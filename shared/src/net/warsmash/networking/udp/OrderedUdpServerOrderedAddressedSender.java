package net.warsmash.networking.udp;
import static net.warsmash.networking.udp.OrderedUdpServer.*;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;

	public class OrderedUdpServerOrderedAddressedSender implements OrderedUdpClientListener {
public final OrderedUdpServer outer;

		private final SocketAddress sourceAddress;

		public OrderedUdpServerOrderedAddressedSender(final OrderedUdpServer outer, final SocketAddress sourceAddress) {
		this.outer = outer;
			this.sourceAddress = sourceAddress;
		}

		@Override
		public void parse(final ByteBuffer buffer) {
			this.outer.listener.parse(this.sourceAddress, buffer);
		}

		@Override
		public void cantReplay(final int seqNo) {
			this.outer.listener.cantReplay(this.sourceAddress, seqNo);
		}

	}
