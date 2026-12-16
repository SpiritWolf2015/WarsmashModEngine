package com.hiveworkshop.blizzard.casc.info;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.fail;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import com.hiveworkshop.blizzard.casc.Key;
import com.hiveworkshop.blizzard.casc.nio.LittleHashBlockProcessor;
import com.hiveworkshop.blizzard.casc.nio.MalformedCASCStructureException;
import com.hiveworkshop.blizzard.casc.storage.IndexEntry;
import com.hiveworkshop.blizzard.casc.storage.IndexFileEntryKeyComparator;

import org.junit.jupiter.api.Test;

/** 职责：用内存缓冲验证 CASC 信息文件、字段描述符、索引比较器与小块哈希处理的字段和失败原因。 */
public class InfoContractTest {

	private ByteBuffer buffer(final String text) {
		return ByteBuffer.wrap(text.getBytes(StandardCharsets.UTF_8));
	}

	@Test
	public void fieldDescriptorParsesTypeAndSize() {
		final FieldDescriptor string = new FieldDescriptor("Branch!STRING:0");
		assertEquals("Branch", string.getName());
		assertEquals(FieldDataType.STRING, string.getDataType());
		assertEquals(0, string.getSize());
		final FieldDescriptor decimal = new FieldDescriptor("Version!DEC:4");
		assertEquals(FieldDataType.DEC, decimal.getDataType());
		assertEquals(4, decimal.getSize());
		final FieldDescriptor hex = new FieldDescriptor("Key!HEX:8");
		assertEquals(FieldDataType.HEX, hex.getDataType());
		assertEquals(8, hex.getSize());
		final FieldDescriptor unknown = new FieldDescriptor("Other!BOGUS:2");
		assertEquals(FieldDataType.UNSUPPORTED, unknown.getDataType());
	}

	@Test
	public void fieldDescriptorRejectsMalformedDeclarations() {
		final String[] malformed = { "Branch", "Branch!STRING" };
		final String[] reasons = { "missing name terminator", "missing data type terminator" };
		for (int i = 0; i < malformed.length; i++) {
			try {
				new FieldDescriptor(malformed[i]);
				fail("IllegalArgumentException expected");
			}
			catch (final IllegalArgumentException error) {
				assertEquals(reasons[i], error.getMessage());
			}
		}
	}

	@Test
	public void infoParsesHeaderAndRecords() throws Exception {
		final String text = "Branch!STRING:0|Version!DEC:4|Key!HEX:8\n"
				+ "wow|1234|0011223344556677\nwow_beta|5678|8899AABBCCDDEEFF\n";
		final Info info = new Info(buffer(text));
		assertEquals(".build.info", Info.BUILD_INFO_FILE_NAME);
		assertEquals(3, info.getFieldCount());
		assertEquals(2, info.getRecordCount());
		assertEquals("Version", info.getFieldDescriptor(1).getName());
		assertEquals(4, info.getFieldDescriptor(1).getSize());
		assertEquals(1, info.getFieldIndex("Version"));
		assertEquals(-1, info.getFieldIndex("Missing"));
		assertEquals("wow_beta", info.getField(1, 0));
		assertEquals("5678", info.getField(1, "Version"));
		assertEquals("0011223344556677", info.getField(0, 2));
		assertNull(info.getField(0, "Missing"));
	}

	@Test
	public void infoWithoutHeadersFailsWithReason() throws Exception {
		try {
			new Info(buffer(""));
			fail("MalformedCASCStructureException expected");
		}
		catch (final MalformedCASCStructureException error) {
			assertEquals("missing headers", error.getMessage());
		}
	}

	@Test
	public void indexFileEntryKeyComparatorDispatchesInOneDirection() {
		final IndexFileEntryKeyComparator comparator = new IndexFileEntryKeyComparator();
		final IndexEntry entry = new IndexEntry(new byte[] { 1, 2 }, 4096L, 2048L);
		assertEquals(0, comparator.compare(entry, new Key(new byte[] { 1, 2 })));
		assertEquals(true, comparator.compare(entry, new Key(new byte[] { 1, 1 })) > 0);
		try {
			comparator.compare(new Key(new byte[] { 1, 2 }), entry);
			fail("IllegalArgumentException expected");
		}
		catch (final IllegalArgumentException error) {
			assertEquals("binary search comparing in inverted order", error.getMessage());
		}
	}

	@Test
	public void littleHashBlockProcessorAssertsBlockSizesAndBounds() throws Exception {
		final LittleHashBlockProcessor processor = new LittleHashBlockProcessor();
		final ByteBuffer header = ByteBuffer.allocate(8);
		header.order(java.nio.ByteOrder.LITTLE_ENDIAN);
		header.putInt(3);
		header.putInt(99);
		header.flip();
		assertEquals(3, processor.processBlock(header));

		final ByteBuffer blockBuffer = ByteBuffer.allocate(13);
		blockBuffer.order(java.nio.ByteOrder.LITTLE_ENDIAN);
		blockBuffer.putInt(5);
		blockBuffer.putInt(77);
		blockBuffer.put(new byte[] { 1, 2, 3, 4, 5 });
		blockBuffer.flip();
		final ByteBuffer block = processor.getBlock(blockBuffer);
		assertEquals(5, block.limit());
		assertEquals(13, blockBuffer.position());
		final byte[] payload = new byte[5];
		block.get(payload);
		assertArrayEquals(new byte[] { 1, 2, 3, 4, 5 }, payload);

		final ByteBuffer shortHeader = ByteBuffer.allocate(4);
		try {
			processor.processBlock(shortHeader);
			fail("MalformedCASCStructureException expected");
		}
		catch (final MalformedCASCStructureException error) {
			assertEquals("little hash block header out of bounds", error.getMessage());
		}

		final ByteBuffer shortBlock = ByteBuffer.allocate(9);
		shortBlock.order(java.nio.ByteOrder.LITTLE_ENDIAN);
		shortBlock.putInt(5);
		shortBlock.putInt(77);
		shortBlock.flip();
		try {
			processor.getBlock(shortBlock);
			fail("MalformedCASCStructureException expected");
		}
		catch (final MalformedCASCStructureException error) {
			assertEquals("little hash block out of bounds", error.getMessage());
		}
		assertSame(FieldDataType.STRING, FieldDataType.valueOf("STRING"));
	}
}
