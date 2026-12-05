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
	private static final Logger LOGGER = LogManager.getLogger(TCPTestServer.class);

	private static final int PORT = 8989;

	public static void main(final String[] args) {
		final SelectableChannelOpener selectableChannelOpener = new SelectableChannelOpener();
		selectableChannelOpener.openTCPServerChannel(PORT, new SocketChannelCallback() {
			@Override
			public TCPClientParser onConnect(final WritableSocketOutput writableOpenedChannel,
					final SocketAddress remoteAddress) {
				LOGGER.info("Received connection from " + remoteAddress);
				return new TCPClientParser() {
					@Override
					public void parse(final ByteBuffer data) {
						LOGGER.info("Got " + data.remaining() + " bytes from " + remoteAddress);
						if (data.hasRemaining()) {
							LOGGER.info("[");
							LOGGER.info(data.get());
							while (data.hasRemaining()) {
								LOGGER.info(", ");
								LOGGER.info(data.get());
							}
							LOGGER.info("]");
						}
						writableOpenedChannel.write(ByteBuffer.wrap("reply".getBytes()));
					}

					@Override
					public void disconnected() {
						LOGGER.info("Disconnected from " + remoteAddress);
					}
				};
			}
		}, ExceptionListener.THROW_RUNTIME, 8 * 1024 * 1024, ByteOrder.BIG_ENDIAN);

		while (true) {
			selectableChannelOpener.select(0);
		}
	}
}
