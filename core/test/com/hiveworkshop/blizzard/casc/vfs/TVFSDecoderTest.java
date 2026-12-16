package com.hiveworkshop.blizzard.casc.vfs;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.hiveworkshop.blizzard.casc.nio.MalformedCASCStructureException;

import org.junit.jupiter.api.Test;

/** 职责：用内存 TVFS 字节布局断言路径节点解码、文件引用字段与各类失败原因。 */
public class TVFSDecoderTest {

	private static final int HEADER_SIZE = 38;
	private static final int PATH_OFFSET = 38;
	private static final int PATH_SIZE = 20;
	private static final int LOGICAL_OFFSET = 58;
	private static final int LOGICAL_SIZE = 10;
	private static final int STORAGE_OFFSET = 68;
	private static final int STORAGE_SIZE = 13;
	private static final int CAPACITY = 81;

	private static byte[] validBuffer() {
		final ByteBuffer buffer = ByteBuffer.allocate(CAPACITY);
		buffer.put("TVFS".getBytes(StandardCharsets.US_ASCII));
		buffer.put((byte) 1);
		buffer.put((byte) HEADER_SIZE);
		buffer.put((byte) 4);
		buffer.put((byte) 0);
		buffer.putInt(0);
		buffer.putInt(PATH_OFFSET);
		buffer.putInt(PATH_SIZE);
		buffer.putInt(LOGICAL_OFFSET);
		buffer.putInt(LOGICAL_SIZE);
		buffer.putInt(STORAGE_OFFSET);
		buffer.putInt(STORAGE_SIZE);
		buffer.putShort((short) 3);

		buffer.put((byte) 3);
		buffer.put("dir".getBytes(StandardCharsets.US_ASCII));
		buffer.put((byte) 0xFF);
		buffer.putInt(0x80000000 | 15);
		buffer.put((byte) 5);
		buffer.put("a.txt".getBytes(StandardCharsets.US_ASCII));
		buffer.put((byte) 0xFF);
		buffer.putInt(0);

		buffer.put((byte) 1);
		buffer.putInt(0);
		buffer.putInt(4);
		buffer.put((byte) 0);

		buffer.put(new byte[] { 1, 2, 3, 4 });
		buffer.putInt(4);
		buffer.put((byte) 0);
		buffer.putInt(4);
		return buffer.array();
	}

	private static void intAt(final byte[] data, final int offset, final int value) {
		ByteBuffer.wrap(data).putInt(offset, value);
	}

	private static void byteAt(final byte[] data, final int offset, final int value) {
		data[offset] = (byte) value;
	}

	private static void assertFailure(final byte[] data, final String reason) {
		try {
			new TVFSDecoder().loadFile(ByteBuffer.wrap(data));
			fail("MalformedCASCStructureException expected");
		}
		catch (final MalformedCASCStructureException error) {
			assertEquals(reason, error.getMessage());
		}
		catch (final Exception error) {
			fail("Unexpected exception type: " + error.getClass().getName());
		}
	}

	@Test
	public void decodesPrefixNodeFileNodeAndStorageReferences() throws Exception {
		final TVFSDecoder decoder = new TVFSDecoder();
		final TVFSFile file = decoder.loadFile(ByteBuffer.wrap(validBuffer()));
		assertEquals(1, file.getVersion());
		assertEquals(0, file.getFlags());
		assertEquals(4, file.getEncodingKeySize());
		assertEquals(0, file.getPatchKeySize());
		assertEquals(3, file.getMaximumPathDepth());
		assertEquals(1, file.getRootNodeCount());
		final PrefixNode root = (PrefixNode) file.getRootNode(0);
		assertEquals(1, root.getPathFragmentCount());
		assertArrayEquals("dir".getBytes(StandardCharsets.US_ASCII), root.getFragment(0));
		assertEquals(1, root.getNodeCount());
		final FileNode child = (FileNode) root.getNode(0);
		assertEquals(1, child.getPathFragmentCount());
		assertArrayEquals("a.txt".getBytes(StandardCharsets.US_ASCII), child.getFragment(0));
		assertEquals(1, child.getFileReferenceCount());
		final StorageReference reference = child.getFileReference(0);
		assertEquals(0L, reference.getOffset());
		assertEquals(4L, reference.getSize());
		assertEquals(4L, reference.getPhysicalSize());
		assertEquals(4L, reference.getActualSize());
		assertEquals("01020304", reference.getEncodingKey().toString());
		assertEquals(0, decoder.decodeContainer().size());
		assertNotNull(file.getRootNode(0));
		assertTrue(child instanceof PathNode);
	}

