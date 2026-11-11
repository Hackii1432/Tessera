package io.papermc.paper.porting;

import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.world.entity.PositionPath;
import net.minecraft.world.phys.Vec3;
import org.bukkit.support.environment.AllFeatures;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@AllFeatures
class Snapshot8PositionSyncTest {
    @ParameterizedTest
    @ValueSource(floats = {0.05F, 73.3125F, -179.99001F, 359.99F})
    void entityPositionSyncPreservesFullPrecisionHeadRotation(float headRotation) {
        var packet = new ClientboundEntityPositionSyncPacket(42, PositionPath.of(new Vec3(1.25, -60.5, 7.75)),
            179.875F, -12.5F, headRotation, true);
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            ClientboundEntityPositionSyncPacket.STREAM_CODEC.encode(buffer, packet);
            var decoded = ClientboundEntityPositionSyncPacket.STREAM_CODEC.decode(buffer);
            assertEquals(packet, decoded);
            assertEquals(headRotation, decoded.yHeadRot(), 0.0F);
            assertTrue(decoded.onGround());
            assertEquals(0, buffer.readableBytes(), "The following packet must start at the correct boundary");
        } finally {
            buffer.release();
        }
    }
}
