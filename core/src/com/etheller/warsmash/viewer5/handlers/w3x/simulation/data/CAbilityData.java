package com.etheller.warsmash.viewer5.handlers.w3x.simulation.data;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.etheller.warsmash.units.GameObject;
import com.etheller.warsmash.units.ObjectData;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityGenericDoNothing;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.item.CAbilityItemHeal;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.item.CAbilityItemManaRegain;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.CAbilityType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.CAbilityTypeDefinition;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbilityFields;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionAcolyteHarvest;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionBlight;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionBlightedGoldMine;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionCargoHold;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionCargoHoldBurrow;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionCargoHoldEntangledMine;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionCarrionSwarmDummy;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionChannelTest;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionColdArrows;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionDrop;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionEngineeringUpgrade;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionGoldMine;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionGoldMineOverlayed;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionHarvest;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionHarvestLumber;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionHumanRepair;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionImmolation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionInventory;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionInvulnerable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionItemAttackBonus;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionItemDefenseBonus;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionItemHeal;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionItemLifeBonus;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionItemManaRegain;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionItemPermanentStatGain;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionItemStatBonus;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionLoad;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionNeutralBuilding;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionPhoenixFire;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionRally;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionRepair;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionReturnResources;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionRoot;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionShopPurchaseItem;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionShopSharing;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionSpellBase;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionStandDown;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.CAbilityTypeDefinitionWispHarvest;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.jass.CAbilityTypeJassDefinition;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.AbilityBuilderConfiguration;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.AbilityBuilderParserUtil;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CAbilityData {
	private static final Logger LOGGER = LogManager.getLogger(CAbilityData.class);


	private final ObjectData abilityData;
	private Map<War3ID, CAbilityType<?>> aliasToAbilityType = new HashMap<>();
	private final Map<War3ID, CAbilityTypeDefinition> codeToAbilityTypeDefinition = new HashMap<>();

	public CAbilityData(final ObjectData abilityData) {
		this.abilityData = abilityData;
		this.aliasToAbilityType = new HashMap<>();
		registerCodes();
	}

	private void registerCodes() {
		// ----Human----
		// Paladin:
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AHhb"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryHolyLight()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AHds"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryDivineShield()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AHre"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryResurrect()));
		// Archmage
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AHwe"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactorySummonWaterElemental()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AHbz"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryBlizzard()));
		// AHab（辉煌光环）由 abilityBehaviors/auras.json 注册，不在此重复登记
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AHmt"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryMassTeleport()));
		// 山丘之王：
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AHtb"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactory_CAbilityThunderBolt()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AHtc"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryThunderClap()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("ANfb"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactory_CAbilityThunderBolt()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AHav"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryAvatar()));
		// 血魔法师：
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Apxf"), new CAbilityTypeDefinitionPhoenixFire());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AHpx"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactory_CAbilitySummonPhoenix()));

		// ----Orc----
		// 先知
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AOfs"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryFarSight()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AOsf"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactory_CAbilityFeralSpirit()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AOcl"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactory_CAbilityChainLightning()));

		// 牛头人酋长
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AOws"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactory_CAbilityWarStomp()));

		// 暗影猎手
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AOwd"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactorySerpentWard()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AOvd"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryBigBadVoodoo()));

		// Burrow:
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Abun"), new CAbilityTypeDefinitionCargoHoldBurrow());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Astd"), new CAbilityTypeDefinitionStandDown());

		// ----暗夜精灵----
		// Keeper
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AEfn"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactory_CAbilityForceOfNature()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AEer"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryEntanglingRoots()));

		// 恶魔猎手：
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AEim"), new CAbilityTypeDefinitionImmolation());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AEmb"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactory_CAbilityManaBurn()));

		// 月之女祭司
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AEst"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactory_CAbilitySummonOwlScout()));

		// Warden
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AEbl"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactory_CAbilityBlink()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AEsv"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactorySpiritOfVengeance()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AEfk"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryFanOfKnives()));

		// ----Undead----
		// 巫妖
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AUfn"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryFrostNova()));
		// 死亡骑士
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AUdc"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactory_CAbilityDeathCoil()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AUdp"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactory_CAbilityDeathPact()));

		// Light
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AUdr"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactory_CAbilityDarkRitual()));

		// 被缠绕的金矿：
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Aenc"),
				new CAbilityTypeDefinitionCargoHoldEntangledMine());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Aent"), new CAbilityTypeDefinitionSpellBase(
				new CAbilityDataFactory_CAbilityEntangleGoldMine()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Aegm"), new CAbilityTypeDefinitionSpellBase(
				new CAbilityDataFactory_CAbilityEntangledMine()));

		// Ancients:
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Aeat"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactory_CAbilityEatTree()));

		// 月亮井
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Ambt"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactory_CAbilityMoonWell()));
		// 按资产 SLK 移植的 B 级范围技能（近似接线，边界见各类注释）
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AEtq"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryTranquility()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AHdr"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactorySiphonMana()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("ANab"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryAcidBomb()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("ANdh"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryDrunkenHaze()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("ANhs"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryHealingSpray()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("ANst"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryStampede()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("ANfl"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryForkedLightning()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AUls"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryLocustSwarm()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("ANeg"),
				new CAbilityTypeDefinitionEngineeringUpgrade());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("ANef"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryStormEarthAndFire()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AOmi"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryMirrorImage()));
		// 按资产 SLK 移植的 C 级引导范围技能（近似接线，边界见各类注释）
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AEsf"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryStarfall()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AUdd"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryDeathAndDecay()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("ANrf"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryRainOfFire()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AUan"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryAnimateDead()));
		// ----Neutral----
		// 阿克蒙德：
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("ANfd"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryFingerOfDeath()));
		// 恐惧魔王 / 炼金术士：
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("ANdc"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryDarkConversion()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("ANtm"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryTransmute()));
		// 熊猫酒仙：
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("ANbf"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryBreathOfFire()));
		// 火焰领主：
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("ANlm"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryLavaSpawn()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("ANvc"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryVolcano()));
		// 黑暗游侠：
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("ANch"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactory_CAbilityCharm()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AIco"), // 物品命令
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactory_CAbilityCharm()));
		// Tinker
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("ANcs"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactory_CAbilityClusterRockets()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("ANfy"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactory_CAbilityFactory()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("ANsy"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactory_CAbilityPocketFactory()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Asds"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactory_CAbilityKaboom()));

		// Beastmaster
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("ANsg"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactory_CAbilitySummonGrizzly()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("ANsq"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactory_CAbilitySummonQuilbeast()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("ANsw"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactory_CAbilitySummonHawk()));

		registerAutocastArrowCodes();
		registerOrbEffectCodes();
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Agld"), new CAbilityTypeDefinitionGoldMine());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Agl2"), new CAbilityTypeDefinitionGoldMineOverlayed());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Abgm"), new CAbilityTypeDefinitionBlightedGoldMine());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Abli"), new CAbilityTypeDefinitionBlight());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Aaha"), new CAbilityTypeDefinitionAcolyteHarvest());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Artn"), new CAbilityTypeDefinitionReturnResources());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Ahar"), new CAbilityTypeDefinitionHarvest());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Awha"), new CAbilityTypeDefinitionWispHarvest());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Ahrl"), new CAbilityTypeDefinitionHarvestLumber());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("ANcl"), new CAbilityTypeDefinitionChannelTest());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AUcs"), new CAbilityTypeDefinitionCarrionSwarmDummy());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AInv"), new CAbilityTypeDefinitionInventory());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Arep"), new CAbilityTypeDefinitionHumanRepair());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Aren"), new CAbilityTypeDefinitionRepair());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Arst"), new CAbilityTypeDefinitionRepair());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Avul"), new CAbilityTypeDefinitionInvulnerable());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Apit"), new CAbilityTypeDefinitionShopPurchaseItem());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Aneu"), new CAbilityTypeDefinitionNeutralBuilding());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Aall"), new CAbilityTypeDefinitionShopSharing());
		// this.codeToAbilityTypeDefinition.put(War3ID.fromString("Acoi"), new
		// CAbilityTypeDefinitionCoupleInstant());
		this.codeToAbilityTypeDefinition.put(CAbilityItemHeal.CODE, new CAbilityTypeDefinitionItemHeal());
		this.codeToAbilityTypeDefinition.put(CAbilityItemManaRegain.CODE, new CAbilityTypeDefinitionItemManaRegain());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AIat"), new CAbilityTypeDefinitionItemAttackBonus());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AIab"), new CAbilityTypeDefinitionItemStatBonus());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AIim"),
				new CAbilityTypeDefinitionItemPermanentStatGain());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AIsm"),
				new CAbilityTypeDefinitionItemPermanentStatGain());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AIam"),
				new CAbilityTypeDefinitionItemPermanentStatGain());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AIxm"),
				new CAbilityTypeDefinitionItemPermanentStatGain());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AIde"), new CAbilityTypeDefinitionItemDefenseBonus());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AIml"), new CAbilityTypeDefinitionItemLifeBonus());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AImm"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactory_CAbilityItemManaBonus()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AIfs"), new CAbilityTypeDefinitionSpellBase(
				new CAbilityDataFactory_CAbilityItemFigurineSummon()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AImi"), new CAbilityTypeDefinitionSpellBase(
				new CAbilityDataFactory_CAbilityItemPermanentLifeGain()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AIem"), new CAbilityTypeDefinitionSpellBase(
				new CAbilityDataFactory_CAbilityItemExperienceGain()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AIgo"), new CAbilityTypeDefinitionSpellBase(
				new CAbilityDataFactory_CAbilityItemChestOfGold()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AIlm"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactory_CAbilityItemLevelGain()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Acar"), new CAbilityTypeDefinitionCargoHold());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Aloa"), new CAbilityTypeDefinitionLoad());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Adro"), new CAbilityTypeDefinitionDrop());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Adri"), new CAbilityTypeDefinitionSpellBase(
				new CAbilityDataFactory_CAbilityDropInstant()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Aroo"), new CAbilityTypeDefinitionRoot());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("ARal"), new CAbilityTypeDefinitionRally());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("Awrp"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactory_CAbilityWayGate()));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AOww"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactory_CAbilityWhirlWind()));

		LOGGER.error("========================================================================");
		LOGGER.error("Starting to load ability builder");
		LOGGER.error("========================================================================");

		if (true) {
			AbilityBuilderParserUtil
					.loadAbilityBuilderFiles(new CAbilityDataAbilityBuilderFileListener(this));
		}

		LOGGER.error("========================================================================");
		LOGGER.error("registered abilities");
		LOGGER.error("========================================================================");

	}


	/** 单独登记自动施法箭族，避免 registerCodes() 超过 200 有效行红线；不同箭类由各自的指令 id 区分。 */
	private void registerAutocastArrowCodes() {
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AHca"), new CAbilityTypeDefinitionColdArrows());
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AHfa"),
				new CAbilityTypeDefinitionColdArrows(OrderIds.flamingarrows, OrderIds.unflamingarrows,
						OrderIds.flamingarrowstarg));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("AEpa"),
				new CAbilityTypeDefinitionColdArrows(OrderIds.poisonarrows, OrderIds.unpoisonarrows,
						OrderIds.poisonarrowstarg));
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("ANba"),
				new CAbilityTypeDefinitionColdArrows(OrderIds.blackarrowon, OrderIds.blackarrowoff,
						OrderIds.blackarrow));
	}

	/** 单独登记法球效果族，避免 registerCodes() 超过 200 有效行红线；ANbs 为黑暗之球的击杀召唤被动。 */
	private void registerOrbEffectCodes() {
		this.codeToAbilityTypeDefinition.put(War3ID.fromString("ANbs"),
				new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryBlackArrowSummon()));
	}

	public void registerJassType(final War3ID war3id, final CAbilityTypeJassDefinition whichAbilityType) {
		this.codeToAbilityTypeDefinition.put(war3id, whichAbilityType);
	}

	public void registerAbilityBuilderType(final War3ID war3id, final AbilityBuilderConfiguration configuration) {
		this.codeToAbilityTypeDefinition.put(war3id, configuration.createDefinition());
	}

	public void registerAbilityBuilderDefinition(final War3ID war3id,
			final CAbilityTypeDefinition definition) {
		this.codeToAbilityTypeDefinition.put(war3id, definition);
	}

	/** 返回按基 code 登记的能力类型定义的只读视图，供审计与回归单测取用；不暴露可写入口，不改变既有分派语义。 */
	public Map<War3ID, CAbilityTypeDefinition> getRegisteredCodeDefinitions() {
		return Collections.unmodifiableMap(this.codeToAbilityTypeDefinition);
	}

	public CAbilityType<?> getAbilityType(final War3ID alias) {
		CAbilityType<?> abilityType = this.aliasToAbilityType.get(alias);
		if (abilityType == null) {
			final GameObject gameObject = this.abilityData.get(alias);
			if (gameObject == null) {
				return null;
			}
			final War3ID code = War3ID.fromString(gameObject.readSLKTag("code"));
			final CAbilityTypeDefinition abilityTypeDefinition = this.codeToAbilityTypeDefinition.get(code);
			if (abilityTypeDefinition != null) {
				abilityType = abilityTypeDefinition.createAbilityType(alias, gameObject);
				this.aliasToAbilityType.put(alias, abilityType);
			}
		}
		return abilityType;
	}

	public int getHeroRequiredLevel(final CSimulation game, final War3ID alias, final int currentLevelOfAbility) {
		// 待办：这里也许该用 CAbilityType，以免查哈希表而直接做
		// 快速符号表解析。
		// (i.e. like all other fields of CAbilityType). For now I didn't bother because
		// 我当时只想先让它跑起来。
		final GameObject mutableGameObject = this.abilityData.get(alias);
		int levelSkip = mutableGameObject.getFieldAsInteger(AbilityFields.REQUIRED_LEVEL_SKIP, 0);
		if (levelSkip == 0) {
			levelSkip = game.getGameplayConstants().getHeroAbilityLevelSkip();
		}
		final int baseRequiredLevel = mutableGameObject.getFieldAsInteger(AbilityFields.REQUIRED_LEVEL, 0);
		return baseRequiredLevel + (currentLevelOfAbility * levelSkip);
	}

	public CAbility createAbility(final War3ID abilityId, final int handleId) {
		final CAbilityType<?> abilityType = getAbilityType(abilityId);
		if (abilityType != null) {
			return abilityType.createAbility(handleId);
		}
		return new CAbilityGenericDoNothing(abilityId, abilityId, handleId);
	}
}
