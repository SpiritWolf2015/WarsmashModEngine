package net.warsmash.networking.udp;
import static net.warsmash.networking.udp.OrderedUdpServer.*;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;

	public class OrderedUdpServerOrderedKnownClient extends OrderedUdpCommuncation {
public final OrderedUdpServer outer;


		private final SocketAddress sourceAddress;

		public OrderedUdpServerOrderedKnownClient(final OrderedUdpServer outer, final SocketAddress sourceAddress, final OrderedUdpClientListener listener) {
		this.outer = outer;
			super(listener);
			this.sourceAddress = sourceAddress;
		}

		@Override
		protected void trySend(final ByteBuffer data) {
			try {
				this.outer.udpServer.send(this.sourceAddress, data);
			}
			catch (final IOException e) {
				throw new RuntimeException(e);
			}
		}

	}
