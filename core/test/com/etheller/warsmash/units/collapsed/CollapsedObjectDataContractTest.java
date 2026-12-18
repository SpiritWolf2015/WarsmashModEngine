package com.etheller.warsmash.units.collapsed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.nio.charset.StandardCharsets;

import com.etheller.warsmash.datasources.MemoryDataSource;
import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.units.GameObject;
import com.etheller.warsmash.units.WarcraftData;
import com.etheller.warsmash.units.custom.Change;
import com.etheller.warsmash.units.custom.ObjectDataChangeEntry;
import com.etheller.warsmash.units.custom.War3ObjectDataChangeset;
import com.etheller.warsmash.units.manager.MutableObjectDataWorldEditorDataType;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.util.WorldEditStrings;

import org.junit.jupiter.api.Test;

/** 职责：用内存数据表与变更集验证 CollapsedObjectData 的应用分支、字段分派与名称解析。 */
public class CollapsedObjectDataContractTest {

	private static WorldEditStrings strings() {
		final MemoryDataSource source = new MemoryDataSource();
		final String content = "WESTRING_FOOTMAN=Footman\n" + "WESTRING_KNIGHT=Knight\n"
				+ "WESTRING_SUFFIX=of Stormwind\n";
		source.put("UI\\WorldEditGameStrings.txt", content.getBytes(StandardCharsets.UTF_8));
		return new WorldEditStrings(source);
	}

	private static DataTable table(final String... ids) {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		for (final String id : ids) {
			table.put(id, new Element(id, table));
		}
		return table;
	}

	private static WarcraftData unitsData(final WorldEditStrings strings) {
		final WarcraftData data = new WarcraftData(strings);
		final DataTable ui = table("hfoo", "hpea");
		ui.get("hfoo").setField("Name", "WESTRING_FOOTMAN");
		ui.get("hfoo").setField("EditorSuffix", "WESTRING_SUFFIX");
		ui.get("hfoo").setField("code", "hpea");
		ui.get("hpea").setField("Name", "WESTRING_KNIGHT");
		ui.get("hpea").setField("Goldcost", "100");
		data.add(ui, "UnitUI", true);
		return data;
	}

	private static void metaField(final DataTable table, final String id, final String slk, final String field,
			final int index, final int repeat, final String appendIndex, final int data) {
		final Element element = new Element(id, table);
		element.setField("slk", slk);
		element.setField("field", field);
		element.setField("index", Integer.toString(index));
		element.setField("repeat", Integer.toString(repeat));
		element.setField("appendIndex", appendIndex);
		element.setField("data", Integer.toString(data));
		table.put(id, element);
	}

	private static WarcraftData metaData(final WorldEditStrings strings) {
		final WarcraftData data = new WarcraftData(strings);
		final DataTable meta = table();
		metaField(meta, "unam", "UnitUI", "Name", -1, 0, "", 0);
		metaField(meta, "ugol", "UnitUI", "Goldcost", -1, 0, "", 0);
		metaField(meta, "urep", "UnitUI", "Rep", 0, 3, "0", 0);
		metaField(meta, "uapp", "UnitUI", "App", 0, 3, "1", 0);
		metaField(meta, "uemp", "UnitUI", "Emp", -1, 3, "", 0);
		metaField(meta, "ulat", "UnitUI", "Lat", 0, 12, "", 2);
		data.add(meta, "MetaData", true);
		return data;
	}

	private static Change change(final String id, final int vartype, final int level) {
		final Change change = new Change();
		change.setId(War3ID.fromString(id));
		change.setVartype(vartype);
		change.setLevel(level);
		return change;
	}

	@Test
	public void applyResolvesStringReferencesInNames() {
		final WorldEditStrings strings = strings();
		final WarcraftData units = unitsData(strings);
		CollapsedObjectData.apply(strings, MutableObjectDataWorldEditorDataType.UNITS, units, metaData(strings),
				new War3ObjectDataChangeset());
		assertEquals("Footman", units.get("hfoo").getField("Name"));
		assertEquals("of Stormwind", units.get("hfoo").getField("EditorSuffix"));
		assertEquals("Knight", units.get("hpea").getField("Name"));
	}

