package com.etheller.warsmash.networking.codec;
// 职责：密码哈希字符数组与字节串互转的等价类测试。

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.protobuf.ByteString;
import org.junit.jupiter.api.Test;

public class LobbyValueCodecTest {

	@Test
	public void highAndLowBytesRoundTripInOrder() {
		final char[] hash = new char[] { 0x0102, 0x0304, 0x00FF, 0xFF00 };
		final ByteString bytes = LobbyValueCodec.hashToBytes(hash);
		assertArrayEquals(new byte[] { 1, 2, 3, 4, 0, (byte) 0xFF, (byte) 0xFF, 0 }, bytes.toByteArray());
		assertArrayEquals(hash, LobbyValueCodec.hashFromBytes(bytes));
	}

	@Test
	public void emptyHashProducesEmptyBytes() {
		final ByteString bytes = LobbyValueCodec.hashToBytes(new char[0]);
		assertEquals(0, bytes.size());
		assertEquals(0, LobbyValueCodec.hashFromBytes(bytes).length);
	}

	@Test
	public void oddByteCountDropsTheIncompleteTrailingByte() {
		final char[] hash = LobbyValueCodec.hashFromBytes(ByteString.copyFrom(new byte[] { 0, 9, 7 }));
		assertEquals(1, hash.length);
		assertEquals(9, hash[0]);
	}
}
