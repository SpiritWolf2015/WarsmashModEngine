package com.etheller.warsmash.units.manager;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.charset.StandardCharsets;

import com.etheller.warsmash.datasources.MemoryDataSource;
import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.units.custom.War3ObjectDataChangeset;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.util.WorldEditStrings;

import org.junit.jupiter.api.Test;

/** 职责：用多类型内存元数据验证可变游戏对象名称的编辑器类别分派、BUFF 回退与后缀。 */
public class MutableGameObjectCategoryNameContractTest {

	private static void metaField(final DataTable meta, final String id, final String field) {
		final Element element = new Element(id, meta);
		element.setField("field", field);
		element.setField("index", "-1");
		element.setField("repeat", "0");
		element.setField("appendIndex", "");
		element.setField("data", "0");
		element.setField("changeFlags", "");
		element.setField("type", "string");
		element.setField("slk", "UnitUI");
		meta.put(id, element);
	}

	private static WorldEditStrings strings() {
		final MemoryDataSource source = new MemoryDataSource();
		source.put("UI\\WorldEditGameStrings.txt", "WESTRING_UNKNOWN=Unknown\n".getBytes(StandardCharsets.UTF_8));
		return new WorldEditStrings(source);
	}

	private static MutableObjectData data(final MutableObjectDataWorldEditorDataType type, final char kind,
			final String nameFieldKey) {
		return data(type, kind, nameFieldKey, "Fireball", "", "");
	}

	private static MutableObjectData data(final MutableObjectDataWorldEditorDataType type, final char kind,
			final String nameFieldKey, final String name, final String editorName, final String buffTip) {
		final DataTable source = new DataTable(StringBundle.EMPTY);
		final Element row = new Element("A000", source);
		row.setField("Name", name);
		row.setField("EditorName", editorName);
		row.setField("BuffTip", buffTip);
		row.setField("EditorSuffix", "");
		row.setField("code", "A000");
		source.put("A000", row);
		final DataTable meta = new DataTable(StringBundle.EMPTY);
		metaField(meta, nameFieldKey, "Name");
		metaField(meta, "unsf", "EditorSuffix");
		metaField(meta, "ansf", "EditorSuffix");
		metaField(meta, "bsuf", "EditorSuffix");
		metaField(meta, "fnsf", "EditorSuffix");
		metaField(meta, "gnsf", "EditorSuffix");
		metaField(meta, "ftip", "BuffTip");
		metaField(meta, "ucam", "campaign");
		metaField(meta, "upro", "Propernames");
		return new MutableObjectData(strings(), type, source, meta, new War3ObjectDataChangeset(kind));
	}

	private static MutableObjectDataMutableGameObject object(final MutableObjectDataWorldEditorDataType type,
			final char kind, final String nameFieldKey) {
		return data(type, kind, nameFieldKey).get(War3ID.fromString("A000"));
	}

	@Test
	public void everyEditorCategoryResolvesTheDeclaredName() {
		assertEquals("Fireball", object(MutableObjectDataWorldEditorDataType.UNITS, 'u', "unam").getName());
		assertEquals("Fireball", object(MutableObjectDataWorldEditorDataType.ITEM, 't', "unam").getName());
		assertEquals("Fireball", object(MutableObjectDataWorldEditorDataType.DESTRUCTIBLES, 'b', "bnam").getName());
		assertEquals("Fireball", object(MutableObjectDataWorldEditorDataType.DOODADS, 'd', "dnam").getName());
		assertEquals("Fireball", object(MutableObjectDataWorldEditorDataType.ABILITIES, 'a', "anam").getName());
		assertEquals("Fireball", object(MutableObjectDataWorldEditorDataType.BUFFS_EFFECTS, 'h', "fnam").getName());
		assertEquals("Fireball", object(MutableObjectDataWorldEditorDataType.UPGRADES, 'q', "gnam").getName());
	}

	@Test
	public void buffTipProvidesFallbackName() {
		final String empty = "";
		final String buffTip = "Slowed";
		final MutableObjectData data = data(MutableObjectDataWorldEditorDataType.BUFFS_EFFECTS, 'h', "fnam", empty,
				empty, buffTip);
		assertEquals("Slowed", data.get(War3ID.fromString("A000")).getName());
	}

	@Test
	public void unknownNameUsesLocalizedWestring() {
		final String empty = "";
		final MutableObjectData data = data(MutableObjectDataWorldEditorDataType.BUFFS_EFFECTS, 'h', "fnam", empty,
				empty, empty);
		assertEquals("Unknown 'A000'", data.get(War3ID.fromString("A000")).getName());
	}
}
