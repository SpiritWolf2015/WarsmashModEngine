package com.etheller.warsmash.networking.codec;
// 职责：解析服务器发往客户端的对局 envelope。

import com.etheller.warsmash.networking.proto.ServerToClientEnvelope;
import com.google.protobuf.InvalidProtocolBufferException;

public class ServerEnvelopeParser implements GameEnvelopeParser {
	@Override
	public Object parse(final byte[] data) throws InvalidProtocolBufferException {
		return ServerToClientEnvelope.parseFrom(data);
	}
}
