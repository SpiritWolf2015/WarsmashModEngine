package com.etheller.warsmash.networking.transport;

import com.etheller.warsmash.networking.ServerToClientListener;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioDatagramChannel;

public class GameClientBootstrap {
	private GameClientBootstrap() {
	}

	public static Channel bind(final ServerToClientListener listener) {
		final Bootstrap bootstrap = new Bootstrap();
		bootstrap.group(new NioEventLoopGroup(1));
		bootstrap.channel(NioDatagramChannel.class);
		bootstrap.handler(new GameClientPipeline(listener));
		return bootstrap.bind(0).syncUninterruptibly().channel();
	}
}
