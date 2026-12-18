package com.etheller.warsmash.viewer5.handlers.w3x;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** 职责：验证地形变体常量表与动画次级标签枚举的固定映射与分派结果。 */
public class StaticConstantsContractTest {

	@Test
	public void cliffVariationTablesKeepFixedMappings() {
		assertEquals(1, Variations.CLIFF_VARS.get("AAAB").intValue());
		assertEquals(0, Variations.CLIFF_VARS.get("AABC").intValue());
		assertEquals(2, Variations.CLIFF_VARS.get("ABBA").intValue());
		assertTrue(Variations.CLIFF_VARS.containsKey("ACCC"));
		assertEquals(2, Variations.CITY_CLIFF_VARS.get("CACA").intValue());
		assertEquals(3, Variations.CITY_CLIFF_VARS.get("CCAA").intValue());
		assertEquals(1, Variations.CITY_CLIFF_VARS.get("CACC").intValue());
	}

	@Test
	public void cliffVariationDispatchUsesTableBounds() {
		assertEquals(0, Variations.getCliffVariation("Cliffs", "AAAB", 0));
		assertEquals(1, Variations.getCliffVariation("Cliffs", "AAAB", 5));
		assertEquals(0, Variations.getCliffVariation("Cliffs", "AABC", 3));
		assertEquals(2, Variations.getCliffVariation("CityCliffs", "CACA", 5));
		assertEquals(1, Variations.getCliffVariation("anythingElse", "CACA", 4));
	}

	@Test
	public void secondaryTagCountsAndHandlesAreStable() {
		assertEquals(53, SecondaryTag.VALUES.length);
		assertSame(SecondaryTag.FIRST, SecondaryTag.fromCount(1));
		assertSame(SecondaryTag.SECOND, SecondaryTag.fromCount(2));
		assertSame(SecondaryTag.THIRD, SecondaryTag.fromCount(3));
		assertSame(SecondaryTag.FOURTH, SecondaryTag.fromCount(4));
		assertSame(SecondaryTag.FIFTH, SecondaryTag.fromCount(5));
		assertNull(SecondaryTag.fromCount(0));
		assertNull(SecondaryTag.fromCount(6));
		assertEquals(0, SecondaryTag.ALTERNATE.getHandleId());
		assertEquals(SecondaryTag.UPGRADE.ordinal(), SecondaryTag.UPGRADE.getHandleId());
		assertSame(SecondaryTag.READY, SecondaryTag.valueOf("READY"));
	}
}
