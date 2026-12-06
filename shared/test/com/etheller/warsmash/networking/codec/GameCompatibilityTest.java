package com.etheller.warsmash.networking.codec;
// 职责：未知字段忽略与坏包跳过的 Protobuf 兼容测试。

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import com.etheller.warsmash.networking.proto.ServerFinishedTurn;
import com.etheller.warsmash.networking.proto.ServerToClientEnvelope;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;

public class GameCompatibilityTest {
	private static ServerToClientEnvelope finishedTurnEnvelope(final int tick) {
		return ServerToClientEnvelope.newBuilder().setProtocolVersion(GameProtocolVersion.CURRENT)
				.setFinishedTurn(ServerFinishedTurn.newBuilder().setGameTurnTick(tick)).build();
	}

	@Test
	public void oldPeerIgnoresUnknownField() throws Exception {
		final ServerToClientEnvelope original = finishedTurnEnvelope(17);
		final ByteBuf extended = Unpooled.buffer();
		extended.writeBytes(original.toByteArray());
		extended.writeByte(0xA0);
		extended.writeByte(0x06);
		extended.writeByte(0x01);
		final byte[] data = new byte[extended.readableBytes()];
		extended.readBytes(data);
		extended.release();
		final ServerToClientEnvelope decoded = ServerToClientEnvelope.parseFrom(data);
		assertEquals(original.getProtocolVersion(), decoded.getProtocolVersion());
		assertEquals(original.getFinishedTurn(), decoded.getFinishedTurn());
	}

	@Test
	public void malformedPayloadIsSkippedWithoutKillingTheChannel() {
		final EmbeddedChannel channel = new EmbeddedChannel(new GameFrameDecoder(new ServerEnvelopeParser()));
		final byte[] junk = new byte[] { (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0x0F };
		final ByteBuf bad = Unpooled.buffer();
		bad.writeInt(junk.length);
		bad.writeBytes(junk);
		channel.writeInbound(bad);
		assertNull(channel.readInbound());
		final ServerToClientEnvelope valid = finishedTurnEnvelope(18);
		channel.writeInbound(GameFrameCodecUtil.encode(valid));
		assertEquals(valid, channel.readInbound());
		channel.finishAndReleaseAll();
	}
}
