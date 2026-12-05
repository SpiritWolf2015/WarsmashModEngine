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

public class TestChatClientRunnable101 implements Runnable {
	private final SelectableChannelOpener selectableChannelOpener;

	public TestChatClientRunnable101(final SelectableChannelOpener selectableChannelOpener) {
		this.selectableChannelOpener = selectableChannelOpener;
	}

	@Override
	public void run() {
				while (true) {
					this.selectableChannelOpener.select(0);
				}
				}
}
