package io.papermc.paper.porting;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.plugin.PluginManager;
import org.bukkit.support.environment.AllFeatures;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@AllFeatures
class Snapshot7NaturalHealingTest {
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void naturalHealingRetainsPluginAmountCancellationReasonAndFastRegen(boolean cancelled) {
        LivingEntity entity = mock(LivingEntity.class);
        entity.valid = true;
        when(entity.getHealth()).thenReturn(10.0F);
        when(entity.getMaxHealth()).thenReturn(20.0F);
        when(entity.canHealNaturally()).thenCallRealMethod();
        when(entity.getBukkitEntity()).thenReturn(mock(CraftLivingEntity.class));
        ServerLevel level = mock(ServerLevel.class);
        CraftServer server = mock(CraftServer.class);
        PluginManager plugins = mock(PluginManager.class);
        when(entity.level()).thenReturn(level);
        when(level.getCraftServer()).thenReturn(server);
        when(server.getPluginManager()).thenReturn(plugins);
        doCallRealMethod().when(entity).healNaturally(anyFloat(), any(), anyBoolean());
        doCallRealMethod().when(entity).heal(anyFloat(), any(), anyBoolean());
        doAnswer(call -> {
            EntityRegainHealthEvent event = call.getArgument(0);
            assertEquals(EntityRegainHealthEvent.RegainReason.SATIATED, event.getRegainReason());
            assertEquals(2.0, event.getAmount());
            assertTrue(event.isFastRegen());
            event.setAmount(3.0);
            event.setCancelled(cancelled);
            return null;
        }).when(plugins).callEvent(any(EntityRegainHealthEvent.class));
        entity.healNaturally(2.0F, EntityRegainHealthEvent.RegainReason.SATIATED, true);
        verify(plugins).callEvent(any(EntityRegainHealthEvent.class));
        if (cancelled) verify(entity, never()).setHealth(anyFloat());
        else verify(entity).setHealth(13.0F);
    }

    @ParameterizedTest
    @ValueSource(floats = {0.0F, 20.0F, 24.0F})
    void naturalHealingDoesNotHealDeadFullOrOverfullEntities(float health) {
        LivingEntity entity = mock(LivingEntity.class);
        when(entity.getHealth()).thenReturn(health);
        when(entity.getMaxHealth()).thenReturn(20.0F);
        when(entity.canHealNaturally()).thenCallRealMethod();
        doCallRealMethod().when(entity).healNaturally(anyFloat(), any(), anyBoolean());
        entity.healNaturally(2.0F, EntityRegainHealthEvent.RegainReason.EATING, false);
        verify(entity, never()).heal(anyFloat(), any(), anyBoolean());
        verify(entity, never()).setHealth(anyFloat());
    }
}
