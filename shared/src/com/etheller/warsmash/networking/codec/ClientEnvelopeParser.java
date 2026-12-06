package com.etheller.warsmash.networking.codec;

import com.etheller.warsmash.networking.proto.ClientToServerEnvelope;
import com.google.protobuf.InvalidProtocolBufferException;

public class ClientEnvelopeParser implements GameEnvelopeParser {
	@Override
	public Object parse(final byte[] data) throws InvalidProtocolBufferException {
		return ClientToServerEnvelope.parseFrom(data);
	}
}
