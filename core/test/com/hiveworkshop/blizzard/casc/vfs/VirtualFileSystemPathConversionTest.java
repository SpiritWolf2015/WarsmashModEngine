package com.hiveworkshop.blizzard.casc.vfs;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.fail;

import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

/** 职责：验证虚拟文件系统路径编码常量与片段转换、往返及非法编码失败原因。 */
public class VirtualFileSystemPathConversionTest {

	@Test
	public void constantsKeepDocumentedValues() {
		assertEquals("vfs-", VirtualFileSystem.CONFIGURATION_KEY_PREFIX);
		assertEquals("root", VirtualFileSystem.ROOT_KEY);
		assertEquals("\\", VirtualFileSystem.PATH_SEPERATOR);
		assertEquals(StandardCharsets.UTF_8, VirtualFileSystem.PATH_ENCODING);
	}

	@Test
	public void filePathIsLowercasedAndSplitIntoFragments() throws Exception {
		final byte[][] fragments = VirtualFileSystem.convertFilePath("Dir\\Sub\\File.TXT");
		assertEquals(3, fragments.length);
		assertArrayEquals("dir".getBytes(StandardCharsets.UTF_8), fragments[0]);
		assertArrayEquals("sub".getBytes(StandardCharsets.UTF_8), fragments[1]);
		assertArrayEquals("file.txt".getBytes(StandardCharsets.UTF_8), fragments[2]);
		assertEquals("dir\\sub\\file.txt", VirtualFileSystem.convertPathFragments(fragments));
	}

	@Test
	public void emptyAndSingleFragmentsRoundTrip() throws Exception {
		final byte[][] single = VirtualFileSystem.convertFilePath("ROOT");
		assertEquals(1, single.length);
		assertArrayEquals("root".getBytes(StandardCharsets.UTF_8), single[0]);
		assertEquals("root", VirtualFileSystem.convertPathFragments(single));
		final byte[][] empty = VirtualFileSystem.convertFilePath("");
		assertEquals(1, empty.length);
		assertEquals(0, empty[0].length);
		assertEquals("", VirtualFileSystem.convertPathFragments(empty));
		final byte[][] pair = new byte[2][];
		pair[0] = "a".getBytes(StandardCharsets.UTF_8);
		pair[1] = "b".getBytes(StandardCharsets.UTF_8);
		assertEquals("a\\b", VirtualFileSystem.convertPathFragments(pair));
	}

	@Test
	public void malformedUtf8FragmentsAreReported() {
		try {
			VirtualFileSystem.convertPathFragments(new byte[][] { { (byte) 0xC3, (byte) 0x28 } });
			fail("CharacterCodingException expected");
		}
		catch (final CharacterCodingException error) {
			assertNotNull(error);
		}
	}
}
