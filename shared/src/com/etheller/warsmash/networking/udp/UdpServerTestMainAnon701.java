package com.etheller.warsmash.networking.udp;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.IOException;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import net.warsmash.networking.udp.UdpServer;
import net.warsmash.networking.udp.UdpServerListener;
import net.warsmash.uberserver.GamingNetwork;

public class UdpServerTestMainAnon701 implements UdpServerListener {
	private final UdpServer warsmashGameServer;

	public UdpServerTestMainAnon701(final UdpServer warsmashGameServer) {
		this.warsmashGameServer = warsmashGameServer;
	}

				int n = 0;
				ByteBuffer sendBuffer = ByteBuffer.allocate(1024);

				@Override
				public void parse(final SocketAddress sourceAddress, final ByteBuffer buffer) {
					UdpServerTestMain.LOGGER.info("Got packet from: " + sourceAddress);
					while (buffer.hasRemaining()) {
						UdpServerTestMain.LOGGER.info("Received: " + buffer.get());
					}
					try {
						this.sendBuffer.clear();
						this.sendBuffer.putInt(this.n++);
						this.sendBuffer.flip();
						this.warsmashGameServer.send(sourceAddress, this.sendBuffer);
					}
					catch (final IOException e) {
						UdpServerTestMain.LOGGER.catching(e);
					}
				}
			}
