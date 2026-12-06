package com.etheller.warsmash.networking.codec;

import java.net.SocketAddress;

public class GameInboundMessage {
	private final SocketAddress sender;
	private final Object envelope;

	public GameInboundMessage(final SocketAddress sender, final Object envelope) {
		this.sender = sender;
		this.envelope = envelope;
	}

	public SocketAddress getSender() {
		return this.sender;
	}

	public Object getEnvelope() {
		return this.envelope;
	}
}
