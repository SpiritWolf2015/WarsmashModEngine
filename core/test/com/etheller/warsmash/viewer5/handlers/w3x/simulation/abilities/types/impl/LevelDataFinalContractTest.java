package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CDefenseType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;
import org.junit.jupiter.api.Test;

/** 职责：验证最后一批技能等级数据值对象的构造字段、目标集合与集合字段。 */
public class LevelDataFinalContractTest {

	private static EnumSet<CTargetType> targets() {
		return EnumSet.of(CTargetType.GROUND, CTargetType.STRUCTURE);
	}

	@Test
	public void coupleInstantAndRootLevelDataKeepFields() {
		final War3ID resulting = War3ID.fromString("hfoo");
		final War3ID partner = War3ID.fromString("hpea");
		final CAbilityTypeCoupleInstantLevelData couple = new CAbilityTypeCoupleInstantLevelData(targets(),
				resulting, partner, true, 500f, 200f, 100, 50);
		assertEquals(resulting, couple.getResultingUnitTypeId());
		assertEquals(partner, couple.getPartnerUnitTypeId());
		assertTrue(couple.isMoveToPartner());
		assertEquals(500f, couple.getCastRange(), 0.0001f);
		assertEquals(200f, couple.getArea(), 0.0001f);
		assertEquals(100, couple.getGoldCost());
		assertEquals(50, couple.getLumberCost());
		final CAbilityTypeRootLevelData root = new CAbilityTypeRootLevelData(targets(), 3, 5, false,
				CDefenseType.FORT, 2.5f, 1.5f);
		assertEquals(3, root.getRootedWeaponsAttackBits());
		assertEquals(5, root.getUprootedWeaponsAttackBits());
		assertFalse(root.isRootedTurning());
		assertSame(CDefenseType.FORT, root.getUprootedDefenseType());
		assertEquals(2.5f, root.getDuration(), 0.0001f);
		assertEquals(1.5f, root.getOffDuration(), 0.0001f);
	}

	@Test
	public void repairPhoenixAndInventoryLevelDataKeepFields() {
		final CAbilityTypeHumanRepairLevelData repair = new CAbilityTypeHumanRepairLevelData(targets(), 100f,
				0.5f, 0.25f, 1.5f, 2.5f, 300f);
		assertEquals(100f, repair.getNavalRangeBonus(), 0.0001f);
		assertEquals(0.5f, repair.getPowerBuildCostRatio(), 0.0001f);
		assertEquals(0.25f, repair.getPowerBuildTimeRatio(), 0.0001f);
		assertEquals(1.5f, repair.getRepairCostRatio(), 0.0001f);
		assertEquals(2.5f, repair.getRepairTimeRatio(), 0.0001f);
		assertEquals(300f, repair.getCastRange(), 0.0001f);
		final CAbilityTypePhoenixFireLevelData phoenix = new CAbilityTypePhoenixFireLevelData(targets(), 10f,
				2f, 150f, 5f, 8f);
		assertEquals(10f, phoenix.getInitialDamage(), 0.0001f);
		assertEquals(2f, phoenix.getDamagePerSecond(), 0.0001f);
		assertEquals(150f, phoenix.getAreaOfEffect(), 0.0001f);
		assertEquals(5f, phoenix.getCooldown(), 0.0001f);
		assertEquals(8f, phoenix.getDuration(), 0.0001f);
		final CAbilityTypeInventoryLevelData inventory = new CAbilityTypeInventoryLevelData(targets(), true,
				false, true, false, 6);
		assertTrue(inventory.isCanDropItems());
		assertFalse(inventory.isCanGetItems());
		assertTrue(inventory.isCanUseItems());
		assertFalse(inventory.isDropItemsOnDeath());
		assertEquals(6, inventory.getItemCapacity());
	}

