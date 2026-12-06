package com.etheller.warsmash.networking.codec;
// 职责：大厅登录、建房与加入消息的编解码往返测试。

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.ByteOrder;

import org.junit.jupiter.api.Test;

import com.etheller.warsmash.networking.proto.lobby.LobbyClientToServerEnvelope;
import com.etheller.warsmash.networking.proto.lobby.LobbyCreateGame;
import com.etheller.warsmash.networking.proto.lobby.LobbyJoinGame;
import com.etheller.warsmash.networking.proto.lobby.LobbyLogin;
import com.google.protobuf.ByteString;

import io.netty.buffer.ByteBuf;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;

public class LobbyFrameCodecTest {
	private static EmbeddedChannel newChannel() {
		return new EmbeddedChannel(
				new LengthFieldBasedFrameDecoder(ByteOrder.BIG_ENDIAN, 8 * 1024 * 1024, 0, 4, 0, 4, false),
				new LobbyFrameDecoder(new LobbyClientEnvelopeParser()), new GameFrameEncoder());
	}

	private static LobbyClientToServerEnvelope roundTrip(final LobbyClientToServerEnvelope envelope) {
		final EmbeddedChannel channel = newChannel();
		assertTrue(channel.writeOutbound(envelope));
		final ByteBuf frame = channel.readOutbound();
		assertNotNull(frame);
		assertTrue(channel.writeInbound(frame));
		final Object decoded = channel.readInbound();
		channel.finishAndReleaseAll();
		return (LobbyClientToServerEnvelope) decoded;
	}

	@Test
	public void loginMessageRoundTrip() {
		final LobbyClientToServerEnvelope envelope = LobbyClientToServerEnvelope.newBuilder()
				.setProtocolVersion(GameProtocolVersion.CURRENT)
				.setLogin(LobbyLogin.newBuilder().setUsername("tester")
						.setPasswordHash(ByteString.copyFrom(new byte[] { 0, 1, 0, 2 })))
				.build();
		assertEquals(envelope, roundTrip(envelope));
	}

	@Test
	public void createGameMessageRoundTrip() {
		final LobbyClientToServerEnvelope envelope = LobbyClientToServerEnvelope.newBuilder()
				.setProtocolVersion(GameProtocolVersion.CURRENT)
				.setCreateGame(LobbyCreateGame.newBuilder().setSessionToken(1337001L)
						.setGameName("test game").setMapName("test map").setTotalSlots(4)
						.setMapChecksum(987654321L))
				.build();
		assertEquals(envelope, roundTrip(envelope));
	}

	@Test
	public void joinGameMessageRoundTrip() {
		final LobbyClientToServerEnvelope envelope = LobbyClientToServerEnvelope.newBuilder()
				.setProtocolVersion(GameProtocolVersion.CURRENT)
				.setJoinGame(LobbyJoinGame.newBuilder().setSessionToken(1337002L).setGameName("test game"))
				.build();
		assertEquals(envelope, roundTrip(envelope));
	}
}
