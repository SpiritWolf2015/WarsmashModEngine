package com.etheller.warsmash.units;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** 职责：验证空游戏对象实现的固定字段值与空集合契约。 */
public class GameObjectAnonContractTest {

	@Test
	public void everyAccessorReturnsItsDeclaredEmptyValue() {
		final GameObjectAnon701 object = new GameObjectAnon701();
		assertEquals("<No data>", object.getName());
		assertEquals("0000", object.getId());
		assertEquals("custom_0000", object.getLegacyName());
		assertNull(object.getTable());
		assertTrue(object.keySet().isEmpty());
		assertEquals(0, object.getFieldValue("anything"));
		assertEquals(0, object.getFieldValue("anything", 3));
		assertEquals(0f, object.getFieldFloatValue("anything"), 0.0001f);
		assertEquals(0f, object.getFieldFloatValue("anything", 3), 0.0001f);
		assertEquals("", object.getField("anything"));
		assertEquals("", object.getField("anything", 3));
		assertTrue(object.getFieldAsList("anything").isEmpty());
		assertTrue(object.getFieldAsList("anything", null).isEmpty());
	}

	@Test
	public void mutatorsAreNoOps() {
		final GameObjectAnon701 object = new GameObjectAnon701();
		object.setField("anything", "value");
		object.setField("slk", "anything", "value");
		object.setField("slk", "anything", "value", 2);
		object.clearFieldList("slk", "anything");
		assertEquals("", object.getField("anything"));
		assertTrue(object.keySet().isEmpty());
	}
}
