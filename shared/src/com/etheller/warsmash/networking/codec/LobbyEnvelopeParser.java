package com.etheller.warsmash.networking.codec;

import com.google.protobuf.InvalidProtocolBufferException;

public interface LobbyEnvelopeParser {
	Object parse(byte[] data) throws InvalidProtocolBufferException;
}
