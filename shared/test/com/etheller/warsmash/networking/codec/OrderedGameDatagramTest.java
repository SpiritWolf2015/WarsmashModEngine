package com.etheller.warsmash.networking.codec;
// 职责：有序层重传请求、按序交付与心跳回合消息测试。

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.InetSocketAddress;

import org.junit.jupiter.api.Test;

import com.etheller.warsmash.networking.proto.ServerFinishedTurn;
import com.etheller.warsmash.networking.proto.ServerHeartbeat;
import com.etheller.warsmash.networking.proto.ServerToClientEnvelope;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.channel.socket.DatagramPacket;

public class OrderedGameDatagramTest {
	private static final InetSocketAddress PEER = new InetSocketAddress("127.0.0.1", 6115);

	private static EmbeddedChannel newChannel() {
		return new EmbeddedChannel(new OrderedGameDatagramHandler(),
				new GameDatagramDecoder(new ServerEnvelopeParser()));
	}

	private static ServerToClientEnvelope finishedTurn(final int tick) {
		return ServerToClientEnvelope.newBuilder().setProtocolVersion(GameProtocolVersion.CURRENT)
				.setFinishedTurn(ServerFinishedTurn.newBuilder().setGameTurnTick(tick)).build();
	}

	private static DatagramPacket outbound(final EmbeddedChannel channel,
			final ServerToClientEnvelope envelope) {
		assertTrue(channel.writeOutbound(new GameOutboundMessage(PEER, envelope)));
		final DatagramPacket packet = channel.readOutbound();
		assertNotNull(packet);
		return packet;
	}

	@Test
	public void gapTriggersReplayRequestAndOrderedDelivery() {
		final EmbeddedChannel channel = newChannel();
		final ServerToClientEnvelope first = finishedTurn(1);
		final ServerToClientEnvelope second = finishedTurn(2);
		final DatagramPacket firstPacket = outbound(channel, first);
		final DatagramPacket secondPacket = outbound(channel, second);
		channel.writeInbound(secondPacket);
		assertNull(channel.readInbound());
		final DatagramPacket replay = channel.readOutbound();
		assertNotNull(replay);
		assertEquals(OrderedGameDatagramHandler.MAGIC_REPLAY_REQUEST, replay.content().getInt(0));
		assertEquals(0, replay.content().getInt(4));
		replay.release();
		channel.writeInbound(firstPacket);
		final GameInboundMessage firstMessage = channel.readInbound();
		final GameInboundMessage secondMessage = channel.readInbound();
		assertEquals(first, firstMessage.getEnvelope());
		assertEquals(second, secondMessage.getEnvelope());
		assertEquals(PEER, firstMessage.getSender());
		assertEquals(PEER, secondMessage.getSender());
		channel.finishAndReleaseAll();
	}

	@Test
	public void cachedFrameIsResentOnReplayRequest() {
		final EmbeddedChannel channel = newChannel();
		final ServerToClientEnvelope envelope = finishedTurn(3);
		final DatagramPacket sent = outbound(channel, envelope);
		sent.release();
		final ByteBuf request = Unpooled.buffer(OrderedGameDatagramHandler.HEADER_BYTES);
		request.writeInt(OrderedGameDatagramHandler.MAGIC_REPLAY_REQUEST);
		request.writeInt(0);
		channel.writeInbound(new DatagramPacket(request, PEER));
		final DatagramPacket resent = channel.readOutbound();
		assertNotNull(resent);
		assertEquals(OrderedGameDatagramHandler.MAGIC_MESSAGE, resent.content().getInt(0));
		channel.writeInbound(resent);
		final GameInboundMessage message = channel.readInbound();
		assertEquals(envelope, message.getEnvelope());
		channel.finishAndReleaseAll();
	}

	@Test
	public void heartbeatAndTurnAdvanceSurviveTheOrderedLayer() {
		final EmbeddedChannel channel = newChannel();
		final ServerToClientEnvelope heartbeat = ServerToClientEnvelope.newBuilder()
				.setProtocolVersion(GameProtocolVersion.CURRENT).setHeartbeat(ServerHeartbeat.getDefaultInstance())
				.build();
		final DatagramPacket heartbeatPacket = outbound(channel, heartbeat);
		channel.writeInbound(heartbeatPacket);
		assertEquals(heartbeat, ((GameInboundMessage) channel.readInbound()).getEnvelope());
		final ServerToClientEnvelope turn = finishedTurn(4);
		final DatagramPacket turnPacket = outbound(channel, turn);
		channel.writeInbound(turnPacket);
		assertEquals(turn, ((GameInboundMessage) channel.readInbound()).getEnvelope());
		channel.finishAndReleaseAll();
	}
}
