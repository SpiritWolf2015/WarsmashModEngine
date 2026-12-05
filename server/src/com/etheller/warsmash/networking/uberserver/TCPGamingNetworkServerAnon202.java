package com.etheller.warsmash.networking.uberserver;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import net.warsmash.networking.udp.UdpServerListener;
import net.warsmash.nio.channels.ChannelOpener;
import net.warsmash.nio.channels.SocketChannelCallback;
import net.warsmash.nio.channels.WritableOutput;
import net.warsmash.nio.channels.WritableSocketOutput;
import net.warsmash.nio.channels.tcp.TCPClientParser;
import net.warsmash.nio.util.ExceptionListener;
import net.warsmash.uberserver.GamingNetwork;

public class TCPGamingNetworkServerAnon202 implements UdpServerListener {
	private final TCPGamingNetworkServer outer;

	public TCPGamingNetworkServerAnon202(final TCPGamingNetworkServer outer) {
		this.outer = outer;
	}

	@Override
	public void parse(SocketAddress sourceAddress, ByteBuffer buffer) {

				}
}
