package mpq.data;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import org.junit.jupiter.api.Test;

/** 职责：用内存小端缓冲验证 MPQ 头部与各表项的字段解码、字节数与数组转换。 */
public class MpqDataStructuresContractTest {

	private static ByteBuffer littleEndian(final int size) {
		return ByteBuffer.allocate(size).order(ByteOrder.LITTLE_ENDIAN);
	}

	@Test
	public void archiveHeaderReadsVersionedFields() {
		final ByteBuffer source = littleEndian(104);
		source.putInt(0, 512);
		source.putShort(4, (short) 1);
		source.putShort(6, (short) 3);
		source.putInt(8, 64);
		source.putInt(12, 128);
		source.putInt(16, 4);
		source.putInt(20, 8);
		source.putLong(24, 0x1000L);
		source.putShort(32, (short) 2);
		source.putShort(34, (short) 5);
		source.putLong(36, 4096L);
		source.putLong(44, 128L);
		source.putLong(52, 256L);
		source.putLong(60, 16L);
		source.putLong(68, 32L);
		source.putLong(76, 48L);
		source.putLong(84, 64L);
		source.putLong(92, 80L);
		source.putInt(100, 96);
		final ArchiveHeader header = new ArchiveHeader(source);
		assertEquals(512, header.getArchiveSize());
		assertEquals(1, header.getFormatVersion());
		assertEquals(3, header.getBlockSize());
		assertEquals(64, header.getHashTablePosition());
		assertEquals(128, header.getBlockTablePosition());
		assertEquals(4, header.getHashTableSize());
		assertEquals(8, header.getBlockTableSize());
		assertEquals(0x1000L, header.getHighBlockTablePosition());
		assertEquals(2, header.getHashTablePositionHigh());
		assertEquals(5, header.getBlockTablePositionHigh());
		assertEquals(4096L, header.getArchiveSizeLong());
		assertEquals(128L, header.getBetTablePosition());
		assertEquals(256L, header.getHetTablePosition());
		assertEquals(16L, header.getHashTableSizeCompressed());
		assertEquals(32L, header.getBlockTableSizeCompressed());
		assertEquals(48L, header.getHighBlockTableSizeCompressed());
		assertEquals(64L, header.getHetTableSizeCompressed());
		assertEquals(80L, header.getBetTableSizeCompressed());
		assertEquals(96, header.getRawChunkSize());
		assertEquals(24, ArchiveHeader.STRUCT_SIZE_V1);
		assertEquals(36, ArchiveHeader.STRUCT_SIZE_V2);
		assertEquals(60, ArchiveHeader.STRUCT_SIZE_V3);
		assertEquals(104, ArchiveHeader.STRUCT_SIZE_V4);
	}

	@Test
	public void tableEntriesReadFieldsAndMoveToNewBuffers() {
		final ByteBuffer block = littleEndian(16);
		block.putInt(0, 12);
		block.putInt(4, 100);
		block.putInt(8, 200);
		block.putInt(12, 0x80000200);
		final BlockTableEntry entry = new BlockTableEntry();
		assertEquals(16, BlockTableEntry.STRUCT_SIZE);
		entry.move(block);
		assertEquals(12, entry.getFilePosition());
		assertEquals(100, entry.getCompressedSize());
		assertEquals(200, entry.getFileSize());
		assertEquals(0x80000200, entry.getFlags());

		final ByteBuffer hash = littleEndian(16);
		hash.putLong(0, 0x123456789ABCL);
		hash.putShort(8, (short) 4);
		hash.putShort(10, (short) 5);
		hash.putInt(12, 7);
		assertEquals(16, HashTableEntry.STRUCT_SIZE);
		final HashTableEntry hashEntry = new HashTableEntry(hash);
		assertEquals(0x123456789ABCL, hashEntry.getHash());
		assertEquals(4, hashEntry.getLocale());
		assertEquals(5, hashEntry.getPlatform());
		assertEquals(7, hashEntry.getBlockIndex());
	}

	@Test
	public void fileAndUserDataHeadersReadIdentifiersAndSizes() {
		assertEquals(8, FileHeader.STRUCT_SIZE);
		assertEquals(8, UserDataHeader.STRUCT_SIZE);
		assertArrayEquals(new byte[] { 'M', 'P', 'Q', 0x1a }, FileHeader.ARCHIVE_IDENTIFIER_BYTES);
		assertArrayEquals(new byte[] { 'M', 'P', 'Q', 0x1b }, FileHeader.USERDATA_IDENTIFIER_BYTES);

		final ByteBuffer archive = littleEndian(8);
		archive.put(FileHeader.ARCHIVE_IDENTIFIER_BYTES);
		archive.putInt(4, 32);
		archive.position(0);
		final FileHeader header = new FileHeader(archive);
		assertArrayEquals(FileHeader.ARCHIVE_IDENTIFIER_BYTES, header.getIdentifierBytes());
		assertEquals(FileHeader.ARCHIVE_IDENTIFIER_INT, header.getIdentifierInt());
		assertEquals(32, header.getHeaderSize());

		final ByteBuffer userData = littleEndian(8);
		userData.put(FileHeader.USERDATA_IDENTIFIER_BYTES);
		userData.putInt(4, 16);
		userData.position(0);
		assertEquals(FileHeader.USERDATA_IDENTIFIER_INT, new FileHeader(userData).getIdentifierInt());
		final ByteBuffer fields = littleEndian(8);
		fields.putInt(0, 512);
		fields.putInt(4, 96);
		final UserDataHeader userDataHeader = new UserDataHeader(fields);
		assertEquals(512, userDataHeader.getArchiveOffset());
		assertEquals(96, userDataHeader.getUserDataSize());
	}

	@Test
	public void rawArraysReadLittleEndianArrays() {
		final ByteBuffer ints = littleEndian(12);
		ints.putInt(0, 1);
		ints.putInt(4, 2);
		ints.putInt(8, 3);
		assertArrayEquals(new int[] { 1, 2, 3 }, RawArrays.getArray(ints));

		final ByteBuffer source = littleEndian(12);
		source.putInt(0, 4);
		source.putInt(4, 5);
		source.putInt(8, 6);
		final int[] destination = new int[3];
		RawArrays.getArray(source, destination);
		assertArrayEquals(new int[] { 4, 5, 6 }, destination);

		final ByteBuffer shorts = littleEndian(4);
		shorts.putShort(0, (short) 7);
		shorts.putShort(2, (short) 8);
		assertArrayEquals(new short[] { 7, 8 }, RawArrays.getShortArray(shorts));
	}
}
