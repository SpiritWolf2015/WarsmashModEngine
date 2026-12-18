package com.etheller.warsmash.units.manager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.List;

import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.units.custom.Change;
import com.etheller.warsmash.units.custom.War3ObjectDataChangeset;
import com.etheller.warsmash.util.War3ID;

import org.junit.jupiter.api.Test;

/** 职责：用内存装配验证可变游戏对象的类型化字段、变更通知、等级排序与 SLK 标签视图。 */
public class MutableGameObjectFieldContractTest {

	private static final War3ID HFOO = War3ID.fromString("hfoo");

	private static MutableObjectDataMutableGameObject standard(final MutableObjectDataFixture fixture) {
		return fixture.data.get(HFOO);
	}

	@Test
	public void stringFieldCreatesChangeAndResetsToDefaults() {
		final MutableObjectDataFixture fixture = new MutableObjectDataFixture();
		final RecordingMutableObjectDataChangeListener listener = new RecordingMutableObjectDataChangeListener();
		fixture.data.addChangeListener(listener);
		final MutableObjectDataMutableGameObject unit = standard(fixture);
		final War3ID unam = War3ID.fromString("unam");
		unit.setField(unam, 0, "Knight");
		assertTrue(unit.hasCustomField(unam, 0));
		assertTrue(unit.hasEditorData());
		assertEquals("Knight", unit.getFieldAsString(unam, 0));
		assertEquals(1, listener.textCount);
		assertEquals(HFOO, listener.lastChangedObject);
		assertEquals(1, fixture.changeset.getOriginal().size());
		unit.setField(unam, 0, "Knight");
		assertEquals(2, listener.textCount);
		unit.setField(unam, 0, "Footman");
		assertFalse(unit.hasCustomField(unam, 0));
		assertEquals("Footman", unit.getFieldAsString(unam, 0));
		assertEquals(4, listener.textCount);
	}

	@Test
	public void typedSettersDispatchToExpectedVartypes() {
		final MutableObjectDataFixture fixture = new MutableObjectDataFixture();
		final MutableObjectDataMutableGameObject unit = standard(fixture);
		final War3ID uint = War3ID.fromString("uint");
		final War3ID uboo = War3ID.fromString("uboo");
		final War3ID urea = War3ID.fromString("urea");
		final War3ID uunr = War3ID.fromString("uunr");
		unit.setField(uint, 0, 7);
		assertEquals(7, unit.getFieldAsInteger(uint, 0));
		assertEquals("7", unit.getFieldAsString(uint, 0));
		assertFalse(unit.getFieldAsBoolean(uint, 0));
		unit.setField(uboo, 0, false);
		assertFalse(unit.getFieldAsBoolean(uboo, 0));
		unit.setField(urea, 0, 2.5f);
		assertEquals(2.5f, unit.getFieldAsFloat(urea, 0), 0.0001f);
		unit.setField(uunr, 0, 3.75f);
		assertEquals(3.75f, unit.getFieldAsFloat(uunr, 0), 0.0001f);
		assertEquals(3, unit.getFieldAsInteger(uunr, 0));
		final List<Change> realChanges = unit.customUnitData.getChanges().get(urea);
		assertNotNull(realChanges);
		assertEquals(War3ObjectDataChangeset.VAR_TYPE_REAL, realChanges.get(0).getVartype());
		assertEquals(War3ObjectDataChangeset.VAR_TYPE_UNREAL,
				unit.customUnitData.getChanges().get(uunr).get(0).getVartype());
		unit.setField(uint, 0, 3);
		assertFalse(unit.hasCustomField(uint, 0));
		unit.setField(uboo, 0, true);
		assertFalse(unit.hasCustomField(uboo, 0));
		unit.setField(urea, 0, 1.5f);
		assertFalse(unit.hasCustomField(urea, 0));
	}

	@Test
	public void typedGettersRejectWrongVartypesWithEnglishReasons() {
		final MutableObjectDataFixture fixture = new MutableObjectDataFixture();
		final MutableObjectDataMutableGameObject unit = standard(fixture);
		final War3ID unam = War3ID.fromString("unam");
		final War3ID uint = War3ID.fromString("uint");
		unit.setField(unam, 0, "Knight");
		unit.setField(uint, 0, 7);
		final War3ID urea = War3ID.fromString("urea");
		unit.setField(urea, 0, 2.5f);
		try {
			unit.getFieldAsString(urea, 0);
			fail("string getter must reject a real change");
		}
		catch (final IllegalStateException e) {
			assertTrue(e.getMessage().contains("Requested string value of"));
		}
		try {
			unit.getFieldAsInteger(unam, 0);
			fail("integer getter must reject a string change");
		}
		catch (final IllegalStateException e) {
			assertTrue(e.getMessage().contains("Requested integer value of"));
		}
		try {
			unit.getFieldAsBoolean(unam, 0);
			fail("boolean getter must reject a string change");
		}
		catch (final IllegalStateException e) {
			assertTrue(e.getMessage().contains("Requested boolean value of"));
		}
		try {
			unit.getFieldAsFloat(uint, 0);
			fail("float getter must reject an int change");
		}
		catch (final IllegalStateException e) {
			assertTrue(e.getMessage().contains("Requested float value of"));
		}
	}

	@Test
	public void changesAreOrderedByLevelAndSlkTagViewsResolveMetaFields() {
		final MutableObjectDataFixture fixture = new MutableObjectDataFixture();
		final MutableObjectDataMutableGameObject unit = standard(fixture);
		final War3ID uint = War3ID.fromString("uint");
		unit.setField(uint, 3, 30);
		unit.setField(uint, 1, 10);
		unit.setField(uint, 2, 20);
		final List<Change> changes = unit.customUnitData.getChanges().get(uint);
		assertEquals(3, changes.size());
		assertEquals(1, changes.get(0).getLevel());
		assertEquals(2, changes.get(1).getLevel());
		assertEquals(3, changes.get(2).getLevel());
		assertEquals("Footman", unit.readSLKTag("Name"));
		assertEquals(3, unit.readSLKTagInt("Intval"));
		assertEquals(1.5f, unit.readSLKTagFloat("Realval"), 0.0001f);
		assertTrue(unit.readSLKTagBoolean("Boolval"));
		assertEquals("human", unit.readSLKTag("race"));
		assertEquals(100, unit.readSLKTagInt("Goldcost"));
		assertTrue(Float.isNaN(unit.readSLKTagFloat("race")));
	}

	@Test
	public void changeFlagsDispatchToNotifierCategories() {
		final MutableObjectDataFixture fixture = new MutableObjectDataFixture();
		final Element extra = new Element("alev", fixture.meta);
		extra.setField("field", "Level");
		extra.setField("index", "-1");
		extra.setField("changeFlags", "");
		extra.setField("type", "string");
		fixture.meta.put("alev", extra);
		fixture.source.get("hfoo").setField("Level", "1");
		final RecordingMutableObjectDataChangeListener listener = new RecordingMutableObjectDataChangeListener();
		fixture.data.addChangeListener(listener);
		final MutableObjectDataMutableGameObject unit = standard(fixture);
		unit.setField(War3ID.fromString("ugol"), 0, "200");
		unit.setField(War3ID.fromString("ufit"), 0, "NewIcon");
		unit.setField(War3ID.fromString("ubdg"), 0, "1");
		unit.setField(War3ID.fromString("alev"), 0, "2");
		assertEquals(1, listener.modelCount);
		assertEquals(1, listener.iconsCount);
		assertEquals(1, listener.categoriesCount);
		assertEquals(1, listener.fieldsCount);
		assertEquals(HFOO, listener.lastChangedObject);
	}
}
