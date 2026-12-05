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
	private static final Logger LOGGER = LogManager.getLogger(UdpServerTestMain.class);


	static UdpServer warsmashGameServer;

	public static void main(final String[] args) {
		try {
			warsmashGameServer = new UdpServer(GamingNetwork.UDP_SINGLE_GAME_PORT, new UdpServerListener() {
				int n = 0;
				ByteBuffer sendBuffer = ByteBuffer.allocate(1024);

				@Override
				public void parse(final SocketAddress sourceAddress, final ByteBuffer buffer) {
					LOGGER.info("Got packet from: " + sourceAddress);
					while (buffer.hasRemaining()) {
						LOGGER.info("Received: " + buffer.get());
					}
					try {
						this.sendBuffer.clear();
						this.sendBuffer.putInt(this.n++);
						this.sendBuffer.flip();
						warsmashGameServer.send(sourceAddress, this.sendBuffer);
					}
					catch (final IOException e) {
						LOGGER.catching(e);
					}
				}
			});
			new Thread(warsmashGameServer).start();
		}
		catch (final IOException e) {
			LOGGER.catching(e);
		}
	}

}
