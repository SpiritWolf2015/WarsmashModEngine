package com.etheller.warsmash.networking.codec;
// 职责：携带发送地址与解码后 envelope 的入站消息。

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
