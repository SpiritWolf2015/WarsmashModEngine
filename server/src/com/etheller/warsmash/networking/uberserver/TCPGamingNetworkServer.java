package com.etheller.warsmash.networking.uberserver;

import io.netty.channel.Channel;

public class TCPGamingNetworkServer {
	private final GamingNetworkServerClientBuilder gamingNetworkServerClientBuilder;
	private Channel channel;

	public TCPGamingNetworkServer(final GamingNetworkServerClientBuilder gamingNetworkServerClientBuilder) {
		this.gamingNetworkServerClientBuilder = gamingNetworkServerClientBuilder;
	}

	public void start() {
		this.channel = LobbyServerBootstrap.bind(this.gamingNetworkServerClientBuilder);
	}

	public Channel getChannel() {
		return this.channel;
	}
}
