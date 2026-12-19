package com.etheller.warsmash.viewer5.handlers.w3x.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

/** 职责：验证菜单光标状态枚举的动画名与特殊空值。 */
public class MenuCursorStateContractTest {

	@Test
	public void everyStateExposesItsDeclaredAnimationName() {
		assertEquals(12, MenuCursorState.values().length);
		assertEquals("Normal", MenuCursorState.NORMAL.getAnimationName());
		assertEquals("Scroll Down Left", MenuCursorState.SCROLL_DOWN_LEFT.getAnimationName());
		assertEquals("Scroll Up Right", MenuCursorState.SCROLL_UP_RIGHT.getAnimationName());
		assertEquals("Select", MenuCursorState.SELECT.getAnimationName());
		assertEquals("HoldItem", MenuCursorState.HOLD_ITEM.getAnimationName());
		assertNull(MenuCursorState.TARGET_CURSOR.getAnimationName());
		assertSame(MenuCursorState.NORMAL, MenuCursorState.valueOf("NORMAL"));
	}
}
