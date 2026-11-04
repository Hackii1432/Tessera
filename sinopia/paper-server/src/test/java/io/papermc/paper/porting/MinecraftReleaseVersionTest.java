package io.papermc.paper.porting;

import net.minecraft.SharedConstants;
import net.minecraft.WorldVersion;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.pack.PackFormat;
import org.bukkit.support.environment.AllFeatures;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@AllFeatures
class MinecraftReleaseVersionTest {
    @Test
    void runtimeUsesTheActualSnapshotVersionAndProtocol() {
        // Verify Minecraft's runtime metadata, not the Gradle artifact name.
        WorldVersion version = SharedConstants.getCurrentVersion();
        assertEquals("26.4-snapshot-7", version.id());
        assertEquals("26.4 Snapshot 7", version.name());
        assertEquals(5127, version.dataVersion().version());
        assertEquals("main", version.dataVersion().series());
        assertEquals(1073742169, version.protocolVersion());
        assertEquals(1073742169, SharedConstants.getProtocolVersion());
        assertEquals(5127, SharedConstants.WORLD_VERSION);
        assertEquals(778, SharedConstants.RELEASE_NETWORK_PROTOCOL_VERSION);
        assertEquals(345, SharedConstants.SNAPSHOT_NETWORK_PROTOCOL_VERSION);
        assertEquals(PackFormat.of(102, 0), version.packVersion(PackType.CLIENT_RESOURCES));
        assertEquals(PackFormat.of(126, 0), version.packVersion(PackType.SERVER_DATA));
        assertTrue(SharedConstants.SNAPSHOT);
        assertFalse(version.stable());
    }
}
