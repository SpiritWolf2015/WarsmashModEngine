package net.warsmash.nio.channels;
import static net.warsmash.nio.channels.SelectableChannelOpener.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.DatagramChannel;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.channels.spi.SelectorProvider;
import java.util.Iterator;
import java.util.Set;
import net.warsmash.networking.udp.UdpServerListener;
import net.warsmash.nio.channels.tcp.TCPClientKeyAttachment;
import net.warsmash.nio.channels.tcp.TCPClientParser;
import net.warsmash.nio.channels.tcp.TCPServerKeyAttachment;
import net.warsmash.nio.channels.udp.UDPServerKeyAttachment;
import net.warsmash.nio.util.ExceptionListener;

	public final class SelectableChannelOpenerClosedChannelListenerImpl implements ChannelListener {
public final SelectableChannelOpener outer;
	public SelectableChannelOpenerClosedChannelListenerImpl(final SelectableChannelOpener outer) {
this.outer = outer;
}

		@Override
		public void channelClosed() {
			this.outer.openChannelCount--;
			if (this.outer.openChannelCount == 0) {
				try {
					this.outer.selector.close();
				}
				catch (final IOException e) {
					throw new RuntimeException(e);
				}
				this.outer.selector = null;
			}
		}

		@Override
		public void channelOpened() {
			this.outer.openChannelCount++;
		}
	}
