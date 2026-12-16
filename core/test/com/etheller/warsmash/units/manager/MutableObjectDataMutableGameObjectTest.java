package com.etheller.warsmash.units.manager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.List;

import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.units.custom.War3ObjectDataChangeset;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.util.War3ID;

import org.junit.jupiter.api.Test;

/** 职责：用内存 SLK 表装配可变单位数据对象，断言字段往返、默认值、别名与具名监听器的回调顺序。 */
public class MutableObjectDataMutableGameObjectTest {

	private static final War3ID NAME_FIELD = War3ID.fromString("unam");
	private static final War3ID MODEL_FIELD = War3ID.fromString("umdl");
	private static final War3ID ICON_FIELD = War3ID.fromString("uico");
	private static final War3ID BUILDING_FIELD = War3ID.fromString("ubdg");
	private static final War3ID LEVEL_FIELD = War3ID.fromString("alev");
	private static final War3ID REAL_FIELD = War3ID.fromString("urel");
	private static final War3ID UNREAL_FIELD = War3ID.fromString("unrl");

	private static Element metaElement(final DataTable meta, final String id, final String changeFlags,
			final String type) {
		final Element element = new Element(id, meta);
		element.setField("field", id);
		element.setField("changeFlags", changeFlags);
		element.setField("type", type);
		element.setField("index", "-1");
		element.setField("repeat", "0");
		element.setField("appendIndex", "0");
		element.setField("data", "0");
		meta.put(id, element);
		return element;
	}

	private static DataTable metaTable() {
		final DataTable meta = new DataTable(StringBundle.EMPTY);
		metaElement(meta, "unam", "t", "string");
		metaElement(meta, "umdl", "m", "string");
		metaElement(meta, "uico", "i", "string");
		metaElement(meta, "ubdg", "", "int");
		metaElement(meta, "alev", "", "int");
		metaElement(meta, "urel", "", "real");
		metaElement(meta, "unrl", "", "unreal");
		metaElement(meta, "unsf", "", "string");
		return meta;
	}

	private static DataTable sourceTable() {
		final DataTable source = new DataTable(StringBundle.EMPTY);
		final Element footman = new Element("hfoo", source);
		footman.setField("Name", "Footman");
		footman.setField("EditorSuffix", "");
		footman.setField("unam", "Footman");
		footman.setField("umdl", "units\\footman\\footman.mdx");
		footman.setField("uico", "icon.blp");
		footman.setField("ubdg", "0");
		footman.setField("alev", "0");
		footman.setField("urel", "0");
		footman.setField("unrl", "0");
		footman.setField("unsf", "");
		footman.setField("code", "hfoo");
		footman.setField("race", "human");
		footman.setField("ratio", "1.25");
		footman.setField("badFloat", "not-a-number");
		source.put("hfoo", footman);
		return source;
	}

	private static MutableObjectData manager(final DataTable source, final DataTable meta,
			final War3ObjectDataChangeset changeset) {
		return new MutableObjectData(null, MutableObjectDataWorldEditorDataType.UNITS, source, meta, changeset);
	}

	@Test
	public void standardObjectReadsSlkDefaultsAndAliases() {
		final DataTable source = sourceTable();
		final MutableObjectData data = manager(source, metaTable(), new War3ObjectDataChangeset());
		final MutableObjectDataMutableGameObject object = data.get(War3ID.fromString("hfoo"));
		assertSame(data, object.outer);
		assertEquals(War3ID.fromString("hfoo"), object.getAlias());
		assertEquals(War3ID.fromString("hfoo"), object.getCode());
		assertFalse(object.isCustom());
		assertFalse(object.hasEditorData());
		assertFalse(object.hasCustomField(NAME_FIELD, 0));
		assertEquals("Footman", object.getFieldAsString(NAME_FIELD, 0));
		assertEquals(0, object.getFieldAsInteger(BUILDING_FIELD, 0));
		assertFalse(object.getFieldAsBoolean(BUILDING_FIELD, 0));
		assertEquals(0f, object.getFieldAsFloat(REAL_FIELD, 0));
		assertEquals("Footman", object.getName());
		assertEquals("custom_hfoo", object.getLegacyName());
		assertEquals("hfoo (Footman)", MutableObjectData.getDisplayAsRawDataName(object));
		assertEquals("Footman", object.readSLKTag("unam"));
		assertEquals("human", object.readSLKTag("race"));
		assertEquals(0, object.readSLKTagInt("ubdg"));
		assertFalse(object.readSLKTagBoolean("missing"));
		assertEquals(1.25f, object.readSLKTagFloat("ratio"));
		assertTrue(Float.isNaN(object.readSLKTagFloat("badFloat")));
		assertSame(object, data.get(War3ID.fromString("hfoo")));
	}

