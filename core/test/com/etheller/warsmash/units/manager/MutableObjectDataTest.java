package com.etheller.warsmash.units.manager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.units.custom.ObjectDataChangeEntry;
import com.etheller.warsmash.units.custom.War3ObjectDataChangeset;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.util.War3ID;

import org.junit.jupiter.api.Test;

/** 职责：验证可变单位数据容器在空输入下的初值、默认 ID 生成分支与元数据展示键等价类。 */
public class MutableObjectDataTest {

	private static DataTable emptyTable() {
		return new DataTable(StringBundle.EMPTY);
	}

	private static Element metaData(final String data, final String repeat, final String appendIndex,
			final String index) {
		final DataTable table = emptyTable();
		final Element element = new Element("meta", table);
		element.setField("field", "unam");
		element.setField("data", data);
		element.setField("repeat", repeat);
		element.setField("appendIndex", appendIndex);
		element.setField("index", index);
		return element;
	}

	@Test
	public void emptyManagerKeepsDefaults() {
		final DataTable source = emptyTable();
		final DataTable meta = emptyTable();
		final War3ObjectDataChangeset changeset = new War3ObjectDataChangeset();
		final MutableObjectData data = new MutableObjectData(null,
				MutableObjectDataWorldEditorDataType.UNITS, source, meta, changeset);
		assertSame(MutableObjectDataWorldEditorDataType.UNITS, data.getWorldEditorDataType());
		assertSame(changeset, data.getEditorData());
		assertSame(meta, data.getSourceSLKMetaData());
		assertNotNull(data.keySet());
		assertTrue(data.keySet().isEmpty());
		assertNull(data.get(War3ID.fromString("hfoo")));
		data.dropCachesHack();
		assertTrue(data.keySet().isEmpty());
		assertEquals("w3u", MutableObjectDataWorldEditorDataType.UNITS.getExtension());
		assertEquals(7, MutableObjectDataWorldEditorDataType.values().length);
	}

	@Test
	public void staticNextEditorIdSkipsInvalidCharactersAndCollisions() {
		final War3ObjectDataChangeset changeset = new War3ObjectDataChangeset();
		final DataTable source = emptyTable();
		assertEquals(War3ID.fromString("u000"), MutableObjectData.getNextDefaultEditorId(
				War3ID.fromString("u000"), changeset, source));
		assertEquals(War3ID.fromString("u000"), MutableObjectData.getNextDefaultEditorId(
				War3ID.fromString("u00/"), changeset, source));

		changeset.getCustom().put(War3ID.fromString("u001"),
				new ObjectDataChangeEntry(War3ID.fromString("hfoo"), War3ID.fromString("u001")));
		assertEquals(War3ID.fromString("u002"), MutableObjectData.getNextDefaultEditorId(
				War3ID.fromString("u001"), changeset, source));
	}

	@Test
	public void editorMetaDataDisplayKeyCoversLevelAndRepeatBranches() {
		assertEquals("unam", MutableObjectData.getEditorMetaDataDisplayKey(0, metaData("0", "0", "0", "0")));
		assertEquals("unamB", MutableObjectData.getEditorMetaDataDisplayKey(0, metaData("2", "0", "0", "0")));
		assertEquals("unam2", MutableObjectData.getEditorMetaDataDisplayKey(3, metaData("0", "0", "1", "0")));
		assertEquals("unam02", MutableObjectData.getEditorMetaDataDisplayKey(2, metaData("0", "10", "", "-1")));
		assertEquals("unam2", MutableObjectData.getEditorMetaDataDisplayKey(2, metaData("0", "3", "", "-1")));
	}
}
