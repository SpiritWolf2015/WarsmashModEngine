package mpq;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.nio.charset.StandardCharsets;

import mpq.util.Cryption;

import org.junit.jupiter.api.Test;

/** 职责：验证 MPQ 哈希查找的大小写归一、文件名提取、标志位与哈希桶查找等价类。 */
public class HashLookupTest {

	@Test
	public void hashLookupIsCaseInsensitiveAndExtractsFileName() {
		final HashLookup lower = new HashLookup("dir\\file.txt");
		final HashLookup upper = new HashLookup("DIR\\FILE.TXT");
		assertEquals(lower.hash, upper.hash);
		assertEquals(lower.index, upper.index);
		assertArrayEquals(lower.lookup, upper.lookup);
		assertArrayEquals("FILE.TXT".getBytes(StandardCharsets.UTF_8), lower.lookup);
		assertArrayEquals("FILE.TXT".getBytes(StandardCharsets.UTF_8),
				new HashLookup("dir/file.txt").lookup);
		assertEquals(0, new HashLookup("").lookup.length);
	}

	@Test
	public void cryptionHelpersAreDeterministic() {
		assertArrayEquals("ABC".getBytes(StandardCharsets.UTF_8), Cryption.stringToHashable("aBc"));
		final byte[] raw = Cryption.stringToHashable("unit\\footman.mdx");
		assertEquals(Cryption.HashString(raw, Cryption.MPQ_HASH_NAME_A),
				Cryption.HashString("unit\\footman.mdx", Cryption.MPQ_HASH_NAME_A));
		assertEquals(Cryption.HashString(raw, Cryption.MPQ_HASH_TABLE_OFFSET),
				Cryption.HashString(raw, Cryption.MPQ_HASH_TABLE_OFFSET));
		assertEquals((7 + 100) ^ 200, Cryption.adjustFileDecryptKey(7, 100, 200));
	}

	@Test
	public void blockTableFlagsFollowBitMasks() {
		final int flags = BlockTable.FLAG_COMPRESS | BlockTable.FLAG_EXISTS;
		assertTrue(BlockTable.flagsToString(flags).contains("COMPRESS "));
		assertTrue(BlockTable.flagsToString(flags).contains("EXISTS "));
		assertFalse(BlockTable.flagsToString(flags).contains("ENCRYPTED "));
		assertEquals("", BlockTable.flagsToString(0));
		final BlockTableEntry entry = new BlockTableEntry();
		entry.flags = flags;
		assertTrue(entry.hasFlag(BlockTable.FLAG_COMPRESS));
		assertFalse(entry.hasFlag(BlockTable.FLAG_IMPLODE));
		assertEquals(flags, entry.getFlags());
		entry.filePosition = 12L;
		entry.compressedSize = 100;
		entry.fileSize = 200;
		assertEquals(12, entry.getFilePosition());
		assertEquals(100, entry.getCompressedSize());
		assertEquals(200, entry.getFileSize());
	}

	@Test
	public void hashTableFindsMatchingBucketAndRejectsMissingEntry() throws Exception {
		final HashLookup what = new HashLookup("unit\\footman.mdx");
		final int mask = 3;
		final int position = what.index & mask;
		final HashTableEntry[] entries = new HashTableEntry[4];
		for (int i = 0; i < entries.length; i++) {
			entries[i] = new HashTableEntry();
			entries[i].blockIndex = HashTable.BLOCK_EMPTY_ALWAYS;
		}
		final HashTableEntry matching = new HashTableEntry();
		matching.hash = what.hash;
		matching.blockIndex = 7;
		entries[position] = matching;
		final HashTable table = new HashTable(entries);
		assertEquals(7, table.lookupBlock(what));
		assertEquals(what.hash, matching.getHash());
		assertEquals(7, matching.getBlockIndex());

		entries[position].blockIndex = HashTable.BLOCK_EMPTY_ALWAYS;
		try {
			table.lookupBlock(what);
			fail("Expected MPQException for a missing hash entry");
		}
		catch (final MPQException expected) {
			assertEquals("lookup not found", expected.getMessage());
		}
	}
}