	@Test
	public void setFieldWritesTypedChangesAndFiresCategorizedCallbacks() {
		final MutableObjectData data = manager(sourceTable(), metaTable(), new War3ObjectDataChangeset());
		final MutableObjectDataChangeListenerRecorder recorder = new MutableObjectDataChangeListenerRecorder();
		data.addChangeListener(recorder);
		final MutableObjectDataMutableGameObject object = data.get(War3ID.fromString("hfoo"));

		object.setField(NAME_FIELD, 0, "Knight");
		object.setField(MODEL_FIELD, 0, "knight.mdx");
		object.setField(ICON_FIELD, 0, "knight.blp");
		object.setField(BUILDING_FIELD, 0, 1);
		object.setField(LEVEL_FIELD, 0, 2);
		object.setField(REAL_FIELD, 0, 1.5f);
		object.setField(UNREAL_FIELD, 0, 2.5f);
		object.setField(NAME_FIELD, 1, "Level Two");

		assertEquals(6, recorder.getEventCount());
		assertEquals("text:hfoo", recorder.getEvent(0));
		assertEquals("model:hfoo", recorder.getEvent(1));
		assertEquals("icons:hfoo", recorder.getEvent(2));
		assertEquals("categories:hfoo", recorder.getEvent(3));
		assertEquals("fields:hfoo", recorder.getEvent(4));
		assertEquals("text:hfoo", recorder.getEvent(5));
		assertTrue(object.hasEditorData());
		assertTrue(object.hasCustomField(NAME_FIELD, 0));
		assertEquals("Knight", object.getFieldAsString(NAME_FIELD, 0));
		assertEquals("Level Two", object.getFieldAsString(NAME_FIELD, 1));
		assertEquals("Footman", object.getFieldAsString(NAME_FIELD, 2));
		assertEquals("1", object.getFieldAsString(BUILDING_FIELD, 0));
		assertEquals(1, object.getFieldAsInteger(BUILDING_FIELD, 0));
		assertEquals(1.5f, object.getFieldAsFloat(REAL_FIELD, 0));
		assertEquals(2, object.getFieldAsInteger(UNREAL_FIELD, 0));
		assertEquals("Knight", object.getName());
		assertEquals(1, data.getEditorData().getOriginal().size());
	}

	@Test
	public void resetToSlkDefaultsRemovesChangesAndRepeatedEvents() {
		final MutableObjectData data = manager(sourceTable(), metaTable(), new War3ObjectDataChangeset());
		final MutableObjectDataChangeListenerRecorder recorder = new MutableObjectDataChangeListenerRecorder();
		data.addChangeListener(recorder);
		final MutableObjectDataMutableGameObject object = data.get(War3ID.fromString("hfoo"));

		object.setField(NAME_FIELD, 0, "Knight");
		assertEquals(1, recorder.getEventCount());
		object.setField(NAME_FIELD, 0, "Footman");
		assertEquals(3, recorder.getEventCount());
		assertEquals("text:hfoo", recorder.getEvent(1));
		assertEquals("text:hfoo", recorder.getEvent(2));
		assertFalse(object.hasCustomField(NAME_FIELD, 0));
		assertEquals("Footman", object.getFieldAsString(NAME_FIELD, 0));

		object.resetFieldToDefaults(NAME_FIELD, 0);
		assertEquals(3, recorder.getEventCount());
		object.setField(BUILDING_FIELD, 0, true);
		assertEquals(4, recorder.getEventCount());
		assertEquals("categories:hfoo", recorder.getEvent(3));
		assertTrue(object.getFieldAsBoolean(BUILDING_FIELD, 0));
	}

