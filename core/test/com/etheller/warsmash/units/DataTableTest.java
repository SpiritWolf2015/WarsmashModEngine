package com.etheller.warsmash.units;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etheller.warsmash.util.StringBundle;

import org.junit.jupiter.api.Test;

/** 职责：验证 SLK/TXT 表结构的元素存取、键集合与继承行为。 */
public class DataTableTest {

	@Test
	public void putAndGetKeepElementIdentity() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final Element element = new Element("hfoo", table);
		table.put("hfoo", element);
		assertNotNull(table.get("hfoo"));
		assertEquals("hfoo", table.get("hfoo").getId());
		assertTrue(table.keySet().contains("hfoo"));
		assertNull(table.get("missing"));
	}

	@Test
	public void setValueAndCloneCopyFields() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final Element element = new Element("hfoo", table);
		element.setField("Name", "Footman");
		table.put("hfoo", element);
		table.setValue("units", "hfoo", "Name", "Peasant");
		assertEquals("Peasant", table.get("hfoo").getField("Name"));
		table.cloneUnit("hfoo", "hpea");
		assertNotNull(table.get("hpea"));
		assertEquals("Peasant", table.get("hpea").getField("Name"));
	}

	@Test
	public void inheritFromCopiesOnlyMissingFields() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final Element parent = new Element("hfoo", table);
		parent.setField("Name", "Footman");
		parent.setField("Race", "human");
		table.put("hfoo", parent);
		final Element child = new Element("hpea", table);
		child.setField("Name", "Peasant");
		table.put("hpea", child);
		table.inheritFrom("hpea", "hfoo");
		assertEquals("Peasant", table.get("hpea").getField("Name"));
		assertEquals("human", table.get("hpea").getField("Race"));
	}

	@Test
	public void localizedStringFallsBackToKey() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		assertEquals("WESTRING_ANYKEY", table.getLocalizedString("WESTRING_ANYKEY"));
	}
}
