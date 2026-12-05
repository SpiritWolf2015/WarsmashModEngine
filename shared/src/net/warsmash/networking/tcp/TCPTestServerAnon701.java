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

public class TCPTestServerAnon701 implements TCPClientParser {
	private final SocketAddress remoteAddress;
	private final WritableSocketOutput writableOpenedChannel;

	public TCPTestServerAnon701(final SocketAddress remoteAddress, final WritableSocketOutput writableOpenedChannel) {
		this.remoteAddress = remoteAddress;
		this.writableOpenedChannel = writableOpenedChannel;
	}

					@Override
					public void parse(final ByteBuffer data) {
						TCPTestServer.LOGGER.info("Got " + data.remaining() + " bytes from " + this.remoteAddress);
						if (data.hasRemaining()) {
							TCPTestServer.LOGGER.info("[");
							TCPTestServer.LOGGER.info(data.get());
							while (data.hasRemaining()) {
								TCPTestServer.LOGGER.info(", ");
								TCPTestServer.LOGGER.info(data.get());
							}
							TCPTestServer.LOGGER.info("]");
						}
						this.writableOpenedChannel.write(ByteBuffer.wrap("reply".getBytes()));
					}

					@Override
					public void disconnected() {
						TCPTestServer.LOGGER.info("Disconnected from " + this.remoteAddress);
					}
				}
