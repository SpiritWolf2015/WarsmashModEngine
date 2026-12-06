package com.etheller.warsmash.networking.codec;

import com.google.protobuf.InvalidProtocolBufferException;

public interface GameEnvelopeParser {
	Object parse(byte[] data) throws InvalidProtocolBufferException;
}
