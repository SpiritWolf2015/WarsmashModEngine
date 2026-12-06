package com.etheller.warsmash.networking.codec;
// 职责：把 UDP 数据报中的长度前缀帧解码为带发送地址的入站消息。

import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.List;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.socket.DatagramPacket;

public class GameDatagramDecoder extends ChannelInboundHandlerAdapter {
	private final GameEnvelopeParser parser;

	public GameDatagramDecoder(final GameEnvelopeParser parser) {
		this.parser = parser;
	}

	@Override
	public void channelRead(final ChannelHandlerContext ctx, final Object msg) throws Exception {
		if (msg instanceof DatagramPacket) {
			final DatagramPacket packet = (DatagramPacket) msg;
			SocketAddress sender = packet.sender();
			if (sender == null) {
				sender = packet.recipient();
			}
			final List<Object> envelopes = new ArrayList<>();
			GameFrameCodecUtil.decodeFrames(packet.content(), this.parser, envelopes);
			for (int i = 0; i < envelopes.size(); i++) {
				ctx.fireChannelRead(new GameInboundMessage(sender, envelopes.get(i)));
			}
			packet.release();
			return;
		}
		ctx.fireChannelRead(msg);
	}
}
