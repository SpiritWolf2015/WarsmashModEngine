package com.etheller.warsmash.units;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.etheller.warsmash.util.StringBundle;

import org.junit.jupiter.api.Test;

/** 职责：用内存表元素验证哈希游戏对象的字段存取、索引扩展、数值转换与列表视图分支。 */
public class HashedGameObjectContractTest {

	private static Element element(final DataTable table, final String id) {
		return new Element(id, table);
	}

	@Test
	public void scalarAndListFieldsKeepCaseInsensitiveKeys() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final Element unit = element(table, "hfoo");
		assertEquals(0, unit.size());
		unit.setField("Name", "Footman");
		assertEquals("Footman", unit.getField("Name"));
		assertEquals("Footman", unit.getField("name"));
		assertTrue(unit.hasField("NAME"));
		assertEquals(1, unit.size());
		assertTrue(unit.keySet().contains("Name"));
		unit.setField("UnitUI", "Name", "Peasant");
		assertEquals("Peasant", unit.getField("Name"));
		final List<String> tags = new ArrayList<>(Arrays.asList("a", "b"));
		unit.setField("Tags", tags);
		assertEquals("a,b", unit.getField("Tags"));
		assertSame(tags, unit.getFieldAsList("Tags"));
		unit.setField("Tags", new ArrayList<>());
		assertFalse(unit.hasField("Tags"));
		assertNull(unit.getFieldAsList("Tags"));
		assertEquals("", unit.getField("Tags"));
		assertEquals("hfoo", unit.getId());
		assertSame(table, unit.getTable());
	}

	@Test
	public void numericReadersFallBackToZeroOrDefault() {
		final Element unit = element(new DataTable(StringBundle.EMPTY), "hfoo");
		unit.setField("Gold", " 125 ");
		unit.setField("Scale", "1.5");
		unit.setField("Bad", "notANumber");
		assertEquals(125, unit.getFieldValue("Gold"));
		assertEquals(1.5f, unit.getFieldFloatValue("Scale"), 0.0001f);
		assertEquals(0, unit.getFieldValue("Bad"));
		assertEquals(0f, unit.getFieldFloatValue("Bad"), 0.0001f);
		assertEquals(0, unit.getFieldValue("Missing"));
		assertEquals(7, unit.getFieldWithDefaultValue("Missing", 0, 7));
		assertEquals(2.5f, unit.getFieldWithDefaultValue("Missing", -3, 2.5f), 0.0001f);
		assertEquals(1.5f, unit.getFieldFloatValue("Scale", 0), 0.0001f);
		assertEquals(1, unit.getFieldValue("Scale", 0));
		assertEquals(0, unit.getFieldValue("Bad", 0));
	}

	@Test
	public void indexedFieldsPadWithEmptyValues() {
		final Element unit = element(new DataTable(StringBundle.EMPTY), "hfoo");
		unit.setField("Levels", "first", 0);
		assertEquals("first", unit.getField("Levels", 0));
		unit.setField("Levels", "second", 1);
		assertEquals("second", unit.getField("Levels", 1));
		unit.setField("Levels", "fourth", 3);
		assertEquals("", unit.getField("Levels", 2));
		assertEquals("fourth", unit.getField("Levels", 3));
		assertEquals("fourth", unit.getField("Levels", 9));
		assertEquals("first", unit.getField("Levels", -2));
		assertEquals("first,second,,fourth", unit.getField("Levels"));
		unit.setField("Sparse", "base", 0);
		unit.setField("UnitUI", "Sparse", "value", 2);
		assertEquals("base,,value", unit.getField("Sparse"));
		unit.clearFieldList("UnitUI", "Levels");
		assertEquals("", unit.getField("Levels"));
	}

	@Test
	public void listViewsResolveReferencesAndAvoidDuplicates() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final Element footman = element(table, "hfoo");
		final Element peasant = element(table, "hpea");
		table.put("hfoo", footman);
		table.put("hpea", peasant);
		footman.setField("Builds", "hpea,hmis");
		assertEquals(1, footman.getFieldAsList("Builds", table).size());
		assertSame(peasant, footman.getFieldAsList("Builds", table).get(0));
		footman.addToList("hkni", "Requires");
		footman.addToList("hkni", "Requires");
		assertEquals(",hkni", footman.getField("Requires"));
		footman.setField("Name", "Footman");
		assertEquals("Footman", footman.toString());
	}
}
