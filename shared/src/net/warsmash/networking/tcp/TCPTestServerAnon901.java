package net.warsmash.networking.tcp;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import net.warsmash.nio.channels.SelectableChannelOpener;
import net.warsmash.nio.channels.SocketChannelCallback;
import net.warsmash.nio.channels.WritableOutput;
import net.warsmash.nio.channels.WritableSocketOutput;
import net.warsmash.nio.channels.tcp.TCPClientParser;
import net.warsmash.nio.util.ExceptionListener;

public class TCPTestServerAnon901 implements SocketChannelCallback {

	public TCPTestServerAnon901() {
	}

			@Override
			public TCPClientParser onConnect(final WritableSocketOutput writableOpenedChannel,
					final SocketAddress remoteAddress) {
				TCPTestServer.LOGGER.info("Received connection from " + remoteAddress);
				return new TCPTestServerAnon701(remoteAddress, writableOpenedChannel);
			}
		}
