package io.papermc.paper.porting;

import io.papermc.paper.registry.data.PaperSulfurCubeArchetypeRegistryEntry;
import io.papermc.paper.registry.data.util.Conversions;
import java.util.List;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.SulfurCubeArchetype;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.Tag;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Orientable;
import org.bukkit.block.data.type.Slab;
import org.bukkit.block.data.type.Stairs;
import org.bukkit.block.data.type.Wall;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.support.RegistryHelper;
import org.bukkit.support.environment.AllFeatures;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@AllFeatures
class Snapshot7RegistryTest {
    @Test
    void snapshotTypedKeysCoverTheCompleteNativeRegistries() throws Exception {
        Map<String, ResourceKey<? extends Registry<?>>> registries = Map.of(
            "BlockType", Registries.BLOCK, "ItemType", Registries.ITEM, "SoundEvent", Registries.SOUND_EVENT,
            "SulfurCubeArchetype", Registries.SULFUR_CUBE_ARCHETYPE, "JukeboxSong", Registries.JUKEBOX_SONG);
        Map<String, Class<?>> apiConstants = Map.of("BlockType", org.bukkit.block.BlockType.class,
            "ItemType", org.bukkit.inventory.ItemType.class, "SoundEvent", Sound.class,
            "SulfurCubeArchetype", org.bukkit.entity.SulfurCube.Archetype.class, "JukeboxSong", org.bukkit.JukeboxSong.class);
        for (var entry : registries.entrySet()) {
            Registry<?> registry = RegistryHelper.registryAccess().lookupOrThrow(entry.getValue());
            Set<String> expected = registry.keySet().stream().filter(key -> key.getNamespace().equals("minecraft"))
                .map(Object::toString).collect(Collectors.toSet());
            Set<String> actual = new HashSet<>();
            Class<?> constants = Class.forName("io.papermc.paper.registry.keys." + entry.getKey() + "Keys");
            for (var field : constants.getFields()) {
                if (field.get(null) instanceof io.papermc.paper.registry.TypedKey<?> key) actual.add(key.key().asString());
            }
            assertEquals(expected, actual, entry.getKey());
            Set<String> publicKeys = new HashSet<>();
            for (var field : apiConstants.get(entry.getKey()).getFields()) {
                if (field.get(null) instanceof org.bukkit.Keyed key) publicKeys.add(key.getKey().toString());
            }
            assertEquals(expected, publicKeys, entry.getKey() + " public constants");
        }
    }

    @Test
    void generatedTagsUseTheFinalNativeNamesAndPublicTagsArePresent() throws Exception {
        Map<String, ResourceKey<? extends Registry<?>>> registries = Map.of(
            "BlockType", Registries.BLOCK, "ItemType", Registries.ITEM, "Fluid", Registries.FLUID,
            "EntityType", Registries.ENTITY_TYPE, "DamageType", Registries.DAMAGE_TYPE, "Biome", Registries.BIOME);
        for (var entry : registries.entrySet()) {
            Registry<?> registry = RegistryHelper.registryAccess().lookupOrThrow(entry.getValue());
            Set<String> expected = registry.getTags().map(tag -> tag.key().location()).filter(key -> key.getNamespace().equals("minecraft"))
                .map(Object::toString).collect(Collectors.toSet());
            Set<String> actual = new HashSet<>();
            Class<?> constants = Class.forName("io.papermc.paper.registry.keys.tags." + entry.getKey() + "TagKeys");
            for (var field : constants.getFields()) {
                if (field.get(null) instanceof io.papermc.paper.registry.tag.TagKey<?> key) actual.add(key.key().asString());
            }
            assertEquals(expected, actual, entry.getKey());
        }
        for (var field : Tag.class.getFields()) {
            if (Tag.class.isAssignableFrom(field.getType())) assertNotNull(field.get(null), field.getName());
        }
    }

