package com.etheller.warsmash.datasources;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** 职责：用内存数据源验证复合数据源的后加优先、缓存、列表合并、刷新与关闭分派。 */
public class CompoundDataSourceContractTest {

	@TempDir
	Path tempDir;

	private static MemoryDataSource source(final String name, final String value) {
		final MemoryDataSource result = new MemoryDataSource();
		result.put(name, value.getBytes(StandardCharsets.UTF_8));
		return result;
	}

	private static List<DataSource> twoSources(final MemoryDataSource first, final MemoryDataSource second) {
		final List<DataSource> sources = new ArrayList<>();
		sources.add(first);
		sources.add(second);
		return sources;
	}

	@Test
	public void laterSourceWinsAndFileCacheShortCircuits() throws Exception {
		final MemoryDataSource first = source("common.j", "first");
		final MemoryDataSource second = source("common.j", "second");
		final CompoundDataSource compound = new CompoundDataSource(twoSources(first, second));
		assertTrue(compound.has("common.j"));
		try (InputStream stream = compound.getResourceAsStream("common.j")) {
			assertNotNull(stream);
			assertEquals("second", new String(stream.readAllBytes(), StandardCharsets.UTF_8));
		}
		assertEquals("second", new String(compound.read("common.j").array(), StandardCharsets.UTF_8));
		assertNotNull(compound.getFile("common.j"));
		assertSame(compound.getFile("common.j"), compound.getFile("common.j"));
		assertTrue(compound.has("common.j"));
		assertNull(compound.getResourceAsStream("missing.j"));
		assertNull(compound.read("missing.j"));
		assertNull(compound.getFile("missing.j"));
		assertNull(compound.getDirectory("common.j"));
		assertEquals("common.j", second.getRequests().get(0));
	}

	@Test
	public void mergedListfileDeduplicatesAndSkipsMissingLists() throws Exception {
		final MemoryDataSource first = source("a.txt", "a");
		final MemoryDataSource second = source("a.txt", "b");
		second.put("b.txt", "b".getBytes(StandardCharsets.UTF_8));
		second.setListfileMissing(true);
		final CompoundDataSource compound = new CompoundDataSource(twoSources(first, second));
		assertEquals(1, compound.getMergedListfile().size());
		assertTrue(compound.getMergedListfile().contains("a.txt"));
		assertEquals(compound.getMergedListfile(), compound.getListfile());
	}

	@Test
	public void refreshClosesOldSourcesAndRebuildsFromDescriptors() throws Exception {
		final MemoryDataSource first = source("first.txt", "first");
		final CompoundDataSource compound = new CompoundDataSource(twoSources(first, source("x.txt", "x")));
		assertTrue(compound.has("first.txt"));
		compound.refresh(null);
		assertEquals(1, first.getCloseCount());
		assertFalse(compound.has("first.txt"));
		assertTrue(compound.getMergedListfile().isEmpty());

		Files.writeString(this.tempDir.resolve("refreshed.txt"), "new");
		final List<DataSourceDescriptor> descriptors = new ArrayList<>();
		descriptors.add(new FolderDataSourceDescriptor(this.tempDir.toString()));
		final CompoundDataSource refreshed = new CompoundDataSource(new ArrayList<>());
		refreshed.refresh(descriptors);
		assertTrue(refreshed.has("refreshed.txt"));
		refreshed.close();
	}

	@Test
	public void closeForwardsToEveryChild() throws Exception {
		final MemoryDataSource first = source("a.txt", "a");
		final MemoryDataSource second = source("b.txt", "b");
		final CompoundDataSource compound = new CompoundDataSource(twoSources(first, second));
		compound.close();
		assertEquals(1, first.getCloseCount());
		assertEquals(1, second.getCloseCount());
	}

	@Test
	public void nullSourceListKeepsEmptyDataSource() throws Exception {
		final CompoundDataSource compound = new CompoundDataSource(null);
		assertFalse(compound.has("anything"));
		assertNull(compound.getResourceAsStream("anything"));
		assertTrue(compound.getMergedListfile().isEmpty());
		assertNull(compound.read("anything"));
		compound.close();
	}
}
