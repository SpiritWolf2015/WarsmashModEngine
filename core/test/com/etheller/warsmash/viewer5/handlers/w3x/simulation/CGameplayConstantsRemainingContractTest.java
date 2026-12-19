package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.util.StringBundle;
import org.junit.jupiter.api.Test;

/** 职责：用扩充的内存 Misc 表验证游戏玩法常量剩余访问器、表值边界与复活成本分派。 */
public class CGameplayConstantsRemainingContractTest {

	private static CGameplayConstants constants() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final Element misc = new Element("Misc", table);
		misc.setField("DamageBonusNormal", "1.0,1.5,2.0");
		misc.setField("HeroFactorXP", "1,2,3");
		misc.setField("NeedHeroXP", "1,2,3");
		misc.setField("GrantHeroXP", "1,2,3");
		misc.setField("GrantNormalXP", "1,2,3");
		misc.setField("DissipateTime", "7");
		misc.setField("StructureDecayTime", "8");
		misc.setField("BulletDeathTime", "9");
		misc.setField("CloseEnoughRange", "10");
		misc.setField("DayHours", "16");
		misc.setField("DayLength", "17");
		misc.setField("BuildingAngle", "11");
		misc.setField("RootAngle", "12");
		misc.setField("FogFlashTime", "13");
		misc.setField("DyingRevealRadius", "14");
		misc.setField("FoggedAttackRevealRadius", "15");
		misc.setField("DefenseArmor", "0.5");
		misc.setField("DefendDeflection", "1");
		misc.setField("GlobalExperience", "0");
		misc.setField("MaxLevelHeroesDrainExp", "1");
		misc.setField("BuildingKillsGiveExp", "0");
		misc.setField("MagicImmunesResistDamage", "1");
		misc.setField("HeroExpRange", "400");
		misc.setField("MaxHeroLevel", "10");
		misc.setField("MaxUnitLevel", "5");
		misc.setField("HeroAbilityLevelSkip", "3");
		misc.setField("SummonedKillFactor", "0.25");
		misc.setField("StrAttackBonus", "1");
		misc.setField("StrHitPointBonus", "2");
		misc.setField("StrRegenBonus", "3");
		misc.setField("IntManaBonus", "4");
		misc.setField("IntRegenBonus", "5");
		misc.setField("AgiDefenseBonus", "6");
		misc.setField("AgiDefenseBase", "7");
		misc.setField("AgiMoveBonus", "8");
		misc.setField("AgiAttackSpeedBonus", "9");
		misc.setField("DropItemRange", "20");
		misc.setField("PickupItemRange", "21");
		misc.setField("GiveItemRange", "22");
		misc.setField("PawnItemRange", "23");
		misc.setField("PawnItemRate", "0.5");
		misc.setField("FollowRange", "24");
		misc.setField("StructureFollowRange", "25");
		misc.setField("FollowItemRange", "26");
		misc.setField("SpellCastRangeBuffer", "27");
		misc.setField("ReviveBaseFactor", "0.5");
		misc.setField("ReviveLevelFactor", "0.1");
		misc.setField("ReviveBaseLumberFactor", "0.3");
		misc.setField("ReviveLumberLevelFactor", "0.05");
		misc.setField("ReviveMaxFactor", "2");
		misc.setField("ReviveTimeFactor", "0.02");
		misc.setField("ReviveMaxTimeFactor", "3");
		misc.setField("HeroReviveLifeFactor", "0.4");
		misc.setField("HeroReviveManaFactor", "0.6");
		misc.setField("HeroReviveManaStart", "0.8");
		misc.setField("MinUnitSpeed", "1");
		misc.setField("MaxUnitSpeed", "2");
		misc.setField("MinBldgSpeed", "3");
		misc.setField("MaxBldgSpeed", "4");
		misc.setField("ChanceToMiss", "0.1");
		misc.setField("MissDamageReduction", "0.2");
		table.put("Misc", misc);
		return new CGameplayConstants(table);
	}

	@Test
	public void floatGettersExposeMiscTableValues() {
		final CGameplayConstants constants = constants();
		assertEquals(7f, constants.getDissipateTime(), 0.0001f);
		assertEquals(8f, constants.getStructureDecayTime(), 0.0001f);
		assertEquals(9f, constants.getBulletDeathTime(), 0.0001f);
		assertEquals(10f, constants.getCloseEnoughRange(), 0.0001f);
		assertEquals(16f, constants.getGameDayHours(), 0.0001f);
		assertEquals(17f, constants.getGameDayLength(), 0.0001f);
		assertEquals(11f, constants.getBuildingAngle(), 0.0001f);
		assertEquals(12f, constants.getRootAngle(), 0.0001f);
		assertEquals(13f, constants.getFogFlashTime(), 0.0001f);
		assertEquals(14f, constants.getDyingRevealRadius(), 0.0001f);
		assertEquals(15f, constants.getFoggedAttackRevealRadius(), 0.0001f);
		assertEquals(0.5f, constants.getDefenseArmor(), 0.0001f);
		assertEquals(20f, constants.getDropItemRange(), 0.0001f);
		assertEquals(21f, constants.getPickupItemRange(), 0.0001f);
		assertEquals(22f, constants.getGiveItemRange(), 0.0001f);
		assertEquals(23f, constants.getPawnItemRange(), 0.0001f);
		assertEquals(0.5f, constants.getPawnItemRate(), 0.0001f);
		assertEquals(24f, constants.getFollowRange(), 0.0001f);
		assertEquals(25f, constants.getStructureFollowRange(), 0.0001f);
		assertEquals(26f, constants.getFollowItemRange(), 0.0001f);
		assertEquals(27f, constants.getSpellCastRangeBuffer(), 0.0001f);
		assertEquals(0.4f, constants.getHeroReviveLifeFactor(), 0.0001f);
		assertEquals(0.6f, constants.getHeroReviveManaFactor(), 0.0001f);
		assertEquals(0.8f, constants.getHeroReviveManaStart(), 0.0001f);
	}

	@Test
	public void booleanAndAttributeGettersExposeMiscTableValues() {
		final CGameplayConstants constants = constants();
		assertTrue(constants.isDefendDeflection());
		assertFalse(constants.isGlobalExperience());
		assertTrue(constants.isMaxLevelHeroesDrainExp());
		assertFalse(constants.isBuildingKillsGiveExp());
		assertTrue(constants.isMagicImmuneResistsDamage());
		assertFalse(constants.isMagicImmuneResistsLeech());
		assertEquals(400, constants.getHeroExpRange());
		assertEquals(10, constants.getMaxHeroLevel());
		assertEquals(5, constants.getMaxUnitLevel());
		assertEquals(3, constants.getHeroAbilityLevelSkip());
		assertEquals(0.25f, constants.getSummonedKillFactor(), 0.0001f);
		assertEquals(1f, constants.getStrAttackBonus(), 0.0001f);
		assertEquals(2f, constants.getStrHitPointBonus(), 0.0001f);
		assertEquals(3f, constants.getStrRegenBonus(), 0.0001f);
		assertEquals(4f, constants.getIntManaBonus(), 0.0001f);
		assertEquals(5f, constants.getIntRegenBonus(), 0.0001f);
		assertEquals(6f, constants.getAgiDefenseBonus(), 0.0001f);
		assertEquals(7f, constants.getAgiDefenseBase(), 0.0001f);
		assertEquals(8, constants.getAgiMoveBonus());
		assertEquals(9f, constants.getAgiAttackSpeedBonus(), 0.0001f);
		assertEquals(1f, constants.getMinUnitSpeed(), 0.0001f);
		assertEquals(2f, constants.getMaxUnitSpeed(), 0.0001f);
		assertEquals(3f, constants.getMinBldgSpeed(), 0.0001f);
		assertEquals(4f, constants.getMaxBldgSpeed(), 0.0001f);
		assertEquals(0.1f, constants.getChanceToMiss(), 0.0001f);
		assertEquals(0.2f, constants.getMissDamageReduction(), 0.0001f);
	}

	@Test
	public void tableValueLookupsClampLevelAndStayAtZeroBelowOne() {
		final CGameplayConstants constants = constants();
		assertEquals(0f, constants.getHeroFactorXp(0), 0.0001f);
		assertEquals(0.01f, constants.getHeroFactorXp(1), 0.0001f);
		assertEquals(0.03f, constants.getHeroFactorXp(99), 0.0001f);
		assertEquals(0, constants.getNeedHeroXP(0));
		assertEquals(2, constants.getNeedHeroXP(2));
		assertEquals(0, constants.getNeedHeroXP(4));
		assertEquals(0, constants.getNeedHeroXP(99));
		assertEquals(0, constants.getGrantHeroXP(-1));
		assertEquals(2, constants.getGrantHeroXP(2));
		assertEquals(0, constants.getGrantHeroXP(50));
		assertEquals(0, constants.getGrantNormalXP(50));
		assertEquals(0, constants.getNeedHeroXPSum(0));
		assertEquals(6, constants.getNeedHeroXPSum(3));
		assertEquals(constants.getNeedHeroXPSum(10), constants.getNeedHeroXPSum(99));
	}

	@Test
	public void reviveCostsUseLevelFactorsAndMaximumClamp() {
		final CGameplayConstants constants = constants();
		assertEquals(50, constants.getHeroReviveGoldCost(100, 1));
		assertEquals(70, constants.getHeroReviveGoldCost(100, 3));
		assertEquals(200, constants.getHeroReviveGoldCost(100, 100));
		assertEquals(35, constants.getHeroReviveLumberCost(100, 2));
		assertEquals(200, constants.getHeroReviveLumberCost(100, 100));
		assertEquals(4, constants.getHeroReviveTime(100, 2));
		assertEquals(300, constants.getHeroReviveTime(100, 1000));
	}
}
