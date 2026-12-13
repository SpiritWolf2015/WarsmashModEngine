package com.etheller.warsmash.viewer5.handlers.w3x.ui;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** 职责：回归验证右键目标订单部件把 ordered 结果写回自身字段。 */
public class MeleeUITouchDownPart9Test {

	@Test
	public void runMarksOrderAsIssued() {
		final MeleeUITouchDownPart9 part = new MeleeUITouchDownPart9(null, false, null, false, false);
		part.run();
		assertTrue(part.ordered);
		assertFalse(part.rallied);
		assertFalse(part.attacked);
	}

	@Test
	public void runPreservesExistingFlags() {
		final MeleeUITouchDownPart9 part = new MeleeUITouchDownPart9(null, false, null, true, true);
		part.run();
		assertTrue(part.ordered);
		assertTrue(part.rallied);
		assertTrue(part.attacked);
	}
}
