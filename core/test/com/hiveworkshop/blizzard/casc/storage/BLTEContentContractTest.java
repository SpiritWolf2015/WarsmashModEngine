package com.hiveworkshop.blizzard.casc.storage;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.nio.ByteBuffer;

import com.hiveworkshop.blizzard.casc.nio.MalformedCASCStructureException;

import org.junit.jupiter.api.Test;

/** 职责：用内存字节缓冲验证 BLTE 头部解码、字段往返、边界与失败原因。 */
public class BLTEContentContractTest {

	private ByteBuffer blte(final int headerSize, final int flags, final int entryCount, final int capacity) {
		final ByteBuffer buffer = ByteBuffer.allocate(capacity);
		buffer.put(new byte[] { 'B', 'L', 'T', 'E' });
		buffer.putInt(headerSize);
		buffer.put((byte) flags);
		buffer.put((byte) (entryCount >>> 16));
		buffer.put((byte) (entryCount >>> 8));
		buffer.put((byte) entryCount);
		buffer.putInt(120);
		buffer.putInt(240);
		for (int i = 0; i < 16; i++) {
			buffer.put((byte) i);
		}
		buffer.flip();
		buffer.limit(capacity);
		return buffer;
	}

	@Test
	public void decodeContentAssertsFieldsAndConsumedBytes() throws Exception {
		final ByteBuffer buffer = blte(36, 0x0F, 1, 36);
		final BLTEContent[] content = BLTEContent.decodeContent(buffer);
		assertEquals(1, content.length);
		assertEquals(120L, content[0].getCompressedSize());
		assertEquals(240L, content[0].getDecompressedSize());
		final byte[] hash = content[0].getHash();
		assertEquals(16, hash.length);
		assertEquals(15, hash[15]);
		hash[0] = 99;
		assertEquals(0, content[0].getHash()[0]);
		assertEquals(36, buffer.position());
		assertTrue(content[0].toString().contains("compressedSize=120"));
		assertTrue(content[0].toString().contains("decompressedSize=240"));
	}

	@Test
	public void zeroHeaderSizeReturnsNoContent() throws Exception {
		final ByteBuffer buffer = ByteBuffer.allocate(8);
		buffer.put(new byte[] { 'B', 'L', 'T', 'E' });
		buffer.putInt(0);
		buffer.flip();
		assertEquals(0, BLTEContent.decodeContent(buffer).length);
		assertEquals(8, buffer.position());
	}

	@Test
	public void malformedHeadersFailWithReasons() {
		final ByteBuffer missing = ByteBuffer.allocate(3);
		missing.put(new byte[] { 'B', 'L', 'T' });
		missing.flip();
		assertReason(missing, "missing BLTE identifier");

		assertReason(blte(64, 0x0F, 1, 36), "BLTE header extends beyond storage buffer bounds");
		assertReason(blte(36, 0x01, 1, 36), "unknown flags");
		assertReason(blte(36, 0x0F, 0, 36), "explicit zero entry count");
		assertReason(blte(37, 0x0F, 1, 37), "unprocessed BLTE bytes");

		final ByteBuffer shortHeader = ByteBuffer.allocate(4);
		shortHeader.put(new byte[] { 'B', 'L', 'T', 'E' });
		shortHeader.flip();
		assertReason(shortHeader, "header preamble goes out of bounds");
	}

	private void assertReason(final ByteBuffer buffer, final String reason) {
		try {
			BLTEContent.decodeContent(buffer);
			fail("MalformedCASCStructureException expected");
		}
		catch (final MalformedCASCStructureException error) {
			assertEquals(reason, error.getMessage());
		}
		catch (final Exception error) {
			fail("unexpected exception " + error.getClass().getName());
		}
	}

	@Test
	public void directConstructorReadsSizesAndHash() {
		final ByteBuffer entry = ByteBuffer.allocate(24);
		entry.putInt(7);
		entry.putInt(9);
		for (int i = 0; i < 16; i++) {
			entry.put((byte) (i + 1));
		}
		entry.flip();
		final BLTEContent content = new BLTEContent(entry);
		assertEquals(7L, content.getCompressedSize());
		assertEquals(9L, content.getDecompressedSize());
		final byte[] expected = new byte[16];
		for (int i = 0; i < 16; i++) {
			expected[i] = (byte) (i + 1);
		}
		assertArrayEquals(expected, content.getHash());
		assertFalse(content.getHash() == content.getHash());
	}
}
