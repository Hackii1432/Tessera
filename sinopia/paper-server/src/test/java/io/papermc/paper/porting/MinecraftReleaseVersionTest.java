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
    void runtimeUsesTheActualPreReleaseVersionAndProtocol() {
        // Verify Minecraft's runtime metadata, not the Gradle artifact name.
        WorldVersion version = SharedConstants.getCurrentVersion();
        assertEquals("26.4-pre-1", version.id());
        assertEquals("26.4 Pre-Release 1", version.name());
        assertEquals(5131, version.dataVersion().version());
        assertEquals("main", version.dataVersion().series());
        assertEquals(1073742173, version.protocolVersion());
        assertEquals(1073742173, SharedConstants.getProtocolVersion());
        assertEquals(5131, SharedConstants.WORLD_VERSION);
        assertEquals(778, SharedConstants.RELEASE_NETWORK_PROTOCOL_VERSION);
        assertEquals(349, SharedConstants.SNAPSHOT_NETWORK_PROTOCOL_VERSION);
        assertEquals(PackFormat.of(104, 0), version.packVersion(PackType.CLIENT_RESOURCES));
        assertEquals(PackFormat.of(128, 1), version.packVersion(PackType.SERVER_DATA));
        assertTrue(SharedConstants.SNAPSHOT);
        assertFalse(version.stable());
    }
}
