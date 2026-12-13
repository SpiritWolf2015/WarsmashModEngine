package com.etheller.warsmash.datasources;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** 职责：验证复合数据源的后加优先、存在性判定与合并列表文件。 */
public class CompoundDataSourceTest {

	@TempDir
	Path firstDir;

	@TempDir
	Path secondDir;

	@Test
	public void laterSourceWinsForDuplicatePath() throws Exception {
		Files.writeString(this.firstDir.resolve("common.j"), "first");
		Files.writeString(this.secondDir.resolve("common.j"), "second");
		final List<DataSource> sources = new ArrayList<>();
		sources.add(new FolderDataSource(this.firstDir));
		sources.add(new FolderDataSource(this.secondDir));
		final CompoundDataSource compound = new CompoundDataSource(sources);
		assertTrue(compound.has("common.j"));
		try (InputStream stream = compound.getResourceAsStream("common.j")) {
			assertNotNull(stream);
			assertEquals("second", new String(stream.readAllBytes(), StandardCharsets.UTF_8));
		}
	}

	@Test
	public void mergedListfileAndMissingPaths() throws Exception {
		Files.writeString(this.firstDir.resolve("a.txt"), "a");
		Files.writeString(this.secondDir.resolve("b.txt"), "b");
		final List<DataSource> sources = new ArrayList<>();
		sources.add(new FolderDataSource(this.firstDir));
		sources.add(new FolderDataSource(this.secondDir));
		final CompoundDataSource compound = new CompoundDataSource(sources);
		assertTrue(compound.getMergedListfile().contains("a.txt"));
		assertTrue(compound.getMergedListfile().contains("b.txt"));
		assertFalse(compound.has("missing.txt"));
		assertNull(compound.getResourceAsStream("missing.txt"));
	}
}
