package net.warsmash.networking.tcp;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import net.warsmash.nio.channels.SelectableChannelOpener;
import net.warsmash.nio.channels.WritableOutput;
import net.warsmash.nio.channels.tcp.TCPClientParser;
import net.warsmash.nio.util.ExceptionListener;

public class TestChatClientAnon701 implements TCPClientParser {

	public TestChatClientAnon701() {
	}

					@Override
					public void parse(final ByteBuffer data) {
						final byte[] bs = new byte[data.remaining()];
						data.get(bs);
						final String message = new String(bs);
						TestChatClient.LOGGER.info(message);
					}

					@Override
					public void disconnected() {
						TestChatClient.LOGGER.info("TCP disconnected!");
					}
				}
