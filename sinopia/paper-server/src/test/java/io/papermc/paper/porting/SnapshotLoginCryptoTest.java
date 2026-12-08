package io.papermc.paper.porting;

import io.netty.channel.DefaultChannelId;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Arrays;
import javax.crypto.Cipher;
import net.minecraft.SharedConstants;
import net.minecraft.util.crypto.PublicPeerInfo;
import net.minecraft.util.crypto.SessionKeyExchange;
import net.minecraft.util.crypto.SessionKeys;
import net.minecraft.util.crypto.StreamCryptoUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@org.bukkit.support.environment.Normal
class SnapshotLoginCryptoTest {
    private static final int PROTOCOL = SharedConstants.getProtocolVersion();

    @Test
    void clientAndServerDeriveMatchingDirectionalKeysAndAuthenticateTheTranscript() throws Exception {
        var server = new SessionKeyExchange.ServerSideFactory(new SecureRandom(), 60_000)
            .createServerSide(DefaultChannelId.newInstance(), "server", PROTOCOL, true);
        var client = SessionKeyExchange.createClientSide("SnapshotProbe", PROTOCOL, server.commonInfo().salt(), true);
        SessionKeys serverKeys = server.createSessionKeys(new PublicPeerInfo(client.publicKey(), "SnapshotProbe"));
        SessionKeys clientKeys = client.createSessionKeys(new PublicPeerInfo(server.publicKey(), "server"));
        assertArrayEquals(serverKeys.computeIntegrityDigest(), clientKeys.computeIntegrityDigest());
        assertEquals(32, serverKeys.computeIntegrityDigest().length);
        assertEquals(serverKeys.computeKeysAuthenticationDigest(), clientKeys.computeKeysAuthenticationDigest());
        assertTrue(serverKeys.computeKeysAuthenticationDigest().matches("[0-9A-V]{40}"));
        assertArrayEquals(serverKeys.streamAToB().getEncoded(), clientKeys.streamAToB().getEncoded());
        assertArrayEquals(serverKeys.streamBToA().getEncoded(), clientKeys.streamBToA().getEncoded());
        assertFalse(Arrays.equals(serverKeys.streamAToB().getEncoded(), serverKeys.streamBToA().getEncoded()));
        var iv = new StreamCryptoUtils.IVGenerator(serverKeys.computeIntegrityDigest()).generatePair();
        assertFalse(Arrays.equals(iv.serverToClient().getIV(), iv.clientToServer().getIV()));
        byte[] plain = "Directional login encryption".getBytes(StandardCharsets.UTF_8);
        var outbound = StreamCryptoUtils.getCipher(Cipher.ENCRYPT_MODE, serverKeys.outboundStreamKey(SessionKeyExchange.DEFAULT_SERVER_SIDE), iv.serverToClient());
        var inbound = StreamCryptoUtils.getCipher(Cipher.DECRYPT_MODE, clientKeys.inboundStreamKey(SessionKeyExchange.DEFAULT_CLIENT_SIDE), iv.serverToClient());
        assertArrayEquals(plain, inbound.update(outbound.update(plain)));
        var wrongAuthRequest = new SessionKeys(new net.minecraft.util.crypto.SessionCommonInfo(PROTOCOL, server.commonInfo().salt(), false),
            clientKeys.peerInfoA(), clientKeys.peerInfoB(), clientKeys.streamAToB(), clientKeys.streamBToA(), clientKeys.authSignature(), clientKeys.integritySignature());
        assertFalse(Arrays.equals(serverKeys.computeIntegrityDigest(), wrongAuthRequest.computeIntegrityDigest()));
        var wrongProtocol = new SessionKeys(new net.minecraft.util.crypto.SessionCommonInfo(PROTOCOL - 1, server.commonInfo().salt(), true),
            clientKeys.peerInfoA(), clientKeys.peerInfoB(), clientKeys.streamAToB(), clientKeys.streamBToA(), clientKeys.authSignature(), clientKeys.integritySignature());
        assertFalse(Arrays.equals(serverKeys.computeIntegrityDigest(), wrongProtocol.computeIntegrityDigest()));
    }

    @Test
    void zeroRotationGeneratesNewKeysAndCachedRotationStillUsesFreshNonces() {
        var ephemeral = new SessionKeyExchange.ServerSideFactory(new SecureRandom(), 0);
        var a = ephemeral.createServerSide(DefaultChannelId.newInstance(), "server", PROTOCOL, true);
        var b = ephemeral.createServerSide(DefaultChannelId.newInstance(), "server", PROTOCOL, true);
        assertFalse(Arrays.equals(a.publicKey().getEncoded(), b.publicKey().getEncoded()));
        var cached = new SessionKeyExchange.ServerSideFactory(new SecureRandom(), 60_000);
        a = cached.createServerSide(DefaultChannelId.newInstance(), "server", PROTOCOL, true);
        b = cached.createServerSide(DefaultChannelId.newInstance(), "server", PROTOCOL, true);
        assertArrayEquals(a.publicKey().getEncoded(), b.publicKey().getEncoded());
        assertNotEquals(a.commonInfo().salt(), b.commonInfo().salt());
    }

