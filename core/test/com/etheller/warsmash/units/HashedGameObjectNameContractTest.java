package com.etheller.warsmash.units;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.etheller.warsmash.util.StringBundle;
import org.junit.jupiter.api.Test;

/** 职责：用内存表与固定字符串资源验证哈希游戏对象名称的回退链、本地化与后缀规则。 */
public class HashedGameObjectNameContractTest {

	private static Element unit(final DataTable table, final String id) {
		return new Element(id, table);
	}

	@Test
	public void nameFallsBackThroughCodeParentObject() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final Element parent = unit(table, "hpea");
		parent.setField("Name", "Peasant");
		table.put("hpea", parent);
		final Element child = unit(table, "hfoo");
		child.setField("code", "hpea:extra");
		assertEquals("Peasant", child.getName());
	}

	@Test
	public void editorAndBuffFieldsProvideFallbackNames() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final String[] keys = { "EditorName", "Editorname", "BuffTip", "Bufftip" };
		for (int i = 0; i < keys.length; i++) {
			final Element unit = unit(table, "hfoo" + i);
			unit.setField(keys[i], "Fallback" + i);
			assertEquals("Fallback" + i, unit.getName());
		}
	}

	@Test
	public void westringsAreLocalizedWordsAndQuotes() {
		final DataTable table = new DataTable(new FixedLocalizedStringBundle());
		final Element quoted = unit(table, "hfoo");
		quoted.setField("Name", "WESTRING_QUOTED");
		assertEquals("Localized", quoted.getName());
		assertEquals("Localized", quoted.getField("Name"));
		final Element words = unit(table, "hbar");
		words.setField("Name", "WESTRING_FIRST plain");
		assertEquals("First plain", words.getName());
		final Element unknown = unit(table, "hxxx");
		assertEquals("Unknown 'hxxx'", unknown.getName());
	}

	@Test
	public void campaignProperNamesOverrideResolvedName() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final Element unit = unit(table, "Hfoo");
		unit.setField("Name", "BaseName");
		unit.setField("campaign", "1");
		unit.setField("Propernames", "Knight,Archer");
		assertEquals("Knight", unit.getName());
		final Element single = unit(table, "Hbar");
		single.setField("campaign", "1");
		single.setField("Propernames", "Archer");
		assertEquals("Archer", single.getName());
	}

	@Test
	public void editorSuffixIsAppendedWithSpacingRules() {
		final DataTable table = new DataTable(new FixedLocalizedStringBundle());
		final Element plain = unit(table, "hfoo");
		plain.setField("Name", "Hero");
		plain.setField("EditorSuffix", "the Brave");
		assertEquals("Hero the Brave", plain.getName());
		final Element spaced = unit(table, "hbar");
		spaced.setField("Name", "Hero");
		spaced.setField("EditorSuffix", " of the East");
		assertEquals("Hero of the East", spaced.getName());
		final Element ignored = unit(table, "hpea");
		ignored.setField("Name", "Hero");
		ignored.setField("EditorSuffix", "_");
		assertEquals("Hero", ignored.getName());
		final Element localized = unit(table, "hkni");
		localized.setField("Name", "Hero");
		localized.setField("EditorSuffix", "WESTRING_SUFFIX");
		assertEquals("Hero the Brave", localized.getName());
	}
}
