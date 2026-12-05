package com.etheller.warsmash.networking.udp;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.io.IOException;
import java.net.SocketAddress;
import java.nio.ByteBuffer;

import net.warsmash.networking.udp.UdpServer;
import net.warsmash.networking.udp.UdpServerListener;
import net.warsmash.uberserver.GamingNetwork;

public class UdpServerTestMain {
	static final Logger LOGGER = LogManager.getLogger(UdpServerTestMain.class);


	static UdpServer warsmashGameServer;

	public static void main(final String[] args) {
		try {
			warsmashGameServer = new UdpServer(GamingNetwork.UDP_SINGLE_GAME_PORT, new UdpServerTestMainAnon701(warsmashGameServer));
			new Thread(warsmashGameServer).start();
		}
		catch (final IOException e) {
			LOGGER.catching(e);
		}
	}

}
