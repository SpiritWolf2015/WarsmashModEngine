package com.etheller.warsmash.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

/** 职责：验证 INI / SLK 映射结构的空集合初值、键大小写归一与字段往返。 */
public class MappedDataTest {

	@Test
	public void emptyMappingHasNoRows() {
		final MappedData data = new MappedData();
		assertNull(data.getRow("missing"));
		assertFalse(data.iterator().hasNext());
	}

	@Test
	public void iniSectionsMapToRowsWithCaseFoldedKeys() {
		final MappedData data = new MappedData("[hfoo]\nName=Footman\n");
		assertNotNull(data.getRow("HFOO"));
		assertEquals("Footman", data.getProperty("hfoo", "name"));
		assertEquals("Footman", data.getRow("HFOO").get("name"));
	}

	@Test
	public void setRowAndGetPropertyRoundTrip() {
		final MappedData data = new MappedData();
		final MappedDataRow row = new MappedDataRow();
		row.put("Name", "Peasant");
		data.setRow("HPEA", row);
		assertEquals("Peasant", data.getProperty("hpea", "Name"));
		assertEquals(1, row.size());
	}

	@Test
	public void slkHeaderAndSparseColumnsAreMapped() {
		final String buffer = "ID;PWXL;N;E\n" + "C;X1;Y1;K\"Name\"\n" + "C;X3;Y1;K\"unitID\"\n"
				+ "C;X1;Y2;K\"HFOO\"\n" + "C;X2;Y2;K1\n" + "C;X3;Y2;K\"hfoo\"\n";
		final MappedData data = new MappedData(buffer);
		assertNotNull(data.getRow("hfoo"));
		assertEquals("HFOO", data.getProperty("hfoo", "Name"));
		assertEquals(1f, data.getProperty("hfoo", "column1"));
		assertEquals("hfoo", data.getProperty("hfoo", "unitID"));
	}
}
