package com.etheller.warsmash.units;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;

import com.etheller.warsmash.util.StringBundle;

import org.junit.jupiter.api.Test;

/** 职责：验证 Element 的名称回退链、战役专名与依赖/科技列表视图的可观察结果。 */
public class ElementNameAndListContractTest {

	private static DataTable table() {
		return new DataTable(StringBundle.EMPTY);
	}

	@Test
	public void nameFallsBackThroughCodeAndEditorFields() {
		final DataTable table = table();
		final Element parent = new Element("hpea", table);
		parent.setField("Name", "Peasant");
		table.put("hpea", parent);
		final Element unit = new Element("hfoo", table);
		assertEquals("WESTRING_UNKNOWN 'hfoo'", unit.getName());
		unit.setField("code", "hpea");
		assertEquals("Peasant", unit.getName());
		unit.setField("EditorName", "Editor Name");
		assertEquals("Peasant", unit.getName());
		unit.setField("code", "hfoo");
		assertEquals("Editor Name", unit.getName());
		unit.clearFieldList("UnitUI", "EditorName");
		unit.setField("Editorname", "Lower Editor Name");
		assertEquals("Lower Editor Name", unit.getName());
		unit.clearFieldList("UnitUI", "Editorname");
		unit.setField("BuffTip", "Buff Tip");
		assertEquals("Buff Tip", unit.getName());
		unit.clearFieldList("UnitUI", "BuffTip");
		unit.setField("Bufftip", "Other Buff Tip");
		assertEquals("Other Buff Tip", unit.getName());
	}

	@Test
	public void westringNamesAndSuffixAreResolved() {
		final Element unit = new Element("hfoo", table());
		unit.setField("Name", "WESTRING_FOOTMAN");
		assertEquals("WESTRING_FOOTMAN", unit.getName());
		assertEquals("WESTRING_FOOTMAN", unit.getField("Name"));
		unit.setField("EditorSuffix", "of Stormwind");
		assertEquals("WESTRING_FOOTMAN of Stormwind", unit.getName());
		unit.setField("EditorSuffix", " the Brave");
		assertEquals("WESTRING_FOOTMAN the Brave", unit.getName());
		unit.setField("EditorSuffix", "_");
		assertEquals("WESTRING_FOOTMAN", unit.getName());
	}

	@Test
	public void campaignProperNamesOverrideDisplayName() {
		final Element unit = new Element("Hfoo", table());
		unit.setField("Name", "Captain");
		unit.setField("campaign", "1");
		unit.setField("Propernames", "Grom,Thrall");
		assertEquals("Grom", unit.getName());
		unit.setField("Propernames", "Thrall");
		assertEquals("Thrall", unit.getName());
		assertNull(unit.getLegacyName());
	}

	@Test
	public void listViewsResolveKnownReferences() {
		final DataTable table = table();
		final Element unit = new Element("hfoo", table);
		final Element other = new Element("hpea", table);
		table.put("hfoo", unit);
		table.put("hpea", other);
		unit.setField("Builds", "hpea");
		unit.setField("Requires", "hpea,hmis");
		unit.setField("Requiresamount", "2,3");
		unit.setField("Upgrade", "hpea");
		unit.setField("abilList", "hpea");
		unit.setField("DependencyOr", "hpea");
		assertSame(other, unit.builds().get(0));
		assertEquals(1, unit.requires().size());
		assertEquals(2, unit.requiresLevels().size());
		assertEquals(2, unit.requiresLevels().get(0).intValue());
		assertEquals(1, unit.upgrades().size());
		assertEquals(1, unit.abilities().size());
		assertEquals(1, unit.dependencyOr().size());
		assertEquals(0, unit.parents().size());
		assertEquals(0, unit.children().size());
		assertEquals(0, unit.requiredBy().size());
		assertEquals(0, unit.trains().size());
		assertEquals(0, unit.researches().size());
	}

	@Test
	public void addHelpersAppendWithoutDuplicates() {
		final Element unit = new Element("hfoo", table());
		unit.addParent("hpea");
		unit.addParent("hpea");
		unit.addChild("hkni");
		unit.addRequiredBy("hmis");
		unit.addResearches("Rhan");
		assertEquals(",hpea", unit.getField("Parents"));
		assertEquals(",hkni", unit.getField("Children"));
		assertEquals(",hmis", unit.getField("RequiredBy"));
		assertEquals(",Rhan", unit.getField("Researches"));
		final List<GameObject> emptyList = unit.parents();
		assertEquals(0, emptyList.size());
	}
}
