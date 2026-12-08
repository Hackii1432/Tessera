package dev.tessera.smoke;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.throwableitemprojectile.IceBall;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BlockTransformers;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.item.component.UseCooldown;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDispenseEvent;
import org.bukkit.event.block.BlockSpreadEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.plugin.java.JavaPlugin;

/** Real Snapshot 9/10 registry data, dispenser dispatch and callback cancellation on a region owner. */
final class NativeSnapshotTenSmoke implements Listener {
    private final JavaPlugin plugin;
    private final String expectedVersion = System.getenv().getOrDefault("TESSERA_SMOKE_MC_VERSION", "26.4-snapshot-10");
    private final boolean hasReleaseCandidateChanges = this.expectedVersion.startsWith("26.4-rc-") || this.expectedVersion.equals("26.4");
    private final boolean hasPreReleaseThreeChanges = this.expectedVersion.equals("26.4-pre-3") || this.hasReleaseCandidateChanges;
    private final boolean hasPreReleaseChanges = this.expectedVersion.startsWith("26.4-pre-") || this.hasReleaseCandidateChanges;
    private final List<String> checks = new ArrayList<>();
    private ServerLevel level;
    private BlockPos pos;
    private String mode = "normal";
    private int events;

    NativeSnapshotTenSmoke(JavaPlugin plugin) { this.plugin = plugin; }

    void start() {
        Bukkit.getPluginManager().registerEvents(this, this.plugin);
        if (this.hasPreReleaseChanges) {
            var server = ((org.bukkit.craftbukkit.CraftServer) Bukkit.getServer()).getServer();
            server.handleConsoleInput("say EARLY_CONSOLE_PROBE");
        }
        this.plugin.getLogger().info("SNAPSHOT_TEN_READY_CLIENTS");
        Bukkit.getGlobalRegionScheduler().runAtFixedRate(this.plugin, task -> {
            if (Bukkit.getOnlinePlayers().isEmpty()) return;
            task.cancel();
            Player player = Bukkit.getOnlinePlayers().iterator().next();
            player.getScheduler().runAtFixedRate(this.plugin, scheduled -> {
                if (!((org.bukkit.craftbukkit.entity.CraftPlayer) player).getHandle().connection.hasClientLoaded()) return;
                scheduled.cancel();
                try {
                    this.level = ((CraftWorld) player.getWorld()).getHandle();
                    this.pos = new BlockPos((player.getLocation().getBlockX() & ~15) + 8, 80, (player.getLocation().getBlockZ() & ~15) + 8);
                    runChecks();
                    if (this.hasPreReleaseChanges) {
                        runPreReleaseChecks(player);
                    }
                    if (this.expectedVersion.equals("26.4-pre-2") || this.hasPreReleaseThreeChanges) {
                        runPreReleaseTwoChecks();
                    }
                    if (this.hasPreReleaseThreeChanges) {
                        checkDispenserHoeFaces();
                        checkContainerVehicleDrops();
                        checkPoweredWitherIceBall();
                        checkCushionCooldown(player);
                    }
                    if (this.hasReleaseCandidateChanges) {
                        checkDatapackProjectile();
                    }
                    checkSnowballBlocking(player);
                } catch (Throwable error) {
                    finish(error);
                }
            }, () -> finish(new AssertionError("player retired before fixture")), 1, 1);
        }, 1, 5);
    }

