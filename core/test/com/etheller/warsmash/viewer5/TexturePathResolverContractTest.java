package com.etheller.warsmash.viewer5;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import com.etheller.warsmash.datasources.MemoryDataSource;
import org.junit.jupiter.api.Test;

/** 职责：用内存数据源与固定路径验证纹理路径解析的候选顺序、分隔符、DDS 变体与去重。 */
public class TexturePathResolverContractTest {

	@Test
	public void originalPathWinsWhenPresent() {
		final MemoryDataSource source = new MemoryDataSource();
		source.put("Textures\\foot.blp", new byte[] { 1 });
		assertEquals("Textures\\foot.blp", TexturePathResolver.resolve(source, "Textures\\foot.blp"));
		assertEquals(1, source.getRequests().size());
		assertEquals("Textures\\foot.blp", source.getRequests().get(0));
		assertTrue(TexturePathResolver.exists(source, "Textures\\foot.blp"));
		assertEquals(2, source.getRequests().size());
	}

	@Test
	public void bothSeparatorFormsAndDdsVariantAreTriedInOrder() {
		final MemoryDataSource source = new MemoryDataSource();
		source.put("Textures/foot.dds", new byte[] { 1 });
		assertEquals("Textures/foot.dds", TexturePathResolver.resolve(source, "Textures\\foot.blp"));
		final List<String> requests = source.getRequests();
		assertEquals("Textures\\foot.blp", requests.get(0));
		assertEquals("Textures/foot.blp", requests.get(1));
		assertEquals("Textures\\foot.dds", requests.get(2));
		assertEquals("Textures/foot.dds", requests.get(3));
		assertEquals(4, requests.size());
	}

	@Test
	public void duplicateFormsAreCollapsed() {
		final MemoryDataSource source = new MemoryDataSource();
		assertEquals("plain", TexturePathResolver.resolve(source, "plain"));
		assertEquals(1, source.getRequests().size());
		assertEquals("plain", source.getRequests().get(0));
	}

	@Test
	public void missingPathsReturnOriginalAndReportAbsence() {
		final MemoryDataSource source = new MemoryDataSource();
		assertEquals("Textures\\missing.blp", TexturePathResolver.resolve(source, "Textures\\missing.blp"));
		assertEquals(4, source.getRequests().size());
		assertEquals("Textures/missing.dds", source.getRequests().get(3));
		assertFalse(TexturePathResolver.exists(source, "Textures\\missing.blp"));
		assertEquals(8, source.getRequests().size());
		assertEquals("Textures/missing.dds", source.getRequests().get(7));
	}

	@Test
	public void nullPathProducesNoCandidates() {
		final MemoryDataSource source = new MemoryDataSource();
		assertNull(TexturePathResolver.resolve(source, null));
		assertFalse(TexturePathResolver.exists(source, null));
		assertTrue(source.getRequests().isEmpty());
	}

	@Test
	public void ddsVariantIsNotGeneratedWithoutExtension() {
		final MemoryDataSource source = new MemoryDataSource();
		source.put("Textures\\folder", new byte[] { 1 });
		assertEquals("Textures\\folder", TexturePathResolver.resolve(source, "Textures/folder"));
		assertTrue(TexturePathResolver.exists(source, "Textures/folder"));
		assertEquals("Textures/folder", source.getRequests().get(0));
		assertEquals("Textures\\folder", source.getRequests().get(1));
	}
}
