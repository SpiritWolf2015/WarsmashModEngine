package com.etheller.warsmash.networking.codec;

import java.net.SocketAddress;

public class GameOutboundMessage {
	private final SocketAddress recipient;
	private final Object envelope;

	public GameOutboundMessage(final SocketAddress recipient, final Object envelope) {
		this.recipient = recipient;
		this.envelope = envelope;
	}

	public SocketAddress getRecipient() {
		return this.recipient;
	}

	public Object getEnvelope() {
		return this.envelope;
	}
}
