package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.item.CItemTypeJass;
import org.junit.jupiter.api.Test;

/** 职责：用固定构造参数验证物品类型 23 个访问器与分类枚举句柄。 */
public class CItemTypeContractTest {

	private static CItemType itemType() {
		final List<War3ID> abilities = new ArrayList<>();
		abilities.add(War3ID.fromString("AInv"));
		final War3ID group = War3ID.fromString("cool");
		final String armor = "cloth";
		return new CItemType(abilities, group, true, 3, true, false, true, 100, 50, 4, 5, 6, 7,
				armor, 8, 9, 10, true, false, true, false, true, false, CItemTypeJass.ARTIFACT);
	}

	@Test
	public void allConstructorFieldsAreExposedByGetters() {
		final CItemType item = itemType();
		assertEquals(1, item.getAbilityList().size());
		assertEquals(War3ID.fromString("AInv"), item.getAbilityList().get(0));
		assertEquals(War3ID.fromString("cool"), item.getCooldownGroup());
		assertTrue(item.isIgnoreCooldown());
		assertEquals(3, item.getNumberOfCharges());
		assertTrue(item.isActivelyUsed());
		assertFalse(item.isPerishable());
		assertTrue(item.isUseAutomaticallyWhenAcquired());
		assertEquals(100, item.getGoldCost());
		assertEquals(50, item.getLumberCost());
		assertEquals(4, item.getStockMax());
		assertEquals(5, item.getStockReplenishInterval());
		assertEquals(6, item.getStockStartDelay());
		assertEquals(7, item.getMaxLife());
		assertEquals("cloth", item.getArmorType());
		assertEquals(8, item.getLevel());
		assertEquals(9, item.getLevelUnclassified());
		assertEquals(10, item.getPriority());
		assertTrue(item.isSellable());
		assertFalse(item.isPawnable());
		assertTrue(item.isDroppedWhenCarrierDies());
		assertFalse(item.isCanBeDropped());
		assertTrue(item.isValidTargetForTransformation());
		assertFalse(item.isIncludeAsRandomChoice());
		assertSame(CItemTypeJass.ARTIFACT, item.getItemClass());
	}

	@Test
	public void classificationEnumKeepsKeysLocalesAndDisplayNames() {
		assertEquals(13, CUnitClassification.values().length);
		assertEquals("giant", CUnitClassification.GIANT.getUnitDataKey());
		assertEquals("GiantClass", CUnitClassification.GIANT.getLocaleKey());
		assertEquals("summoned", CUnitClassification.SUMMONED.getUnitDataKey());
		assertEquals(null, CUnitClassification.SUMMONED.getLocaleKey());
		assertEquals(CUnitClassification.TAUREN, CUnitClassification.parseUnitClassification("TAUREN"));
		assertEquals(CUnitClassification.PEON, CUnitClassification.parseUnitClassification("peon"));
		assertEquals(null, CUnitClassification.parseUnitClassification("not_a_class"));
		CUnitClassification.TAUREN.setDisplayName("Tauren Display");
		assertEquals("Tauren Display", CUnitClassification.TAUREN.getDisplayName());
	}

	@Test
	public void itemClassEnumKeepsHandleIds() {
		assertEquals(9, CItemTypeJass.VALUES.length);
		assertEquals(0, CItemTypeJass.PERMANENT.getHandleId());
		assertEquals(CItemTypeJass.ANY, CItemTypeJass.VALUES[8]);
	}
}
