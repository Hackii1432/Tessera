package dev.tessera.smoke;

import ca.spottedleaf.moonrise.common.util.TickThread;
import io.papermc.paper.threadedregions.TickRegionScheduler;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.debug.DebugSubscription;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.TrackingDebugSynchronizer;
import net.minecraft.world.level.ChunkPos;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/** Actual native debug ticking with real remote clients, not a simulated collection. */
final class NativeDebugOwnershipSmoke {
    private final JavaPlugin plugin;
    private final List<String> checks = new CopyOnWriteArrayList<>();
    private final AtomicInteger getterCalls = new AtomicInteger();
    private final AtomicInteger foreignGetterCalls = new AtomicInteger();
    private World world, nether;
    private ServerPlayer firstHandle, secondHandle;
    private org.bukkit.entity.Entity sentinel;

    NativeDebugOwnershipSmoke(JavaPlugin plugin) { this.plugin = plugin; }

    void start() {
        List<Integer> ids = new ArrayList<>();
        for (DebugSubscription<?> subscription : BuiltInRegistries.DEBUG_SUBSCRIPTION) ids.add(BuiltInRegistries.DEBUG_SUBSCRIPTION.getId(subscription));
        this.plugin.getLogger().info("DEBUG_SUBSCRIPTION_IDS " + ids);
        this.plugin.getLogger().info("DEBUG_READY_CLIENTS");
        Bukkit.getGlobalRegionScheduler().runAtFixedRate(this.plugin, task -> {
            if (Bukkit.getOnlinePlayers().size() != 3) return;
            task.cancel();
            Bukkit.getAsyncScheduler().runNow(this.plugin, ignored -> run());
        }, 1, 5);
    }

