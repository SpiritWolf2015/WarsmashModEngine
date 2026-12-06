package com.etheller.warsmash.networking.uberserver;
// 职责：大厅客户端 bootstrap，连接 NioSocketChannel 并返回可写出的 Channel。

import java.net.InetSocketAddress;

import com.etheller.warsmash.networking.transport.LobbyClientPipeline;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;
import net.warsmash.uberserver.GamingNetwork;
import net.warsmash.uberserver.GamingNetworkServerToClientListener;

public class LobbyClientBootstrap {
	private LobbyClientBootstrap() {
	}

	public static Channel connect(final String gateway, final GamingNetworkServerToClientListener listener) {
		final Bootstrap bootstrap = new Bootstrap();
		bootstrap.group(new NioEventLoopGroup(1));
		bootstrap.channel(NioSocketChannel.class);
		bootstrap.handler(new LobbyClientPipeline(listener));
		return bootstrap.connect(new InetSocketAddress(gateway, GamingNetwork.PORT)).syncUninterruptibly().channel();
	}
}
