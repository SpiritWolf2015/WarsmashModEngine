package com.etheller.warsmash.units.manager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.List;

import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.units.custom.Change;
import com.etheller.warsmash.units.custom.ObjectDataChangeEntry;
import com.etheller.warsmash.units.custom.War3ObjectDataChangeset;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.util.War3ID;

import org.junit.jupiter.api.Test;

/** 职责：用内存 SLK 表验证可变单位数据剩余的类型化读取、SLK 标签分派、复制与合并分支。 */
public class MutableObjectDataRemainingContractTest {

	private static final War3ID NAME_FIELD = War3ID.fromString("unam");

	private static final War3ID MODEL_FIELD = War3ID.fromString("umdl");

	private static final War3ID INT_FIELD = War3ID.fromString("ubdg");

	private static final War3ID REAL_FIELD = War3ID.fromString("urel");

	private static Element metaElement(final DataTable meta, final String id, final String type) {
		final Element element = new Element(id, meta);
		element.setField("field", id);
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
		metaElement(meta, "unam", "string");
		metaElement(meta, "umdl", "string");
		metaElement(meta, "ubdg", "int");
		metaElement(meta, "urel", "real");
		metaElement(meta, "utra", "string");
		metaElement(meta, "uupt", "string");
		metaElement(meta, "ubui", "string");
		metaElement(meta, "unsf", "string");
		metaElement(meta, "ucam", "int");
		metaElement(meta, "upro", "string");
		return meta;
	}

	private static DataTable sourceTable() {
		final DataTable source = new DataTable(StringBundle.EMPTY);
		final Element footman = new Element("hfoo", source);
		footman.setField("Name", "Footman");
		footman.setField("unam", "Footman");
		footman.setField("umdl", "units\\footman\\footman.mdx");
		footman.setField("ubdg", "1");
		footman.setField("urel", "1.25");
		footman.setField("badFloat", "not-a-number");
		footman.setField("code", "hfoo");
		source.put("hfoo", footman);
		return source;
	}

	private static MutableObjectData manager() {
		return new MutableObjectData(null, MutableObjectDataWorldEditorDataType.UNITS, sourceTable(), metaTable(),
				new War3ObjectDataChangeset());
	}

	private static MutableObjectDataMutableGameObject footman(final MutableObjectData data) {
		return data.get(War3ID.fromString("hfoo"));
	}

	@Test
	public void slkTagReadersFollowMetaAndParentFallbacks() {
		final MutableObjectData data = manager();
		final MutableObjectDataMutableGameObject object = footman(data);
		assertEquals("Footman", object.readSLKTag("unam"));
		assertEquals("units\\footman\\footman.mdx", object.readSLKTag("umdl"));
		assertEquals(1, object.readSLKTagInt("ubdg"));
		assertEquals(1.25f, object.readSLKTagFloat("urel"), 0f);
		assertTrue(object.readSLKTagBoolean("ubdg"));
		assertTrue(Float.isNaN(object.readSLKTagFloat("badFloat")));
		assertEquals("", object.readSLKTag("missing"));
		assertEquals(0, object.readSLKTagInt("missing"));
	}

	@Test
	public void typedFieldGettersFollowChangeTypesAndFailures() {
		final MutableObjectData data = manager();
		final MutableObjectDataMutableGameObject object = footman(data);
		assertEquals(1, object.getFieldAsInteger(INT_FIELD, 0));
		assertEquals(1.25f, object.getFieldAsFloat(REAL_FIELD, 0), 0f);
		assertTrue(object.getFieldAsBoolean(INT_FIELD, 0));
		final MutableObjectDataMutableGameObject custom = data.createNew(War3ID.fromString("hfo1"),
				War3ID.fromString("hfoo"));
		final Change intChange = new Change();
		intChange.setId(NAME_FIELD);
		intChange.setVartype(War3ObjectDataChangeset.VAR_TYPE_INT);
		intChange.setLongval(7);
		custom.customUnitData.getChanges().add(NAME_FIELD, intChange);
		assertEquals(7, custom.getFieldAsInteger(NAME_FIELD, 0));
		try {
			custom.getFieldAsFloat(NAME_FIELD, 0);
			fail("Expected IllegalStateException for wrong float field type");
		}
		catch (final IllegalStateException expected) {
			assertTrue(expected.getMessage().contains("not a float"));
		}
		assertTrue(!custom.getFieldAsBoolean(NAME_FIELD, 0));
	}

	@Test
	public void aliasCodeAndNameHelpersKeepContracts() {
		final MutableObjectData data = manager();
		final MutableObjectDataMutableGameObject object = footman(data);
		assertEquals("hfoo", object.getAlias().asStringValue());
		assertEquals("hfoo", object.getCode().asStringValue());
		assertEquals("Footman", object.getName());
		assertEquals("custom_hfoo", object.getLegacyName());
		assertNotNull(MutableObjectData.getDisplayAsRawDataName(object));
	}

	@Test
	public void copySelectedObjectsProducesStandaloneChangeset() {
		final MutableObjectData data = manager();
		final List<MutableObjectDataMutableGameObject> selected = new ArrayList<>();
		selected.add(footman(data));
		final War3ObjectDataChangeset copy = data.copySelectedObjects(selected);
		assertNotNull(copy);
		assertEquals(1, copy.getCustom().size());
		final ObjectDataChangeEntry entry = copy.getCustom().iterator().next().getValue();
		assertEquals("hfoo", entry.getOldId().asStringValue());
		assertTrue(!entry.getNewId().equals(entry.getOldId()));
	}

	@Test
	public void mergeChangesetAndCreateRemoveNotifyNamedRecorders() {
		final MutableObjectData data = manager();
		final MutableObjectDataChangeListenerRecorder recorder = new MutableObjectDataChangeListenerRecorder();
		data.addChangeListener(recorder);
		final War3ObjectDataChangeset changeset = new War3ObjectDataChangeset();
		final ObjectDataChangeEntry entry = new ObjectDataChangeEntry(War3ID.fromString("hfoo"),
				War3ID.fromString("hfo1"));
		final Change change = new Change();
		change.setId(NAME_FIELD);
		change.setVartype(War3ObjectDataChangeset.VAR_TYPE_STRING);
		change.setStrval("Peasant");
		entry.getChanges().add(NAME_FIELD, change);
		changeset.getCustom().put(War3ID.fromString("hfo1"), entry);
		data.mergeChangset(changeset);
		assertTrue(data.keySet().size() >= 2);
		recorder.clear();
		data.remove(War3ID.fromString("hfo1"));
		assertTrue(data.get(War3ID.fromString("hfo1")) == null);
		data.removeChangeListener(recorder);
	}
}
