package io.papermc.paper.porting;

import io.papermc.paper.registry.keys.BlockTypeKeys;
import io.papermc.paper.registry.keys.tags.BlockTypeTagKeys;
import net.minecraft.SharedConstants;
import net.minecraft.WorldVersion;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.pack.PackFormat;
import org.bukkit.Material;
import org.bukkit.Registry;
import org.bukkit.Tag;
import org.bukkit.support.environment.AllFeatures;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@AllFeatures
class MinecraftReleaseVersionTest {
    @Test
    void runtimeUsesTheActualPreReleaseVersionAndProtocol() {
        // Verify Minecraft's runtime metadata, not the Gradle artifact name.
        WorldVersion version = SharedConstants.getCurrentVersion();
        assertEquals("26.4-pre-2", version.id());
        assertEquals("26.4 Pre-Release 2", version.name());
        assertEquals(5132, version.dataVersion().version());
        assertEquals("main", version.dataVersion().series());
        assertEquals(1073742174, version.protocolVersion());
        assertEquals(1073742174, SharedConstants.getProtocolVersion());
        assertEquals(5132, SharedConstants.WORLD_VERSION);
        assertEquals(778, SharedConstants.RELEASE_NETWORK_PROTOCOL_VERSION);
        assertEquals(350, SharedConstants.SNAPSHOT_NETWORK_PROTOCOL_VERSION);
        assertEquals(PackFormat.of(104, 0), version.packVersion(PackType.CLIENT_RESOURCES));
        assertEquals(PackFormat.of(128, 2), version.packVersion(PackType.SERVER_DATA));
        assertTrue(SharedConstants.SNAPSHOT);
        assertFalse(version.stable());
    }

    @Test
    void wallSideShapeTagIsAvailableThroughBothApis() {
        assertTrue(Tag.WALL_SIDE_SHAPE_OVERRIDE.isTagged(Material.HONEY_BLOCK));
        assertFalse(Tag.WALL_SIDE_SHAPE_OVERRIDE.isTagged(Material.COBBLESTONE));

        final var tag = Registry.BLOCK.getTag(BlockTypeTagKeys.WALL_SIDE_SHAPE_OVERRIDE);
        assertTrue(tag.contains(BlockTypeKeys.HONEY_BLOCK));
        assertFalse(tag.contains(BlockTypeKeys.COBBLESTONE));
    }
}
