package org.bukkit.craftbukkit;

import net.kyori.adventure.key.Key;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.PalettedContainerRO;
import org.bukkit.craftbukkit.block.CraftBiome;
import org.bukkit.support.RegistryHelper;
import org.bukkit.support.environment.AllFeatures;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@AllFeatures
class ChunkSnapshotBiomeResolutionTest {
    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void adjacentBlockBiomesAndTemperaturesSurviveSnapshotsAcrossNegativeSections() {
        var registry = RegistryHelper.registryAccess().lookupOrThrow(Registries.BIOME);
        Holder<Biome> plains = registry.getOrThrow(Biomes.PLAINS);
        Holder<Biome> desert = registry.getOrThrow(Biomes.DESERT);
        var factory = PalettedContainerFactory.create(RegistryHelper.registryAccess());
        PalettedContainerRO<Holder<Biome>>[] biomes = new PalettedContainerRO[2];
        for (int section = 0; section < 2; section++) {
            var palette = factory.createForBiomes();
            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    for (int x = 0; x < 16; x++) {
                        palette.set(x, y, z, ((x ^ y ^ z ^ section) & 1) == 0 ? plains : desert);
                    }
                }
            }
            biomes[section] = palette;
        }
        var snapshot = new CraftChunkSnapshot(3, -2, -32, 0, 63, "test", Key.key("minecraft:overworld"), 0L,
            new PalettedContainer[] {factory.createForBlockStates(), factory.createForBlockStates()},
            new byte[2][2048], new byte[2][2048], new boolean[2], null, biomes);
        for (int y = -32; y < 0; y++) {
            int section = (y + 32) >> 4;
            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    Holder<Biome> expected = ((x ^ y ^ z ^ section) & 1) == 0 ? plains : desert;
                    assertEquals(CraftBiome.minecraftHolderToBukkit(expected), snapshot.getBiome(x, y, z));
                    assertEquals((double) expected.value().getTemperature(new BlockPos(48 + x, y, -32 + z), 63),
                        snapshot.getRawBiomeTemperature(x, y, z));
                }
            }
        }
    }
}
