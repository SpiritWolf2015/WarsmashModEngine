package com.etheller.warsmash.networking.transport;
// 职责：大厅客户端的拆帧、解码与分发 pipeline。

import java.nio.ByteOrder;

import com.etheller.warsmash.networking.codec.GameFrameEncoder;
import com.etheller.warsmash.networking.codec.LobbyClientHandler;
import com.etheller.warsmash.networking.codec.LobbyFrameDecoder;
import com.etheller.warsmash.networking.codec.LobbyServerEnvelopeParser;

import io.netty.channel.ChannelInitializer;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import net.warsmash.uberserver.GamingNetworkServerToClientListener;

public class LobbyClientPipeline extends ChannelInitializer<SocketChannel> {
	public static final int MAX_FRAME_LENGTH = 8 * 1024 * 1024;

	private final GamingNetworkServerToClientListener listener;

	public LobbyClientPipeline(final GamingNetworkServerToClientListener listener) {
		this.listener = listener;
	}

	@Override
	protected void initChannel(final SocketChannel ch) throws Exception {
		ch.pipeline().addLast(new LengthFieldBasedFrameDecoder(ByteOrder.BIG_ENDIAN, MAX_FRAME_LENGTH, 0, 4, 0, 4,
				false));
		ch.pipeline().addLast(new LobbyFrameDecoder(new LobbyServerEnvelopeParser()));
		ch.pipeline().addLast(new LobbyClientHandler(this.listener));
		ch.pipeline().addLast(new GameFrameEncoder());
	}
}
