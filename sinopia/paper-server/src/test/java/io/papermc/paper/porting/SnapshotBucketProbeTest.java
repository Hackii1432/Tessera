package io.papermc.paper.porting;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BucketPickup;
import org.bukkit.craftbukkit.util.DummyLevelAccessor;
import org.bukkit.support.RegistryHelper;
import org.bukkit.support.environment.VanillaFeature;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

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
}
