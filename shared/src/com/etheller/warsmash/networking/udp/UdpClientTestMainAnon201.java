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

public class UdpClientTestMainAnon201 implements UdpClientListener {
	

	public UdpClientTestMainAnon201() {}

	@Override
	public void parse(final ByteBuffer buffer) {
							UdpClientTestMain.LOGGER.info("got " + buffer.remaining() + " bytes, pos=" + buffer.position()
									+ ", lim=" + buffer.limit());
							UdpClientTestMain.LOGGER.info("got from server: " + buffer.getInt());
							}
}
