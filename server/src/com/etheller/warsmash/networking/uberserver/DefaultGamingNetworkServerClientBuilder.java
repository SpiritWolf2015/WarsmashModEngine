package com.etheller.warsmash.networking.uberserver;

import java.nio.ByteBuffer;

import net.warsmash.nio.channels.WritableOutput;
import net.warsmash.nio.channels.WritableSocketOutput;
import net.warsmash.uberserver.GamingNetworkClientToServerListener;
import net.warsmash.uberserver.HostedGameVisibility;
import net.warsmash.uberserver.LobbyGameSpeed;
import net.warsmash.uberserver.LobbyPlayerType;

public class DefaultGamingNetworkServerClientBuilder implements GamingNetworkServerClientBuilder {
	final GamingNetworkServerBusinessLogicImpl businessLogicImpl;

	public DefaultGamingNetworkServerClientBuilder(final GamingNetworkServerBusinessLogicImpl businessLogicImpl) {
		this.businessLogicImpl = businessLogicImpl;
	}

	@Override
	public GamingNetworkClientToServerListener createClient(final WritableSocketOutput output) {
		final GamingNetworkServerToClientWriter writer = new GamingNetworkServerToClientWriter(output);
		return new DefaultGamingNetworkServerClientBuilderAnon701(this, writer);
	}

}
