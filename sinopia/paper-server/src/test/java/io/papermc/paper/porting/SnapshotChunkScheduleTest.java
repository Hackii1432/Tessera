package io.papermc.paper.porting;

import ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemChunkStatus;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.status.ChunkPyramid;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.bukkit.support.environment.AllFeatures;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@AllFeatures
class SnapshotChunkScheduleTest {
    private static void initializeSchedulerMetadata() throws ClassNotFoundException {
        Class.forName(ChunkTaskScheduler.class.getName(), true, ChunkTaskScheduler.class.getClassLoader());
    }

    @Test
    void everyNativeStatusHasFiniteSchedulingBounds() throws ClassNotFoundException {
        initializeSchedulerMetadata();
        for (ChunkStatus status : ChunkStatus.getStatusList()) {
            assertTrue(((ChunkSystemChunkStatus) status).moonrise$getWriteRadius() >= 0,
                () -> "Unconfigured chunk status: " + status);
        }
        ChunkSystemChunkStatus noise = (ChunkSystemChunkStatus) ChunkStatus.NOISE_BIOMES;
        assertEquals(0, noise.moonrise$getWriteRadius());
        assertTrue(noise.moonrise$isParallelCapable());
        assertTrue(noise.moonrise$isEmptyLoadStatus());
        assertFalse(((ChunkSystemChunkStatus) ChunkStatus.FEATURES).moonrise$isParallelCapable());
        assertEquals(1, ((ChunkSystemChunkStatus) ChunkStatus.FEATURES).moonrise$getWriteRadius());
    }

    @Test
    void loadingFeaturesRetainsNativeNoiseBiomeCleanup() throws ClassNotFoundException {
        initializeSchedulerMetadata();
        assertFalse(((ChunkSystemChunkStatus) ChunkStatus.FEATURES).moonrise$isEmptyLoadStatus(),
            "The snapshot FEATURES load step must execute its noise-biome cleanup");
        ProtoChunk chunk = mock(ProtoChunk.class);
        when(chunk.getPersistedStatus()).thenReturn(ChunkStatus.FEATURES);
        assertSame(chunk, ChunkPyramid.LOADING_PYRAMID.getStepTo(ChunkStatus.FEATURES).apply(null, null, chunk).join());
        verify(chunk).setNoiseBiomeChunk(null);
    }
}
