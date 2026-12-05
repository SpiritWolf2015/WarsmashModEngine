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

public class TestChatServerAnon701 implements TCPClientParser {
	private final Set<WritableOutput> outputs;
private final SocketAddress remoteAddress;
	private final WritableSocketOutput writableOpenedChannel;

	public TestChatServerAnon701(final Set<WritableOutput> outputs, final SocketAddress remoteAddress, final WritableSocketOutput writableOpenedChannel) {
		this.outputs = outputs;
this.remoteAddress = remoteAddress;
		this.writableOpenedChannel = writableOpenedChannel;
	}

					@Override
					public void parse(final ByteBuffer data) {
						final byte[] bs = new byte[data.remaining()];
						data.get(bs);
						final String message = new String(bs);
						for (final WritableOutput output : outputs) {
							output.write(ByteBuffer.wrap((this.remoteAddress.toString() + ":" + message).getBytes()));
						}
					}

					@Override
					public void disconnected() {
						outputs.remove(this.writableOpenedChannel);
						for (final WritableOutput output : outputs) {
							output.write(
									ByteBuffer.wrap((this.remoteAddress.toString() + " has left the chat.").getBytes()));
						}
						TestChatServer.LOGGER.info("Disconnected from " + this.remoteAddress);
					}
				}