    private void checkSnowballBlocking(Player player) {
        var handle = ((org.bukkit.craftbukkit.entity.CraftPlayer) player).getHandle();
        player.setGameMode(org.bukkit.GameMode.SURVIVAL);
        player.setInvulnerable(false);
        player.setNoDamageTicks(0);
        handle.stopUsingItem();
        handle.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
        var projectile = snowball(handle);
        double health = player.getHealth();
        require(handle.hurtServer(this.level, this.level.damageSources().thrown(projectile, null), 0.0F)
            && handle.getDeltaMovement().horizontalDistanceSqr() > 0.0 && player.getHealth() == health,
            "snowball-unblocked: tagged zero-damage snowball retained vanilla knockback without health loss");
        projectile.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.PLUGIN);
        player.getInventory().setItemInOffHand(new org.bukkit.inventory.ItemStack(Material.SHIELD));
        handle.startUsingItem(net.minecraft.world.InteractionHand.OFF_HAND);
        var attempts = new java.util.concurrent.atomic.AtomicInteger();
        player.getScheduler().runAtFixedRate(this.plugin, task -> {
            try {
                if (handle.getItemBlockingWith() == null) {
                    if (attempts.incrementAndGet() > 40) throw new AssertionError("shield never became active");
                    return;
                }
                task.cancel();
                player.setNoDamageTicks(0);
                handle.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
                var blockedProjectile = snowball(handle);
                var source = this.level.damageSources().thrown(blockedProjectile, null);
                var blocked = handle.applyItemBlocking(this.level, source, 0.0F);
                require(blocked.isPresent() && blocked.get() == 0.0F, "snowball-block-result: zero blocked damage remained a present blocking result");
                require(!handle.hurtServer(this.level, source, 0.0F) && handle.getDeltaMovement().horizontalDistanceSqr() == 0.0
                    && player.getHealth() == health, "snowball-shield: active shield prevented zero-damage knockback without health loss");
                blockedProjectile.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.PLUGIN);
                if (this.hasPreReleaseChanges) {
                    checkMeleeWhileHoldingSnowball(handle);
                }
                if (this.hasPreReleaseThreeChanges) {
                    checkShieldStopsIceBallThorns(handle);
                }
                handle.stopUsingItem();
                finish(null);
            } catch (Throwable error) { task.cancel(); finish(error); }
        }, () -> finish(new AssertionError("player retired during shield fixture")), 1, 1);
    }

    private void checkMeleeWhileHoldingSnowball(ServerPlayer player) {
        final var attacker = EntityTypes.ZOMBIE.create(this.level, EntitySpawnReason.COMMAND);
        if (attacker == null) throw new AssertionError("Could not create the shield test attacker");
        final Vec3 look = net.minecraft.world.entity.Entity.calculateViewVector(0.0F, player.getYHeadRot());
        attacker.setPos(player.getX() + look.x * 2, player.getY(), player.getZ() + look.z * 2);
        attacker.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SNOWBALL));
        this.level.addFreshEntity(attacker, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CUSTOM);
        try {
            final var blocked = player.applyItemBlocking(this.level, this.level.damageSources().mobAttack(attacker), 4.0F);
            require(blocked.isPresent() && blocked.get() == 4.0F,
                "snowball-melee-shield: a held snowball did not interfere with blocking a melee hit");
        } finally {
            attacker.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.PLUGIN);
        }
    }

    private void checkShieldStopsIceBallThorns(ServerPlayer defender) {
        final var attacker = EntityTypes.COW.create(this.level, EntitySpawnReason.COMMAND);
        if (attacker == null) throw new AssertionError("Could not create the ice ball shooter");
        final Vec3 look = net.minecraft.world.entity.Entity.calculateViewVector(0.0F, defender.getYHeadRot());
        attacker.setPos(defender.getX() + look.x * 2, defender.getY(), defender.getZ() + look.z * 2);
        if (!this.level.addFreshEntity(attacker, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CUSTOM)) {
            throw new AssertionError("Could not register the ice ball shooter");
        }

        final ItemStack previousArmor = defender.getItemBySlot(EquipmentSlot.CHEST);
        final var iceBall = new ProbeIceBall(this.level, attacker);
        iceBall.setDeltaMovement(look.scale(-2.0));
        try {
            final ItemStack armor = new ItemStack(Items.LEATHER_CHESTPLATE);
            // A high test level makes the native Thorns effect deterministic.
            armor.enchant(this.level.registryAccess().getOrThrow(Enchantments.THORNS), 10);
            defender.setItemSlot(EquipmentSlot.CHEST, armor);
            if (!this.level.addFreshEntity(iceBall)) throw new AssertionError("Could not register the ice ball");
            final float defenderHealth = defender.getHealth();
            final float attackerHealth = attacker.getHealth();
            defender.setInvulnerableTime(0);
            iceBall.hit(defender);
            if (defender.getHealth() != defenderHealth || attacker.getHealth() != attackerHealth) {
                throw new AssertionError("A shield-blocked ice ball caused damage to the defender or shooter");
            }

            defender.stopUsingItem();
            defender.setInvulnerableTime(0);
            iceBall.hit(defender);
            require(defender.getHealth() < defenderHealth && attacker.getHealth() < attackerHealth,
                "ice-ball-thorns: a fully blocked ice ball leaves the shooter unharmed and an unblocked hit triggers Thorns");
        } finally {
            if (!iceBall.isRemoved()) iceBall.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.PLUGIN);
            defender.setItemSlot(EquipmentSlot.CHEST, previousArmor);
            attacker.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.PLUGIN);
        }
    }

    private net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball snowball(net.minecraft.server.level.ServerPlayer player) {
        var look = net.minecraft.world.entity.Entity.calculateViewVector(0.0F, player.getYHeadRot());
        var projectile = new net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball(this.level,
            player.getX() + look.x * 2, player.getY() + 1, player.getZ() + look.z * 2, new ItemStack(Items.SNOWBALL));
        projectile.setNoGravity(true);
        projectile.setDeltaMovement(look.scale(-1.0));
        this.level.addFreshEntity(projectile);
        return projectile;
    }

    private void finish(Throwable error) {
        try { Files.writeString(Path.of("snapshot-ten-checks.txt"), String.join("\n", this.checks)); }
        catch (Throwable failure) { if (error == null) error = failure; }
        if (error == null) {
            try {
                this.plugin.getLogger().info("SNAPSHOT_TEN_PASS");
            } catch (Throwable failure) { error = failure; }
        }
        if (error != null) this.plugin.getLogger().log(java.util.logging.Level.SEVERE, "SNAPSHOT_TEN_FAIL", error);
        Bukkit.getGlobalRegionScheduler().execute(this.plugin, Bukkit::shutdown);
    }

    private void runChecks() {
        require(net.minecraft.SharedConstants.getCurrentVersion().id().equals(this.expectedVersion),
            "metadata: actual " + this.expectedVersion + " runtime");
        var legacyOcelot = new CompoundTag();
        legacyOcelot.putString("id", "minecraft:ocelot");
        legacyOcelot.putInt("CatType", 0);
        legacyOcelot.putBoolean("Trusting", true);
        var converted = ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(
            ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.ENTITY, legacyOcelot.copy(), 1903, net.minecraft.SharedConstants.WORLD_VERSION);
        var vanilla = net.minecraft.util.datafix.DataFixers.getDataFixer().update(net.minecraft.util.datafix.fixes.References.ENTITY,
            new com.mojang.serialization.Dynamic<>(net.minecraft.nbt.NbtOps.INSTANCE, legacyOcelot.copy()), 1903, net.minecraft.SharedConstants.WORLD_VERSION).getValue();
        require(converted.getBooleanOr("Trusting", false) && vanilla instanceof CompoundTag tag && tag.getBooleanOr("Trusting", false),
            "migration: existing Ocelot Trusting survived both vanilla and DataConverter upgrade paths");
        var key = ResourceKey.create(Registries.DISPENSE_BEHAVIOR, Identifier.fromNamespaceAndPath("tessera_smoke", "fallback"));
        var chain = this.level.registryAccess().getOrThrow(key);
        require(chain.value().size() == 2 && chain.value().getFirst() instanceof FillBucketDispenseBehavior
            && chain.value().getLast() instanceof DropItemDispenseBehavior, "datapack: loaded new registry behavior list in declared order");

        reset(false);
        var stone = new ItemStack(Items.STONE, 2);
        stone.set(DataComponents.DISPENSE_BEHAVIOR, chain);
        blockEntity().setItem(0, stone);
        dispense();
        require(stone.getCount() == 1 && items().size() == 1 && this.events == 1, "fallback: failed fill_bucket continued to drop_item, one event and one consumed item");

        reset(false);
        this.mode = "cancel";
        stone = new ItemStack(Items.STONE, 2);
        stone.set(DataComponents.DISPENSE_BEHAVIOR, chain);
        blockEntity().setItem(0, stone);
        dispense();
        require(stone.getCount() == 2 && items().isEmpty(), "cancel: cancelled fallback preserved inventory and created no item");

        reset(false);
        this.mode = "amount";
        stone = new ItemStack(Items.STONE, 2);
        blockEntity().setItem(0, stone);
        dispense();
        require(stone.getCount() == 1 && items().size() == 1 && items().getFirst().getItem().getCount() == 3,
            "replacement-amount: changed drop count consumed exactly one original item");

        reset(false);
        this.mode = "replace";
        stone = new ItemStack(Items.STONE, 2);
        blockEntity().setItem(0, stone);
        dispense();
        require(stone.getCount() == 2 && items().isEmpty()
            && !this.level.getEntitiesOfClass(AbstractArrow.class, bounds()).isEmpty(),
            "replacement-chain: changed item followed its new projectile behavior without consuming the original");

        reset(true);
        this.mode = "replace";
        stone = new ItemStack(Items.STONE, 2);
        blockEntity().setItem(0, stone);
        dispense();
        require(stone.getCount() == 1 && items().size() == 1 && items().getFirst().getItem().is(Items.ARROW),
            "dropper: replacement arrow remained an item drop and consumed one original");

        reset(true);
        this.level.setBlockAndUpdate(this.pos.east(), Blocks.CHEST.defaultBlockState());
        this.mode = "cancel-move";
        stone = new ItemStack(Items.STONE, 2);
        blockEntity().setItem(0, stone);
        dispense();
        require(stone.getCount() == 2 && ((net.minecraft.world.Container) this.level.getBlockEntity(this.pos.east())).isEmpty(),
            "dropper-inventory: InventoryMoveItemEvent cancellation preserved both inventories");

        reset(false);
        this.mode = "cancel";
        this.level.setBlockAndUpdate(this.pos.east(), Blocks.WATER.defaultBlockState());
        var bucket = new ItemStack(Items.BUCKET, 2);
        blockEntity().setItem(0, bucket);
        dispense();
        require(bucket.getCount() == 2 && this.level.getBlockState(this.pos.east()).is(Blocks.WATER),
            "bucket: cancelled pickup left the source fluid untouched");

        reset(false);
        this.mode = "cancel";
        this.level.setBlockAndUpdate(this.pos.east(), Blocks.LAVA.defaultBlockState());
        var lavaBucket = new ItemStack(Items.BUCKET, 2);
        blockEntity().setItem(0, lavaBucket);
        dispense();
        require(lavaBucket.getCount() == 2 && this.level.getBlockState(this.pos.east()).is(Blocks.LAVA),
            "lava-bucket: cancelled pickup left the source lava untouched");

        reset(false);
        var boat = new ItemStack(Items.OAK_BOAT);
        boat.set(DataComponents.ENTITY_DATA, TypedEntityData.of(EntityTypes.PIG, new CompoundTag()));
        this.level.setBlockAndUpdate(this.pos.east(), Blocks.WATER.defaultBlockState());
        var source = source();
        require(PlaceBoatDispenseBehavior.INSTANCE.execute(source, boat) instanceof DispenseBehavior.DispenseResult.Failure
            && boat.getCount() == 1, "boat-data: invalid entity_data type rejected without consuming the boat");

        reset(false);
        boat = new ItemStack(Items.OAK_BOAT);
        boat.set(DataComponents.ENTITY_DATA, TypedEntityData.of(EntityTypes.SPRUCE_BOAT, new CompoundTag()));
        this.level.setBlockAndUpdate(this.pos.east(), Blocks.WATER.defaultBlockState());
        blockEntity().setItem(0, boat);
        dispense();
        var boats = this.level.getEntitiesOfClass(net.minecraft.world.entity.vehicle.boat.AbstractBoat.class, bounds());
        require(boat.isEmpty() && boats.size() == 1 && boats.getFirst().getType() == EntityTypes.SPRUCE_BOAT,
            "boat-entity-data: an oak item created the spruce boat specified by entity_data; remaining=" + boat.getCount()
                + ", boats=" + boats.stream().map(e -> e.getType() + "@" + e.position()).toList() + ", events=" + this.events);

        reset(false);
        var cart = new ItemStack(Items.MINECART);
        cart.set(DataComponents.ENTITY_DATA, TypedEntityData.of(EntityTypes.TNT_MINECART, new CompoundTag()));
        this.level.setBlockAndUpdate(this.pos.east().below(), Blocks.STONE.defaultBlockState());
        this.level.setBlockAndUpdate(this.pos.east(), Blocks.RAIL.defaultBlockState());
        blockEntity().setItem(0, cart);
        dispense();
        var carts = this.level.getEntitiesOfClass(net.minecraft.world.entity.vehicle.minecart.AbstractMinecart.class, bounds());
        require(cart.isEmpty() && carts.size() == 1 && carts.getFirst().getType() == EntityTypes.TNT_MINECART,
            "minecart-entity-data: a minecart item created the TNT cart specified by entity_data");

        reset(false);
        var far = this.pos.offset(2048, 0, 0);
        var arrow = new ItemStack(Items.ARROW, 2);
        var offsetShot = ShootProjectileDispenseBehavior.builder().position(new net.minecraft.world.phys.Vec3(2048, 0, 0), 0.7).build();
        require(this.level.getChunkIfLoaded(far.getX() >> 4, far.getZ() >> 4) == null
            && offsetShot.execute(source(), arrow) instanceof DispenseBehavior.DispenseResult.StoppingFailure
            && arrow.getCount() == 2 && this.level.getChunkIfLoaded(far.getX() >> 4, far.getZ() >> 4) == null,
            "ownership: custom projectile offset rejected without loading or consuming across regions");

        reset(false);
        this.mode = "remove-entity";
        var target = new net.minecraft.world.entity.decoration.ArmorStand(this.level, this.pos.getX() + 1.5, this.pos.getY(), this.pos.getZ() + 0.5);
        this.level.addFreshEntity(target, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CUSTOM);
        var helmet = new ItemStack(Items.IRON_HELMET);
        blockEntity().setItem(0, helmet);
        dispense();
        require(target.isRemoved() && helmet.getCount() == 1,
            "equipment-retirement: removing the target in BlockDispenseArmorEvent stopped equipment continuation");

        reset(false);
        this.mode = "remove";
        stone = new ItemStack(Items.STONE, 2);
        blockEntity().setItem(0, stone);
        dispense();
        require(this.level.getBlockState(this.pos).isAir() && items().isEmpty() && stone.getCount() == 2,
            "retirement: removing the dispenser in its event stopped world and inventory continuation");

        reset(false);
        var fireball = new ProbeDragonFireball(this.level);
        fireball.setPos(this.pos.getX() + 3, this.pos.getY() + 10, this.pos.getZ());
        fireball.collide();
        require(fireball.isRemoved(), "dragon-fireball: collision discarded the fireball even with no nearby living entities");
        require(((net.minecraft.core.particles.WaterCurrentDownParticleOptions) org.bukkit.craftbukkit.CraftParticle.createParticleParam(org.bukkit.Particle.CURRENT_DOWN, null)).radius() == 0.5F
            && ((net.minecraft.core.particles.BubbleColumnUpParticleOptions) org.bukkit.craftbukkit.CraftParticle.createParticleParam(org.bukkit.Particle.BUBBLE_COLUMN_UP, null)).popChance() == 0.0F,
            "particles: legacy calls use the Snapshot 9 native defaults");
    }

    private void runPreReleaseChecks(Player player) {
        reset(false);
        final ItemStack stone = new ItemStack(Items.STONE, 2);
        stone.set(DataComponents.DISPENSE_BEHAVIOR,
            Holder.direct(List.of(ShootProjectileDispenseBehavior.DEFAULT, DropItemDispenseBehavior.INSTANCE)));
        blockEntity().setItem(0, stone);
        dispense();
        require(stone.getCount() == 1 && items().size() == 1 && this.events == 1,
            "invalid-projectile-fallback: incompatible item reached the drop step without premature consumption");

        reset(false);
        this.level.setBlockAndUpdate(this.pos.east().below(), Blocks.STONE.defaultBlockState());
        this.level.setBlockAndUpdate(this.pos.east(), Blocks.SNOW.defaultBlockState());
        final ItemStack snow = new ItemStack(Items.SNOW, 2);
        snow.set(DataComponents.DISPENSE_BEHAVIOR, Holder.direct(List.of(PlaceBlockDispenseBehavior.INSTANCE)));
        blockEntity().setItem(0, snow);
        dispense();
        final var state = this.level.getBlockState(this.pos.east());
        require(state.is(Blocks.SNOW) && state.getValue(SnowLayerBlock.LAYERS) == 2 && snow.getCount() == 1 && this.events == 1,
            "stackable-placement: dispenser added a snow layer without placing in the adjacent block");

        final var handle = ((org.bukkit.craftbukkit.entity.CraftPlayer) player).getHandle();
        final var cow = EntityTypes.COW.create(this.level, EntitySpawnReason.COMMAND);
        if (cow == null) throw new AssertionError("Could not create cooldown fixture entity");
        cow.setPos(handle.getX(), handle.getY(), handle.getZ());
        this.level.addFreshEntity(cow, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CUSTOM);
        final ItemStack namedTag = new ItemStack(Items.NAME_TAG, 2);
        final var label = net.minecraft.network.chat.Component.literal("Pre-release cooldown");
        namedTag.set(DataComponents.CUSTOM_NAME, label);
        namedTag.set(DataComponents.USE_COOLDOWN, new UseCooldown(2.0F));
        final ItemStack previous = handle.getItemInHand(InteractionHand.MAIN_HAND);
        try {
            handle.setItemInHand(InteractionHand.MAIN_HAND, namedTag);
            final var interaction = handle.interactOn(cow, InteractionHand.MAIN_HAND, Vec3.ZERO);
            final boolean startsCooldown = !this.hasPreReleaseThreeChanges;
            require(interaction.consumesAction() && label.equals(cow.getCustomName())
                && handle.getCooldowns().isOnCooldown(namedTag) == startsCooldown,
                "interaction-cooldown: naming a cow follows this version's native entity interaction and cooldown rules");
        } finally {
            handle.setItemInHand(InteractionHand.MAIN_HAND, previous);
            cow.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.PLUGIN);
        }
    }

    private void runPreReleaseTwoChecks() {
        final BlockPos wall = this.pos.above(4);
        this.level.setBlockAndUpdate(wall, Blocks.COBBLESTONE_WALL.defaultBlockState());
        this.level.setBlockAndUpdate(wall.east(), Blocks.STONE.defaultBlockState());
        final WallSide uncovered = this.level.getBlockState(wall).getValue(WallBlock.EAST);
        this.level.setBlockAndUpdate(wall.above(), Blocks.HONEY_BLOCK.defaultBlockState());
        require(uncovered == WallSide.LOW && this.level.getBlockState(wall).getValue(WallBlock.EAST) == WallSide.TALL,
            "wall-side-shape: honey above a wall raises its connected side using the new tag");

        final var fireball = EntityTypes.FIREBALL.create(this.level, EntitySpawnReason.COMMAND);
        if (fireball == null) throw new AssertionError("Could not create the fireball height fixture");
        final int cutoff = this.level.getMaxY() + 30;
        fireball.setPos(this.pos.getX() + 0.5, cutoff, this.pos.getZ() + 0.5);
        if (!this.level.addFreshEntity(fireball, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CUSTOM)) {
            throw new AssertionError("Could not register the fireball height fixture");
        }
        try {
            fireball.tick();
            if (fireball.isRemoved()) throw new AssertionError("Fireball despawned at the height limit");
            fireball.setPos(this.pos.getX() + 0.5, cutoff + 1, this.pos.getZ() + 0.5);
            fireball.tick();
            require(fireball.isRemoved() && fireball.removeEventCause == org.bukkit.event.entity.EntityRemoveEvent.Cause.OUT_OF_WORLD,
                "fireball-height: fireball survives at the limit and despawns above it with the out-of-world cause");
        } finally {
            if (!fireball.isRemoved()) fireball.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.PLUGIN);
        }

        final var cube = EntityTypes.SULFUR_CUBE.create(this.level, EntitySpawnReason.COMMAND);
        if (cube == null) throw new AssertionError("Could not create the sulfur cube fixture");
        cube.setItemSlot(EquipmentSlot.BODY, new ItemStack(Items.TNT));
        final boolean readyBeforePriming = cube.readyForShearing();
        cube.setFuse(80);
        require(readyBeforePriming && cube.isPrimed() && !cube.readyForShearing(),
            "sulfur-cube-shears: a primed sulfur cube cannot eject its item using shears");
    }

    private void checkDispenserHoeFaces() {
        reset(false);
        final var hoe = this.level.registryAccess().lookupOrThrow(Registries.BLOCK_TRANSFORMER).getOrThrow(BlockTransformers.HOE);
        final var transform = Holder.direct(List.<DispenseBehavior>of(new TransformBlockDispenseBehavior(hoe)));
        final BlockPos dirtAbove = this.pos.above();
        final BlockPos dirtBeside = this.pos.east();
        final ItemStack tool = new ItemStack(Items.STONE_HOE);
        tool.set(DataComponents.DISPENSE_BEHAVIOR, transform);

        this.level.setBlockAndUpdate(dirtAbove, Blocks.DIRT.defaultBlockState());
        this.level.setBlockAndUpdate(this.pos, this.level.getBlockState(this.pos).setValue(DispenserBlock.FACING, Direction.UP));
        blockEntity().setItem(0, tool);
        dispense();
        if (!this.level.getBlockState(dirtAbove).is(Blocks.DIRT)) {
            throw new AssertionError("An upward dispenser tilled dirt from its underside");
        }

        reset(false);
        this.mode = "cancel-transform";
        this.level.setBlockAndUpdate(dirtBeside, Blocks.DIRT.defaultBlockState());
        blockEntity().setItem(0, tool.copy());
        dispense();
        if (!this.level.getBlockState(dirtBeside).is(Blocks.DIRT) || this.events != 1) {
            throw new AssertionError("Cancelling BlockSpreadEvent did not stop the dispenser transformation");
        }

        reset(false);
        this.level.setBlockAndUpdate(dirtBeside, Blocks.DIRT.defaultBlockState());
        blockEntity().setItem(0, tool.copy());
        dispense();
        require(this.level.getBlockState(dirtBeside).is(Blocks.FARMLAND) && this.events == 1,
            "dispenser-hoe-face: side tilling succeeds, underside tilling is rejected and both Bukkit events are preserved");
    }

    private void checkContainerVehicleDrops() {
        final var rules = this.level.getGameRules();
        final boolean previous = rules.get(GameRules.ENTITY_DROPS);
        try {
            for (final boolean drops : new boolean[] {false, true}) {
                rules.set(GameRules.ENTITY_DROPS, drops, this.level);
                for (final var type : List.of(EntityTypes.CHEST_MINECART, EntityTypes.HOPPER_MINECART,
                    EntityTypes.OAK_CHEST_BOAT, EntityTypes.BAMBOO_CHEST_RAFT)) {
                    reset(false);
                    final VehicleEntity vehicle = type.create(this.level, EntitySpawnReason.COMMAND);
                    if (vehicle == null) throw new AssertionError("Could not create vehicle " + type);
                    final BlockPos vehiclePos = this.pos.above(2);
                    vehicle.setPos(vehiclePos.getX() + 0.5, vehiclePos.getY(), vehiclePos.getZ() + 0.5);
                    ((ContainerEntity) vehicle).setItem(0, new ItemStack(Items.DIAMOND, 3));
                    if (!this.level.addFreshEntity(vehicle, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CUSTOM)) {
                        throw new AssertionError("Could not register vehicle " + type);
                    }
                    if (!vehicle.hurtServer(this.level, vehicle.damageSources().generic(), 20.0F)) {
                        throw new AssertionError("Could not damage vehicle " + type);
                    }
                    final int diamonds = items().stream().map(ItemEntity::getItem)
                        .filter(stack -> stack.is(Items.DIAMOND)).mapToInt(ItemStack::getCount).sum();
                    if (!vehicle.isRemoved() || diamonds != (drops ? 3 : 0)) {
                        throw new AssertionError("Wrong inventory drops for " + type + " with entity_drops=" + drops + ": " + diamonds);
                    }
                }
            }
        } finally {
            rules.set(GameRules.ENTITY_DROPS, previous, this.level);
        }
        this.checks.add("vehicle-container-drops: all four container vehicles respect entity_drops and emit their inventory once");
    }

    private void checkPoweredWitherIceBall() {
        reset(false);
        final var wither = EntityTypes.WITHER.create(this.level, EntitySpawnReason.COMMAND);
        final var iceBall = EntityTypes.ICE_BALL.create(this.level, EntitySpawnReason.COMMAND);
        if (wither == null || iceBall == null) throw new AssertionError("Could not create Wither and ice ball test entities");
        final BlockPos witherPos = this.pos.above(2);
        wither.setPos(witherPos.getX() + 0.5, witherPos.getY(), witherPos.getZ() + 0.5);
        if (!this.level.addFreshEntity(wither, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CUSTOM)) {
            throw new AssertionError("Could not register Wither");
        }
        try {
            final var hit = this.level.damageSources().thrown(iceBall, null);
            final float belowHalfHealth = wither.getMaxHealth() * 0.4F;
            wither.setHealth(belowHalfHealth);
            if (!wither.isPowered() || wither.hurtServer(this.level, hit, 3.0F) || wither.getHealth() != belowHalfHealth) {
                throw new AssertionError("Ice ball damaged a powered Wither");
            }
            wither.setHealth(wither.getMaxHealth());
            require(wither.hurtServer(this.level, hit, 3.0F) && wither.getHealth() < wither.getMaxHealth(),
                "wither-ice-ball: the Wither rejects ice ball damage below half health and accepts it above half health");
        } finally {
            wither.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.PLUGIN);
        }
    }

    private void checkCushionCooldown(Player player) {
        final var handle = ((org.bukkit.craftbukkit.entity.CraftPlayer) player).getHandle();
        final var cushion = EntityTypes.CUSHION.create(this.level, EntitySpawnReason.COMMAND);
        if (cushion == null) throw new AssertionError("Could not create the cushion fixture");
        cushion.setPos(handle.getX(), handle.getY(), handle.getZ());
        if (!this.level.addFreshEntity(cushion, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CUSTOM)) {
            throw new AssertionError("Could not register the cushion");
        }
        final ItemStack pearl = new ItemStack(Items.ENDER_PEARL);
        final ItemStack previous = handle.getItemInHand(InteractionHand.MAIN_HAND);
        try {
            handle.setItemInHand(InteractionHand.MAIN_HAND, pearl);
            final var mounted = handle.interactOn(cushion, InteractionHand.MAIN_HAND, Vec3.ZERO);
            require(mounted.consumesAction() && handle.getVehicle() == cushion && !handle.getCooldowns().isOnCooldown(pearl),
                "cushion-cooldown: mounting a cushion does not start the held Ender pearl cooldown");
        } finally {
            handle.stopRiding();
            handle.setItemInHand(InteractionHand.MAIN_HAND, previous);
            cushion.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.PLUGIN);
        }
    }

    private void checkDatapackProjectile() {
        reset(false);
        final var key = ResourceKey.create(Registries.DISPENSE_BEHAVIOR, Identifier.fromNamespaceAndPath("tessera_smoke", "arrow"));
        final var behavior = this.level.registryAccess().getOrThrow(key);
        final ItemStack arrows = new ItemStack(Items.ARROW, 2);
        arrows.set(DataComponents.DISPENSE_BEHAVIOR, behavior);
        blockEntity().setItem(0, arrows);
        dispense();
        require(behavior.value().getFirst() instanceof ShootProjectileDispenseBehavior projectileBehavior
                && projectileBehavior.power() == 1.25F && projectileBehavior.uncertainty() == 0.0F
                && this.level.getEntitiesOfClass(AbstractArrow.class, bounds()).size() == 1
                && arrows.getCount() == 1 && this.events == 1,
            "datapack-projectile: a format 129.0 behavior fired one arrow and delivered one BlockDispenseEvent");
    }

    private void reset(boolean dropper) {
        this.mode = "normal";
        this.events = 0;
        if (this.level.getBlockEntity(this.pos) instanceof DispenserBlockEntity previous) previous.clearContent();
        for (var entity : this.level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, bounds(), e -> !(e instanceof net.minecraft.world.entity.player.Player))) entity.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.PLUGIN);
        this.level.setBlockAndUpdate(this.pos.east(), Blocks.AIR.defaultBlockState());
        this.level.setBlockAndUpdate(this.pos, Blocks.AIR.defaultBlockState());
        this.level.setBlockAndUpdate(this.pos, (dropper ? Blocks.DROPPER : Blocks.DISPENSER).defaultBlockState().setValue(DispenserBlock.FACING, Direction.EAST));
    }

    private DispenserBlockEntity blockEntity() { return (DispenserBlockEntity) this.level.getBlockEntity(this.pos); }
    private BlockSource source() { return new BlockSource(this.level, this.pos, this.level.getBlockState(this.pos), blockEntity()); }
    private AABB bounds() { return new AABB(this.pos).inflate(5); }
    private List<ItemEntity> items() { return this.level.getEntitiesOfClass(ItemEntity.class, bounds()); }
    private void dispense() { ((DispenserBlock) this.level.getBlockState(this.pos).getBlock()).dispenseFrom(this.level, this.level.getBlockState(this.pos), this.pos); }

    @EventHandler
    public void dispenseEvent(BlockDispenseEvent event) {
        if (this.pos == null || event.getBlock().getX() != this.pos.getX() || event.getBlock().getY() != this.pos.getY() || event.getBlock().getZ() != this.pos.getZ()) return;
        ++this.events;
        switch (this.mode) {
            case "cancel" -> event.setCancelled(true);
            case "amount" -> event.setItem(new org.bukkit.inventory.ItemStack(Material.STONE, 3));
            case "replace" -> event.setItem(new org.bukkit.inventory.ItemStack(Material.ARROW));
            case "remove" -> {
                // Exclude the ordinary container drops from this continuation check.
                blockEntity().clearContent();
                event.getBlock().setType(Material.AIR, false);
            }
            case "remove-entity" -> { if (event instanceof org.bukkit.event.block.BlockDispenseArmorEvent armor) armor.getTargetEntity().remove(); }
        }
    }

    @EventHandler
    public void spreadEvent(BlockSpreadEvent event) {
        if (this.mode.equals("cancel-transform") && event.getSource().equals(org.bukkit.craftbukkit.block.CraftBlock.at(this.level, this.pos))) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void moveEvent(InventoryMoveItemEvent event) { if (this.mode.equals("cancel-move")) event.setCancelled(true); }

    private void require(boolean ok, String check) { if (!ok) throw new AssertionError(check); this.checks.add(check); }

    private static final class ProbeDragonFireball extends net.minecraft.world.entity.projectile.hurtingprojectile.DragonFireball {
        ProbeDragonFireball(ServerLevel level) { super(EntityTypes.DRAGON_FIREBALL, level); }
        void collide() { super.onHit(new net.minecraft.world.phys.BlockHitResult(this.position(), Direction.UP, this.blockPosition(), false)); }
    }

    private static final class ProbeIceBall extends IceBall {
        ProbeIceBall(ServerLevel level, net.minecraft.world.entity.LivingEntity shooter) {
            super(level, shooter, new ItemStack(Items.ICE_BALL));
        }

        void hit(ServerPlayer defender) {
            super.onHitEntity(new EntityHitResult(defender));
        }
    }
}
