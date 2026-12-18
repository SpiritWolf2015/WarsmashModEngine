package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.EnumSet;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;

import org.junit.jupiter.api.Test;

/** 职责：验证剩余技能等级数据值对象的构造字段与目标集合。 */
public class LevelDataRemainingContractTest {

	private static EnumSet<CTargetType> targets() {
		return EnumSet.of(CTargetType.GROUND, CTargetType.STRUCTURE);
	}

	@Test
	public void itemLevelDataKeepFields() {
		final EnumSet<CTargetType> targets = targets();
		final CAbilityTypeItemHealLevelData heal = new CAbilityTypeItemHealLevelData(targets, 100, 8f);
		assertEquals(100, heal.getLifeToRegain());
		assertEquals(8f, heal.getCooldown(), 0.0001f);
		assertSame(targets, heal.getTargetsAllowed());
		final CAbilityTypeItemManaRegainLevelData mana = new CAbilityTypeItemManaRegainLevelData(targets, 50, 12f);
		assertEquals(50, mana.getManaToRegain());
		assertEquals(12f, mana.getCooldown(), 0.0001f);
	}

	@Test
	public void economicLevelDataKeepFields() {
		final EnumSet<CTargetType> targets = targets();
		final CAbilityTypeGoldMineLevelData gold = new CAbilityTypeGoldMineLevelData(targets, 10000, 5f, 10);
		assertEquals(10000, gold.getMaxGold());
		assertEquals(5f, gold.getMiningDuration(), 0.0001f);
		assertEquals(10, gold.getMiningCapacity());
		final CAbilityTypeCargoHoldLevelData cargo = new CAbilityTypeCargoHoldLevelData(targets, 8, 2f, 300f);
		assertEquals(8, cargo.getCargoCapcity());
		assertEquals(2f, cargo.getDuration(), 0.0001f);
		assertEquals(300f, cargo.getCastRange(), 0.0001f);
		final CAbilityTypeNeutralBuildingLevelData shop = new CAbilityTypeNeutralBuildingLevelData(targets,
				600f, 1, true, false);
		assertEquals(600f, shop.getActivationRadius(), 0.0001f);
		assertEquals(1, shop.getInteractionType());
	}

	@Test
	public void immolationAndSummonLevelDataKeepFields() {
		final EnumSet<CTargetType> targets = targets();
		final CAbilityTypeImmolationLevelData immolation = new CAbilityTypeImmolationLevelData(targets, 10f,
				20f, 3f, 250f, 50, 8f, War3ID.fromString("B000"));
		assertEquals(10f, immolation.getBufferManaRequired(), 0.0001f);
		assertEquals(20f, immolation.getDamagePerInterval(), 0.0001f);
		assertEquals(3f, immolation.getManaDrainedPerSecond(), 0.0001f);
		assertEquals(250f, immolation.getAreaOfEffect(), 0.0001f);
		assertEquals(50, immolation.getManaCost());
		assertEquals(8f, immolation.getDuration(), 0.0001f);
		assertEquals(War3ID.fromString("B000"), immolation.getBuffId());
		final CAbilityTypeSummonWaterElementalLevelData summon = new CAbilityTypeSummonWaterElementalLevelData(
				targets, 100, 700f, 10f, 1f, War3ID.fromString("hfoo"), 2, War3ID.fromString("B001"), 60f, 200f);
		assertEquals(War3ID.fromString("hfoo"), summon.getSummonUnitId());
		assertEquals(2, summon.getSummonUnitCount());
		assertEquals(War3ID.fromString("B001"), summon.getBuffId());
		assertEquals(60f, summon.getDuration(), 0.0001f);
		assertEquals(200f, summon.getAreaOfEffect(), 0.0001f);
		assertSame(targets, summon.getTargetsAllowed());
	}
}
