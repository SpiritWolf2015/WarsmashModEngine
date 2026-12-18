package com.etheller.warsmash.units.manager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.units.custom.ObjectDataChangeEntry;
import com.etheller.warsmash.util.War3ID;

import org.junit.jupiter.api.Test;

/** 职责：用内存装配验证可变单位数据容器的键集合、创建移除、ID 生成与元数据展示键分支。 */
public class MutableObjectDataContractTest {

	@Test
	public void getResolvesStandardOriginalAndCustomEntries() {
		final MutableObjectDataFixture fixture = new MutableObjectDataFixture();
		final War3ID hfoo = War3ID.fromString("hfoo");
		final MutableObjectDataMutableGameObject standard = fixture.data.get(hfoo);
		assertNotNull(standard);
		assertFalse(standard.hasEditorData());
		assertFalse(standard.isCustom());
		assertEquals(hfoo, standard.getAlias());
		assertEquals(hfoo, standard.getCode());
		assertFalse(standard.hasCustomField(War3ID.fromString("unam"), 0));
		assertEquals("Footman", standard.getFieldAsString(War3ID.fromString("unam"), 0));
		assertSame(fixture.data, standard.outer);
		assertNull(fixture.data.get(War3ID.fromString("zzzz")));
		final ObjectDataChangeEntry original = new ObjectDataChangeEntry(hfoo, War3ID.NONE);
		fixture.changeset.getOriginal().put(hfoo, original);
		fixture.data.dropCachesHack();
		final MutableObjectDataMutableGameObject modified = fixture.data.get(hfoo);
		assertNotNull(modified);
		assertEquals(hfoo, modified.getAlias());
		assertFalse(modified.hasEditorData());
		final ObjectDataChangeEntry custom = new ObjectDataChangeEntry(hfoo, War3ID.fromString("h001"));
		fixture.changeset.getCustom().put(War3ID.fromString("h001"), custom);
		final MutableObjectDataMutableGameObject created = fixture.data.get(War3ID.fromString("h001"));
		assertNotNull(created);
		assertTrue(created.isCustom());
		assertEquals(War3ID.fromString("h001"), created.getAlias());
		assertEquals(hfoo, created.getCode());
	}

	@Test
	public void createAndRemoveNotifySubscribers() {
		final MutableObjectDataFixture fixture = new MutableObjectDataFixture();
		final RecordingMutableObjectDataChangeListener listener = new RecordingMutableObjectDataChangeListener();
		fixture.data.addChangeListener(listener);
		final War3ID h001 = War3ID.fromString("h001");
		final MutableObjectDataMutableGameObject created = fixture.data.createNew(h001,
				War3ID.fromString("hfoo"));
		assertNotNull(created);
		assertTrue(created.isCustom());
		assertEquals(1, listener.objectCreatedCount);
		assertEquals(h001, listener.lastCreatedObject);
		assertTrue(fixture.data.keySet().contains(h001));
		final List<MutableObjectDataMutableGameObject> objects = new ArrayList<>();
		objects.add(created);
		objects.add(fixture.data.get(War3ID.fromString("hfoo")));
		fixture.data.remove(objects);
		assertEquals(1, listener.objectsRemovedCount);
		assertFalse(fixture.data.keySet().contains(h001));
		fixture.data.removeChangeListener(listener);
		fixture.data.createNew(War3ID.fromString("h002"), War3ID.fromString("hfoo"));
		assertEquals(1, listener.objectCreatedCount);
	}

	@Test
	public void nextEditorIdSkipsInvalidCharacters() {
		final MutableObjectDataFixture fixture = new MutableObjectDataFixture();
		assertEquals(War3ID.fromString("h000"),
				fixture.data.getNextDefaultEditorId(War3ID.fromString("h000")));
		assertEquals(War3ID.fromString("h000"),
				fixture.data.getNextDefaultEditorId(War3ID.fromString("h00/")));
		assertEquals(War3ID.fromString("h000"), MutableObjectData.getNextDefaultEditorId(
				War3ID.fromString("h000"), fixture.changeset, fixture.source));
	}

	@Test
	public void numericParsersHandleSentinelValues() {
		assertEquals(0, MutableObjectData.asInt("#VALUE!"));
		assertEquals(0, MutableObjectData.asInt(null));
		assertEquals(0, MutableObjectData.asInt(""));
		assertEquals(0, MutableObjectData.asInt("-"));
		assertEquals(0, MutableObjectData.asInt("_"));
		assertEquals(42, MutableObjectData.asInt("42"));
		assertEquals(0f, MutableObjectData.asFloat(null), 0.0001f);
		assertEquals(0f, MutableObjectData.asFloat(""), 0.0001f);
		assertEquals(0f, MutableObjectData.asFloat("-"), 0.0001f);
		assertEquals(0f, MutableObjectData.asFloat("_"), 0.0001f);
		assertEquals(1.25f, MutableObjectData.asFloat("1.25"), 0.0001f);
	}

	@Test
	public void editorMetaDataDisplayKeyCoversLevelAndRepeatBranches() {
		final MutableObjectDataFixture fixture = new MutableObjectDataFixture();
		final Element meta = (Element) fixture.meta.get("unam");
		assertEquals("Name", MutableObjectData.getEditorMetaDataDisplayKey(0, meta));
		meta.setField("data", "2");
		assertEquals("NameB", MutableObjectData.getEditorMetaDataDisplayKey(0, meta));
		meta.setField("data", "0");
		meta.setField("appendIndex", "1");
		assertEquals("Name3", MutableObjectData.getEditorMetaDataDisplayKey(4, meta));
		meta.setField("appendIndex", "");
		meta.setField("repeat", "3");
		meta.setField("index", "-1");
		assertEquals("Name2", MutableObjectData.getEditorMetaDataDisplayKey(2, meta));
		meta.setField("repeat", "12");
		assertEquals("Name02", MutableObjectData.getEditorMetaDataDisplayKey(2, meta));
	}
}
