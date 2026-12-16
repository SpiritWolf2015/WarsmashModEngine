package com.etheller.warsmash.datasources;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

/** 职责：验证子目录数据源的前缀拼接、列表裁剪、存在性判定与关闭转发。 */
public class SubdirDataSourceTest {

	private static MemoryDataSource populated() {
		final MemoryDataSource source = new MemoryDataSource();
		source.put("war3mod\\units\\footman.mdx", "model".getBytes(StandardCharsets.UTF_8));
		source.put("war3mod\\units\\knight.mdx", "knight".getBytes(StandardCharsets.UTF_8));
		source.put("other\\readme.txt", "other".getBytes(StandardCharsets.UTF_8));
		return source;
	}

	@Test
	public void everyOperationPrependsSubdir() throws Exception {
		final MemoryDataSource backing = populated();
		final SubdirDataSource source = new SubdirDataSource(backing, "war3mod\\units\\");
		assertTrue(source.has("footman.mdx"));
		assertFalse(source.has("readme.txt"));
		assertEquals("war3mod\\units\\footman.mdx", backing.getRequests().get(0));
		assertEquals("knight", new String(source.read("knight.mdx").array(), StandardCharsets.UTF_8));
		assertEquals("war3mod\\units\\knight.mdx", backing.getRequests().get(2));
		assertNotNull(source.getResourceAsStream("footman.mdx"));
		assertNull(source.getResourceAsStream("missing.mdx"));
		assertNotNull(source.getFile("footman.mdx"));
		assertNull(source.getDirectory("footman.mdx"));
		assertEquals("war3mod\\units\\missing.mdx", backing.getRequests().get(4));
	}

	@Test
	public void listfileIsTrimmedToSubdirAndCloseIsForwarded() throws Exception {
		final MemoryDataSource backing = populated();
		final SubdirDataSource source = new SubdirDataSource(backing, "war3mod\\units\\");
		assertEquals(2, source.getListfile().size());
		assertTrue(source.getListfile().contains("footman.mdx"));
		assertTrue(source.getListfile().contains("knight.mdx"));
		assertFalse(source.getListfile().contains("other\\readme.txt"));
		assertEquals(0, backing.getCloseCount());
		source.close();
		assertEquals(1, backing.getCloseCount());
	}
}
