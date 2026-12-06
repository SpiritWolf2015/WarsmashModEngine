package com.etheller.warsmash.networking.transport;
// 职责：对局服务器 bootstrap，绑定 NioDatagramChannel 并返回 Channel。

import com.etheller.warsmash.networking.ClientToServerListener;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioDatagramChannel;

public class GameServerBootstrap {
	private GameServerBootstrap() {
	}

	public static Channel bind(final int port, final ClientToServerListener listener) {
		final Bootstrap bootstrap = new Bootstrap();
		bootstrap.group(new NioEventLoopGroup(1));
		bootstrap.channel(NioDatagramChannel.class);
		bootstrap.handler(new GameServerPipeline(listener));
		return bootstrap.bind(port).syncUninterruptibly().channel();
	}
}
