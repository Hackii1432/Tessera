package io.papermc.paper.porting;

import net.minecraft.core.BlockPos;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BucketPickup;
import org.bukkit.craftbukkit.util.DummyLevelAccessor;
import org.bukkit.support.RegistryHelper;
import org.bukkit.support.environment.VanillaFeature;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@VanillaFeature
class SnapshotBucketProbeTest {
    @Test
    void sourceFluidProbesResolveBucketsWithoutMutatingAnyWorld() {
        var registries = RegistryHelper.registryAccess();
        var probe = DummyLevelAccessor.withRegistryAccess(registries);
        var pos = new BlockPos(8, 70, 8);
        assertSame(registries, probe.registryAccess());
        assertTrue(((BucketPickup) Blocks.WATER).pickupBlock(null, probe, pos, Blocks.WATER.defaultBlockState()).is(Items.WATER_BUCKET));
        assertTrue(((BucketPickup) Blocks.LAVA).pickupBlock(null, probe, pos, Blocks.LAVA.defaultBlockState()).is(Items.LAVA_BUCKET));
        assertFalse(probe.setBlock(pos, Blocks.STONE.defaultBlockState(), Block.UPDATE_ALL));
        assertTrue(probe.getBlockState(pos).isAir());
        assertThrows(UnsupportedOperationException.class, () -> DummyLevelAccessor.INSTANCE.registryAccess());
    }

    @Test
    void evaporatingWaterRejectsPositionsOutsideTheBuildBounds() {
        final Level level = mock(Level.class);
        final EnvironmentAttributeSystem attributes = mock(EnvironmentAttributeSystem.class);
        when(level.environmentAttributes()).thenReturn(attributes);
        final BucketItem bucket = (BucketItem) Items.WATER_BUCKET;

        for (final int y : new int[] {-1, 256}) {
            final BlockPos target = new BlockPos(8, y, 8);
            when(level.getBlockState(target)).thenReturn(Blocks.AIR.defaultBlockState());
            when(level.isInValidBounds(target)).thenReturn(false);
            when(attributes.getValue(EnvironmentAttributes.WATER_EVAPORATES, target)).thenReturn(true);
            assertFalse(bucket.emptyContents(null, level, target, null));
            verify(level).isInValidBounds(target);
        }
        verify(level, never()).getRandom();
    }
}
