package com.etheller.warsmash.networking.uberserver;
// 职责：大厅服务器 bootstrap，绑定 NioServerSocketChannel 并装配子通道 pipeline。

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import net.warsmash.uberserver.GamingNetwork;

public class LobbyServerBootstrap {
	private LobbyServerBootstrap() {
	}

	public static Channel bind(final GamingNetworkServerClientBuilder builder) {
		return bind(GamingNetwork.PORT, builder);
	}

	public static Channel bind(final int port, final GamingNetworkServerClientBuilder builder) {
		final ServerBootstrap bootstrap = new ServerBootstrap();
		bootstrap.group(new NioEventLoopGroup(1), new NioEventLoopGroup(1));
		bootstrap.channel(NioServerSocketChannel.class);
		bootstrap.childHandler(new LobbyServerPipeline(builder));
		return bootstrap.bind(port).syncUninterruptibly().channel();
	}
}
