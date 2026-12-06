package com.etheller.warsmash.networking.codec;
// 职责：对局 envelope 的解析策略接口。

import com.google.protobuf.InvalidProtocolBufferException;

public interface GameEnvelopeParser {
	Object parse(byte[] data) throws InvalidProtocolBufferException;
}