	@Test
	public void harvestFamilyLevelDataKeepFields() {
		final CAbilityTypeHarvestLevelData harvest = new CAbilityTypeHarvestLevelData(targets(), 5, 10, 20,
				300f, 2f);
		assertEquals(5, harvest.getDamageToTree());
		assertEquals(10, harvest.getGoldCapacity());
		assertEquals(20, harvest.getLumberCapacity());
		assertEquals(300f, harvest.getCastRange(), 0.0001f);
		assertEquals(2f, harvest.getDuration(), 0.0001f);
		final CAbilityTypeWispHarvestLevelData wisp = new CAbilityTypeWispHarvestLevelData(targets(), 3, 40f,
				200f, 4f);
		assertEquals(3, wisp.getLumberPerInterval());
		assertEquals(40f, wisp.getArtAttachmentHeight(), 0.0001f);
		assertEquals(200f, wisp.getCastRange(), 0.0001f);
		assertEquals(4f, wisp.getDuration(), 0.0001f);
		final CAbilityTypeHarvestLumberLevelData lumber = new CAbilityTypeHarvestLumberLevelData(targets(), 7,
				15, 250f, 6f);
		assertEquals(7, lumber.getDamageToTree());
		assertEquals(15, lumber.getLumberCapacity());
		assertEquals(250f, lumber.getCastRange(), 0.0001f);
		assertEquals(6f, lumber.getDuration(), 0.0001f);
		final CAbilityTypeAcolyteHarvestLevelData acolyte = new CAbilityTypeAcolyteHarvestLevelData(targets(),
				350f, 9f);
		assertEquals(350f, acolyte.getCastRange(), 0.0001f);
		assertEquals(9f, acolyte.getDuration(), 0.0001f);
	}

	@Test
	public void mineAndBlightLevelDataKeepFields() {
		final CAbilityTypeBlightedGoldMineLevelData mine = new CAbilityTypeBlightedGoldMineLevelData(targets(),
				10, 5f, 5, 100f);
		assertEquals(10, mine.getGoldPerInterval());
		assertEquals(5f, mine.getIntervalDuration(), 0.0001f);
		assertEquals(5, mine.getMaxNumberOfMiners());
		assertEquals(100f, mine.getRadiusOfMiningRing(), 0.0001f);
		final CAbilityTypeBlightLevelData blight = new CAbilityTypeBlightLevelData(targets(), true, 20f, 300f, 4f);
		assertTrue(blight.isCreatesBlight());
		assertEquals(20f, blight.getExpansionAmount(), 0.0001f);
		assertEquals(300f, blight.getAreaOfEffect(), 0.0001f);
		assertEquals(4f, blight.getGameSecondsPerBlightExpansion(), 0.0001f);
	}

	@Test
	public void itemStatLoadAndReturnLevelDataKeepFields() {
		final CAbilityTypeItemStatBonusLevelData stats = new CAbilityTypeItemStatBonusLevelData(targets(), 3, 4, 5);
		assertEquals(3, stats.getStrength());
		assertEquals(4, stats.getAgility());
		assertEquals(5, stats.getIntelligence());
		final CAbilityTypeReturnResourcesLevelData returns = new CAbilityTypeReturnResourcesLevelData(targets(),
				true, false);
		assertTrue(returns.isAcceptsGold());
		assertFalse(returns.isAcceptsLumber());
		final Set<War3ID> allowed = new HashSet<>();
		allowed.add(War3ID.fromString("hfoo"));
		final CAbilityTypeLoadLevelData load = new CAbilityTypeLoadLevelData(targets(), 400f, allowed);
		assertEquals(400f, load.getCastRange(), 0.0001f);
		assertSame(allowed, load.getAllowedUnitTypes());
		final CAbilityTypeCargoHoldBurrowLevelData burrow = new CAbilityTypeCargoHoldBurrowLevelData(targets(), 8,
				2f, 300f);
		assertEquals(8, burrow.getCargoCapcity());
	}
}
