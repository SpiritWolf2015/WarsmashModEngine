package com.etheller.warsmash.parsers.fdf;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.nio.charset.StandardCharsets;

import com.etheller.warsmash.datasources.MemoryDataSource;

import org.junit.jupiter.api.Test;

/** 职责：用内存数据源验证 FDF 解析器构造器的路径分派与缺失资源失败原因。 */
public class DataSourceFDFParserBuilderContractTest {

	@Test
	public void buildReturnsAParserForAnInMemoryDefinition() {
		final MemoryDataSource dataSource = new MemoryDataSource();
		dataSource.put("UI/FrameDef.fdf", "Frame \"GLUETEXTBUTTON\" \"Test\" {\n}\n"
				.getBytes(StandardCharsets.UTF_8));
		final DataSourceFDFParserBuilder builder = new DataSourceFDFParserBuilder(dataSource);
		assertNotNull(builder.build("UI/FrameDef.fdf"));
		assertEquals(1, dataSource.getRequests().size());
		assertEquals("UI/FrameDef.fdf", dataSource.getRequests().get(0));
	}

	@Test
	public void missingResourceIsRejected() {
		final MemoryDataSource dataSource = new MemoryDataSource();
		final DataSourceFDFParserBuilder builder = new DataSourceFDFParserBuilder(dataSource);
		try {
			builder.build("UI/Missing.fdf");
			fail("Expected a missing resource to be rejected");
		}
		catch (final RuntimeException exception) {
			assertTrue(dataSource.getRequests().contains("UI/Missing.fdf"));
		}
	}
}
