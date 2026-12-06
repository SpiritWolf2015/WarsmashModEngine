package com.etheller.warsmash.networking.uberserver;
// 职责：大厅服务器子通道的拆帧、解码与分发 pipeline。

import java.nio.ByteOrder;

import com.etheller.warsmash.networking.codec.GameFrameEncoder;
import com.etheller.warsmash.networking.codec.LobbyClientEnvelopeParser;
import com.etheller.warsmash.networking.codec.LobbyFrameDecoder;
import com.etheller.warsmash.networking.codec.LobbyServerHandler;

import io.netty.channel.ChannelInitializer;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import net.warsmash.uberserver.GamingNetworkClientToServerListener;

public class LobbyServerPipeline extends ChannelInitializer<SocketChannel> {
	public static final int MAX_FRAME_LENGTH = 8 * 1024 * 1024;

	private final GamingNetworkServerClientBuilder builder;

	public LobbyServerPipeline(final GamingNetworkServerClientBuilder builder) {
		this.builder = builder;
	}

	@Override
	protected void initChannel(final SocketChannel ch) throws Exception {
		final GamingNetworkClientToServerListener listener = this.builder.createClient(ch);
		ch.pipeline().addLast(new LengthFieldBasedFrameDecoder(ByteOrder.BIG_ENDIAN, MAX_FRAME_LENGTH, 0, 4, 0, 4,
				false));
		ch.pipeline().addLast(new LobbyFrameDecoder(new LobbyClientEnvelopeParser()));
		ch.pipeline().addLast(new LobbyServerHandler(listener));
		ch.pipeline().addLast(new GameFrameEncoder());
	}
}
