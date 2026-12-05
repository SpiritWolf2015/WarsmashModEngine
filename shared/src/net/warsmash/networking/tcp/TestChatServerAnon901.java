package net.warsmash.networking.tcp;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HashSet;
import java.util.Set;
import net.warsmash.nio.channels.SelectableChannelOpener;
import net.warsmash.nio.channels.SocketChannelCallback;
import net.warsmash.nio.channels.WritableOutput;
import net.warsmash.nio.channels.WritableSocketOutput;
import net.warsmash.nio.channels.tcp.TCPClientParser;
import net.warsmash.nio.util.ExceptionListener;

public class TestChatServerAnon901 implements SocketChannelCallback {
	private final Set<WritableOutput> outputs;

	public TestChatServerAnon901(final Set<WritableOutput> outputs) {
		this.outputs = outputs;
	}

			@Override
			public TCPClientParser onConnect(final WritableSocketOutput writableOpenedChannel,
					final SocketAddress remoteAddress) {
				TestChatServer.LOGGER.info("Received connection from " + remoteAddress);
				this.outputs.add(writableOpenedChannel);
				return new TestChatServerAnon701(this.outputs, remoteAddress, writableOpenedChannel);
			}
		}
