package com.etheller.warsmash.networking.codec;
// 职责：把大厅帧解析为 Protobuf envelope。

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.google.protobuf.InvalidProtocolBufferException;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;

public class LobbyFrameDecoder extends MessageToMessageDecoder<ByteBuf> {
	private static final Logger LOGGER = LogManager.getLogger(LobbyFrameDecoder.class);

	private final LobbyEnvelopeParser parser;

	public LobbyFrameDecoder(final LobbyEnvelopeParser parser) {
		this.parser = parser;
	}

	@Override
	protected void decode(final ChannelHandlerContext ctx, final ByteBuf frame, final List<Object> out)
			throws Exception {
		final byte[] data = new byte[frame.readableBytes()];
		frame.readBytes(data);
		try {
			out.add(this.parser.parse(data));
		}
		catch (final InvalidProtocolBufferException exc) {
			LOGGER.warn("discarding malformed lobby envelope", exc);
		}
	}
}
