package com.etheller.warsmash.networking.udp;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.ByteBuffer;

import net.warsmash.networking.udp.UdpClient;
import net.warsmash.networking.udp.UdpClientListener;
import net.warsmash.uberserver.GamingNetwork;

public class UdpClientTestMain {
	private static final Logger LOGGER = LogManager.getLogger(UdpClientTestMain.class);


	static UdpClient warsmashUdpClient;

	public static void main(final String[] args) {
		try {
			warsmashUdpClient = new UdpClient(InetAddress.getLocalHost(), GamingNetwork.UDP_SINGLE_GAME_PORT,
					new UdpClientListener() {
						@Override
						public void parse(final ByteBuffer buffer) {
							LOGGER.info("got " + buffer.remaining() + " bytes, pos=" + buffer.position()
									+ ", lim=" + buffer.limit());
							LOGGER.info("got from server: " + buffer.getInt());
						}
					});
			new Thread(warsmashUdpClient).start();

			final ByteBuffer sendBuffer = ByteBuffer.allocate(1024);
			for (int i = 0; i < 10; i++) {
				sendBuffer.clear();
				sendBuffer.put((byte) (1 + i));
				sendBuffer.put((byte) 3);
				sendBuffer.put((byte) 5);
				sendBuffer.put((byte) 7);
				sendBuffer.flip();
				warsmashUdpClient.send(sendBuffer);
				try {
					Thread.sleep(1000);
				}
				catch (final InterruptedException e) {
					LOGGER.catching(e);
				}
			}
		}
		catch (final UnknownHostException e) {
			LOGGER.catching(e);
		}
		catch (final IOException e) {
			LOGGER.catching(e);
		}
	}

}
