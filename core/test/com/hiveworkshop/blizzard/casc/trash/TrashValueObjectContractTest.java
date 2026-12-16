package com.hiveworkshop.blizzard.casc.trash;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import com.hiveworkshop.blizzard.casc.nio.MalformedCASCStructureException;

import org.junit.jupiter.api.Test;

/** 职责：用内存缓冲验证 trash 值对象的字段、十六进制展示、BLTE 判定与 TVFS 头部失败原因。 */
public class TrashValueObjectContractTest {

	private static byte[] tvfsHeader() {
		final ByteBuffer buffer = ByteBuffer.allocate(64);
		buffer.put("TVFS".getBytes(StandardCharsets.US_ASCII));
		buffer.put((byte) 1);
		buffer.put((byte) 38);
		buffer.put((byte) 4);
		buffer.put((byte) 4);
		buffer.putInt(0);
		buffer.putInt(38);
		buffer.putInt(8);
		buffer.putInt(46);
		buffer.putInt(4);
		buffer.putInt(50);
		buffer.putInt(4);
		buffer.putShort((short) 1);
		return buffer.array();
	}

	@Test
	public void blteChunkReportsSizesAndHexChecksum() {
		final BLTEChunk chunk = new BLTEChunk();
		chunk.compressedOffset = 10;
		chunk.compressedSize = 20;
		chunk.decompressedOffset = 30;
		chunk.decompressedSize = 40;
		chunk.checksumHash = new byte[] { 0x0A, (byte) 0xFF };
		assertEquals(40L, chunk.getSize());
		assertEquals(30L, chunk.getOffset());
		final String text = chunk.toString();
		assertTrue(text.contains("BLTEChunk{"));
		assertTrue(text.contains("compressedSize=20"));
		assertTrue(text.contains("compressedOffset=10"));
		assertTrue(text.contains("decompressedOffset=30"));
		assertTrue(text.contains("checksumHash=0x0AFF"));
	}

	@Test
	public void fileEntryReportsKeyAndBlteBoundary() {
		final FileEntry entry = new FileEntry();
		entry.key = new byte[] { 1, (byte) 0xAB };
		entry.dataFile = 3;
		entry.fileOffset = 4096;
		entry.size = 30;
		entry.flags = 5;
		final String text = entry.toString();
		assertTrue(text.contains("FileEntry{key=0x01AB"));
		assertTrue(text.contains("dataFile=3"));
		assertTrue(text.contains("fileOffset=4096"));
		assertTrue(text.contains("size=30"));
		assertTrue(text.contains("flags=101"));
		assertFalse(entry.hasBLTE());
		entry.size = 31;
		assertTrue(entry.hasBLTE());
	}

	@Test
	public void indexEntryReportsOffsetsKeyAndComparison() {
		final IndexEntry entry = new IndexEntry();
		entry.key = new byte[] { 1, 2, 3 };
		entry.dataOffset = 8192;
		entry.fileSize = 2048;
		assertEquals(8192L, entry.getDataOffset());
		assertEquals(2048L, entry.getFileSize());
		assertEquals("010203", entry.getKeyString());
		assertTrue(entry.toString().contains("IndexEntry{key=0x010203"));
		assertTrue(entry.toString().contains("dataOffset=8192"));
		assertTrue(entry.compareKey(new byte[] { 1, 2, 3, 9 }));
		assertFalse(entry.compareKey(new byte[] { 1, 2, 4 }));
	}

	@Test
	public void virtualFileSystemChecksIdentifierVersionAndHeaderSize() {
		final byte[] valid = tvfsHeader();
		try {
			final VirtualFileSystem vfs = new VirtualFileSystem(ByteBuffer.wrap(valid));
			final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
			vfs.printPaths(new PrintStream(bytes));
			assertEquals(0, bytes.size());
		}
		catch (final Exception error) {
			fail("Unexpected exception: " + error.getMessage());
		}
		final byte[] badIdentifier = tvfsHeader();
		badIdentifier[0] = 'X';
		assertFailure(badIdentifier, "missing TVFS identifier");
		final byte[] smallHeader = tvfsHeader();
		smallHeader[5] = 37;
		assertFailure(smallHeader, "vfs header too small");
		final byte[] badVersion = tvfsHeader();
		badVersion[4] = 2;
		try {
			new VirtualFileSystem(ByteBuffer.wrap(badVersion));
			fail("UnsupportedOperationException expected");
		}
		catch (final UnsupportedOperationException error) {
			assertEquals("unsupported vfs version: 2", error.getMessage());
		}
		catch (final Exception error) {
			fail("Unexpected exception type");
		}
	}

	private static void assertFailure(final byte[] data, final String reason) {
		try {
			new VirtualFileSystem(ByteBuffer.wrap(data));
			fail("MalformedCASCStructureException expected");
		}
		catch (final MalformedCASCStructureException error) {
			assertEquals(reason, error.getMessage());
		}
		catch (final Exception error) {
			fail("Unexpected exception type: " + error.getClass().getName());
		}
	}
}
