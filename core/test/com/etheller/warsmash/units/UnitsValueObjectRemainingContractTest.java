package com.etheller.warsmash.units;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import com.etheller.warsmash.util.StringBundle;

import org.junit.jupiter.api.Test;

/** 职责：用固定字段与内存表验证单位值对象的索引字段、列表 getter、名称回退与本地化分支。 */
public class UnitsValueObjectRemainingContractTest {

	private static DataTable table() {
		return new DataTable(StringBundle.EMPTY);
	}

	@Test
	public void indexedFieldsCoverInsertionFallbackAndDefaultBranches() {
		final DataTable table = table();
		final Element element = new Element("hfoo", table);
		assertEquals(0, element.size());
		element.setField("Builds", "hpea", 0);
		assertEquals("hpea", element.getField("Builds", 0));
		element.setField("Builds", "hkni", 1);
		assertEquals("hkni", element.getField("Builds", 1));
		element.setField("Builds", "hrif", 4);
		assertEquals("", element.getField("Builds", 2));
		assertEquals("hrif", element.getField("Builds", 4));
		assertEquals("hrif", element.getField("Builds", 9));
		assertEquals("hpea", element.getField("Builds", -1));
		element.setField("Goldcost", "135", 0);
		element.setField("Goldcost", "200", 1);
		assertEquals(135, element.getFieldValue("Goldcost", 0));
		assertEquals(0, element.getFieldValue("Goldcost", 9));
		assertEquals(9, element.getFieldWithDefaultValue("Goldcost", 9, 9));
		element.setField("Realcost", "2.5", 0);
		assertEquals(2.5f, element.getFieldWithDefaultValue("Realcost", 0, 0f), 0f);
		assertEquals(4.5f, element.getFieldWithDefaultValue("Realcost", 9, 4.5f), 0f);
		assertEquals(2.5f, element.getFieldFloatValue("Realcost"), 0f);
		assertEquals(0f, element.getFieldFloatValue("Missing"), 0f);
		assertEquals(0, element.getFieldValue("Missing"));
		element.clearFieldList("units", "Builds");
		assertEquals("", element.getField("Builds"));
		assertEquals(2, element.keySet().size());
		assertTrue(element.keySet().contains("Goldcost"));
		assertEquals(table, element.getTable());
		assertEquals("", element.toString());
	}

	@Test
	public void elementListGettersFollowCommaSeparatedFields() {
		final DataTable table = table();
		final Element peasant = new Element("hpea", table);
		peasant.setField("Name", "Peasant");
		table.put("hpea", peasant);
		final Element element = new Element("hfoo", table);
		element.setField("Builds", "hpea,hpea");
		element.setField("Requires", "hpea,hpea");
		element.setField("Requiresamount", "2,3");
		element.setField("Parents", "hpea");
		element.setField("Children", "hpea");
		element.setField("RequiredBy", "hpea");
		element.setField("Trains", "hpea");
		element.setField("Upgrade", "hpea");
		element.setField("Researches", "hpea");
		element.setField("DependencyOr", "hpea");
		element.setField("abilList", "hpea");
		assertEquals(2, element.builds().size());
		assertEquals(2, element.requires().size());
		assertEquals(2, element.requiresLevels().size());
		assertEquals(3, element.requiresLevels().get(1).intValue());
		assertEquals(1, element.parents().size());
		assertEquals(1, element.children().size());
		assertEquals(1, element.requiredBy().size());
		assertEquals(1, element.trains().size());
		assertEquals(1, element.upgrades().size());
		assertEquals(1, element.researches().size());
		assertEquals(1, element.dependencyOr().size());
		assertEquals(1, element.abilities().size());
		element.addParent("hkni");
		element.addChild("hkni");
		element.addRequiredBy("hkni");
		element.addResearches("hkni");
		assertTrue(element.getField("Parents").contains("hkni"));
		assertTrue(element.getField("Children").contains("hkni"));
		assertTrue(element.getField("RequiredBy").contains("hkni"));
		assertTrue(element.getField("Researches").contains("hkni"));
	}

	@Test
	public void elementNamesCoverCodeEditorAndLocalizationFallbacks() {
		final DataTable table = table();
		final Element base = new Element("hpea", table);
		base.setField("Name", "Peasant");
		table.put("hpea", base);
		final Element element = new Element("hfoo", table);
		assertEquals("WESTRING_UNKNOWN 'hfoo'", element.getName());
		element.setField("code", "hpeaABCD");
		assertEquals("Peasant", element.getName());
		final Element editor = new Element("hbar", table);
		editor.setField("EditorName", "Barracks");
		assertEquals("Barracks", editor.getName());
		final Element editorLower = new Element("hbar", table);
		editorLower.setField("Editorname", "BarracksLower");
		assertEquals("BarracksLower", editorLower.getName());
		final Element buff = new Element("B000", table);
		buff.setField("BuffTip", "BuffTipName");
		assertEquals("BuffTipName", buff.getName());
		final Element buffLower = new Element("B001", table);
		buffLower.setField("Bufftip", "BufftipName");
		assertEquals("BufftipName", buffLower.getName());
		final Element localized = new Element("hkni", table);
		localized.setField("Name", "WESTRING_KNIGHT");
		assertEquals("WESTRING_KNIGHT", localized.getName());
		assertEquals("WESTRING_KNIGHT", localized.getField("Name"));
		final Element spaced = new Element("hrif", table);
		spaced.setField("Name", "WESTRING_A WESTRING_B");
		assertEquals("WESTRING_A WESTRING_B", spaced.getName());
		final Element campaign = new Element("H000", table);
		campaign.setField("Name", "Hero");
		campaign.setField("campaign", "1");
		campaign.setField("Propernames", "Uther,Arthas");
		assertEquals("Uther", campaign.getName());
		final Element suffix = new Element("hsuf", table);
		suffix.setField("Name", "Footman");
		suffix.setField("EditorSuffix", "WESTRING_SUFFIX");
		assertEquals("Footman WESTRING_SUFFIX", suffix.getName());
		assertNull(element.getLegacyName());
	}

	@Test
	public void elementTechIconAndListMutationsKeepContracts() {
		final DataTable table = table();
		final Element element = new Element("hfoo", table);
		element.setTechTier(3);
		element.setTechDepth(2);
		assertEquals(3, element.getTechTier());
		assertEquals(2, element.getTechDepth());
		element.setField("Art", "ReplaceableTextures\\a.blp,other.blp");
		assertEquals("ReplaceableTextures\\a.blp", element.getIconPath());
		assertEquals("hfoo", element.getUnitId());
		element.addToList("hpea", "Builds");
		element.addToList("hpea", "Builds");
		assertEquals(",hpea", element.getField("Builds"));
		final List<String> values = element.getFieldAsList("Builds");
		assertEquals(1, values.size());
	}
}
