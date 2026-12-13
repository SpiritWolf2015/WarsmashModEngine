package com.etheller.warsmash.units;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import com.etheller.warsmash.util.StringBundle;

import org.junit.jupiter.api.Test;

/** 职责：验证单位表元素的字段读写、数值转换与列表字段。 */
public class ElementTest {

	@Test
	public void fieldsSupportStringAndIntegerAccess() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final Element element = new Element("hfoo", table);
		assertEquals("hfoo", element.getId());
		element.setField("Goldcost", "135");
		assertEquals("135", element.getField("Goldcost"));
		assertEquals(135, element.getFieldValue("Goldcost"));
		assertTrue(element.hasField("Goldcost"));
		assertFalse(element.hasField("Missing"));
		assertEquals(0, element.getFieldValue("Missing"));
	}

	@Test
	public void listFieldsKeepOrder() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final Element element = new Element("hfoo", table);
		element.setField("Builds", "hpea", 0);
		element.setField("Builds", "hkni", 1);
		final List<String> values = element.getFieldAsList("Builds");
		assertEquals(2, values.size());
		assertEquals("hpea", values.get(0));
		assertEquals("hkni", values.get(1));
		assertEquals("hkni", element.getField("Builds", 1));
	}

	@Test
	public void techTierAndDepthRoundTrip() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final Element element = new Element("hfoo", table);
		element.setTechTier(3);
		element.setTechDepth(2);
		assertEquals(3, element.getTechTier());
		assertEquals(2, element.getTechDepth());
	}
}
