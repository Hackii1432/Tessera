package io.papermc.paper.porting;

import net.minecraft.core.particles.BubbleColumnUpParticleOptions;
import net.minecraft.core.particles.WaterCurrentDownParticleOptions;
import org.bukkit.Particle;
import org.bukkit.craftbukkit.CraftParticle;
import org.bukkit.support.environment.VanillaFeature;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@VanillaFeature
class SnapshotParticleOptionsTest {
    @Test
    void existingNoDataCallsUseTheNativeDefaults() {
        assertEquals(0.5F, ((WaterCurrentDownParticleOptions) CraftParticle.createParticleParam(Particle.CURRENT_DOWN, null)).radius());
        assertEquals(0.0F, ((BubbleColumnUpParticleOptions) CraftParticle.createParticleParam(Particle.BUBBLE_COLUMN_UP, null)).popChance());
    }

    @Test
    void customParticleParametersRespectTheirDifferentBounds() {
        for (float invalid : new float[] {-1, Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class, () -> CraftParticle.createParticleParam(Particle.CURRENT_DOWN, invalid));
            assertThrows(IllegalArgumentException.class, () -> CraftParticle.createParticleParam(Particle.BUBBLE_COLUMN_UP, invalid));
        }
        assertThrows(IllegalArgumentException.class, () -> CraftParticle.createParticleParam(Particle.BUBBLE_COLUMN_UP, 1.01F));
        assertEquals(2.0F, ((WaterCurrentDownParticleOptions) CraftParticle.createParticleParam(Particle.CURRENT_DOWN, 2.0F)).radius());
        assertEquals(1.0F, ((BubbleColumnUpParticleOptions) CraftParticle.createParticleParam(Particle.BUBBLE_COLUMN_UP, 1.0F)).popChance());
    }
}
