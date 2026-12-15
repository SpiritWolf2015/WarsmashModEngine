package com.hiveworkshop.blizzard.casc.vfs;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.hiveworkshop.blizzard.casc.Key;
import com.hiveworkshop.blizzard.casc.storage.IndexEntry;

import org.junit.jupiter.api.Test;

/** 职责：验证 CASC 存储引用、索引条目与编码键的默认值、往返与等价类断言。 */
public class StorageReferenceTest {

	@Test
	public void storageReferenceKeepsConstructorValues() {
		final Key key = new Key(new byte[] { 1, 2, 3, 4 });
		final StorageReference reference = new StorageReference(100L, 200L, key, 150, 250);
		assertEquals(100L, reference.getOffset());
		assertEquals(200L, reference.getSize());
		assertSame(key, reference.getEncodingKey());
		assertEquals(150L, reference.getPhysicalSize());
		assertEquals(250L, reference.getActualSize());
		final String text = reference.toString();
		assertTrue(text.contains("FileReference{"));
		assertTrue(text.contains("offset=100"));
		assertTrue(text.contains("size=200"));
		assertTrue(text.contains("physicalSize=150"));
		assertTrue(text.contains("actualSize=250"));
		final StorageReference zero = new StorageReference(0L, 0L, null, 0, 0);
		assertEquals(0L, zero.getOffset());
		assertEquals(0L, zero.getActualSize());
		assertTrue(zero.toString().contains("encodingKey=null"));
	}

	@Test
	public void keyKeepsBytesAndComparesByCommonLength() {
		final byte[] bytes = new byte[] { 0, 1, (byte) 0xFF, 3 };
		final Key key = new Key(bytes);
		assertArrayEquals(bytes, key.getKey());
		assertEquals("0001FF03", key.toString());
		assertEquals(key, new Key(new byte[] { 0, 1, (byte) 0xFF, 3 }));
		assertEquals(key, new Key(new byte[] { 0, 1, (byte) 0xFF }));
		assertEquals(0, key.compareTo(new Key(new byte[] { 0, 1, (byte) 0xFF })));
		assertTrue(key.compareTo(new Key(new byte[] { 0, 1, 0 })) > 0);
		assertTrue(new Key(new byte[] { 0, 1, 0 }).compareTo(key) < 0);
		assertEquals("0A0B", new Key("0a0b").toString());
		try {
			key.hashCode();
			fail("Expected UnsupportedOperationException for key hash code");
		}
		catch (final UnsupportedOperationException expected) {
			assertTrue(expected.getMessage().contains("hash code"));
		}
	}

	@Test
	public void indexEntryRoundTripsKeyAndSizes() {
		final IndexEntry entry = new IndexEntry(new byte[] { 1, 2 }, 4096L, 2048L);
		assertEquals(4096L, entry.getDataOffset());
		assertEquals(2048L, entry.getFileSize());
		assertEquals("0102", entry.getKeyString());
		assertEquals(0, entry.compareKey(new Key(new byte[] { 1, 2 })));
		final String text = entry.toString();
		assertTrue(text.contains("IndexEntry{"));
		assertTrue(text.contains("dataOffset=4096"));
		assertTrue(text.contains("fileSize=2048"));
	}
}