	@Test
	public void decodesSingleFileNodeAtRoot() throws Exception {
		final byte[] data = validBuffer();
		intAt(data, 12, 47);
		intAt(data, 16, 11);
		final TVFSFile file = new TVFSDecoder().loadFile(ByteBuffer.wrap(data));
		assertEquals(1, file.getRootNodeCount());
		final FileNode root = (FileNode) file.getRootNode(0);
		assertArrayEquals("a.txt".getBytes(StandardCharsets.US_ASCII), root.getFragment(0));
		assertEquals(1, root.getFileReferenceCount());
		assertEquals("01020304", root.getFileReference(0).getEncodingKey().toString());
	}

	@Test
	public void malformedHeaderVariantsReportSpecificReasons() {
		final byte[] wrongIdentifier = validBuffer();
		wrongIdentifier[0] = 'X';
		assertFailure(wrongIdentifier, "missing TVFS identifier");
		final byte[] shortBuffer = validBuffer();
		byteAt(shortBuffer, 5, 30);
		assertFailure(shortBuffer, "header goes out of bounds");
		final byte[] badVersion = validBuffer();
		byteAt(badVersion, 4, 2);
		try {
			new TVFSDecoder().loadFile(ByteBuffer.wrap(badVersion));
			fail("UnsupportedOperationException expected");
		}
		catch (final UnsupportedOperationException error) {
			assertEquals("unsupported TVFS version: 2", error.getMessage());
		}
		catch (final Exception error) {
			fail("Unexpected exception type");
		}
		final byte[] hugeHeader = validBuffer();
		byteAt(hugeHeader, 5, 100);
		assertFailure(hugeHeader, "TVFS header extends past end of file");
		final byte[] longPath = validBuffer();
		intAt(longPath, 16, 1000);
		assertFailure(longPath, "path stream extends past end of file");
		final byte[] longLogical = validBuffer();
		intAt(longLogical, 24, 1000);
		assertFailure(longLogical, "logical data extends past end of file");
		final byte[] longStorage = validBuffer();
		intAt(longStorage, 32, 1000);
		assertFailure(longStorage, "storage data extends past end of file");
	}

	@Test
	public void malformedNodeVariantsReportSpecificReasons() {
		final byte[] badContainer = validBuffer();
		intAt(badContainer, PATH_OFFSET + 5, 0x80000000 | 200);
		assertFailure(badContainer, "prefix node container extends beyond path container");
		final byte[] shortPath = validBuffer();
		intAt(shortPath, 16, 5);
		assertFailure(shortPath, "path stream goes beyond path container");
		final byte[] badLogicalOffset = validBuffer();
		intAt(badLogicalOffset, PATH_OFFSET + 16, 100);
		assertFailure(badLogicalOffset, "logical offset beyond file reference chunk");
		final byte[] shortLogical = validBuffer();
		intAt(shortLogical, 24, 5);
		assertFailure(shortLogical, "logical reference goes out of bounds");
		final byte[] badStorageOffset = validBuffer();
		byteAt(badStorageOffset, LOGICAL_OFFSET + 9, 100);
		assertFailure(badStorageOffset, "storage offset beyond casc reference chunk");
		final byte[] shortStorage = validBuffer();
		intAt(shortStorage, 32, 5);
		assertFailure(shortStorage, "storage goes out of bounds");
	}

	@Test
	public void decoderIsReusableAcrossFiles() throws Exception {
		final TVFSDecoder decoder = new TVFSDecoder();
		final TVFSFile first = decoder.loadFile(ByteBuffer.wrap(validBuffer()));
		final TVFSFile second = decoder.loadFile(ByteBuffer.wrap(validBuffer()));
		assertEquals(first.getRootNodeCount(), second.getRootNodeCount());
		final List<PathNode> nodes = decoder.decodeContainer();
		assertEquals(0, nodes.size());
	}
}
