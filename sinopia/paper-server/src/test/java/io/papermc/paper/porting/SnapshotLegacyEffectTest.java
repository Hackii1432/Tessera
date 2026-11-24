package io.papermc.paper.porting;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import org.bukkit.Effect;
import org.bukkit.craftbukkit.CraftEffect;
import org.bukkit.support.environment.VanillaFeature;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@VanillaFeature
@SuppressWarnings("removal")
class SnapshotLegacyEffectTest {
    @Test
    void removedWorldEventsStillProduceTheReplacementSounds() {
        var pos = new BlockPos(-3, 70, 8);
        for (Effect effect : new Effect[] {Effect.DISPENSER_PROJECTILE_LAUNCH, Effect.FIREWORK_SHOOT, Effect.WIND_CHARGE_SHOOT}) {
            var packet = assertInstanceOf(ClientboundSoundPacket.class, CraftEffect.createPacket(effect, pos, 0));
            assertEquals(SoundSource.BLOCKS, packet.getSource());
            assertEquals(-2.5, packet.getX());
            assertEquals(70.5, packet.getY());
            assertEquals(8.5, packet.getZ());
            switch (effect) {
                case DISPENSER_PROJECTILE_LAUNCH -> assertEquals(SoundEvents.DISPENSER_LAUNCH, packet.getSound());
                case FIREWORK_SHOOT -> assertEquals(SoundEvents.FIREWORK_ROCKET_SHOOT, packet.getSound());
                case WIND_CHARGE_SHOOT -> assertEquals(SoundEvents.WIND_CHARGE_THROW, packet.getSound());
                default -> fail("Unexpected legacy effect");
            }
            if (effect == Effect.WIND_CHARGE_SHOOT) {
                assertEquals(0.5F, packet.getVolume());
                assertTrue(packet.getPitch() >= 1.0F / 3.0F && packet.getPitch() < 0.5F);
            } else {
                assertEquals(1.0F, packet.getVolume());
                assertEquals(1.2F, packet.getPitch());
            }
        }
        assertInstanceOf(ClientboundLevelEventPacket.class, CraftEffect.createPacket(Effect.DISPENSER_DISPENSE, pos, 0));
    }
}
