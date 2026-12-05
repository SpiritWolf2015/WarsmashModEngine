package net.warsmash.networking.udp;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;

public class OrderedUdpServer implements UdpServerListener, Runnable {
	 final OrderedUdpServerListener listener;
	 final UdpServer udpServer;
	private final Map<SocketAddress, OrderedUdpServerOrderedKnownClient> addrToClient = new HashMap<>();

	public OrderedUdpServer(final int port, final OrderedUdpServerListener listener) throws IOException {
		this.listener = listener;
		this.udpServer = new UdpServer(port, this);
	}

	public int getPort() {
		return this.udpServer.getPort();
	}

	public InetSocketAddress getLocalAddress() {
		return this.udpServer.getLocalAddress();
	}

	@Override
	public void parse(final SocketAddress sourceAddress, final ByteBuffer buffer) {
		getClient(sourceAddress).parse(buffer);
	}

	public void send(final SocketAddress destination, final ByteBuffer buffer) throws IOException {
		getClient(destination).send(buffer);
	}

	private OrderedUdpServerOrderedKnownClient getClient(final SocketAddress sourceAddress) {
		OrderedUdpServerOrderedKnownClient orderedKnownClient = this.addrToClient.get(sourceAddress);
		if (orderedKnownClient == null) {
			orderedKnownClient = new OrderedUdpServerOrderedKnownClient(this, sourceAddress, new OrderedUdpServerOrderedAddressedSender(this, sourceAddress));
			this.addrToClient.put(sourceAddress, orderedKnownClient);
		}
		return orderedKnownClient;
	}





	@Override
	public void run() {
		this.udpServer.run();
	}
}