	@Test
	public void abilitiesBranchInheritsFromCodeObjects() {
		final WorldEditStrings strings = strings();
		final WarcraftData units = unitsData(strings);
		units.get("hfoo").setField("Name", "WESTRING_FOOTMAN WESTRING_KNIGHT");
		CollapsedObjectData.apply(strings, MutableObjectDataWorldEditorDataType.ABILITIES, units, metaData(strings),
				new War3ObjectDataChangeset());
		assertEquals("100", units.get("hfoo").getField("Goldcost"));
		assertEquals("Footman Knight", units.get("hfoo").getField("Name"));
		assertNotNull(units.get("hpea"));
	}

	@Test
	public void customAndOriginalChangesApplyTypedFields() {
		final WorldEditStrings strings = strings();
		final WarcraftData units = unitsData(strings);
		final War3ObjectDataChangeset changeset = new War3ObjectDataChangeset();
		final ObjectDataChangeEntry custom = new ObjectDataChangeEntry(War3ID.fromString("hfoo"),
				War3ID.fromString("hfo1"));
		final Change intChange = change("ugol", War3ObjectDataChangeset.VAR_TYPE_INT, 0);
		intChange.setLongval(275);
		custom.getChanges().add(War3ID.fromString("ugol"), intChange);
		final Change realChange = change("urep", War3ObjectDataChangeset.VAR_TYPE_REAL, 2);
		realChange.setRealval(1.5f);
		custom.getChanges().add(War3ID.fromString("urep"), realChange);
		final Change stringChange = change("unam", War3ObjectDataChangeset.VAR_TYPE_STRING, 0);
		stringChange.setStrval("a,b,c");
		custom.getChanges().add(War3ID.fromString("unam"), stringChange);
		final Change unknown = change("nope", War3ObjectDataChangeset.VAR_TYPE_INT, 0);
		custom.getChanges().add(War3ID.fromString("nope"), unknown);
		changeset.getCustom().put(War3ID.fromString("hfo1"), custom);
		final ObjectDataChangeEntry original = new ObjectDataChangeEntry(War3ID.fromString("hfoo"),
				War3ID.fromString("hfoo"));
		final Change boolChange = change("uemp", War3ObjectDataChangeset.VAR_TYPE_BOOLEAN, 1);
		boolChange.setLongval(1);
		original.getChanges().add(War3ID.fromString("uemp"), boolChange);
		final Change unrealChange = change("ulat", War3ObjectDataChangeset.VAR_TYPE_UNREAL, 0);
		unrealChange.setRealval(2.5f);
		original.getChanges().add(War3ID.fromString("ulat"), unrealChange);
		changeset.getOriginal().put(War3ID.fromString("hfoo"), original);
		CollapsedObjectData.apply(strings, MutableObjectDataWorldEditorDataType.UNITS, units, metaData(strings),
				changeset);
		final GameObject clone = units.get("hfo1");
		assertNotNull(clone);
		assertEquals("275", clone.getField("Goldcost"));
		assertEquals("a,b,c", clone.getField("Name"));
		assertEquals("b", clone.getField("Name", 1));
		assertEquals("1", units.get("hfoo").getField("Emp1"));
	}

	@Test
	public void unsupportedVartypeReportsEnglishReason() {
		final WorldEditStrings strings = strings();
		final WarcraftData units = unitsData(strings);
		final War3ObjectDataChangeset changeset = new War3ObjectDataChangeset();
		final ObjectDataChangeEntry entry = new ObjectDataChangeEntry(War3ID.fromString("hfoo"),
				War3ID.fromString("hfo2"));
		final Change bad = change("unam", 7, 0);
		bad.setStrval("text");
		entry.getChanges().add(War3ID.fromString("unam"), bad);
		changeset.getCustom().put(War3ID.fromString("hfo2"), entry);
		try {
			CollapsedObjectData.apply(strings, MutableObjectDataWorldEditorDataType.UNITS, units, metaData(strings),
					changeset);
			fail("Expected IllegalStateException for unsupported change type");
		}
		catch (final IllegalStateException expected) {
			assertEquals("Unsupported type: 7", expected.getMessage());
		}
		assertTrue(!units.getTables().isEmpty());
	}
}
