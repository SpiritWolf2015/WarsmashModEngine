package com.etheller.warsmash.networking.codec;
// 职责：密码哈希字符数组与字节串的互转工具。

import com.google.protobuf.ByteString;

public class LobbyValueCodec {
	private LobbyValueCodec() {
	}

	public static ByteString hashToBytes(final char[] hash) {
		final byte[] bytes = new byte[hash.length * 2];
		for (int i = 0; i < hash.length; i++) {
			bytes[i * 2] = (byte) (hash[i] >>> 8);
			bytes[i * 2 + 1] = (byte) hash[i];
		}
		return ByteString.copyFrom(bytes);
	}

	public static char[] hashFromBytes(final ByteString bytes) {
		final int count = bytes.size() / 2;
		final char[] hash = new char[count];
		for (int i = 0; i < count; i++) {
			hash[i] = (char) (((bytes.byteAt(i * 2) & 0xFF) << 8) | (bytes.byteAt(i * 2 + 1) & 0xFF));
		}
		return hash;
	}
}
