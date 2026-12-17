package mpq;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import org.junit.jupiter.api.Test;

/** 职责：用内存字节缓冲与哈希表桶数组验证 MPQ 表项包装、标志位与查找分派。 */
public class MpqTableContractTest {

	private static ByteBuffer littleEndian(final int size) {
		return ByteBuffer.allocate(size).order(ByteOrder.LITTLE_ENDIAN);
	}

	@Test
	public void flagsToStringListsEveryFlagInOrder() {
		final int all = BlockTable.FLAG_IMPLODE | BlockTable.FLAG_COMPRESS | BlockTable.FLAG_ENCRYPTED
				| BlockTable.FLAG_FIX_KEY | BlockTable.FLAG_PATCH_FILE | BlockTable.FLAG_SINGLE_UNIT
				| BlockTable.FLAG_DELETE_MARKER | BlockTable.FLAG_SECTOR_CRC | BlockTable.FLAG_EXISTS;
		assertEquals("IMPLODE COMPRESS ENCRYPTED FIX_KEY PATCH_FILE SINGLE_UNIT DELETE_MARKER "
				+ "SECTOR_CRC EXISTS ", BlockTable.flagsToString(all));
		assertEquals("COMPRESS ", BlockTable.flagsToString(BlockTable.FLAG_COMPRESS));
		assertEquals("", BlockTable.flagsToString(0));
	}

	@Test
	public void blockTableEntryWrapsRawStruct() {
		final ByteBuffer buffer = littleEndian(16);
		buffer.putInt(0, 12);
		buffer.putInt(4, 100);
		buffer.putInt(8, 200);
		buffer.putInt(12, BlockTable.FLAG_COMPRESS | BlockTable.FLAG_EXISTS);
		final BlockTableEntry entry = new BlockTableEntry(new mpq.data.BlockTableEntry(buffer));
		assertEquals(12, entry.getFilePosition());
		assertEquals(100, entry.getCompressedSize());
		assertEquals(200, entry.getFileSize());
		assertEquals(BlockTable.FLAG_COMPRESS | BlockTable.FLAG_EXISTS, entry.getFlags());
		assertTrue(entry.hasFlag(BlockTable.FLAG_COMPRESS));
		assertTrue(entry.hasFlag(BlockTable.FLAG_EXISTS));

		final BlockTableEntry[] entries = { new BlockTableEntry(), entry };
		assertSame(entry, new BlockTable(entries).lookupEntry(1));
		assertEquals(200, new BlockTable(entries).lookupEntry(1).getFileSize());
	}

	@Test
	public void hashTableEntryWrapsRawStruct() {
		final ByteBuffer buffer = littleEndian(16);
		buffer.putLong(0, 0x123456789ABCL);
		buffer.putShort(8, (short) 4);
		buffer.putShort(10, (short) 5);
		buffer.putInt(12, 7);
		final HashTableEntry entry = new HashTableEntry(new mpq.data.HashTableEntry(buffer));
		assertEquals(0x123456789ABCL, entry.getHash());
		assertEquals(4, entry.getLocale());
		assertEquals(5, entry.getPlatform());
		assertEquals(7, entry.getBlockIndex());
	}

	@Test
	public void hashTableLookupWrapsAroundAndRejectsMissing() throws Exception {
		final HashLookup what = new HashLookup("unit\\footman.mdx");
		final int mask = 3;
		final int start = what.index & mask;
		final HashTableEntry[] entries = new HashTableEntry[4];
		for (int index = 0; index < entries.length; index++) {
			entries[index] = new HashTableEntry();
			entries[index].blockIndex = HashTable.BLOCK_EMPTY_NOW;
		}
		final HashTable table = new HashTable(entries);
		try {
			table.lookupBlock(what);
			fail("MPQException expected");
		}
		catch (final MPQException error) {
			assertEquals("lookup not found", error.getMessage());
		}

		final HashTableEntry matching = new HashTableEntry();
		matching.hash = what.hash;
		matching.blockIndex = 9;
		entries[(start + 2) & mask] = matching;
		assertEquals(9, table.lookupBlock(what));

		entries[(start + 1) & mask].blockIndex = HashTable.BLOCK_EMPTY_ALWAYS;
		try {
			table.lookupBlock(what);
			fail("MPQException expected");
		}
		catch (final MPQException error) {
			assertEquals("lookup not found", error.getMessage());
		}
		assertEquals(0, entries[start].getHash());
	}

	@Test
	public void mpqExceptionConstructorsKeepMessageAndCause() {
		final IllegalArgumentException cause = new IllegalArgumentException("cause");
		assertNull(new MPQException().getMessage());
		assertEquals("reason", new MPQException("reason").getMessage());
		assertSame(cause, new MPQException(cause).getCause());
		assertEquals("reason", new MPQException("reason", cause).getMessage());
		assertSame(cause, new MPQException("reason", cause).getCause());
		assertEquals("reason", new MPQException("reason", cause, true, false).getMessage());
	}
}
