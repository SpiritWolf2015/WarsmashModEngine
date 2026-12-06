package com.etheller.warsmash.networking.uberserver;

import io.netty.channel.Channel;
import net.warsmash.uberserver.GamingNetworkClientToServerListener;

public class DefaultGamingNetworkServerClientBuilder implements GamingNetworkServerClientBuilder {
	final GamingNetworkServerBusinessLogicImpl businessLogicImpl;

	public DefaultGamingNetworkServerClientBuilder(final GamingNetworkServerBusinessLogicImpl businessLogicImpl) {
		this.businessLogicImpl = businessLogicImpl;
	}

	@Override
	public GamingNetworkClientToServerListener createClient(final Channel channel) {
		final GamingNetworkServerToClientWriter writer = new GamingNetworkServerToClientWriter(channel);
		return new DefaultGamingNetworkServerClientBuilderAnon701(this, writer);
	}

}