    @Test
    void modifyingColdArchetypePreservesNativeLocationEffects() {
        SulfurCubeArchetype cold = RegistryHelper.registryAccess().lookupOrThrow(Registries.SULFUR_CUBE_ARCHETYPE)
            .getOrThrow(ResourceKey.create(Registries.SULFUR_CUBE_ARCHETYPE, Identifier.withDefaultNamespace("cold"))).value();
        assertFalse(cold.locationBasedEffects().isEmpty(), "Cold must retain its actual frost-walker definition");
        var builder = new PaperSulfurCubeArchetypeRegistryEntry.PaperBuilder(Conversions.global(), cold);
        builder.buoyant(false);
        SulfurCubeArchetype rebuilt = builder.build();
        assertFalse(rebuilt.buoyant());
        assertEquals(cold.locationBasedEffects(), rebuilt.locationBasedEffects());
        assertEquals(cold.items(), rebuilt.items());
        assertEquals(cold.soundSettings(), rebuilt.soundSettings());
        assertThrows(UnsupportedOperationException.class, () -> rebuilt.locationBasedEffects().clear());
    }

    @Test
    void newArchetypesDoNotInheritUnrelatedNativeEffects() {
        SulfurCubeArchetype cold = RegistryHelper.registryAccess().lookupOrThrow(Registries.SULFUR_CUBE_ARCHETYPE)
            .getOrThrow(ResourceKey.create(Registries.SULFUR_CUBE_ARCHETYPE, Identifier.withDefaultNamespace("cold"))).value();
        var source = new PaperSulfurCubeArchetypeRegistryEntry.PaperBuilder(Conversions.global(), cold);
        var fresh = new PaperSulfurCubeArchetypeRegistryEntry.PaperBuilder(Conversions.global(), null);
        fresh.items(source.items()).knockbackModifiers(source.knockbackModifiers()).soundSettings(source.soundSettings());
        assertEquals(List.of(), fresh.build().locationBasedEffects());
    }

    @Test
    void newBuildingBlocksPreserveTheirTypedProperties() {
        Orientable pillar = assertInstanceOf(Orientable.class, Material.CALCITE_PILLAR.createBlockData());
        pillar.setAxis(org.bukkit.Axis.Z);
        assertEquals(pillar, CraftBlockData.fromString(null, pillar.getAsString()));
        for (String prefix : List.of("CALCITE", "POLISHED_CALCITE", "POLISHED_CALCITE_BRICK", "SNOW_BRICK")) {
            Slab slab = assertInstanceOf(Slab.class, Material.valueOf(prefix + "_SLAB").createBlockData());
            slab.setType(Slab.Type.TOP);
            slab.setWaterlogged(true);
            assertEquals(slab, CraftBlockData.fromString(null, slab.getAsString()));
            Stairs stairs = assertInstanceOf(Stairs.class, Material.valueOf(prefix + "_STAIRS").createBlockData());
            stairs.setFacing(BlockFace.EAST);
            stairs.setShape(Stairs.Shape.INNER_RIGHT);
            assertEquals(stairs, CraftBlockData.fromString(null, stairs.getAsString()));
            Wall wall = assertInstanceOf(Wall.class, Material.valueOf(prefix + "_WALL").createBlockData());
            wall.setHeight(BlockFace.SOUTH, Wall.Height.TALL);
            wall.setWaterlogged(true);
            assertEquals(wall, CraftBlockData.fromString(null, wall.getAsString()));
        }
        assertEquals(Sound.BLOCK_CHISELED_SOULSHALE_BREAK,
            Material.CHISELED_SOULSHALE.createBlockData().getSoundGroup().breakSound());
        assertTrue(com.destroystokyo.paper.MaterialTags.MUSIC_DISCS.isTagged(Material.MUSIC_DISC_FLURRY));
        assertTrue(Tag.FLUIDS_SWIMMABLE.isTagged(org.bukkit.Fluid.WATER));
        assertFalse(Tag.FLUIDS_SWIMMABLE.isTagged(org.bukkit.Fluid.LAVA));
    }
}
