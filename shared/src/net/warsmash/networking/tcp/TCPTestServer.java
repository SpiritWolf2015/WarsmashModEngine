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

public class TCPTestServer {
	static final Logger LOGGER = LogManager.getLogger(TCPTestServer.class);

	private static final int PORT = 8989;

	public static void main(final String[] args) {
		final SelectableChannelOpener selectableChannelOpener = new SelectableChannelOpener();
		selectableChannelOpener.openTCPServerChannel(PORT, new TCPTestServerAnon901(), ExceptionListener.THROW_RUNTIME, 8 * 1024 * 1024, ByteOrder.BIG_ENDIAN);

		while (true) {
			selectableChannelOpener.select(0);
		}
	}
}
