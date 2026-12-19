package com.hiveworkshop.blizzard.casc.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import com.hiveworkshop.blizzard.casc.Key;
import org.junit.jupiter.api.Test;

/** 职责：用固定哈希块与索引项字节验证 IndexFile 的头部、条目、分派与英文失败原因。 */
public class IndexFileContractTest {

	private static ByteBuffer block(final int length, final byte[] data) {
		final ByteBuffer block = ByteBuffer.allocate(8 + data.length).order(ByteOrder.LITTLE_ENDIAN);
		block.putInt(length);
		block.putInt(0);
		block.put(data);
		block.flip();
		return block;
	}

	private static ByteBuffer index(final byte[] header, final byte[] entries) {
		final ByteBuffer first = block(header.length, header);
		final ByteBuffer second = block(entries.length, entries);
		final ByteBuffer result = ByteBuffer.allocate(64 + second.capacity());
		result.put(first);
		while ((result.position() % 16) != 0) {
			result.put((byte) 0);
		}
		result.put(second);
		result.flip();
		return result;
	}

	private static byte[] header() {
		final ByteBuffer buffer = ByteBuffer.allocate(16).order(ByteOrder.LITTLE_ENDIAN);
		buffer.putShort((short) 7);
		buffer.put((byte) 3);
		buffer.put((byte) 0);
		buffer.put((byte) 4);
		buffer.put((byte) 4);
		buffer.put((byte) 4);
		buffer.put((byte) 30);
		buffer.putLong(0x100000L);
		return buffer.array();
	}

	private static byte[] entries() {
		final ByteBuffer buffer = ByteBuffer.allocate(24);
		buffer.put(new byte[] { 0x01, 0x02, 0x03, 0x04 });
		buffer.put(new byte[] { 0, 0, 0, 0x12 });
		buffer.put(new byte[] { 0x34, 0, 0, 0 });
		buffer.put(new byte[] { 0x05, 0x06, 0x07, 0x08 });
		buffer.put(new byte[] { 0x40, 0, 0, 0x07 });
		buffer.put(new byte[] { 0x56, 0, 0, 0 });
		return buffer.array();
	}

	@Test
	public void headerAndEntriesAreDecodedFromFixedBlocks() throws IOException {
		final ByteBuffer source = index(header(), entries());
		final IndexFile file = new IndexFile(source);
		assertEquals(3, file.getBucketIndex());
		assertEquals(4, file.getEncodingKeyLength());
		assertEquals(0x100000L, file.getDataSizeMaximum());
		assertEquals(2, file.getEntryCount());
		assertEquals(64, source.position());
		assertEquals("01020304", file.getEntry(0).getKeyString());
		assertEquals(18L, file.getEntry(0).getDataOffset());
		assertEquals(52L, file.getEntry(0).getFileSize());
		assertEquals("05060708", file.getEntry(1).getKeyString());
		assertEquals(0x40000007L, file.getEntry(1).getDataOffset());
		assertEquals(86L, file.getEntry(1).getFileSize());
	}

	@Test
	public void storeIndexOffsetAndKeyLookupUseHeaderFields() throws IOException {
		final IndexFile file = new IndexFile(index(header(), entries()));
		assertEquals(1, file.getStoreIndex(0x40000007L));
		assertEquals(7L, file.getStoreOffset(0x40000007L));
		assertEquals(0, file.getStoreIndex(7L));
		assertEquals(7L, file.getStoreOffset(7L));
		assertNotNull(file.getEntry(new Key("01020304")));
		assertEquals("05060708", file.getEntry(new Key("05060708")).getKeyString());
		assertNull(file.getEntry(new Key("FFFFFFFF")));
		assertEquals(0, file.getEntry(0).compareKey(new Key("01020304")));
		assertTrue(file.getEntry(0).toString().contains("01020304"));
	}

	@Test
	public void shortHeaderBlockReportsEnglishReason() {
		final ByteBuffer source = index(new byte[] { 7, 0 }, entries());
		try {
			new IndexFile(source);
			fail("short header must be rejected");
		}
		catch (final IOException e) {
			assertEquals("header block too small", e.getMessage());
		}
	}

	@Test
	public void trailingEntryBytesReportEnglishReason() {
		final byte[] padded = new byte[25];
		System.arraycopy(entries(), 0, padded, 0, 24);
		final ByteBuffer source = index(header(), padded);
		try {
			new IndexFile(source);
			fail("unaligned entry block must be rejected");
		}
		catch (final IOException e) {
			assertEquals("unable to fully process entries block", e.getMessage());
		}
	}

	@Test
	public void truncatedBlockHeaderReportsEnglishReason() {
		final ByteBuffer source = ByteBuffer.allocate(4);
		try {
			new IndexFile(source);
			fail("truncated block header must be rejected");
		}
		catch (final IOException e) {
			assertEquals("little hash block header out of bounds", e.getMessage());
		}
	}
}
