package com.etheller.warsmash.networking.codec;

import com.google.protobuf.MessageLite;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;

public class GameFrameEncoder extends MessageToByteEncoder<MessageLite> {
	@Override
	protected void encode(final ChannelHandlerContext ctx, final MessageLite msg, final ByteBuf out) throws Exception {
		final byte[] data = msg.toByteArray();
		out.writeInt(data.length);
		out.writeBytes(data);
	}
}
