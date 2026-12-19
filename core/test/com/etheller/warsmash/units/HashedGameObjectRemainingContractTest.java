package com.etheller.warsmash.units;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etheller.warsmash.util.StringBundle;

import org.junit.jupiter.api.Test;

/** 职责：验证哈希游戏对象本体的名称回退链、本地化、后缀与数值字段边界。 */
public class HashedGameObjectRemainingContractTest {

	private static FixedHashedGameObject object(final ObjectData table, final String id) {
		return new FixedHashedGameObject(id, table);
	}

	@Test
	public void nameFallsBackThroughCodeParentAndEditorFields() {
		final FixedObjectData table = new FixedObjectData(StringBundle.EMPTY);
		final FixedHashedGameObject parent = object(table, "hpea");
		parent.setField("Name", "Peasant");
		table.put("hpea", parent);
		final FixedHashedGameObject child = object(table, "hfoo");
		child.setField("code", "hpea:extra");
		assertEquals("Peasant", child.getName());
		final String[] keys = { "EditorName", "Editorname", "BuffTip", "Bufftip" };
		for (int i = 0; i < keys.length; i++) {
			final FixedHashedGameObject fallback = object(table, "hfoo" + i);
			fallback.setField(keys[i], "Fallback" + i);
			assertEquals("Fallback" + i, fallback.getName());
		}
	}

	@Test
	public void westringsAreLocalizedWordsQuotesAndUnknownNames() {
		final FixedObjectData table = new FixedObjectData(new FixedLocalizedStringBundle());
		final FixedHashedGameObject quoted = object(table, "hfoo");
		quoted.setField("Name", "WESTRING_QUOTED");
		assertEquals("Localized", quoted.getName());
		assertEquals("Localized", quoted.getField("Name"));
		final FixedHashedGameObject words = object(table, "hbar");
		words.setField("Name", "WESTRING_FIRST plain");
		assertEquals("First plain", words.getName());
		final FixedHashedGameObject unknown = object(table, "hxxx");
		assertEquals("Unknown 'hxxx'", unknown.getName());
	}

	@Test
	public void campaignProperNamesAndEditorSuffixAreApplied() {
		final FixedObjectData table = new FixedObjectData(new FixedLocalizedStringBundle());
		final FixedHashedGameObject campaign = object(table, "Hfoo");
		campaign.setField("Name", "BaseName");
		campaign.setField("campaign", "1");
		campaign.setField("Propernames", "Knight,Archer");
		assertEquals("Knight", campaign.getName());
		final FixedHashedGameObject spaced = object(table, "hbar");
		spaced.setField("Name", "Hero");
		spaced.setField("EditorSuffix", " of the East");
		assertEquals("Hero of the East", spaced.getName());
		final FixedHashedGameObject localized = object(table, "hkni");
		localized.setField("Name", "Hero");
		localized.setField("EditorSuffix", "WESTRING_SUFFIX");
		assertEquals("Hero the Brave", localized.getName());
		final FixedHashedGameObject ignored = object(table, "hpea");
		ignored.setField("Name", "Hero");
		ignored.setField("EditorSuffix", "_");
		assertEquals("Hero", ignored.getName());
	}

	@Test
	public void numericFieldHelpersClampIndexAndSwallowMalformedNumbers() {
		final FixedObjectData table = new FixedObjectData(StringBundle.EMPTY);
		final FixedHashedGameObject object = object(table, "hfoo");
		object.setField("intField", "7");
		object.setField("floatField", "2.5");
		object.setField("badField", "notANumber");
		assertEquals(7, object.getFieldWithDefaultValue("intField", -3, 4));
		assertEquals(4, object.getFieldWithDefaultValue("intField", 9, 4));
		assertEquals(4, object.getFieldWithDefaultValue("badField", 0, 4));
		assertEquals(2.5f, object.getFieldWithDefaultValue("floatField", -1, 1f), 0.0001f);
		assertEquals(1f, object.getFieldWithDefaultValue("badField", 0, 1f), 0.0001f);
		assertEquals(1f, object.getFieldWithDefaultValue("floatField", 8, 1f), 0.0001f);
	}

	@Test
	public void containerViewsAndToStringExposeDeclaredFields() {
		final FixedObjectData table = new FixedObjectData(StringBundle.EMPTY);
		final FixedHashedGameObject object = object(table, "hfoo");
		assertSame(table, object.getTable());
		assertEquals("custom_hfoo", object.getLegacyName());
		assertEquals(0, object.size());
		assertFalse(object.hasField("Name"));
		object.setField("Name", "Peasant");
		assertTrue(object.hasField("Name"));
		assertEquals(1, object.size());
		assertTrue(object.keySet().contains("Name"));
		assertEquals("Peasant", object.toString());
	}
}
