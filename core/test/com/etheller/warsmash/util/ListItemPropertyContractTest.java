package com.etheller.warsmash.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** 职责：验证 AbstractListItemProperty 的工厂分派与字符串项基础契约。 */
public class ListItemPropertyContractTest {

	@Test
	public void stringItemsAreCreatedByFactory() {
		final AbstractListItemProperty property = AbstractListItemProperty
				.createFromType("Maps\\Test.w3x", ListItemEnum.ITEM_STRING, null, null);
		assertTrue(property instanceof ListItemStringProperty);
		assertEquals("Maps\\Test.w3x", property.getRawValue());
		assertSame(ListItemEnum.ITEM_STRING, property.getItemType());
		assertEquals(0, property.compare(new ListItemStringProperty("other")));
	}

	@Test
	public void directStringItemKeepsRawValueAndType() {
		final ListItemStringProperty property = new ListItemStringProperty("abc");
		assertEquals("abc", property.getRawValue());
		assertSame(ListItemEnum.ITEM_STRING, property.getItemType());
		assertEquals(0, property.compare(property));
	}

	@Test
	public void itemTypeEnumKeepsDeclaredValues() {
		assertEquals(2, ListItemEnum.values().length);
		assertSame(ListItemEnum.ITEM_STRING, ListItemEnum.valueOf("ITEM_STRING"));
		assertSame(ListItemEnum.ITEM_MAP, ListItemEnum.valueOf("ITEM_MAP"));
		assertEquals(4, MapType.values().length);
	}
}
