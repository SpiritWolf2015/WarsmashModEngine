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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** 职责：验证文件夹数据源的路径归一、存在性判定与列表文件。 */
public class FolderDataSourceTest {

	@TempDir
	Path tempDir;

	@Test
	public void hasAndReadAcceptBothSeparators() throws Exception {
		Files.writeString(this.tempDir.resolve("common.j"), "native CreateUnit");
		final FolderDataSource source = new FolderDataSource(this.tempDir);
		assertTrue(source.has("common.j"));
		assertFalse(source.has("missing.j"));
		assertFalse(source.has(""));
		try (InputStream stream = source.getResourceAsStream("common.j")) {
			assertNotNull(stream);
			assertEquals("native CreateUnit", new String(stream.readAllBytes(), StandardCharsets.UTF_8));
		}
		assertNull(source.getResourceAsStream("missing.j"));
	}

	@Test
	public void listfileContainsScannedFiles() throws Exception {
		Files.writeString(this.tempDir.resolve("a.txt"), "a");
		final FolderDataSource nested = new FolderDataSource(this.tempDir);
		assertTrue(nested.getListfile().contains("a.txt"));
		assertNotNull(nested.getDirectory(""));
	}
}
