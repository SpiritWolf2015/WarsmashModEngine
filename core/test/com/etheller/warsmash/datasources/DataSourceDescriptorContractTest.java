package com.etheller.warsmash.datasources;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** 职责：验证数据源描述符的展示名、前缀编辑、等值判定、创建分派与失败原因。 */
public class DataSourceDescriptorContractTest {

	@TempDir
	Path firstDir;

	@TempDir
	Path secondDir;

	@Test
	public void cascDescriptorEditsPrefixesAndComparesByValue() {
		final List<String> prefixes = new ArrayList<>(Arrays.asList("w3mod", "enus", "custom"));
		final CascDataSourceDescriptor descriptor = new CascDataSourceDescriptor("install", prefixes);
		assertEquals("CASC: install", descriptor.getDisplayName());
		assertEquals("install", descriptor.getGameInstallPath());
		assertEquals(3, descriptor.getPrefixes().size());
		descriptor.movePrefixUp(0);
		assertEquals(Arrays.asList("w3mod", "enus", "custom"), descriptor.getPrefixes());
		descriptor.movePrefixUp(2);
		assertEquals(Arrays.asList("w3mod", "custom", "enus"), descriptor.getPrefixes());
		descriptor.movePrefixDown(0);
		assertEquals(Arrays.asList("custom", "w3mod", "enus"), descriptor.getPrefixes());
		descriptor.movePrefixDown(2);
		assertEquals(Arrays.asList("custom", "w3mod", "enus"), descriptor.getPrefixes());
		descriptor.addPrefix("root");
		assertEquals(4, descriptor.getPrefixes().size());
		assertEquals("root", descriptor.getPrefixes().get(3));
		descriptor.deletePrefix(0);
		assertEquals(Arrays.asList("w3mod", "enus", "root"), descriptor.getPrefixes());

		final CascDataSourceDescriptor same = new CascDataSourceDescriptor("install",
				new ArrayList<>(Arrays.asList("w3mod", "enus", "root")));
		assertEquals(descriptor, same);
		assertEquals(descriptor.hashCode(), same.hashCode());
		assertNotEquals(descriptor, new CascDataSourceDescriptor("other", descriptor.getPrefixes()));
		assertNotEquals(descriptor, new FolderDataSourceDescriptor("install"));
		assertFalse(descriptor.equals(null));
		assertTrue(descriptor.equals(descriptor));
	}

	@Test
	public void folderAndMpqDescriptorsReportNamesAndFailures() {
		final FolderDataSourceDescriptor folder = new FolderDataSourceDescriptor("assets");
		assertEquals("Folder: assets", folder.getDisplayName());
		assertEquals(folder, new FolderDataSourceDescriptor("assets"));
		assertEquals(folder.hashCode(), new FolderDataSourceDescriptor("assets").hashCode());
		assertNotEquals(folder, new FolderDataSourceDescriptor("other"));
		assertNotNull(folder.createDataSource());

		final MpqDataSourceDescriptor mpq = new MpqDataSourceDescriptor("missing.mpq");
		assertEquals("MPQ Archive: missing.mpq", mpq.getDisplayName());
		assertEquals("missing.mpq", mpq.getMpqFilePath());
		assertEquals(mpq, new MpqDataSourceDescriptor("missing.mpq"));
		assertEquals(mpq.hashCode(), new MpqDataSourceDescriptor("missing.mpq").hashCode());
		assertNotEquals(mpq, new MpqDataSourceDescriptor("other.mpq"));
		try {
			mpq.createDataSource();
			fail("RuntimeException expected");
		}
		catch (final RuntimeException error) {
			assertNotNull(error.getCause());
			assertTrue(error.getCause().getClass().getName().endsWith("NoSuchFileException")
					|| error.getCause().getClass().getName().endsWith("IOException"));
		}
	}

	@Test
	public void compoundDescriptorDispatchesToEveryChild() throws Exception {
		Files.writeString(this.firstDir.resolve("a.txt"), "a");
		Files.writeString(this.secondDir.resolve("b.txt"), "b");
		final List<DataSourceDescriptor> descriptors = new ArrayList<>();
		descriptors.add(new FolderDataSourceDescriptor(this.firstDir.toString()));
		descriptors.add(new FolderDataSourceDescriptor(this.secondDir.toString()));
		final CompoundDataSourceDescriptor descriptor = new CompoundDataSourceDescriptor(descriptors);
		assertEquals("CompoundDataSourceDescriptor", descriptor.getDisplayName());
		final DataSource source = descriptor.createDataSource();
		assertTrue(source.has("a.txt"));
		assertTrue(source.has("b.txt"));
		assertFalse(source.has("missing.txt"));
		assertEquals(2, source.getListfile().size());
		final RegularFileFilter filter = new RegularFileFilter();
		assertTrue(filter.test(this.firstDir.resolve("a.txt")));
		assertFalse(filter.test(this.firstDir));
		assertEquals("a", new String(source.read("a.txt").array(), StandardCharsets.UTF_8));
		source.close();
	}
}
