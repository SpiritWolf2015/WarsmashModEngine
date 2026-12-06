package com.etheller.warsmash.networking.codec;
// 职责：大厅 envelope 的解析策略接口。

import com.google.protobuf.InvalidProtocolBufferException;

public interface LobbyEnvelopeParser {
	Object parse(byte[] data) throws InvalidProtocolBufferException;
}
