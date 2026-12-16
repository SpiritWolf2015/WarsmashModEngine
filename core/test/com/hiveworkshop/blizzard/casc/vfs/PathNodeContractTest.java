package com.hiveworkshop.blizzard.casc.vfs;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.FileNotFoundException;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import com.hiveworkshop.blizzard.casc.Key;

import org.junit.jupiter.api.Test;

/** 职责：验证路径节点、TVFS 文件与路径结果在内存装配下的片段、引用与失败原因。 */
public class PathNodeContractTest {

	private static List<byte[]> fragments(final String... values) {
		final List<byte[]> result = new ArrayList<>();
		for (final String value : values) {
			result.add(value.getBytes(StandardCharsets.US_ASCII));
		}
		return result;
	}

	private static StorageReference reference(final long offset, final long size) {
		return new StorageReference(offset, size, new Key(new byte[] { 1, 2, 3, 4 }), 8, 8);
	}

	@Test
	public void prefixAndFileNodesKeepFragmentsAndChildren() {
		final List<StorageReference> references = new ArrayList<>();
		references.add(reference(0, 4));
		references.add(reference(4, 8));
		final FileNode file = new FileNode(fragments("a.txt", "extra"), references);
		assertEquals(2, file.getPathFragmentCount());
		assertArrayEquals("extra".getBytes(StandardCharsets.US_ASCII), file.getFragment(1));
		assertEquals(2, file.getFileReferenceCount());
		assertSame(references.get(1), file.getFileReference(1));
		final List<PathNode> children = new ArrayList<>();
		children.add(file);
		final PrefixNode prefix = new PrefixNode(fragments("dir"), children);
		assertEquals(1, prefix.getNodeCount());
		assertSame(file, prefix.getNode(0));
		assertArrayEquals("dir".getBytes(StandardCharsets.US_ASCII), prefix.getFragment(0));
	}

	@Test
	public void tvfsFileKeepsHeaderFieldsAndRoots() {
		final List<PathNode> roots = new ArrayList<>();
		roots.add(new FileNode(fragments("a.txt"), new ArrayList<>()));
		final TVFSFile file = new TVFSFile((byte) 1, 7, 9, 4, 5, roots);
		assertEquals(1, file.getVersion());
		assertEquals(7, file.getFlags());
		assertEquals(9, file.getEncodingKeySize());
		assertEquals(4, file.getPatchKeySize());
		assertEquals(5, file.getMaximumPathDepth());
		assertEquals(1, file.getRootNodeCount());
		assertSame(roots.get(0), file.getRootNode(0));
	}

	@Test
	public void nonFilePathResultReportsDefaultsAndRejectsRead() throws Exception {
		final List<PathNode> children = new ArrayList<>();
		children.add(new FileNode(fragments("a.txt"), new ArrayList<>()));
		final PrefixNode prefix = new PrefixNode(fragments("dir"), children);
		final byte[][] path = new byte[2][];
		path[0] = "dir".getBytes(StandardCharsets.US_ASCII);
		path[1] = "a.txt".getBytes(StandardCharsets.US_ASCII);
		final VirtualFileSystemPathResult result = new VirtualFileSystemPathResult(null, prefix, path);
		assertFalse(result.isFile());
		assertEquals(0L, result.getFileSize());
		assertTrue(result.existsInStorage());
		assertFalse(result.isTVFS());
		assertEquals("dir\\a.txt", result.getPath());
		assertEquals(2, result.getPathFragments().length);
		try {
			result.readFile(ByteBuffer.allocate(4));
			fail("FileNotFoundException expected");
		}
		catch (final FileNotFoundException error) {
			assertEquals("result is not a file", error.getMessage());
		}
	}

	@Test
	public void filePathResultComputesMaxSizeAndChecksBufferCapacity() throws Exception {
		final List<StorageReference> references = new ArrayList<>();
		references.add(reference(0, 4));
		references.add(reference(8, 9));
		final FileNode file = new FileNode(fragments("a.txt"), references);
		final byte[][] path = { "a.txt".getBytes(StandardCharsets.US_ASCII) };
		final VirtualFileSystemPathResult result = new VirtualFileSystemPathResult(null, file, path);
		assertTrue(result.isFile());
		assertEquals(17L, result.getFileSize());
		assertEquals("a.txt", result.getPath());
		try {
			result.readFile(ByteBuffer.allocate(1));
			fail("BufferOverflowException expected");
		}
		catch (final BufferOverflowException expected) {
			assertEquals(17L, result.getFileSize());
		}
	}
}