    private void run() {
        try {
            Player one = Bukkit.getPlayerExact("DebugAlpha"), two = Bukkit.getPlayerExact("DebugBeta"), guest = Bukkit.getPlayerExact("DebugGuest");
            require(one != null && two != null && guest != null, "three native connected clients");
            this.world = on(one, one::getWorld).get(10, TimeUnit.SECONDS);
            this.nether = global(() -> Bukkit.getWorlds().stream().filter(w -> w.getEnvironment() == World.Environment.NETHER).findFirst().orElseThrow()).get(10, TimeUnit.SECONDS);
            prepare(this.world, 0).get(60, TimeUnit.SECONDS);
            prepare(this.world, 128).get(60, TimeUnit.SECONDS);
            prepare(this.nether, 0).get(60, TimeUnit.SECONDS);
            move(one, this.world, 8.5); move(two, this.world, 2056.5); move(guest, this.world, 10.5);
            this.firstHandle = on(one, () -> nativePlayer(one)).get(10, TimeUnit.SECONDS);
            this.secondHandle = on(two, () -> nativePlayer(two)).get(10, TimeUnit.SECONDS);
            require(on(one, TickRegionScheduler::getCurrentRegion).get(10, TimeUnit.SECONDS) != on(two, TickRegionScheduler::getCurrentRegion).get(10, TimeUnit.SECONDS), "two native independent regions");
            on(one, () -> { scene(one); return null; }).get(10, TimeUnit.SECONDS);
            on(two, () -> { scene(two); return null; }).get(10, TimeUnit.SECONDS);
            this.sentinel = on(one, () -> one.getWorld().spawnEntity(one.getLocation().add(1, 0, 0), EntityType.COW)).get(10, TimeUnit.SECONDS);
            int initialAge = on(one, () -> ((CraftEntity)this.sentinel).getHandle().tickCount).get(10, TimeUnit.SECONDS);
            waitFor(() -> this.getterCalls.get() >= 20, "real native source getters polled in both regions");
            require(on(one, () -> ((CraftEntity)this.sentinel).getHandle().tickCount).get(10, TimeUnit.SECONDS) > initialAge, "gameplay sentinel ticks before freeze");
            on(guest, () -> { require(!nativePlayer(guest).debugSubscriptions().iterator().hasNext(), "non-OP debug subscriptions rejected"); return null; }).get(10, TimeUnit.SECONDS);
            phase("parallel");
            pause(1800);
            require(this.foreignGetterCalls.get() == 0, "foreign cached source getters never evaluated");

            // Freeze normal gameplay, while native connection/debug control continues.
            global(() -> { net.minecraft.server.MinecraftServer.getServer().tickRateManager().setFrozen(true); return null; }).get(10, TimeUnit.SECONDS);
            phase("freeze");
            on(one, () -> { scene(one); return null; }).get(10, TimeUnit.SECONDS);
            on(two, () -> { scene(two); return null; }).get(10, TimeUnit.SECONDS);
            int frozenAge = on(one, () -> ((CraftEntity)this.sentinel).getHandle().tickCount).get(10, TimeUnit.SECONDS);
            int before = this.getterCalls.get();
            pause(1800);
            require(this.getterCalls.get() > before, "debug sources continue during tick freeze");
            require(on(one, () -> ((CraftEntity)this.sentinel).getHandle().tickCount).get(10, TimeUnit.SECONDS) == frozenAge, "gameplay sentinel remains frozen while debug traffic continues");
            global(() -> { net.minecraft.server.MinecraftServer.getServer().tickRateManager().setFrozen(false); return null; }).get(10, TimeUnit.SECONDS);

            // Controlled subscription cancellation, re-subscription and permission changes.
            phase("steady"); pause(400);
            on(one, () -> { nativePlayer(one).requestDebugSubscriptions(Set.of()); return null; }).get(10, TimeUnit.SECONDS);
            on(two, () -> { nativePlayer(two).requestDebugSubscriptions(Set.of()); return null; }).get(10, TimeUnit.SECONDS);
            pause(450);
            require(!net.minecraft.server.MinecraftServer.getServer().debugSubscribers().hasAnySubscriberFor(DebugSubscriptions.POIS), "global snapshot drops cancelled subscriptions");
            on(one, () -> { subscribe(one); return null; }).get(10, TimeUnit.SECONDS);
            on(two, () -> { subscribe(two); return null; }).get(10, TimeUnit.SECONDS);
            pause(500);
            require(net.minecraft.server.MinecraftServer.getServer().debugSubscribers().hasAnySubscriberFor(DebugSubscriptions.POIS), "global snapshot republishes subscriptions");
            global(() -> { one.setOp(false); return null; }).get(10, TimeUnit.SECONDS);
            pause(350);
            on(one, () -> { require(nativePlayer(one).debugSubscriptions().isEmpty(), "OP revocation removes effective subscriptions"); return null; }).get(10, TimeUnit.SECONDS);
            global(() -> { one.setOp(true); return null; }).get(10, TimeUnit.SECONDS);
            on(one, () -> { subscribe(one); return null; }).get(10, TimeUnit.SECONDS);

            // Real merge and subsequent separation must rebuild owner-bound state.
            Object original = on(two, () -> nativePlayer(two).level().getCurrentWorldData().debugSynchronizers).get(10, TimeUnit.SECONDS);
            // Moving both players together would only test entity transfer. Keep
            // them 128 chunks apart and connect their actual loaded regions.
            phase("merging");
            var bridge = new ArrayList<CompletableFuture<Void>>();
            for (int x = 1; x < 128; x++) bridge.add(bridgeChunk(x, true));
            CompletableFuture.allOf(bridge.toArray(CompletableFuture[]::new)).get(90, TimeUnit.SECONDS);
            waitFor(() -> on(one, TickRegionScheduler::getCurrentRegion).get(5, TimeUnit.SECONDS) == on(two, TickRegionScheduler::getCurrentRegion).get(5, TimeUnit.SECONDS), "native region merge");
            on(one, () -> { scene(one); return null; }).get(10, TimeUnit.SECONDS);
            phase("merged"); pause(700);
            bridge.clear();
            for (int x = 1; x < 128; x++) bridge.add(bridgeChunk(x, false));
            CompletableFuture.allOf(bridge.toArray(CompletableFuture[]::new)).get(30, TimeUnit.SECONDS);
            waitFor(() -> on(one, TickRegionScheduler::getCurrentRegion).get(5, TimeUnit.SECONDS) != on(two, TickRegionScheduler::getCurrentRegion).get(5, TimeUnit.SECONDS), "native region separation after merge");
            require(original != on(two, () -> nativePlayer(two).level().getCurrentWorldData().debugSynchronizers).get(10, TimeUnit.SECONDS), "debug state is rebuilt after region lifecycle change");
            on(two, () -> { scene(two); return null; }).get(10, TimeUnit.SECONDS);

            move(two, this.nether, 8.5);
            on(two, () -> { scene(two); return null; }).get(10, TimeUnit.SECONDS);
            phase("dimension"); pause(700);
            move(two, this.world, 2056.5);
            on(two, () -> { scene(two); return null; }).get(10, TimeUnit.SECONDS);
            phase("returned"); pause(700);
            require(this.foreignGetterCalls.get() == 0, "dimension and region changes never evaluate old foreign sources");

            // Cached removed entities are rejected even if their drop hook was missed.
            on(one, () -> {
                var mob = one.getWorld().spawnEntity(one.getLocation().add(2, 0, 0), EntityType.COW);
                var handle = ((CraftEntity)mob).getHandle();
                source(one).registerEntity(handle, () -> { this.foreignGetterCalls.incrementAndGet(); return List.of(); });
                mob.remove();
                return null;
            }).get(10, TimeUnit.SECONDS);
            pause(300);
            require(this.foreignGetterCalls.get() == 0, "removed cached entities are retired without evaluating getter");

            phase("disconnect");
            this.plugin.getLogger().info("DEBUG_DISCONNECT_BETA");
            waitFor(() -> Bukkit.getPlayerExact("DebugBeta") == null, "normal client disconnect observed");
            pause(350);
            require(global(() -> net.minecraft.server.MinecraftServer.getServer().getPlayerList().getPlayerByName("DebugBeta") == null).get(10, TimeUnit.SECONDS), "disconnected native player removed");
            on(one, () -> { nativePlayer(one).requestDebugSubscriptions(Set.of()); return null; }).get(10, TimeUnit.SECONDS);
            pause(350);
            require(net.minecraft.server.MinecraftServer.getServer().debugSubscribers().enabledSubscriptions().isEmpty(), "no stale subscriber or login after disconnect and cancellation");
            require(Bukkit.getOnlinePlayers().size() == 2, "remaining clients stay connected");
            Files.writeString(Path.of("debug-checks.txt"), String.join("\n", this.checks));
            this.plugin.getLogger().info("DEBUG_PASS " + this.checks.size() + " checks, native getter polls=" + this.getterCalls.get());
        } catch (Throwable failure) {
            this.plugin.getLogger().log(java.util.logging.Level.SEVERE, "DEBUG_FAIL", failure);
        } finally {
            global(() -> { net.minecraft.server.MinecraftServer.getServer().tickRateManager().setFrozen(false); Bukkit.shutdown(); return null; });
        }
    }

