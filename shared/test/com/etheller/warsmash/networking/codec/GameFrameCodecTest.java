package com.etheller.warsmash.networking.codec;
// 职责：对局帧编解码往返、多消息、坏包与半包测试。

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.etheller.warsmash.networking.proto.ServerFinishedTurn;
import com.etheller.warsmash.networking.proto.ServerToClientEnvelope;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;

public class GameFrameCodecTest {
	private static EmbeddedChannel newChannel() {
		return new EmbeddedChannel(new GameFrameEncoder(), new GameFrameDecoder(new ServerEnvelopeParser()));
	}

	private static ServerToClientEnvelope finishedTurnEnvelope(final int tick) {
		return ServerToClientEnvelope.newBuilder().setProtocolVersion(GameProtocolVersion.CURRENT)
				.setFinishedTurn(ServerFinishedTurn.newBuilder().setGameTurnTick(tick)).build();
	}

	private static ByteBuf encode(final EmbeddedChannel channel, final ServerToClientEnvelope envelope) {
		assertTrue(channel.writeOutbound(envelope));
		final ByteBuf frame = channel.readOutbound();
		assertNotNull(frame);
		return frame;
	}

	@Test
	public void roundTripPreservesEveryField() {
		final EmbeddedChannel channel = newChannel();
		final ServerToClientEnvelope envelope = finishedTurnEnvelope(42);
		final ByteBuf frame = encode(channel, envelope);
		assertTrue(channel.writeInbound(frame));
		final ServerToClientEnvelope decoded = channel.readInbound();
		assertEquals(envelope, decoded);
		channel.finishAndReleaseAll();
	}

	@Test
	public void oneDatagramWithSeveralMessages() {
		final EmbeddedChannel channel = newChannel();
		final ServerToClientEnvelope first = finishedTurnEnvelope(7);
		final ServerToClientEnvelope second = finishedTurnEnvelope(8);
		final ByteBuf firstFrame = encode(channel, first);
		final ByteBuf secondFrame = encode(channel, second);
		final ByteBuf combined = Unpooled.buffer();
		combined.writeBytes(firstFrame);
		combined.writeBytes(secondFrame);
		firstFrame.release();
		secondFrame.release();
		assertTrue(channel.writeInbound(combined));
		assertEquals(first, channel.readInbound());
		assertEquals(second, channel.readInbound());
		channel.finishAndReleaseAll();
	}

	@Test
	public void malformedFrameIsSkippedAndChannelSurvives() {
		final EmbeddedChannel channel = newChannel();
		final ServerToClientEnvelope valid = finishedTurnEnvelope(99);
		final ByteBuf good = encode(channel, valid);
		final ByteBuf bad = Unpooled.buffer();
		bad.writeInt(Integer.MAX_VALUE);
		bad.writeBytes(new byte[8]);
		channel.writeInbound(bad);
		assertNull(channel.readInbound());
		assertTrue(channel.writeInbound(good));
		assertEquals(valid, channel.readInbound());
		channel.finishAndReleaseAll();
	}

	@Test
	public void splitFrameWaitsForTheLastFragment() {
		final EmbeddedChannel channel = newChannel();
		final ServerToClientEnvelope envelope = finishedTurnEnvelope(11);
		final ByteBuf frame = encode(channel, envelope);
		final ByteBuf firstHalf = Unpooled.buffer();
		firstHalf.writeBytes(frame, frame.readableBytes() / 2);
		channel.writeInbound(firstHalf);
		assertNull(channel.readInbound());
		channel.writeInbound(frame);
		assertEquals(envelope, channel.readInbound());
		channel.finishAndReleaseAll();
	}
}
