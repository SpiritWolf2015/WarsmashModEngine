package com.etheller.warsmash.networking.codec;
// 职责：解析大厅客户端发往服务器的 envelope。

import com.etheller.warsmash.networking.proto.lobby.LobbyClientToServerEnvelope;
import com.google.protobuf.InvalidProtocolBufferException;

public class LobbyClientEnvelopeParser implements LobbyEnvelopeParser {
	@Override
	public Object parse(final byte[] data) throws InvalidProtocolBufferException {
		return LobbyClientToServerEnvelope.parseFrom(data);
	}
}
