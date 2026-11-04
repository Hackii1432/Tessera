package io.papermc.paper.porting;

import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.ChunkTerrainBuilder;
import net.minecraft.world.level.levelgen.CustomChunkTerrainBuilder;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.densityfunction.DensitySamplerSet;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.material.MaterialSystem;
import net.minecraft.world.level.levelgen.material.rule.BlockRule;
import org.bukkit.support.RegistryHelper;
import org.bukkit.support.environment.AllFeatures;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@AllFeatures
class CustomSnapshotTerrainTest {
    private static final class Fixture {
        final ChunkAccess chunk = mock(ChunkAccess.class);
        final NoiseChunk noise = mock(NoiseChunk.class);
        final Aquifer aquifer = mock(Aquifer.class);
        final LevelChunkSection[] sections = {
            new LevelChunkSection(PalettedContainerFactory.create(RegistryHelper.registryAccess())),
            new LevelChunkSection(PalettedContainerFactory.create(RegistryHelper.registryAccess()))
        };
        final DensityVolume volume = new DensityVolume(16, 32, 16, 32, -16, -48);

        Fixture() {
            when(chunk.getPos()).thenReturn(new ChunkPos(2, -3));
            when(chunk.getHeightAccessorForGeneration()).thenReturn(LevelHeightAccessor.create(-16, 32));
            when(chunk.getSections()).thenReturn(sections);
            when(chunk.getSectionIndex(anyInt())).thenAnswer(i -> (i.<Integer>getArgument(0) >> 4) + 1);
            when(chunk.getSection(anyInt())).thenAnswer(i -> sections[i.<Integer>getArgument(0)]);
            when(chunk.getBlockState(any(BlockPos.class))).thenAnswer(i -> {
                BlockPos pos = i.getArgument(0);
                if (pos.getY() < -16 || pos.getY() > 15) return Blocks.AIR.defaultBlockState();
                return sections[(pos.getY() >> 4) + 1].getBlockState(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15);
            });
            var plains = RegistryHelper.registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(Biomes.PLAINS);
            when(chunk.getBiome(anyInt(), anyInt(), anyInt())).thenReturn(plains);
            when(noise.volume()).thenReturn(volume);
            when(noise.volumeWithBlocks()).thenReturn(volume);
            when(noise.aquifer()).thenReturn(aquifer);
        }

        ChunkTerrainBuilder surface() {
            RandomState random = mock(RandomState.class);
            when(random.materialSystem()).thenReturn(mock(MaterialSystem.class));
            return new ChunkTerrainBuilder(random, mock(DensitySamplerSet.class), volume,
                new BlockRule(Blocks.GRASS_BLOCK.defaultBlockState()), chunk, Set.of(), null, true);
        }
    }

    @Test
    void surfaceReadsPluginTerrainWhenVanillaNoiseWasDisabled() {
        Fixture f = new Fixture();
        // Plugin noise writes on both sides of y=0, including a non-quart-aligned column.
        f.sections[0].setBlockState(3, 15, 5, Blocks.STONE.defaultBlockState());
        f.sections[1].setBlockState(3, 0, 5, Blocks.STONE.defaultBlockState());
        f.surface().buildCustomSurface(f.chunk, f.noise);
        assertEquals(Blocks.GRASS_BLOCK.defaultBlockState(), f.sections[0].getBlockState(3, 15, 5));
        assertEquals(Blocks.GRASS_BLOCK.defaultBlockState(), f.sections[1].getBlockState(3, 0, 5));
        assertTrue(f.sections[1].getBlockState(4, 0, 5).isAir());
        verify(f.noise, never()).prepareColumn(anyInt(), anyInt());
    }

    @Test
    void noiseDoesNotApplySurfaceOrCarvingBeforePluginCallback() {
        Fixture f = new Fixture();
        NoiseColumn column = new NoiseColumn(-16, 32);
        column.setSolid(-1);
        column.setFluid(0, Blocks.WATER.defaultBlockState());
        when(f.noise.prepareColumn(anyInt(), anyInt())).thenReturn(column);
        CustomChunkTerrainBuilder.fillNoise(f.chunk, f.noise);
        assertEquals(Blocks.STONE.defaultBlockState(), f.sections[0].getBlockState(3, 15, 5));
        assertEquals(Blocks.WATER.defaultBlockState(), f.sections[1].getBlockState(3, 0, 5));
        verifyNoInteractions(f.aquifer);
    }

    @Test
    void carvingReadsPluginSurfaceAndPreservesUncarvableBlocks() {
        Fixture f = new Fixture();
        f.sections[0].setBlockState(3, 15, 5, Blocks.STONE.defaultBlockState());
        f.sections[1].setBlockState(3, 0, 5, Blocks.BEDROCK.defaultBlockState());
        CarvingMask mask = new CarvingMask(-16, 15);
        mask.carve(3, -1, 5);
        mask.carve(3, 0, 5);
        when(f.aquifer.computeSubstance(anyInt(), anyInt(), anyInt(), anyDouble())).thenReturn(Blocks.AIR.defaultBlockState());
        CustomChunkTerrainBuilder.applyCarvers(f.chunk, f.noise, mask, f.surface());
        assertTrue(f.sections[0].getBlockState(3, 15, 5).isAir());
        assertEquals(Blocks.BEDROCK.defaultBlockState(), f.sections[1].getBlockState(3, 0, 5));
        verify(f.aquifer).computeSubstance(35, -1, -43, 0.0);
        verify(f.aquifer, never()).computeSubstance(35, 0, -43, 0.0);
    }
}
