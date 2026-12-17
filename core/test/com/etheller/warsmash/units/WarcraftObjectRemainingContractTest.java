package com.etheller.warsmash.units;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;

import com.etheller.warsmash.datasources.MemoryDataSource;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.util.WorldEditStrings;

import org.junit.jupiter.api.Test;

/** 职责：用内存表装配验证 WarcraftObject 的字段读写、SLK 表创建、名称回退与列表分派。 */
public class WarcraftObjectRemainingContractTest {

	private static WarcraftData data(final DataTable ui, final DataTable profile) {
		final MemoryDataSource source = new MemoryDataSource();
		source.put("UI\\WorldEditGameStrings.txt", "WESTRING_FOOTMAN=Footman\n".getBytes(StandardCharsets.UTF_8));
		final WarcraftData data = new WarcraftData(new WorldEditStrings(source));
		data.add(profile, "Profile", true);
		data.add(ui, "UnitUI", true);
		return data;
	}

	private static Element element(final DataTable table, final String id) {
		final Element element = new Element(id, table);
		table.put(id, element);
		return element;
	}

	@Test
	public void fieldWritersFollowExistingFieldAndSlkTableBranches() {
		final DataTable profile = new DataTable(StringBundle.EMPTY);
		final Element footman = element(profile, "hfoo");
		footman.setField("Name", "Footman");
		footman.setField("Goldcost", "100");
		footman.setField("Realcost", "1.5");
		final DataTable ui = new DataTable(StringBundle.EMPTY);
		element(ui, "hfoo");
		final WarcraftData data = data(ui, profile);
		final WarcraftObject object = (WarcraftObject) data.get("hfoo");
		assertEquals("hfoo", object.getId());
		assertSame(data, object.getTable());
		object.setField("Name", "Peasant");
		assertEquals("Peasant", object.getField("Name"));
		object.setField("Name", "Knight", -1);
		assertEquals("Knight", object.getField("Name"));
		object.setField("Goldcost", "135", 0);
		assertEquals("135", object.getField("Goldcost", 0));
		assertEquals(135, object.getFieldValue("Goldcost", 0));
		assertEquals(0, object.getFieldValue("Missing", 0));
		object.setField("Realcost", "2.5", 1);
		assertEquals(2.5f, object.getFieldFloatValue("Realcost", 1), 0f);
		assertEquals(0f, object.getFieldFloatValue("Missing"), 0f);
		assertEquals("", object.getLegacyName());
		ui.get("hfoo").setField("name", "LegacyFootman");
		assertEquals("LegacyFootman", object.getLegacyName());
	}

	@Test
	public void slkScopedWritersCreateTablesAndElements() {
		final DataTable profile = new DataTable(StringBundle.EMPTY);
		element(profile, "hfoo");
		final DataTable ui = new DataTable(StringBundle.EMPTY);
		final WarcraftData data = data(ui, profile);
		final WarcraftObject object = (WarcraftObject) data.get("hfoo");
		assertNull(data.getTable("UnitBalance"));
		object.setField("UnitBalance", "Goldcost", "200");
		final DataTable balance = data.getTable("UnitBalance");
		assertNotNull(balance);
		assertEquals("200", object.getField("Goldcost"));
		object.setField("UnitBalance", "Goldcost", "300", -1);
		assertEquals("300", object.getField("Goldcost"));
		object.setField("UnitBalance", "Lumbercost", "50", 0);
		assertEquals("50", object.getField("Lumbercost", 0));
		object.clearFieldList("UnitBalance", "Lumbercost");
		assertEquals("", object.getField("Lumbercost"));
		for (final DataTable table : data.getTables()) {
			if (table.get("hfoo") == null) {
				element(table, "hfoo");
			}
		}
		assertTrue(object.keySet().contains("Goldcost"));
	}

	@Test
	public void nameFallbacksCoverCodeEditorCampaignAndSuffixBranches() {
		final DataTable profile = new DataTable(StringBundle.EMPTY);
		final Element base = element(profile, "hpea");
		base.setField("Name", "Peasant");
		final DataTable ui = new DataTable(StringBundle.EMPTY);
		final WarcraftData data = data(ui, profile);
		final WarcraftObject object = (WarcraftObject) data.get("hpea");
		assertEquals("Peasant", object.getName());
		object.setField("Name", "WESTRING_FOOTMAN");
		assertEquals("Footman", object.getName());
		object.setField("Name", "");
		object.setField("EditorName", "EditorPeasant");
		assertEquals("EditorPeasant", object.getName());
		object.setField("EditorName", "");
		object.setField("BuffTip", "BuffPeasant");
		assertEquals("BuffPeasant", object.getName());
		object.setField("BuffTip", "");
		object.setField("campaign", "1");
		object.setField("Propernames", "Uther,Arthas");
		assertEquals("WESTRING_UNKNOWN 'hpea'", object.getName());
	}

	@Test
	public void listAndNameFallbacksCoverEmptyAndLocalizedBranches() {
		final DataTable profile = new DataTable(StringBundle.EMPTY);
		final Element footman = element(profile, "hfoo");
		footman.setField("Builds", "hpea,hpea");
		final DataTable ui = new DataTable(StringBundle.EMPTY);
		final WarcraftData data = data(ui, profile);
		final WarcraftObject object = (WarcraftObject) data.get("hfoo");
		assertEquals(1, object.getFieldAsList("Builds").size());
		assertTrue(object.getFieldAsList("Missing").isEmpty());
		assertTrue(object.getFieldAsList("Builds", data).isEmpty());
		assertEquals("WESTRING_UNKNOWN 'hfoo'", object.getName());
		assertEquals(0f, object.getFieldFloatValue("Missing", 0), 0f);
		assertEquals("", object.getField("Missing", 0));
	}
}
