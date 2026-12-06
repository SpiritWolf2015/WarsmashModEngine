package com.etheller.warsmash.networking.uberserver;

import io.netty.channel.Channel;
import net.warsmash.uberserver.GamingNetworkClientToServerListener;

public interface GamingNetworkServerClientBuilder {
	GamingNetworkClientToServerListener createClient(Channel channel);
}