	@Test
	public void wrongVartypeRequestsFailWithReasons() {
		final MutableObjectData data = manager(sourceTable(), metaTable(), new War3ObjectDataChangeset());
		final MutableObjectDataMutableGameObject object = data.get(War3ID.fromString("hfoo"));
		object.setField(REAL_FIELD, 0, 1.5f);
		try {
			object.getFieldAsString(REAL_FIELD, 0);
			fail("IllegalStateException expected");
		}
		catch (final IllegalStateException error) {
			assertTrue(error.getMessage().contains("was not a string"));
		}
		try {
			object.getFieldAsBoolean(REAL_FIELD, 0);
			fail("IllegalStateException expected");
		}
		catch (final IllegalStateException error) {
			assertTrue(error.getMessage().contains("was not a bool"));
		}
		object.setField(NAME_FIELD, 0, "Knight");
		try {
			object.getFieldAsInteger(NAME_FIELD, 0);
			fail("IllegalStateException expected");
		}
		catch (final IllegalStateException error) {
			assertTrue(error.getMessage().contains("was not an int"));
		}
		try {
			object.getFieldAsFloat(NAME_FIELD, 0);
			fail("IllegalStateException expected");
		}
		catch (final IllegalStateException error) {
			assertTrue(error.getMessage().contains("was not a float"));
		}
	}

	@Test
	public void createAndRemoveCustomObjectsNotifyNamedListeners() {
		final MutableObjectData data = manager(sourceTable(), metaTable(), new War3ObjectDataChangeset());
		final MutableObjectDataChangeListenerRecorder recorder = new MutableObjectDataChangeListenerRecorder();
		data.addChangeListener(recorder);
		assertTrue(data.keySet().contains(War3ID.fromString("hfoo")));
		final MutableObjectDataMutableGameObject created = data.createNew(War3ID.fromString("u000"),
				War3ID.fromString("hfoo"));
		assertEquals(1, recorder.getEventCount());
		assertEquals("created:u000", recorder.getEvent(0));
		assertEquals(War3ID.fromString("u000"), created.getAlias());
		assertEquals(War3ID.fromString("hfoo"), created.getCode());
		assertTrue(created.isCustom());
		assertTrue(data.keySet().contains(War3ID.fromString("u000")));
		assertEquals("Footman", created.getFieldAsString(NAME_FIELD, 0));

		data.remove(War3ID.fromString("u000"));
		assertEquals("removed:u000", recorder.getEvent(1));
		assertFalse(data.keySet().contains(War3ID.fromString("u000")));

		final MutableObjectDataMutableGameObject first = data.createNew(War3ID.fromString("u001"),
				War3ID.fromString("hfoo"));
		final MutableObjectDataMutableGameObject second = data.createNew(War3ID.fromString("u002"),
				War3ID.fromString("hfoo"));
		final List<MutableObjectDataMutableGameObject> objects = new ArrayList<>();
		objects.add(first);
		objects.add(second);
		data.remove(objects);
		assertEquals("removedMany:2", recorder.getEvent(recorder.getEventCount() - 1));
		assertFalse(data.keySet().contains(War3ID.fromString("u002")));
	}

	@Test
	public void dropCacheAndIdHelpersKeepObservedContracts() {
		final MutableObjectData data = manager(sourceTable(), metaTable(), new War3ObjectDataChangeset());
		final MutableObjectDataMutableGameObject cached = data.get(War3ID.fromString("hfoo"));
		data.dropCachesHack();
		assertNotSame(cached, data.get(War3ID.fromString("hfoo")));
		assertEquals(War3ID.fromString("u000"), data.getNextDefaultEditorId(War3ID.fromString("u000")));
		assertEquals(31, MutableObjectData.asInt("31"));
		assertEquals(0, MutableObjectData.asInt("#VALUE!"));
		assertEquals(0, MutableObjectData.asInt(null));
		assertEquals(0, MutableObjectData.asInt("-"));
		assertEquals(2.5f, MutableObjectData.asFloat("2.5"));
		assertEquals(0f, MutableObjectData.asFloat("_"));
		assertEquals(0f, MutableObjectData.asFloat(null));
	}
}