    @Test
    void connectionHandlersPreserveSeparateIvsAcrossFragmentedBuffers() throws Exception {
        var random = new SecureRandom();
        byte[] incomingKey = new byte[16], outgoingKey = new byte[16], incomingIv = new byte[16], outgoingIv = new byte[16];
        for (byte[] bytes : new byte[][] {incomingKey, outgoingKey, incomingIv, outgoingIv}) random.nextBytes(bytes);
        var inKey = new javax.crypto.spec.SecretKeySpec(incomingKey, "AES");
        var outKey = new javax.crypto.spec.SecretKeySpec(outgoingKey, "AES");
        var serverDecrypt = StreamCryptoUtils.getCipher(Cipher.DECRYPT_MODE, inKey, new javax.crypto.spec.IvParameterSpec(incomingIv));
        var clientEncrypt = StreamCryptoUtils.getCipher(Cipher.ENCRYPT_MODE, inKey, new javax.crypto.spec.IvParameterSpec(incomingIv));
        var serverEncrypt = StreamCryptoUtils.getCipher(Cipher.ENCRYPT_MODE, outKey, new javax.crypto.spec.IvParameterSpec(outgoingIv));
        var clientDecrypt = StreamCryptoUtils.getCipher(Cipher.DECRYPT_MODE, outKey, new javax.crypto.spec.IvParameterSpec(outgoingIv));
        var channel = new io.netty.channel.embedded.EmbeddedChannel();
        channel.pipeline().addLast(net.minecraft.network.HandlerNames.SPLITTER, new io.netty.channel.ChannelInboundHandlerAdapter());
        channel.pipeline().addLast(net.minecraft.network.HandlerNames.PREPENDER, new io.netty.channel.ChannelOutboundHandlerAdapter());
        var connection = new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
        connection.channel = channel;
        connection.setEncryptionKey(serverDecrypt, serverEncrypt);
        byte[] plain = "Fragmented Snapshot 10 packet stream".getBytes(StandardCharsets.UTF_8);
        byte[] encrypted = clientEncrypt.update(plain);
        try {
            for (int i = 0; i < plain.length; i++) {
                channel.writeInbound(io.netty.buffer.Unpooled.wrappedBuffer(new byte[] {encrypted[i]}));
                io.netty.buffer.ByteBuf decoded = channel.readInbound();
                try { assertEquals(plain[i], decoded.readByte()); } finally { decoded.release(); }
            }
            channel.writeOutbound(io.netty.buffer.Unpooled.wrappedBuffer(plain.clone()));
            io.netty.buffer.ByteBuf encoded = channel.readOutbound();
            try {
                byte[] bytes = new byte[encoded.readableBytes()];
                encoded.readBytes(bytes);
                assertArrayEquals(plain, clientDecrypt.update(bytes));
            } finally { encoded.release(); }
        } finally { channel.finishAndReleaseAll(); }
    }

    @Test
    void keyPacketsRoundTripX25519AndTheFixedIntegritySignature() {
        var publicKey = SessionKeyExchange.createKeyPair(new SecureRandom()).getPublic();
        var buffer = io.netty.buffer.Unpooled.buffer();
        try {
            var request = new net.minecraft.network.protocol.login.ClientboundKeyPacket(123456789L, "server", publicKey, true);
            net.minecraft.network.protocol.login.ClientboundKeyPacket.STREAM_CODEC.encode(buffer, request);
            var decoded = net.minecraft.network.protocol.login.ClientboundKeyPacket.STREAM_CODEC.decode(buffer);
            assertEquals(request.salt(), decoded.salt());
            assertEquals("server", decoded.serverId());
            assertTrue(decoded.shouldAuthenticate());
            assertArrayEquals(publicKey.getEncoded(), decoded.serverKey().getEncoded());
            assertEquals(0, buffer.readableBytes());
            buffer.clear();
            byte[] signature = new byte[32];
            new SecureRandom().nextBytes(signature);
            var reply = new net.minecraft.network.protocol.login.ServerboundKeyPacket(publicKey, signature);
            net.minecraft.network.protocol.login.ServerboundKeyPacket.STREAM_CODEC.encode(buffer, reply);
            var response = net.minecraft.network.protocol.login.ServerboundKeyPacket.STREAM_CODEC.decode(buffer);
            assertArrayEquals(publicKey.getEncoded(), response.clientKey().getEncoded());
            assertArrayEquals(signature, response.signature());
            assertEquals(0, buffer.readableBytes());
            buffer.clear();
            net.minecraft.network.protocol.login.ServerboundKeyPacket.STREAM_CODEC.encode(buffer, reply);
            buffer.writerIndex(buffer.writerIndex() - 1);
            assertThrows(RuntimeException.class, () -> net.minecraft.network.protocol.login.ServerboundKeyPacket.STREAM_CODEC.decode(buffer));
        } finally { buffer.release(); }
    }
}
