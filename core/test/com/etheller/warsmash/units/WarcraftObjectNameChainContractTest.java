package com.etheller.warsmash.units;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;

import com.etheller.warsmash.datasources.MemoryDataSource;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.util.WorldEditStrings;

import org.junit.jupiter.api.Test;

/** 职责：用内存表与字符串资源验证 WarcraftObject 名称回退链、本地化与后缀残余分支。 */
public class WarcraftObjectNameChainContractTest {

	private static final String STRINGS = "WESTRING_UNKNOWN=Unknown\n" + "WESTRING_FOOTMAN=Footman\n"
			+ "WESTRING_QUOTED=\"Localized\"\n" + "WESTRING_SUFFIX=the Brave\n";

	private static WarcraftData data(final DataTable... tables) {
		final MemoryDataSource source = new MemoryDataSource();
		source.put("UI\\WorldEditGameStrings.txt", STRINGS.getBytes(StandardCharsets.UTF_8));
		final WarcraftData data = new WarcraftData(new WorldEditStrings(source));
		for (int i = 0; i < tables.length; i++) {
			data.add(tables[i], "Table" + i, true);
		}
		return data;
	}

	private static Element element(final DataTable table, final String id) {
		final Element element = new Element(id, table);
		table.put(id, element);
		return element;
	}

	@Test
	public void nameFallsBackThroughCodeAndEditorFields() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		element(table, "hpea").setField("Name", "Peasant");
		element(table, "hfoo").setField("code", "hpea:extra");
		element(table, "hbar").setField("Editorname", "Lower Editor");
		element(table, "hbaz").setField("Bufftip", "Other Buff Tip");
		final WarcraftData data = data(table);
		assertEquals("Peasant", data.get("hfoo").getName());
		assertEquals("Lower Editor", data.get("hbar").getName());
		assertEquals("Other Buff Tip", data.get("hbaz").getName());
	}

	@Test
	public void westringsAreLocalizedWordsQuotesAndUnknownNames() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		element(table, "hfoo").setField("Name", "WESTRING_QUOTED");
		element(table, "hbar").setField("Name", "WESTRING_FOOTMAN plain");
		element(table, "hxxx");
		final WarcraftData data = data(table);
		assertEquals("Localized", data.get("hfoo").getName());
		assertEquals("Footman plain", data.get("hbar").getName());
		assertEquals("Unknown 'hxxx'", data.get("hxxx").getName());
	}

	@Test
	public void campaignProperNamesAndEditorSuffixAreApplied() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		element(table, "Hfoo").setField("campaign", "1");
		table.get("Hfoo").setField("Propernames", "Knight,Archer");
		element(table, "hbar").setField("Name", "Hero");
		table.get("hbar").setField("EditorSuffix", " of the East");
		element(table, "hkni").setField("Name", "Hero");
		table.get("hkni").setField("EditorSuffix", "WESTRING_SUFFIX");
		final WarcraftData data = data(table);
		assertEquals("Knight", data.get("Hfoo").getName());
		assertEquals("Hero of the East", data.get("hbar").getName());
		assertEquals("Hero the Brave", data.get("hkni").getName());
	}

	@Test
	public void missingTablesAndListsReturnDeclaredDefaults() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		element(table, "hfoo");
		final WarcraftData data = data(table);
		final WarcraftObject object = (WarcraftObject) data.get("hfoo");
		assertNull(object.getLegacyName());
		assertTrue(object.getFieldAsList("Missing", data).isEmpty());
		assertEquals(0, object.getFieldValue("Missing"));
		assertEquals(0f, object.getFieldFloatValue("Missing"), 0.0001f);
		assertEquals("", object.getField("Missing"));
	}
}
