package com.etheller.warsmash.viewer5.handlers.w3x.simulation.util;

import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.util.StringBundle;

/** 职责：构造含 Misc 段默认数值的最小游戏数据表。 */
public class MiscDataStubFactory {
	private static final String MISC_FIELD_NAMES = "AgiAttackSpeedBonus,AgiDefenseBase,AgiDefenseBonus,AgiMoveBonus,AttackHalfAngle,AwakenBaseFactor"
			+ ",AwakenBaseLumberFactor,AwakenLevelFactor,AwakenLumberLevelFactor,AwakenMaxFactor,BoneDecayTime"
			+ ",BuildingAngle,BuildingKillsGiveExp,BulletDeathTime,CloseEnoughRange,Dawn,DayHours,DayLength"
			+ ",DecayTime,DefendDeflection,DefenseArmor,DissipateTime,DropItemRange,Dusk,DyingRevealRadius"
			+ ",EtherealDamageBonus,EtherealDamageBonusAlly,FogFlashTime,FoggedAttackRevealRadius,GiveItemRange"
			+ ",GlobalExperience,GrantHeroXP,GrantHeroXPFormulaA,GrantHeroXPFormulaB,GrantHeroXPFormulaC"
			+ ",GrantNormalXP,GrantNormalXPFormulaA,GrantNormalXPFormulaB,GrantNormalXPFormulaC,HeroAbilityLevelSkip"
			+ ",HeroAwakenLifeFactor,HeroAwakenManaFactor,HeroAwakenManaStart,HeroExpRange,HeroFactorXP"
			+ ",HeroMaxAwakenCostGold,HeroMaxAwakenCostLumber,HeroMaxReviveCostGold,HeroMaxReviveCostLumber"
			+ ",HeroMaxReviveTime,HeroReviveLifeFactor,HeroReviveManaFactor,HeroReviveManaStart,IntManaBonus"
			+ ",IntRegenBonus,MagicImmunesResistDamage,MagicImmunesResistLeech,MagicImmunesResistThorns"
			+ ",MagicImmunesResistUltimates,MaxCollisionRadius,MaxHeroLevel,MaxLevelHeroesDrainExp,MaxUnitLevel"
			+ ",NeedHeroXP,NeedHeroXPFormulaA,NeedHeroXPFormulaB,NeedHeroXPFormulaC,PawnItemRange,PawnItemRate"
			+ ",PickupItemRange,ReviveBaseFactor,ReviveBaseLumberFactor,ReviveLevelFactor,ReviveLumberLevelFactor"
			+ ",ReviveMaxFactor,ReviveMaxTimeFactor,ReviveTimeFactor,RootAngle,StrAttackBonus,StrHitPointBonus"
			+ ",StrRegenBonus,StructureDecayTime,SummonedKillFactor";

	public static DataTable create() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final Element misc = new Element("Misc", table);
		for (final String field : MISC_FIELD_NAMES.split(",")) {
			misc.setField(field, "1");
		}
		table.put("Misc", misc);
		return table;
	}
}
