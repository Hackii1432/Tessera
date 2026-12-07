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
    void runtimeUsesTheActualReleaseCandidateVersionAndProtocol() {
        // Verify Minecraft's runtime metadata, not the Gradle artifact name.
        WorldVersion version = SharedConstants.getCurrentVersion();
        assertEquals("26.4-rc-2", version.id());
        assertEquals("26.4 Release Candidate 2", version.name());
        assertEquals(5135, version.dataVersion().version());
        assertEquals("main", version.dataVersion().series());
        assertEquals(1073742177, version.protocolVersion());
        assertEquals(1073742177, SharedConstants.getProtocolVersion());
        assertEquals(5135, SharedConstants.WORLD_VERSION);
        assertEquals(778, SharedConstants.RELEASE_NETWORK_PROTOCOL_VERSION);
        assertEquals(353, SharedConstants.SNAPSHOT_NETWORK_PROTOCOL_VERSION);
        assertEquals(PackFormat.of(104, 0), version.packVersion(PackType.CLIENT_RESOURCES));
        assertEquals(PackFormat.of(129, 0), version.packVersion(PackType.SERVER_DATA));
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
