package com.etheller.warsmash.networking.codec;
// 职责：解析大厅服务器发往客户端的 envelope。

import com.etheller.warsmash.networking.proto.lobby.LobbyServerToClientEnvelope;
import com.google.protobuf.InvalidProtocolBufferException;

public class LobbyServerEnvelopeParser implements LobbyEnvelopeParser {
	@Override
	public Object parse(final byte[] data) throws InvalidProtocolBufferException {
		return LobbyServerToClientEnvelope.parseFrom(data);
	}
}
