package io.papermc.paper.porting;

import net.minecraft.world.level.block.Blocks;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.type.IceCrystal;
import org.bukkit.block.data.type.Icicle;
import org.bukkit.block.data.type.Jukebox;
import org.bukkit.block.data.type.Speleothem;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.support.environment.AllFeatures;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@AllFeatures
class SnapshotContentMappingTest {
    @Test
    void frostbiteEggUsesSpawnEggMetadataAndTheCompleteSpawnEggTag() {
        assertTrue(com.destroystokyo.paper.MaterialTags.SPAWN_EGGS.isTagged(org.bukkit.Material.FROSTBITE_SPAWN_EGG));
        assertInstanceOf(org.bukkit.inventory.meta.SpawnEggMeta.class,
            org.bukkit.inventory.ItemType.FROSTBITE_SPAWN_EGG.createItemStack().getItemMeta());
    }

    @Test
    void iceBlockPropertiesSurviveSerializationWithoutMutatingDefaults() {
        Ageable brittle = assertInstanceOf(Ageable.class, Blocks.BRITTLE_ICE.defaultBlockState().asBlockData());
        brittle.setAge(brittle.getMaximumAge());
        assertEquals(3, brittle.getAge());
        assertThrows(IllegalArgumentException.class, () -> brittle.setAge(4));
        assertEquals(brittle, CraftBlockData.fromString(null, brittle.getAsString()));
        assertEquals(0, ((Ageable) Blocks.BRITTLE_ICE.defaultBlockState().asBlockData()).getAge());

        Icicle icicle = assertInstanceOf(Icicle.class, Blocks.ICICLE.defaultBlockState().asBlockData());
        icicle.setAttached(true);
        icicle.setWaterlogged(true);
        icicle.setVerticalDirection(BlockFace.DOWN);
        icicle.setThickness(Speleothem.Thickness.BASE);
        Icicle loaded = (Icicle) CraftBlockData.fromString(null, icicle.getAsString());
        assertTrue(loaded.isAttached());
        assertTrue(loaded.isWaterlogged());
        assertEquals(BlockFace.DOWN, loaded.getVerticalDirection());
        assertEquals(Speleothem.Thickness.BASE, loaded.getThickness());
        assertThrows(IllegalArgumentException.class, () -> loaded.setVerticalDirection(BlockFace.EAST));

        IceCrystal crystal = assertInstanceOf(IceCrystal.class, Blocks.ICE_CRYSTAL.defaultBlockState().asBlockData());
        crystal.setFacing(BlockFace.WEST);
        crystal.setWaterlogged(true);
        assertEquals(crystal, CraftBlockData.fromString(null, crystal.getAsString()));
    }

    @Test
    void jukeboxPlaylistAndRecordFlagsRemainIndependent() {
        Jukebox jukebox = (Jukebox) Blocks.JUKEBOX.defaultBlockState().asBlockData();
        jukebox.setPlaylistMode(true);
        assertFalse(jukebox.hasRecord());
        jukebox.setHasRecord(true);
        Jukebox loaded = (Jukebox) CraftBlockData.fromString(null, jukebox.getAsString());
        assertTrue(loaded.isPlaylistMode());
        assertTrue(loaded.hasRecord());
        loaded.setPlaylistMode(false);
        assertTrue(loaded.hasRecord());
    }
}
