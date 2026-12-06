package com.etheller.warsmash.networking.codec;
// 职责：解析客户端发往服务器的对局 envelope。

import com.etheller.warsmash.networking.proto.ClientToServerEnvelope;
import com.google.protobuf.InvalidProtocolBufferException;

public class ClientEnvelopeParser implements GameEnvelopeParser {
	@Override
	public Object parse(final byte[] data) throws InvalidProtocolBufferException {
		return ClientToServerEnvelope.parseFrom(data);
	}
}
