package net.warsmash.networking.tcp;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import net.warsmash.nio.channels.SelectableChannelOpener;
import net.warsmash.nio.channels.WritableOutput;
import net.warsmash.nio.channels.tcp.TCPClientParser;
import net.warsmash.nio.util.ExceptionListener;

public class TCPTestClientAnon701 implements TCPClientParser {

	public TCPTestClientAnon701() {
	}

					@Override
					public void parse(final ByteBuffer data) {
						TCPTestClient.LOGGER.info("Got " + data.remaining() + " bytes from server!");
						if (data.hasRemaining()) {
							TCPTestClient.LOGGER.info("[");
							TCPTestClient.LOGGER.info(data.get());
							while (data.hasRemaining()) {
								TCPTestClient.LOGGER.info(", ");
								TCPTestClient.LOGGER.info(data.get());
							}
							TCPTestClient.LOGGER.info("]");
						}
					}

					@Override
					public void disconnected() {
						TCPTestClient.LOGGER.info("TCP disconnected!");
					}
				}
