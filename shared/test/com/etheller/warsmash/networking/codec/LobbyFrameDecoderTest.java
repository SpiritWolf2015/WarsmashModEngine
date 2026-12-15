package com.etheller.warsmash.networking.codec;
// 职责：大厅帧解析器的坏包跳过、正常解析与 pipeline 组装语义测试。

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.ArrayList;
import java.util.List;

import com.etheller.warsmash.networking.proto.ClientToServerEnvelope;
import com.etheller.warsmash.networking.proto.lobby.LobbyServerToClientEnvelope;
import com.etheller.warsmash.networking.transport.GameClientPipeline;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import org.junit.jupiter.api.Test;

public class LobbyFrameDecoderTest {

	@Test
	public void malformedEnvelopeIsDiscardedButValidOneIsParsed() throws Exception {
		final EmbeddedChannel channel = new EmbeddedChannel(new LobbyFrameDecoder(new LobbyServerEnvelopeParser()));
		final ByteBuf junk = Unpooled.wrappedBuffer(new byte[] { (byte) 0xFF, (byte) 0xFF, 0x0F });
		channel.writeInbound(junk);
		assertNull(channel.readInbound());
		final LobbyServerToClientEnvelope expected = LobbyServerToClientEnvelope.newBuilder()
				.setProtocolVersion(GameProtocolVersion.CURRENT).build();
		channel.writeInbound(Unpooled.wrappedBuffer(expected.toByteArray()));
		assertEquals(expected, channel.readInbound());
		channel.finishAndReleaseAll();
	}

	@Test
	public void clientEnvelopeParserRestoresTheMessage() throws Exception {
		final ClientToServerEnvelope expected = ClientToServerEnvelope.newBuilder()
				.setProtocolVersion(GameProtocolVersion.CURRENT).build();
		assertEquals(expected, new ClientEnvelopeParser().parse(expected.toByteArray()));
	}

	@Test
	public void decodeFramesSkipsNegativeLengthAndIncompleteFrames() {
		final List<Object> out = new ArrayList<>();
		final ByteBuf negative = Unpooled.buffer();
		negative.writeInt(-1);
		negative.writeByte(7);
		GameFrameCodecUtil.decodeFrames(negative, new ServerEnvelopeParser(), out);
		assertEquals(0, out.size());
		assertEquals(0, negative.readableBytes());
		negative.release();

		final List<Object> partial = new ArrayList<>();
		final ByteBuf incomplete = Unpooled.buffer();
		incomplete.writeInt(16);
		incomplete.writeByte(1);
		GameFrameCodecUtil.decodeFrames(incomplete, new ServerEnvelopeParser(), partial);
		assertEquals(0, partial.size());
		assertEquals(5, incomplete.readableBytes());
		incomplete.release();
	}

	@Test
	public void gameClientPipelineInstallsAllThreeHandlers() {
		final EmbeddedChannel channel = new EmbeddedChannel(new GameClientPipeline(null));
		assertNotNull(channel.pipeline().get(OrderedGameDatagramHandler.class));
		assertNotNull(channel.pipeline().get(GameDatagramDecoder.class));
		assertNotNull(channel.pipeline().get(com.etheller.warsmash.networking.WarsmashClientParser.class));
		channel.finishAndReleaseAll();
	}
}
