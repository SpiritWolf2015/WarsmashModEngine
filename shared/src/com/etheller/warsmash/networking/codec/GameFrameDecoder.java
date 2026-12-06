package com.etheller.warsmash.networking.codec;
// 职责：按长度前缀把字节流解码为对局 envelope。

import java.util.List;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;

public class GameFrameDecoder extends ByteToMessageDecoder {
	public static final int LENGTH_FIELD_BYTES = 4;
	public static final int MAX_FRAME_LENGTH = 1 << 20;

	private final GameEnvelopeParser parser;

	public GameFrameDecoder(final GameEnvelopeParser parser) {
		this.parser = parser;
	}

	@Override
	protected void decode(final ChannelHandlerContext ctx, final ByteBuf in, final List<Object> out) throws Exception {
		GameFrameCodecUtil.decodeFrames(in, this.parser, out);
	}
}