    @SuppressWarnings("unchecked")
    private TrackingDebugSynchronizer.SourceSynchronizer<List<net.minecraft.util.debug.DebugStructureInfo>> source(Player player) throws Exception {
        Object state = nativePlayer(player).level().getCurrentWorldData().debugSynchronizers;
        Field field = state.getClass().getDeclaredField("sourceSynchronizers"); field.setAccessible(true);
        return (TrackingDebugSynchronizer.SourceSynchronizer<List<net.minecraft.util.debug.DebugStructureInfo>>) ((Map<?, ?>)field.get(state)).get(DebugSubscriptions.STRUCTURES);
    }

    private void scene(Player player) throws Exception {
        ServerPlayer handle = nativePlayer(player);
        require(TickThread.isTickThreadFor(handle), "native scene runs on actual player owner");
        // Establish the native active state before installing the counted test
        // source: the first normal wake-up would otherwise replace that source.
        subscribe(player);
        handle.level().debugSynchronizers().tick(net.minecraft.server.MinecraftServer.getServer().debugSubscribers());
        player.setInvulnerable(true);
        BlockPos pos = handle.blockPosition().offset(2, 0, 2);
        player.getWorld().getBlockAt(pos.getX(), pos.getY(), pos.getZ()).setType(Material.BEE_NEST);
        var mob = player.getWorld().spawnEntity(player.getLocation().add(3, 0, 0), EntityType.VILLAGER);
        mob.setGravity(false); mob.setInvulnerable(true);
        ((org.bukkit.entity.Mob)mob).setAI(false);
        var nativeMob = (net.minecraft.world.entity.Mob)((CraftEntity)mob).getHandle();
        ServerPlayer opponent = player.getName().equals("DebugAlpha") ? this.secondHandle : this.firstHandle;
        nativeMob.getBrain().setMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.NEAREST_PLAYERS, List.of(opponent));
        var level = handle.level();
        var dump = net.minecraft.util.debug.DebugBrainDump.takeBrainDump(level, nativeMob);
        boolean localOpponent = TickThread.isTickThreadFor(opponent) && !opponent.isRemoved() && opponent.level() == level;
        String expected = localOpponent ? opponent.getPlainTextName() : net.minecraft.network.protocol.game.DebugEntityNameGenerator.getEntityName(opponent.getUUID());
        require(dump.memories().stream().anyMatch(memory -> memory.contains(expected)),
            (localOpponent ? "native brain dump retains local names" : "native brain dump resolves foreign memory by UUID") + "; expected=" + expected + "; memories=" + dump.memories());
        if (!localOpponent) source(player).registerEntity(opponent, () -> { this.foreignGetterCalls.incrementAndGet(); throw new AssertionError("foreign entity getter"); });
        nativeMob.getNavigation().moveTo(player.getX() + 5, 4, player.getZ(), 1.0);
        ChunkPos chunk = ChunkPos.containing(pos);
        source(player).registerChunk(chunk, () -> {
            if (!TickThread.isTickThreadFor(level, chunk)) { this.foreignGetterCalls.incrementAndGet(); throw new AssertionError("foreign debug getter"); }
            this.getterCalls.incrementAndGet();
            return List.of();
        });
        source(player).registerBlockEntity(pos.offset(100000, 0, 0), () -> { this.foreignGetterCalls.incrementAndGet(); throw new AssertionError("foreign block getter"); });
        level.debugSynchronizers().registerEntity(((CraftEntity)mob).getHandle());
        level.debugSynchronizers().broadcastEventToTracking(pos, DebugSubscriptions.NEIGHBOR_UPDATES, pos);
    }

    private void subscribe(Player player) {
        Set<DebugSubscription<?>> all = new java.util.HashSet<>();
        BuiltInRegistries.DEBUG_SUBSCRIPTION.forEach(all::add);
        nativePlayer(player).requestDebugSubscriptions(all);
    }

    private static ServerPlayer nativePlayer(Player player) { return ((CraftPlayer)player).getHandle(); }
    private void phase(String phase) { this.plugin.getLogger().info("DEBUG_PHASE " + phase); }
    private static void pause(long millis) throws InterruptedException { Thread.sleep(millis); }
    private void waitFor(Callable<Boolean> condition, String description) throws Exception {
        long until = System.nanoTime() + TimeUnit.SECONDS.toNanos(45);
        while (!condition.call() && System.nanoTime() < until) pause(100);
        require(condition.call(), description);
    }
    private void move(Player player, World world, double x) throws Exception {
        require(on(player, () -> player.teleportAsync(new Location(world, x, 5, 8.5))).get(10, TimeUnit.SECONDS).get(50, TimeUnit.SECONDS), "native player transfer " + player.getName() + " " + world.getName() + " " + x);
    }
    private CompletableFuture<Void> prepare(World world, int x) {
        return world.getChunkAtAsync(x, 0, true).thenCompose(chunk -> {
            var future = new CompletableFuture<Void>();
            Bukkit.getRegionScheduler().execute(this.plugin, world, x, 0, () -> {
                try {
                    chunk.addPluginChunkTicket(this.plugin);
                    for (int dx = 0; dx < 16; dx++) for (int dz = 0; dz < 16; dz++) chunk.getBlock(dx, 3, dz).setType(Material.STONE);
                    future.complete(null);
                } catch (Throwable failure) { future.completeExceptionally(failure); }
            });
            return future;
        });
    }
    private CompletableFuture<Void> bridgeChunk(int x, boolean add) {
        CompletableFuture<?> loaded = add ? this.world.getChunkAtAsync(x, 0, true) : CompletableFuture.completedFuture(null);
        return loaded.thenCompose(ignored -> {
            var future = new CompletableFuture<Void>();
            Bukkit.getRegionScheduler().execute(this.plugin, this.world, x, 0, () -> {
                try {
                    var level = ((org.bukkit.craftbukkit.CraftWorld)this.world).getHandle();
                    if (!TickThread.isTickThreadFor(level, new ChunkPos(x, 0))) throw new AssertionError("bridge ticket is not on its native owner");
                    if (add) this.world.addPluginChunkTicket(x, 0, this.plugin);
                    else this.world.removePluginChunkTicket(x, 0, this.plugin);
                    future.complete(null);
                } catch (Throwable failure) { future.completeExceptionally(failure); }
            });
            return future;
        });
    }
    private <T> CompletableFuture<T> on(Player player, Callable<T> action) {
        return ((CraftEntity)player).taskScheduler.scheduleRestore(entity -> {
            try { return CompletableFuture.completedFuture(action.call()); }
            catch (Throwable failure) { return CompletableFuture.failedFuture(failure); }
        }).toCompletableFuture();
    }
    private <T> CompletableFuture<T> global(Callable<T> action) {
        var future = new CompletableFuture<T>();
        Bukkit.getGlobalRegionScheduler().execute(this.plugin, () -> {
            try { future.complete(action.call()); } catch (Throwable failure) { future.completeExceptionally(failure); }
        }); return future;
    }
    private void require(boolean condition, String description) { if (!condition) throw new AssertionError(description); this.checks.add(description); }
}
