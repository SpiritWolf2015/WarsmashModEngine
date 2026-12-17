package com.hiveworkshop.blizzard.casc.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.hiveworkshop.blizzard.casc.Key;

import org.junit.jupiter.api.Test;

/** 职责：用内存编码键验证索引表项的比较分派、字段往返与反向比较失败原因。 */
public class IndexFileEntryKeyComparatorContractTest {

	@Test
	public void comparatorComparesEntryKeyAndRejectsInvertedOrder() {
		final IndexEntry entry = new IndexEntry(new byte[] { 1, 2 }, 0, 16);
		final IndexFileEntryKeyComparator comparator = new IndexFileEntryKeyComparator();
		assertEquals(0, comparator.compare(entry, new Key(new byte[] { 1, 2 })));
		assertTrue(comparator.compare(entry, new Key(new byte[] { 1, 3 })) < 0);
		assertTrue(comparator.compare(entry, new Key(new byte[] { 1, 1 })) > 0);
		assertEquals("0102", entry.getKeyString());
		assertEquals(0, entry.getDataOffset());
		assertEquals(16, entry.getFileSize());
		assertEquals(0, entry.compareKey(new Key(new byte[] { 1, 2 })));
		assertTrue(entry.toString().contains("IndexEntry{key=0102"));
		assertTrue(entry.toString().contains("dataOffset=0"));
		assertTrue(entry.toString().contains("fileSize=16"));
	}

	@Test
	public void comparatorRejectsUnsupportedOperandPairs() {
		final IndexFileEntryKeyComparator comparator = new IndexFileEntryKeyComparator();
		final Key key = new Key(new byte[] { 1, 2 });
		final IndexEntry entry = new IndexEntry(new byte[] { 1, 2 }, 8, 32);
		try {
			comparator.compare(key, entry);
			fail("IllegalArgumentException expected");
		}
		catch (final IllegalArgumentException error) {
			assertEquals("binary search comparing in inverted order", error.getMessage());
		}
		try {
			comparator.compare(new Object(), key);
			fail("IllegalArgumentException expected");
		}
		catch (final IllegalArgumentException error) {
			assertEquals("binary search comparing in inverted order", error.getMessage());
		}
	}
}
