package com.etheller.warsmash.viewer5.handlers.w3x.simulation.data;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.etheller.warsmash.units.GameObject;
import com.etheller.warsmash.units.ObjectData;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.MovementType;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingGrid;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CGameplayConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitClassification;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitTypeRequirement;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUpgradeType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.HandleIdAllocator;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityAttack;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityMove;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.GetAbilityByRawcodeVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.autocast.CAutocastAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.CAbilityHumanBuild;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.CAbilityNagaBuild;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.CAbilityNightElfBuild;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.CAbilityOrcBuild;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.CAbilityUndeadBuild;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.CLevelingAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.hero.CAbilityHero;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.hero.CPrimaryAttribute;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.inventory.CAbilityInventory;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.item.shop.CAbilitySellItems;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.queue.CAbilityQueue;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.queue.CAbilityRally;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.queue.CAbilityReviveHero;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.upgrade.CAbilityUpgrade;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CRegenType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CWeaponType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttack;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttackInstant;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttackMissile;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttackMissileBounce;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttackMissileLine;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttackMissileSplash;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttackNormal;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.SimulationRenderController;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CUnitData {
	private static final Logger LOGGER = LogManager.getLogger(CUnitData.class);

	private static final String MANA_INITIAL_AMOUNT = "mana0"; // 由 'umpi' 替换而来
	private static final String MANA_MAXIMUM = "manaN"; // 由 'umpm' 替换而来
	private static final String MANA_REGEN = "regenMana"; // 由 'umpr' 替换而来
	private static final String HIT_POINT_MAXIMUM = "HP"; // 由 'uhpm' 替换而来
	private static final String HIT_POINT_REGEN = "regenHP"; // 由 'uhpr' 替换而来
	private static final String HIT_POINT_REGEN_TYPE = "regenType"; // 由 'uhrt' 替换而来
	private static final String MOVEMENT_SPEED_BASE = "spd"; // 由 'umvs' 替换而来
	private static final String PROPULSION_WINDOW = "propWin"; // 由 'uprw' 替换而来
	private static final String TURN_RATE = "turnRate"; // 由 'umvr' 替换而来
	private static final String IS_BLDG = "isbldg"; // 由 'ubdg' 替换而来
	private static final String NAME = "Name"; // 由 'unam' 替换而来
	private static final String PROPER_NAMES = "Propernames"; // 由 'upro' 替换而来
	private static final String PROPER_NAMES_COUNT = "nameCount"; // 由 'upru' 替换而来
	private static final String PROJECTILE_LAUNCH_X = "launchX"; // 由 'ulpx' 替换而来
	private static final String PROJECTILE_LAUNCH_Y = "launchY"; // 由 'ulpy' 替换而来
	private static final String PROJECTILE_LAUNCH_Z = "launchZ"; // 由 'ulpz' 替换而来
	private static final String ATTACKS_ENABLED = "weapsOn"; // 由 'uaen' 替换而来
	private static final String ATTACK1_BACKSWING_POINT = "backSw1"; // 由 'ubs1' 替换而来
	private static final String ATTACK1_DAMAGE_POINT = "dmgpt1"; // 由 'udp1' 替换而来
	private static final String ATTACK1_AREA_OF_EFFECT_FULL_DMG = "Farea1"; // 由 'ua1f' 替换而来
	private static final String ATTACK1_AREA_OF_EFFECT_HALF_DMG = "Harea1"; // 由 'ua1h' 替换而来
	private static final String ATTACK1_AREA_OF_EFFECT_QUARTER_DMG = "Qarea1"; // 由 'ua1q' 替换而来
	private static final String ATTACK1_AREA_OF_EFFECT_TARGETS = "splashTargs1"; // 由 'ua1p' 替换而来
	private static final String ATTACK1_ATTACK_TYPE = "atkType1"; // 由 'ua1t' 替换而来
	private static final String ATTACK1_COOLDOWN = "cool1"; // 由 'ua1c' 替换而来
	private static final String ATTACK1_DMG_BASE = "dmgplus1"; // 由 'ua1b' 替换而来
	private static final String ATTACK1_DAMAGE_FACTOR_HALF = "Hfact1"; // 由 'uhd1' 替换而来
	private static final String ATTACK1_DAMAGE_FACTOR_QUARTER = "Qfact1"; // 由 'uqd1' 替换而来
	private static final String ATTACK1_DAMAGE_LOSS_FACTOR = "damageLoss1"; // 由 'udl1' 替换而来
	private static final String ATTACK1_DMG_DICE = "dice1"; // 由 'ua1d' 替换而来
	private static final String ATTACK1_DMG_SIDES_PER_DIE = "sides1"; // 由 'ua1s' 替换而来
	private static final String ATTACK1_DMG_SPILL_DIST = "spillDist1"; // 由 'usd1' 替换而来
	private static final String ATTACK1_DMG_SPILL_RADIUS = "spillRadius1"; // 由 'usr1' 替换而来
	private static final String ATTACK1_DMG_UPGRADE_AMT = "dmgUp1"; // 由 'udu1' 替换而来
	private static final String ATTACK1_TARGET_COUNT = "targCount1"; // 由 'utc1' 替换而来
	private static final String ATTACK1_PROJECTILE_ARC = "Missilearc"; // 由 'uma1' 替换而来
	private static final String ATTACK1_MISSILE_ART = "Missileart"; // 由 'ua1m' 替换而来
	private static final String ATTACK1_PROJECTILE_HOMING_ENABLED = "MissileHoming"; // 由 'umh1' 替换而来
	private static final String ATTACK1_PROJECTILE_SPEED = "Missilespeed"; // 由 'ua1z' 替换而来
	private static final String ATTACK1_RANGE = "rangeN1"; // 由 'ua1r' 替换而来
	private static final String ATTACK1_RANGE_MOTION_BUFFER = "RngBuff1"; // 由 'urb1' 替换而来
	private static final String ATTACK1_SHOW_UI = "showUI1"; // 由 'uwu1' 替换而来
	private static final String ATTACK1_TARGETS_ALLOWED = "targs1"; // 由 'ua1g' 替换而来
	private static final String ATTACK1_WEAPON_SOUND = "weapType1"; // 由 'ucs1' 替换而来
	private static final String ATTACK1_WEAPON_TYPE = "weapTp1"; // 由 'ua1w' 替换而来

	private static final String ATTACK2_BACKSWING_POINT = "backSw2"; // 由 'ubs2' 替换而来
	private static final String ATTACK2_DAMAGE_POINT = "dmgpt2"; // 由 'udp2' 替换而来
	private static final String ATTACK2_AREA_OF_EFFECT_FULL_DMG = "Farea2"; // 由 'ua2f' 替换而来
	private static final String ATTACK2_AREA_OF_EFFECT_HALF_DMG = "Harea2"; // 由 'ua2h' 替换而来
	private static final String ATTACK2_AREA_OF_EFFECT_QUARTER_DMG = "Qarea2"; // 由 'ua2q' 替换而来
	private static final String ATTACK2_AREA_OF_EFFECT_TARGETS = "splashTargs2"; // 由 'ua2p' 替换而来
	private static final String ATTACK2_ATTACK_TYPE = "atkType2"; // 由 'ua2t' 替换而来
	private static final String ATTACK2_COOLDOWN = "cool2"; // 由 'ua2c' 替换而来
	private static final String ATTACK2_DMG_BASE = "dmgplus2"; // 由 'ua2b' 替换而来
	private static final String ATTACK2_DAMAGE_FACTOR_HALF = "Hfact2"; // 由 'uhd2' 替换而来
	private static final String ATTACK2_DAMAGE_FACTOR_QUARTER = "Qfact2"; // 由 'uqd2' 替换而来
	private static final String ATTACK2_DAMAGE_LOSS_FACTOR = "damageLoss2"; // 由 'udl2' 替换而来
	private static final String ATTACK2_DMG_DICE = "dice2"; // 由 'ua2d' 替换而来
	private static final String ATTACK2_DMG_SIDES_PER_DIE = "sides2"; // 由 'ua2s' 替换而来
	private static final String ATTACK2_DMG_SPILL_DIST = "spillDist2"; // 由 'usd2' 替换而来
	private static final String ATTACK2_DMG_SPILL_RADIUS = "spillRadius2"; // 由 'usr2' 替换而来
	private static final String ATTACK2_DMG_UPGRADE_AMT = "dmgUp2"; // 由 'udu2' 替换而来
	private static final String ATTACK2_TARGET_COUNT = "targCount2"; // 由 'utc2' 替换而来
	private static final String ATTACK2_PROJECTILE_ARC = "Missilearc"; // 由 'uma2' 替换而来
	private static final String ATTACK2_MISSILE_ART = "Missileart"; // 由 'ua2m' 替换而来
	private static final String ATTACK2_PROJECTILE_HOMING_ENABLED = "MissileHoming"; // 由 'umh2' 替换而来
	private static final String ATTACK2_PROJECTILE_SPEED = "Missilespeed"; // 由 'ua2z' 替换而来
	private static final String ATTACK2_RANGE = "rangeN2"; // 由 'ua2r' 替换而来
	private static final String ATTACK2_RANGE_MOTION_BUFFER = "RngBuff2"; // 由 'urb2' 替换而来
	private static final String ATTACK2_SHOW_UI = "showUI2"; // 由 'uwu2' 替换而来
	private static final String ATTACK2_TARGETS_ALLOWED = "targs2"; // 由 'ua2g' 替换而来
	private static final String ATTACK2_WEAPON_SOUND = "weapType2"; // 由 'ucs2' 替换而来
	private static final String ATTACK2_WEAPON_TYPE = "weapTp2"; // 由 'ua2w' 替换而来

	private static final String CAST_BACKSWING_POINT = "castbsw"; // 由 'ucbs' 替换而来
	private static final String CAST_POINT = "castpt"; // 由 'ucpt' 替换而来

	private static final String ACQUISITION_RANGE = "acquire"; // 由 'uacq' 替换而来
	private static final String MINIMUM_ATTACK_RANGE = "minRange"; // 由 'uamn' 替换而来

	private static final String PROJECTILE_IMPACT_Z = "impactZ"; // 由 'uimz' 替换而来

	private static final String DEATH_TYPE = "deathType"; // 由 'udea' 替换而来
	private static final String ARMOR_TYPE = "armor"; // 由 'uarm' 替换而来

	private static final String DEFENSE = "def"; // 由 'udef' 替换而来
	private static final String DEFENSE_TYPE = "defType"; // 由 'udty' 替换而来
	private static final String DEFENSE_UPGRADE_BONUS = "defUp"; // 由 'udup' 替换而来
	private static final String MOVE_HEIGHT = "moveHeight"; // 由 'umvh' 替换而来
	private static final String MOVE_TYPE = "movetp"; // 由 'umvt' 替换而来
	private static final String COLLISION_SIZE = "collision"; // 由 'ucol' 替换而来
	private static final String CLASSIFICATION = "type"; // 由 'utyp' 替换而来
	private static final String DEATH_TIME = "death"; // 由 'udtm' 替换而来
	private static final String TARGETED_AS = "targType"; // 由 'utar' 替换而来

	private static final String ABILITIES_DEFAULT_AUTO = "auto"; // 由 'uabi' 替换而来
	private static final String ABILITIES_NORMAL = "abilList"; // 由 'uabi' 替换而来
	private static final String ABILITIES_HERO = "heroAbilList"; // 由 'uhab' 替换而来

	private static final String STRUCTURES_BUILT = "Builds"; // 由 'ubui' 替换而来
	private static final String UNITS_TRAINED = "Trains"; // 由 'utra' 替换而来
	private static final String RESEARCHES_AVAILABLE = "Researches"; // 由 'ures' 替换而来
	private static final String UPGRADES_USED = "upgrades"; // 由 'upgr' 替换而来
	private static final String UPGRADES_TO = "Upgrade"; // 由 'uupt' 替换而来
	private static final String ITEMS_SOLD = "Sellitems"; // 由 'usei' 替换而来
	private static final String ITEMS_MADE = "Makeitems"; // 由 'umki' 替换而来
	private static final String REVIVES_HEROES = "Revive"; // 由 'urev' 替换而来
	private static final String UNIT_RACE = "race"; // 由 'urac' 替换而来

	private static final String REQUIRES = "Requires"; // 由 'ureq' 替换而来
	private static final String REQUIRES_AMOUNT = "Requiresamount"; // 由 'urqa' 替换而来
	private static final String REQUIRES_TIER_COUNT = "Requirescount"; // 由 'urqc' 替换而来
	// 由 'urq1'、'urq3'、'urq7' 替换而来
	private static final String[] REQUIRES_TIER_X = { "Requires1", "Requires2", "Requires3", "Requires4"
			, "Requires5", "Requires6", "Requires7", "Requires8", "Requires9" };

	private static final String GOLD_COST = "goldcost"; // 由 'ugol' 替换而来
	private static final String LUMBER_COST = "lumbercost"; // 由 'ulum' 替换而来
	private static final String BUILD_TIME = "bldtm"; // 由 'ubld' 替换而来
	private static final String FOOD_USED = "fused"; // 由 'ufoo' 替换而来
	private static final String FOOD_MADE = "fmade"; // 由 'ufma' 替换而来
	private static final String GOLD_REPAIR_COST = "goldRep";
	private static final String LUMBER_REPAIR_COST = "lumberRep";
	private static final String REPAIR_TIME = "reptm";

	private static final String REQUIRE_PLACE = "requirePlace"; // 由 'upar' 替换而来
	private static final String PREVENT_PLACE = "preventPlace"; // 由 'upap' 替换而来

	private static final String UNIT_LEVEL = "level"; // 由 'ulev' 替换而来

	private static final String STR = "STR"; // 由 'ustr' 替换而来
	private static final String STR_PLUS = "STRplus"; // 由 'ustp' 替换而来
	private static final String AGI = "AGI"; // 由 'uagi' 替换而来
	private static final String AGI_PLUS = "AGIplus"; // 由 'uagp' 替换而来
	private static final String INT = "INT"; // 由 'uint' 替换而来
	private static final String INT_PLUS = "INTplus"; // 由 'uinp' 替换而来
	private static final String PRIMARY_ATTRIBUTE = "Primary"; // 由 'upra' 替换而来

	private static final String CAN_FLEE = "canFlee"; // 由 'ufle' 替换而来
	private static final String PRIORITY = "prio"; // 由 'upri' 替换而来

	private static final String POINT_VALUE = "points"; // 由 'upoi' 替换而来

	private static final String CAN_BE_BUILT_ON_THEM = "isBuildOn"; // 由 'uibo' 替换而来
	private static final String CAN_BUILD_ON_ME = "canBuildOn"; // 由 'ucbo' 替换而来

	private static final String SIGHT_RADIUS_DAY = "sight"; // 由 'usid' 替换而来
	private static final String SIGHT_RADIUS_NIGHT = "nsight"; // 由 'usin' 替换而来
	private static final String EXTENDED_LOS = "fatLOS"; // 由 'ulos' 替换而来

	private static final String GOLD_BOUNTY_AWARDED_BASE = "bountyplus"; // 由 'ubba' 替换而来
	private static final String GOLD_BOUNTY_AWARDED_DICE = "bountydice"; // 由 'ubdi' 替换而来
	private static final String GOLD_BOUNTY_AWARDED_SIDES = "bountysides"; // 由 'ubsi' 替换而来

	private static final String LUMBER_BOUNTY_AWARDED_BASE = "lumberbountyplus"; // 由 'ulba' 替换而来
	private static final String LUMBER_BOUNTY_AWARDED_DICE = "lumberbountydice"; // 由 'ulbd' 替换而来
	private static final String LUMBER_BOUNTY_AWARDED_SIDES = "lumberbountysides"; // 由 'ulbs' 替换而来

	private static final String NEUTRAL_BUILDING_SHOW_ICON = "nbmmIcon";

	private final CGameplayConstants gameplayConstants;
	private final ObjectData unitData;
	final Map<War3ID, CUnitType> unitIdToUnitType = new HashMap<>();
	final Map<String, War3ID> jassLegacyNameToUnitId = new HashMap<>();
	private final CAbilityData abilityData;
	final CUpgradeData upgradeData;
	private final SimulationRenderController simulationRenderController;

	public CUnitData(final CGameplayConstants gameplayConstants, final ObjectData unitData,
			final CAbilityData abilityData, final CUpgradeData upgradeData,
			final SimulationRenderController simulationRenderController) {
		this.gameplayConstants = gameplayConstants;
		this.unitData = unitData;
		this.abilityData = abilityData;
		this.upgradeData = upgradeData;
		this.simulationRenderController = simulationRenderController;
	}

	public CUnit create(final CSimulation simulation, final int playerIndex, final War3ID typeId, final float x,
			final float y, final float facing, final BufferedImage buildingPathingPixelMap,
			final HandleIdAllocator handleIdAllocator) {
		final GameObject unitType = this.unitData.get(typeId.asStringValue());
		final int handleId = handleIdAllocator.createId();

		final CUnitType unitTypeInstance = getUnitTypeInstance(typeId, buildingPathingPixelMap, unitType);
		final int life = unitTypeInstance.getMaxLife();
		final float lifeRegen = unitTypeInstance.getLifeRegen();
		final int manaInitial = unitTypeInstance.getManaInitial();
		final int manaMaximum = unitTypeInstance.getManaMaximum();
		final int speed = unitTypeInstance.getSpeed();

		final CUnit unit = new CUnit(handleId, playerIndex, x, y, life, typeId, facing, manaInitial, life, lifeRegen,
				manaMaximum, speed, unitTypeInstance);
		return unit;
	}

	public void applyPlayerUpgradesToUnit(final CSimulation simulation, final int playerIndex,
			final CUnitType unitTypeInstance, final CUnit unit) {
		final CPlayer player = simulation.getPlayer(playerIndex);
		for (final War3ID upgradeId : unitTypeInstance.getUpgradesUsed()) {
			final int techtreeUnlocked = player.getTechtreeUnlocked(upgradeId);
			if (techtreeUnlocked > 0) {
				final CUpgradeType upgradeType = this.upgradeData.getType(upgradeId);
				if (upgradeType != null) {
					upgradeType.apply(simulation, unit, techtreeUnlocked);
				}
			}
		}
	}

	public void unapplyPlayerUpgradesToUnit(final CSimulation simulation, final int playerIndex,
			final CUnitType unitTypeInstance, final CUnit unit) {
		final CPlayer player = simulation.getPlayer(playerIndex);
		for (final War3ID upgradeId : unitTypeInstance.getUpgradesUsed()) {
			final int techtreeUnlocked = player.getTechtreeUnlocked(upgradeId);
			if (techtreeUnlocked > 0) {
				final CUpgradeType upgradeType = this.upgradeData.getType(upgradeId);
				if (upgradeType != null) {
					upgradeType.unapply(simulation, unit, techtreeUnlocked);
				}
			}
		}
	}

	public void addDefaultAbilitiesToUnit(final CSimulation simulation, final HandleIdAllocator handleIdAllocator,
			final CUnitType unitTypeInstance, final boolean resetMana, final int manaInitial, final int speed,
			final CUnit unit) {
		if (speed > 0) {
			unit.add(simulation, new CAbilityMove(handleIdAllocator.createId()));
		}
		final List<CUnitAttack> unitSpecificAttacks = new ArrayList<>();
		for (final CUnitAttack attack : unitTypeInstance.getAttacks()) {
			unitSpecificAttacks.add(attack.copy());
		}
		unit.setUnitSpecificAttacks(unitSpecificAttacks);
		unit.setUnitSpecificCurrentAttacks(
				getEnabledAttacks(unitSpecificAttacks, unitTypeInstance.getAttacksEnabled()));
		if (!unit.getCurrentAttacks().isEmpty()) {
			unit.add(simulation, new CAbilityAttack(handleIdAllocator.createId()));
		}
		final List<War3ID> structuresBuilt = unitTypeInstance.getStructuresBuilt();
		if (!structuresBuilt.isEmpty()) {
						{
				final Object _sw109 = unitTypeInstance.getRace();
					if ((((Enum<?>) _sw109).name().equals("ORC"))) {

										unit.add(simulation, new CAbilityOrcBuild(handleIdAllocator.createId(), structuresBuilt));


					} else if ((((Enum<?>) _sw109).name().equals("HUMAN"))) {

										unit.add(simulation, new CAbilityHumanBuild(handleIdAllocator.createId(), structuresBuilt));


					} else if ((((Enum<?>) _sw109).name().equals("UNDEAD"))) {

										unit.add(simulation, new CAbilityUndeadBuild(handleIdAllocator.createId(), structuresBuilt));


					} else if ((((Enum<?>) _sw109).name().equals("NIGHTELF"))) {

										unit.add(simulation, new CAbilityNightElfBuild(handleIdAllocator.createId(), structuresBuilt));


					} else if ((((Enum<?>) _sw109).name().equals("NAGA"))) {

										unit.add(simulation, new CAbilityNagaBuild(handleIdAllocator.createId(), structuresBuilt));


					} else if ((((Enum<?>) _sw109).name().equals("CREEPS")) || (((Enum<?>) _sw109).name().equals("CRITTERS")) || (((Enum<?>) _sw109).name().equals("DEMON")) || (((Enum<?>) _sw109).name().equals("OTHER"))) {

										unit.add(simulation, new CAbilityOrcBuild(handleIdAllocator.createId(), structuresBuilt));


					}
			}
		}
		final List<War3ID> unitsTrained = unitTypeInstance.getUnitsTrained();
		final List<War3ID> researchesAvailable = unitTypeInstance.getResearchesAvailable();
		final List<War3ID> upgradesTo = unitTypeInstance.getUpgradesTo();
		final List<War3ID> itemsSold = unitTypeInstance.getItemsSold();
		final List<War3ID> itemsMade = unitTypeInstance.getItemsMade();
		if (!unitsTrained.isEmpty() || !researchesAvailable.isEmpty()) {
			unit.add(simulation, new CAbilityQueue(handleIdAllocator.createId(), unitsTrained, researchesAvailable));
		}
		if (!upgradesTo.isEmpty()) {
			unit.add(simulation, new CAbilityUpgrade(handleIdAllocator.createId(), upgradesTo));
		}
		if (!itemsSold.isEmpty()) {
			unit.add(simulation, new CAbilitySellItems(handleIdAllocator.createId(), itemsSold));
		}
		if (!itemsMade.isEmpty()) {
			unit.add(simulation, new CAbilitySellItems(handleIdAllocator.createId(), itemsMade));
		}
		if (unitTypeInstance.isRevivesHeroes()) {
			unit.add(simulation, new CAbilityReviveHero(handleIdAllocator.createId()));
		}
		if (!unitsTrained.isEmpty() || unitTypeInstance.isRevivesHeroes()) {
			unit.add(simulation, new CAbilityRally(handleIdAllocator.createId()));
		}
		if (unitTypeInstance.isHero()) {
			final List<War3ID> heroAbilityList = unitTypeInstance.getHeroAbilityList();
			unit.add(simulation, new CAbilityHero(handleIdAllocator.createId(), heroAbilityList));
			// 按英雄数据调整数值后重置初始魔法值
			unit.setMana(manaInitial);
		}
		for (final War3ID ability : unitTypeInstance.getAbilityList()) {
			final CLevelingAbility existingAbility = unit
					.getAbility(GetAbilityByRawcodeVisitor.getInstance().reset(ability));
			if ((existingAbility == null) || !existingAbility.isPermanent()) {
				final CAbility createAbility = this.abilityData.createAbility(ability, handleIdAllocator.createId());
				if (createAbility != null) {
					unit.add(simulation, createAbility);
				}
				if (ability.equals(unitTypeInstance.getDefaultAutocastAbility())
						&& (createAbility instanceof CAutocastAbility)) {
					((CAutocastAbility) createAbility).setAutoCastOn(unit, true);
				}
			} else {
				if (ability.equals(unitTypeInstance.getDefaultAutocastAbility())
						&& (existingAbility instanceof CAutocastAbility)) {
					((CAutocastAbility) existingAbility).setAutoCastOn(unit, true);
				}
			}
		}

		if (unitTypeInstance.isHero() && simulation.isMapReignOfChaos()
				&& (unit.getFirstAbilityOfType(CAbilityInventory.class) == null)) {
			unit.add(simulation,
					simulation.getAbilityData().createAbility(War3ID.fromString("AInv"), handleIdAllocator.createId()));
		}
	}

	public void addMissingDefaultAbilitiesToUnit(final CSimulation simulation,
			final HandleIdAllocator handleIdAllocator, final CUnitType unitTypeInstance, final boolean resetMana,
			final int manaInitial, final int speed, final CUnit unit) {
		final CAbilityMove preMove = unit.getFirstAbilityOfType(CAbilityMove.class);
		if ((speed > 0) && (preMove == null)) {
			unit.add(simulation, new CAbilityMove(handleIdAllocator.createId()));
		}
		if ((speed <= 0) && (preMove != null)) {
			unit.remove(simulation, preMove);
		}
		final List<CUnitAttack> unitSpecificAttacks = new ArrayList<>();
		for (final CUnitAttack attack : unitTypeInstance.getAttacks()) {
			unitSpecificAttacks.add(attack.copy());
		}
		unit.setUnitSpecificAttacks(unitSpecificAttacks);
		unit.setUnitSpecificCurrentAttacks(
				getEnabledAttacks(unitSpecificAttacks, unitTypeInstance.getAttacksEnabled()));
		final CAbilityAttack preAttack = unit.getFirstAbilityOfType(CAbilityAttack.class);
		if (!unit.getCurrentAttacks().isEmpty() && (preAttack == null)) {
			unit.add(simulation, new CAbilityAttack(handleIdAllocator.createId()));
		}
		final List<War3ID> structuresBuilt = unitTypeInstance.getStructuresBuilt();
		if (!structuresBuilt.isEmpty()) {
						{
				final Object _sw108 = unitTypeInstance.getRace();
					if ((((Enum<?>) _sw108).name().equals("ORC"))) {

										unit.add(simulation, new CAbilityOrcBuild(handleIdAllocator.createId(), structuresBuilt));


					} else if ((((Enum<?>) _sw108).name().equals("HUMAN"))) {

										unit.add(simulation, new CAbilityHumanBuild(handleIdAllocator.createId(), structuresBuilt));


					} else if ((((Enum<?>) _sw108).name().equals("UNDEAD"))) {

										unit.add(simulation, new CAbilityUndeadBuild(handleIdAllocator.createId(), structuresBuilt));


					} else if ((((Enum<?>) _sw108).name().equals("NIGHTELF"))) {

										unit.add(simulation, new CAbilityNightElfBuild(handleIdAllocator.createId(), structuresBuilt));


					} else if ((((Enum<?>) _sw108).name().equals("NAGA"))) {

										unit.add(simulation, new CAbilityNagaBuild(handleIdAllocator.createId(), structuresBuilt));


					} else if ((((Enum<?>) _sw108).name().equals("CREEPS")) || (((Enum<?>) _sw108).name().equals("CRITTERS")) || (((Enum<?>) _sw108).name().equals("DEMON")) || (((Enum<?>) _sw108).name().equals("OTHER"))) {

										unit.add(simulation, new CAbilityOrcBuild(handleIdAllocator.createId(), structuresBuilt));


					}
			}
		}
		final List<War3ID> unitsTrained = unitTypeInstance.getUnitsTrained();
		final List<War3ID> researchesAvailable = unitTypeInstance.getResearchesAvailable();
		final List<War3ID> upgradesTo = unitTypeInstance.getUpgradesTo();
		final List<War3ID> itemsSold = unitTypeInstance.getItemsSold();
		final List<War3ID> itemsMade = unitTypeInstance.getItemsMade();
		if (!unitsTrained.isEmpty() || !researchesAvailable.isEmpty()) {
			unit.add(simulation, new CAbilityQueue(handleIdAllocator.createId(), unitsTrained, researchesAvailable));
		}
		if (!upgradesTo.isEmpty()) {
			unit.add(simulation, new CAbilityUpgrade(handleIdAllocator.createId(), upgradesTo));
		}
		if (!itemsSold.isEmpty()) {
			unit.add(simulation, new CAbilitySellItems(handleIdAllocator.createId(), itemsSold));
		}
		if (!itemsMade.isEmpty()) {
			unit.add(simulation, new CAbilitySellItems(handleIdAllocator.createId(), itemsMade));
		}
		if (unitTypeInstance.isRevivesHeroes()) {
			unit.add(simulation, new CAbilityReviveHero(handleIdAllocator.createId()));
		}
		if (!unitsTrained.isEmpty() || unitTypeInstance.isRevivesHeroes()) {
			unit.add(simulation, new CAbilityRally(handleIdAllocator.createId()));
		}
		if (unitTypeInstance.isHero()) {
			final List<War3ID> heroAbilityList = unitTypeInstance.getHeroAbilityList();
			if (unit.getFirstAbilityOfType(CAbilityHero.class) != null) {
				final CAbilityHero abil = unit.getFirstAbilityOfType(CAbilityHero.class);
				abil.setSkillsAvailable(heroAbilityList);
				abil.recalculateAllStats(simulation, unit);
			} else {
				unit.add(simulation, new CAbilityHero(handleIdAllocator.createId(), heroAbilityList));
				// 按英雄数据调整数值后重置初始魔法值
				unit.setMana(manaInitial);
			}
		}
		for (final War3ID ability : unitTypeInstance.getAbilityList()) {
			final CLevelingAbility existingAbility = unit
					.getAbility(GetAbilityByRawcodeVisitor.getInstance().reset(ability));
			if ((existingAbility == null)) {
				final CAbility createAbility = this.abilityData.createAbility(ability, handleIdAllocator.createId());
				if (createAbility != null) {
					unit.add(simulation, createAbility);
				}
				if (ability.equals(unitTypeInstance.getDefaultAutocastAbility())
						&& (createAbility instanceof CAutocastAbility)) {
					((CAutocastAbility) createAbility).setAutoCastOn(unit, true);
				}
			} else {
				if (ability.equals(unitTypeInstance.getDefaultAutocastAbility())
						&& (existingAbility instanceof CAutocastAbility)) {
					((CAutocastAbility) existingAbility).setAutoCastOn(unit, true);
				}
			}
		}

		if (unitTypeInstance.isHero() && simulation.isMapReignOfChaos()
				&& (unit.getFirstAbilityOfType(CAbilityInventory.class) == null)) {
			unit.add(simulation,
					simulation.getAbilityData().createAbility(War3ID.fromString("AInv"), handleIdAllocator.createId()));
		}
	}

	private CUnitType getUnitTypeInstance(final War3ID typeId, final BufferedImage buildingPathingPixelMap,
			final GameObject unitType) {
		CUnitType unitTypeInstance = this.unitIdToUnitType.get(typeId);
		if (unitTypeInstance == null) {
			final String legacyName = getLegacyName(unitType);
			final int life = unitType.getFieldAsInteger(HIT_POINT_MAXIMUM, 0);
			final float lifeRegen = unitType.getFieldAsFloat(HIT_POINT_REGEN, 0);
			final CRegenType lifeRegenType = CRegenType.parseRegenType(unitType.getFieldAsString(HIT_POINT_REGEN_TYPE, 0));
			final int manaInitial = unitType.getFieldAsInteger(MANA_INITIAL_AMOUNT, 0);
			final int manaMaximum = unitType.getFieldAsInteger(MANA_MAXIMUM, 0);
			final float manaRegen = unitType.getFieldAsFloat(MANA_REGEN, 0);
			final int speed = unitType.getFieldAsInteger(MOVEMENT_SPEED_BASE, 0);
			final int defense = unitType.getFieldAsInteger(DEFENSE, 0);
			final String defaultAutocastAbility = unitType.getFieldAsString(ABILITIES_DEFAULT_AUTO, 0);
			final List<String> abilityListString = unitType.getFieldAsList(ABILITIES_NORMAL);
			final List<String> heroAbilityListString = unitType.getFieldAsList(ABILITIES_HERO);
			final int unitLevel = unitType.getFieldAsInteger(UNIT_LEVEL, 0);
			final int priority = unitType.getFieldAsInteger(PRIORITY, 0);
			final int defenseUpgradeBonus = unitType.getFieldAsInteger(DEFENSE_UPGRADE_BONUS, 0);

			final float moveHeight = unitType.getFieldAsFloat(MOVE_HEIGHT, 0);
			final String movetp = unitType.getFieldAsString(MOVE_TYPE, 0);
			final float collisionSize = unitType.getFieldAsFloat(COLLISION_SIZE, 0);
			final float propWindow = unitType.getFieldAsFloat(PROPULSION_WINDOW, 0);
			final float turnRate = unitType.getFieldAsFloat(TURN_RATE, 0);

			final boolean canFlee = unitType.getFieldAsBoolean(CAN_FLEE, 0);

			final boolean canBeBuiltOnThem = unitType.getFieldAsBoolean(CAN_BE_BUILT_ON_THEM, 0);
			final boolean canBuildOnMe = unitType.getFieldAsBoolean(CAN_BUILD_ON_ME, 0);

			final float strPlus = unitType.getFieldAsFloat(STR_PLUS, 0);
			final float agiPlus = unitType.getFieldAsFloat(AGI_PLUS, 0);
			final float intPlus = unitType.getFieldAsFloat(INT_PLUS, 0);

			final int strength = unitType.getFieldAsInteger(STR, 0);
			final int agility = unitType.getFieldAsInteger(AGI, 0);
			final int intelligence = unitType.getFieldAsInteger(INT, 0);
			final CPrimaryAttribute primaryAttribute = CPrimaryAttribute
					.parsePrimaryAttribute(unitType.getFieldAsString(PRIMARY_ATTRIBUTE, 0));

			final String properNames = unitType.getFieldAsString(PROPER_NAMES, 0);
			final int properNamesCount = unitType.getFieldAsInteger(PROPER_NAMES_COUNT, 0);

			final boolean isBldg = unitType.getFieldAsBoolean(IS_BLDG, 0);
			MovementType movementType = PathingGrid.getMovementType(movetp);
			if (movementType == null) {
				movementType = MovementType.DISABLED;
			}
			final String unitName = unitType.getFieldAsString(NAME, 0);
			final float acquisitionRange = unitType.getFieldAsFloat(ACQUISITION_RANGE, 0);
			// 注意：下面 uamn 预期类型为 int，不太确定当初为何
			// 这样定，但我会支持它
			final float minimumAttackRange = unitType.getFieldAsInteger(MINIMUM_ATTACK_RANGE, 0);
			final EnumSet<CTargetType> targetedAs = CTargetType.parseTargetTypeSet(unitType.getFieldAsList(TARGETED_AS));
			final List<String> classificationStringList = unitType.getFieldAsList(CLASSIFICATION);
			final EnumSet<CUnitClassification> classifications = EnumSet.noneOf(CUnitClassification.class);
			if (!classificationStringList.isEmpty()) {
				for (final String unitEditorKey : classificationStringList) {
					final CUnitClassification unitClassification = CUnitClassification.parseUnitClassification(unitEditorKey);
					if (unitClassification != null) {
						classifications.add(unitClassification);
					}
				}
			}
			final List<CUnitAttack> attacks = new ArrayList<>();
			final int attacksEnabled = unitType.getFieldAsInteger(ATTACKS_ENABLED, 0);
			try {
				// 攻击一
				final float animationBackswingPoint = unitType.getFieldAsFloat(ATTACK1_BACKSWING_POINT, 0);
				final float animationDamagePoint = unitType.getFieldAsFloat(ATTACK1_DAMAGE_POINT, 0);
				final int areaOfEffectFullDamage = unitType.getFieldAsInteger(ATTACK1_AREA_OF_EFFECT_FULL_DMG, 0);
				final int areaOfEffectMediumDamage = unitType.getFieldAsInteger(ATTACK1_AREA_OF_EFFECT_HALF_DMG, 0);
				final int areaOfEffectSmallDamage = unitType.getFieldAsInteger(ATTACK1_AREA_OF_EFFECT_QUARTER_DMG, 0);
				final EnumSet<CTargetType> areaOfEffectTargets = CTargetType
						.parseTargetTypeSet(unitType.getFieldAsList(ATTACK1_AREA_OF_EFFECT_TARGETS));
				final CAttackType attackType = CAttackType.parseAttackType(unitType.getFieldAsString(ATTACK1_ATTACK_TYPE, 0));
				final float cooldownTime = unitType.getFieldAsFloat(ATTACK1_COOLDOWN, 0);
				final int damageBase = unitType.getFieldAsInteger(ATTACK1_DMG_BASE, 0);
				final float damageFactorMedium = unitType.getFieldAsFloat(ATTACK1_DAMAGE_FACTOR_HALF, 0);
				final float damageFactorSmall = unitType.getFieldAsFloat(ATTACK1_DAMAGE_FACTOR_QUARTER, 0);
				final float damageLossFactor = unitType.getFieldAsFloat(ATTACK1_DAMAGE_LOSS_FACTOR, 0);
				final int damageDice = unitType.getFieldAsInteger(ATTACK1_DMG_DICE, 0);
				final int damageSidesPerDie = unitType.getFieldAsInteger(ATTACK1_DMG_SIDES_PER_DIE, 0);
				final float damageSpillDistance = unitType.getFieldAsFloat(ATTACK1_DMG_SPILL_DIST, 0);
				final float damageSpillRadius = unitType.getFieldAsFloat(ATTACK1_DMG_SPILL_RADIUS, 0);
				final int damageUpgradeAmount = unitType.getFieldAsInteger(ATTACK1_DMG_UPGRADE_AMT, 0);
				final int maximumNumberOfTargets = unitType.getFieldAsInteger(ATTACK1_TARGET_COUNT, 0);
				final float projectileArc = unitType.getFieldAsFloat(ATTACK1_PROJECTILE_ARC, 0);
				final String projectileArt = unitType.getFieldAsString(ATTACK1_MISSILE_ART, 0);
				final boolean projectileHomingEnabled = unitType.getFieldAsBoolean(ATTACK1_PROJECTILE_HOMING_ENABLED, 0);
				final int projectileSpeed = unitType.getFieldAsInteger(ATTACK1_PROJECTILE_SPEED, 0);
				final int range = unitType.getFieldAsInteger(ATTACK1_RANGE, 0);
				final float rangeMotionBuffer = unitType.getFieldAsFloat(ATTACK1_RANGE_MOTION_BUFFER, 0);
				final boolean showUI = unitType.getFieldAsBoolean(ATTACK1_SHOW_UI, 0);
				final EnumSet<CTargetType> targetsAllowed = CTargetType
						.parseTargetTypeSet(unitType.getFieldAsList(ATTACK1_TARGETS_ALLOWED));
				final String weaponSound = unitType.getFieldAsString(ATTACK1_WEAPON_SOUND, 0);
				final String weapon_type_temp = unitType.getFieldAsString(ATTACK1_WEAPON_TYPE, 0);
				CWeaponType weaponType = CWeaponType.NONE;
				if (!"_".equals(weapon_type_temp)) {
					weaponType = CWeaponType.parseWeaponType(weapon_type_temp);
				}
				attacks.add(createAttack(animationBackswingPoint, animationDamagePoint, areaOfEffectFullDamage,
						areaOfEffectMediumDamage, areaOfEffectSmallDamage, areaOfEffectTargets, attackType,
						cooldownTime, damageBase, damageFactorMedium, damageFactorSmall, damageLossFactor, damageDice,
						damageSidesPerDie, damageSpillDistance, damageSpillRadius, damageUpgradeAmount,
						maximumNumberOfTargets, projectileArc, projectileArt, projectileHomingEnabled, projectileSpeed,
						range, rangeMotionBuffer, showUI, targetsAllowed, weaponSound, weaponType));
			}
			catch (final Exception exc) {
				LOGGER.error("Attack 1 failed to parse with: " + exc.getClass() + ":" + exc.getMessage());
			}
			try {
				// 攻击二
				final float animationBackswingPoint = unitType.getFieldAsFloat(ATTACK2_BACKSWING_POINT, 0);
				final float animationDamagePoint = unitType.getFieldAsFloat(ATTACK2_DAMAGE_POINT, 0);
				final int areaOfEffectFullDamage = unitType.getFieldAsInteger(ATTACK2_AREA_OF_EFFECT_FULL_DMG, 0);
				final int areaOfEffectMediumDamage = unitType.getFieldAsInteger(ATTACK2_AREA_OF_EFFECT_HALF_DMG, 0);
				final int areaOfEffectSmallDamage = unitType.getFieldAsInteger(ATTACK2_AREA_OF_EFFECT_QUARTER_DMG, 0);
				final EnumSet<CTargetType> areaOfEffectTargets = CTargetType
						.parseTargetTypeSet(unitType.getFieldAsList(ATTACK2_AREA_OF_EFFECT_TARGETS));
				final CAttackType attackType = CAttackType.parseAttackType(unitType.getFieldAsString(ATTACK2_ATTACK_TYPE, 0));
				final float cooldownTime = unitType.getFieldAsFloat(ATTACK2_COOLDOWN, 0);
				final int damageBase = unitType.getFieldAsInteger(ATTACK2_DMG_BASE, 0);
				final float damageFactorMedium = unitType.getFieldAsFloat(ATTACK2_DAMAGE_FACTOR_HALF, 0);
				final float damageFactorSmall = unitType.getFieldAsFloat(ATTACK2_DAMAGE_FACTOR_QUARTER, 0);
				final float damageLossFactor = unitType.getFieldAsFloat(ATTACK2_DAMAGE_LOSS_FACTOR, 0);
				final int damageDice = unitType.getFieldAsInteger(ATTACK2_DMG_DICE, 0);
				final int damageSidesPerDie = unitType.getFieldAsInteger(ATTACK2_DMG_SIDES_PER_DIE, 0);
				final float damageSpillDistance = unitType.getFieldAsFloat(ATTACK2_DMG_SPILL_DIST, 0);
				final float damageSpillRadius = unitType.getFieldAsFloat(ATTACK2_DMG_SPILL_RADIUS, 0);
				final int damageUpgradeAmount = unitType.getFieldAsInteger(ATTACK2_DMG_UPGRADE_AMT, 0);
				final int maximumNumberOfTargets = unitType.getFieldAsInteger(ATTACK2_TARGET_COUNT, 0);
				float projectileArc = unitType.getFieldAsFloat(ATTACK2_PROJECTILE_ARC, 0);
				String projectileArt = unitType.getFieldAsString(ATTACK2_MISSILE_ART, 0);
				int projectileSpeed = unitType.getFieldAsInteger(ATTACK2_PROJECTILE_SPEED, 0);
				if ("_".equals(projectileArt) || projectileArt.isEmpty()) {
					projectileArt = unitType.getFieldAsString(ATTACK1_MISSILE_ART, 0);
					projectileSpeed = unitType.getFieldAsInteger(ATTACK1_PROJECTILE_SPEED, 0);
					projectileArc = unitType.getFieldAsFloat(ATTACK1_PROJECTILE_ARC, 0);
				}
				final boolean projectileHomingEnabled = unitType.getFieldAsBoolean(ATTACK2_PROJECTILE_HOMING_ENABLED, 0);
				final int range = unitType.getFieldAsInteger(ATTACK2_RANGE, 0);
				final float rangeMotionBuffer = unitType.getFieldAsFloat(ATTACK2_RANGE_MOTION_BUFFER, 0);
				boolean showUI = unitType.getFieldAsBoolean(ATTACK2_SHOW_UI, 0);
				final EnumSet<CTargetType> targetsAllowed = CTargetType
						.parseTargetTypeSet(unitType.getFieldAsList(ATTACK2_TARGETS_ALLOWED));
				final String weaponSound = unitType.getFieldAsString(ATTACK2_WEAPON_SOUND, 0);
				final String weapon_type_temp = unitType.getFieldAsString(ATTACK2_WEAPON_TYPE, 0);
				CWeaponType weaponType = CWeaponType.NONE;
				if (!"_".equals(weapon_type_temp)) {
					weaponType = CWeaponType.parseWeaponType(weapon_type_temp);
				}
				if (!attacks.isEmpty()) {
					final CUnitAttack otherAttack = attacks.get(0);
					if ((otherAttack.getAttackType() == attackType) && (targetsAllowed.size() == 1)
							&& (targetsAllowed.contains(CTargetType.TREE)
									|| (targetsAllowed.contains(CTargetType.STRUCTURE)
											&& (otherAttack.getDamageBase() == damageBase)
											&& (otherAttack.getDamageSidesPerDie() == damageSidesPerDie)
											&& (otherAttack.getDamageDice() == damageDice)))) {
						showUI = false;
					}
				}
				attacks.add(createAttack(animationBackswingPoint, animationDamagePoint, areaOfEffectFullDamage,
						areaOfEffectMediumDamage, areaOfEffectSmallDamage, areaOfEffectTargets, attackType,
						cooldownTime, damageBase, damageFactorMedium, damageFactorSmall, damageLossFactor, damageDice,
						damageSidesPerDie, damageSpillDistance, damageSpillRadius, damageUpgradeAmount,
						maximumNumberOfTargets, projectileArc, projectileArt, projectileHomingEnabled, projectileSpeed,
						range, rangeMotionBuffer, showUI, targetsAllowed, weaponSound, weaponType));
			}
			catch (final Exception exc) {
				LOGGER.error("Attack 2 failed to parse with: " + exc.getClass() + ":" + exc.getMessage());
			}
			final List<CUnitAttack> enabledAttacks = getEnabledAttacks(attacks, attacksEnabled);
			final var part = new CUnitDataGetUnitTypeInstancePart1(this, GOLD_REPAIR_COST, DEFENSE_TYPE,
					unitType, GOLD_COST, ARMOR_TYPE, REPAIR_TIME, BUILD_TIME, DEATH_TIME, FOOD_USED,
					LUMBER_REPAIR_COST, LUMBER_COST, DEATH_TYPE, PROJECTILE_IMPACT_Z);
			part.primaryAttribute = primaryAttribute; part.properNamesCount = properNamesCount; part.canFlee = canFlee;
			part.agiPlus = agiPlus; part.canBuildOnMe = canBuildOnMe; part.intelligence = intelligence; part.intPlus = intPlus;
			part.priority = priority; part.canBeBuiltOnThem = canBeBuiltOnThem; part.defenseUpgradeBonus = defenseUpgradeBonus;
			part.REQUIRES_TIER_COUNT = REQUIRES_TIER_COUNT; part.POINT_VALUE = POINT_VALUE;
			part.abilityListString = abilityListString; part.buildingPathingPixelMap = buildingPathingPixelMap;
			part.classifications = classifications; part.ITEMS_SOLD = ITEMS_SOLD; part.manaInitial = manaInitial;
			part.attacksEnabled = attacksEnabled; part.unitName = unitName;
			part.GOLD_BOUNTY_AWARDED_SIDES = GOLD_BOUNTY_AWARDED_SIDES; part.UNITS_TRAINED = UNITS_TRAINED;
			part.lifeRegenType = lifeRegenType; part.unitLevel = unitLevel;
			part.GOLD_BOUNTY_AWARDED_BASE = GOLD_BOUNTY_AWARDED_BASE; part.FOOD_MADE = FOOD_MADE;
			part.UPGRADES_USED = UPGRADES_USED; part.strength = strength; part.REVIVES_HEROES = REVIVES_HEROES;
			part.REQUIRES = REQUIRES; part.REQUIRES_TIER_X = REQUIRES_TIER_X; part.REQUIRE_PLACE = REQUIRE_PLACE;
			part.typeId = typeId; part.defense = defense; part.LUMBER_BOUNTY_AWARDED_SIDES = LUMBER_BOUNTY_AWARDED_SIDES;
			part.isBldg = isBldg; part.agility = agility; part.GOLD_BOUNTY_AWARDED_DICE = GOLD_BOUNTY_AWARDED_DICE;
			part.UPGRADES_TO = UPGRADES_TO; part.heroAbilityListString = heroAbilityListString;
			part.SIGHT_RADIUS_NIGHT = SIGHT_RADIUS_NIGHT; part.properNames = properNames;
			part.NEUTRAL_BUILDING_SHOW_ICON = NEUTRAL_BUILDING_SHOW_ICON; part.lifeRegen = lifeRegen; part.turnRate = turnRate;
			part.STRUCTURES_BUILT = STRUCTURES_BUILT; part.CAST_BACKSWING_POINT = CAST_BACKSWING_POINT; part.attacks = attacks;
			part.moveHeight = moveHeight; part.EXTENDED_LOS = EXTENDED_LOS; part.manaRegen = manaRegen;
			part.UNIT_RACE = UNIT_RACE; part.REQUIRES_AMOUNT = REQUIRES_AMOUNT; part.legacyName = legacyName;
			part.ITEMS_MADE = ITEMS_MADE; part.minimumAttackRange = minimumAttackRange;
			part.LUMBER_BOUNTY_AWARDED_DICE = LUMBER_BOUNTY_AWARDED_DICE; part.manaMaximum = manaMaximum;
			part.propWindow = propWindow; part.RESEARCHES_AVAILABLE = RESEARCHES_AVAILABLE;
			part.SIGHT_RADIUS_DAY = SIGHT_RADIUS_DAY; part.movementType = movementType; part.life = life;
			part.targetedAs = targetedAs; part.acquisitionRange = acquisitionRange;
			part.defaultAutocastAbility = defaultAutocastAbility; part.PREVENT_PLACE = PREVENT_PLACE; part.speed = speed;
			part.collisionSize = collisionSize; part.strPlus = strPlus; part.CAST_POINT = CAST_POINT;
			part.LUMBER_BOUNTY_AWARDED_BASE = LUMBER_BOUNTY_AWARDED_BASE;
			part.run(); unitTypeInstance = part.unitTypeInstance;
		}
		return unitTypeInstance;
	}

	public static List<CUnitAttack> getEnabledAttacks(final List<CUnitAttack> attacks, final int attacksEnabled) {
		final List<CUnitAttack> enabledAttacks = new ArrayList<>();
		if ((attacksEnabled & 0x1) != 0) {
			if (attacks.size() > 0) {
				enabledAttacks.add(attacks.get(0));
			}
		}
		if ((attacksEnabled & 0x2) != 0) {
			if (attacks.size() > 1) {
				enabledAttacks.add(attacks.get(1));
			}
		}
		return enabledAttacks;
	}

	public static List<War3ID> parseIDList(final List<String> structuresBuiltString) {
		final List<War3ID> structuresBuilt = new ArrayList<>();
		for (final String structuresBuiltStringItem : structuresBuiltString) {
			if (structuresBuiltStringItem.length() == 4) {
				structuresBuilt.add(War3ID.fromString(structuresBuiltStringItem));
			}
		}
		return structuresBuilt;
	}

	public static Set<War3ID> parseIDSet(final List<String> structuresBuiltString) {
		final Set<War3ID> structuresBuilt = new HashSet<>();
		for (final String structuresBuiltStringItem : structuresBuiltString) {
			if (structuresBuiltStringItem.length() == 4) {
				structuresBuilt.add(War3ID.fromString(structuresBuiltStringItem));
			}
		}
		return structuresBuilt;
	}

	public static List<CUnitTypeRequirement> parseRequirements(final List<String> requirementsString,
			final List<String> requirementsLevelsString) {
		final List<CUnitTypeRequirement> requirements = new ArrayList<>();
		for (int i = 0; i < requirementsString.size(); i++) {
			final String item = requirementsString.get(i);
			if (!item.isEmpty() && (item.length() == 4)) {
				int level;
				if (i < requirementsLevelsString.size()) {
					if (requirementsLevelsString.get(i).isEmpty()) {
						level = 1;
					} else {
						try {
							level = Integer.parseInt(requirementsLevelsString.get(i));
						}
						catch (final NumberFormatException exc) {
							level = 1;
						}
					}
				} else if (requirementsLevelsString.size() > 0) {
					final String requirementLevel = requirementsLevelsString.get(requirementsLevelsString.size() - 1);
					if (requirementLevel.isEmpty()) {
						level = 1;
					} else {
						try {
							level = Integer.parseInt(requirementLevel);
						}
						catch (final NumberFormatException exc) {
							level = 1;
						}
					}
				} else {
					level = 1;
				}
				requirements.add(new CUnitTypeRequirement(War3ID.fromString(item), level));
			}
		}
		return requirements;
	}

	private String getLegacyName(final GameObject unitType) {
		return unitType.getLegacyName();
	}

	private static int[] populateHeroStatTable(final int maxHeroLevel, final float statPerLevel) {
		final int[] table = new int[maxHeroLevel];
		float sumBonusAtLevel = 0f;
		for (int i = 0; i < table.length; i++) {
			final float newSumBonusAtLevel = sumBonusAtLevel + statPerLevel;
			if (i == 0) {
				table[i] = (int) newSumBonusAtLevel;
			} else {
				table[i] = (int) newSumBonusAtLevel - table[i - 1];
			}
			sumBonusAtLevel = newSumBonusAtLevel;
		}
		return table;
	}

	private CUnitAttack createAttack(final float animationBackswingPoint, final float animationDamagePoint,
			final int areaOfEffectFullDamage, final int areaOfEffectMediumDamage, final int areaOfEffectSmallDamage,
			final EnumSet<CTargetType> areaOfEffectTargets, final CAttackType attackType, final float cooldownTime,
			final int damageBase, final float damageFactorMedium, final float damageFactorSmall,
			final float damageLossFactor, final int damageDice, final int damageSidesPerDie,
			final float damageSpillDistance, final float damageSpillRadius, final int damageUpgradeAmount,
			final int maximumNumberOfTargets, final float projectileArc, final String projectileArt,
			final boolean projectileHomingEnabled, final int projectileSpeed, final int range,
			final float rangeMotionBuffer, final boolean showUI, final EnumSet<CTargetType> targetsAllowed,
			final String weaponSound, final CWeaponType weaponType) {
		final CUnitAttack attack; {
			final Object _sw107 = weaponType;
				if ((((Enum<?>) _sw107).name().equals("MISSILE"))) {

								attack = new CUnitAttackMissile(animationBackswingPoint, animationDamagePoint, attackType, cooldownTime,
										damageBase, damageDice, damageSidesPerDie, damageUpgradeAmount, range, rangeMotionBuffer, showUI,
										targetsAllowed, weaponSound, weaponType, projectileArc, projectileArt, projectileHomingEnabled,
										projectileSpeed);


				} else if ((((Enum<?>) _sw107).name().equals("MBOUNCE"))) {

								attack = new CUnitAttackMissileBounce(animationBackswingPoint, animationDamagePoint, attackType,
										cooldownTime, damageBase, damageDice, damageSidesPerDie, damageUpgradeAmount, range,
										rangeMotionBuffer, showUI, targetsAllowed, weaponSound, weaponType, projectileArc, projectileArt,
										projectileHomingEnabled, projectileSpeed, damageLossFactor, maximumNumberOfTargets,
										areaOfEffectFullDamage, areaOfEffectTargets);


				} else if ((((Enum<?>) _sw107).name().equals("MSPLASH")) || (((Enum<?>) _sw107).name().equals("ARTILLERY"))) {

								attack = new CUnitAttackMissileSplash(animationBackswingPoint, animationDamagePoint, attackType,
										cooldownTime, damageBase, damageDice, damageSidesPerDie, damageUpgradeAmount, range,
										rangeMotionBuffer, showUI, targetsAllowed, weaponSound, weaponType, projectileArc, projectileArt,
										projectileHomingEnabled, projectileSpeed, areaOfEffectFullDamage, areaOfEffectMediumDamage,
										areaOfEffectSmallDamage, areaOfEffectTargets, damageFactorMedium, damageFactorSmall);


				} else if ((((Enum<?>) _sw107).name().equals("MLINE")) || (((Enum<?>) _sw107).name().equals("ALINE"))) {

								attack = new CUnitAttackMissileLine(animationBackswingPoint, animationDamagePoint, attackType, cooldownTime,
										damageBase, damageDice, damageSidesPerDie, damageUpgradeAmount, range, rangeMotionBuffer, showUI,
										targetsAllowed, weaponSound, weaponType, projectileArc, projectileArt, projectileHomingEnabled,
										projectileSpeed, damageSpillDistance, damageSpillRadius);


				} else if ((((Enum<?>) _sw107).name().equals("INSTANT"))) {

								attack = new CUnitAttackInstant(animationBackswingPoint, animationDamagePoint, attackType, cooldownTime,
										damageBase, damageDice, damageSidesPerDie, damageUpgradeAmount, range, rangeMotionBuffer, showUI,
										targetsAllowed, weaponSound, weaponType, projectileArt);


				} else if ((((Enum<?>) _sw107).name().equals("NORMAL"))) {

								attack = new CUnitAttackNormal(animationBackswingPoint, animationDamagePoint, attackType, cooldownTime,
										damageBase, damageDice, damageSidesPerDie, damageUpgradeAmount, range, rangeMotionBuffer, showUI,
										targetsAllowed, weaponSound, weaponType);


				} else {

								attack = new CUnitAttackNormal(animationBackswingPoint, animationDamagePoint, attackType, cooldownTime,
										damageBase, damageDice, damageSidesPerDie, damageUpgradeAmount, range, rangeMotionBuffer, showUI,
										targetsAllowed, weaponSound, weaponType);


				}
		}
		return attack;
	}

	public float getPropulsionWindow(final War3ID unitTypeId) {
		return this.unitData.get(unitTypeId.asStringValue()).getFieldAsFloat(PROPULSION_WINDOW, 0);
	}

	public float getTurnRate(final War3ID unitTypeId) {
		return this.unitData.get(unitTypeId.asStringValue()).getFieldAsFloat(TURN_RATE, 0);
	}

	public boolean isBuilding(final War3ID unitTypeId) {
		return this.unitData.get(unitTypeId.asStringValue()).getFieldAsBoolean(IS_BLDG, 0);
	}

	public String getName(final War3ID unitTypeId) {
		return this.unitData.get(unitTypeId.asStringValue()).getName();
	}

	public int getA1MinDamage(final War3ID unitTypeId) {
		return this.unitData.get(unitTypeId.asStringValue()).getFieldAsInteger(ATTACK1_DMG_BASE, 0)
				+ this.unitData.get(unitTypeId.asStringValue()).getFieldAsInteger(ATTACK1_DMG_DICE, 0);
	}

	public int getA1MaxDamage(final War3ID unitTypeId) {
		return this.unitData.get(unitTypeId.asStringValue()).getFieldAsInteger(ATTACK1_DMG_BASE, 0)
				+ (this.unitData.get(unitTypeId.asStringValue()).getFieldAsInteger(ATTACK1_DMG_DICE, 0) * this.unitData
						.get(unitTypeId.asStringValue()).getFieldAsInteger(ATTACK1_DMG_SIDES_PER_DIE, 0));
	}

	public int getA2MinDamage(final War3ID unitTypeId) {
		return this.unitData.get(unitTypeId.asStringValue()).getFieldAsInteger(ATTACK2_DMG_BASE, 0)
				+ this.unitData.get(unitTypeId.asStringValue()).getFieldAsInteger(ATTACK2_DMG_DICE, 0);
	}

	public int getA2MaxDamage(final War3ID unitTypeId) {
		return this.unitData.get(unitTypeId.asStringValue()).getFieldAsInteger(ATTACK2_DMG_BASE, 0)
				+ (this.unitData.get(unitTypeId.asStringValue()).getFieldAsInteger(ATTACK2_DMG_DICE, 0) * this.unitData
						.get(unitTypeId.asStringValue()).getFieldAsInteger(ATTACK2_DMG_SIDES_PER_DIE, 0));
	}

	public int getDefense(final War3ID unitTypeId) {
		return this.unitData.get(unitTypeId.asStringValue()).getFieldAsInteger(DEFENSE, 0);
	}

	public int getA1ProjectileSpeed(final War3ID unitTypeId) {
		return this.unitData.get(unitTypeId.asStringValue()).getFieldAsInteger(ATTACK1_PROJECTILE_SPEED, 0);
	}

	public float getA1ProjectileArc(final War3ID unitTypeId) {
		return this.unitData.get(unitTypeId.asStringValue()).getFieldAsFloat(ATTACK1_PROJECTILE_ARC, 0);
	}

	public int getA2ProjectileSpeed(final War3ID unitTypeId) {
		return this.unitData.get(unitTypeId.asStringValue()).getFieldAsInteger(ATTACK2_PROJECTILE_SPEED, 0);
	}

	public float getA2ProjectileArc(final War3ID unitTypeId) {
		return this.unitData.get(unitTypeId.asStringValue()).getFieldAsFloat(ATTACK2_PROJECTILE_ARC, 0);
	}

	public String getA1MissileArt(final War3ID unitTypeId) {
		return this.unitData.get(unitTypeId.asStringValue()).getFieldAsString(ATTACK1_MISSILE_ART, 0);
	}

	public String getA2MissileArt(final War3ID unitTypeId) {
		return this.unitData.get(unitTypeId.asStringValue()).getFieldAsString(ATTACK2_MISSILE_ART, 0);
	}

	public float getA1Cooldown(final War3ID unitTypeId) {
		return this.unitData.get(unitTypeId.asStringValue()).getFieldAsFloat(ATTACK1_COOLDOWN, 0);
	}

	public float getA2Cooldown(final War3ID unitTypeId) {
		return this.unitData.get(unitTypeId.asStringValue()).getFieldAsFloat(ATTACK2_COOLDOWN, 0);
	}

	public float getProjectileLaunchX(final War3ID unitTypeId) {
		return this.unitData.get(unitTypeId.asStringValue()).getFieldAsFloat(PROJECTILE_LAUNCH_X, 0);
	}

	public float getProjectileLaunchY(final War3ID unitTypeId) {
		return this.unitData.get(unitTypeId.asStringValue()).getFieldAsFloat(PROJECTILE_LAUNCH_Y, 0);
	}

	public float getProjectileLaunchZ(final War3ID unitTypeId) {
		return this.unitData.get(unitTypeId.asStringValue()).getFieldAsFloat(PROJECTILE_LAUNCH_Z, 0);
	}

	public CUnitType getUnitType(final War3ID rawcode) {
		final CUnitType unitTypeInstance = this.unitIdToUnitType.get(rawcode);
		if (unitTypeInstance != null) {
			return unitTypeInstance;
		}
		final GameObject unitType = this.unitData.get(rawcode.asStringValue());
		if (unitType == null) {
			return null;
		}
		final BufferedImage buildingPathingPixelMap = this.simulationRenderController
				.getBuildingPathingPixelMap(rawcode);
		return getUnitTypeInstance(rawcode, buildingPathingPixelMap, unitType);
	}

	public CUnitType getUnitTypeByJassLegacyName(final String jassLegacyName) {
		final War3ID typeId = this.jassLegacyNameToUnitId.get(jassLegacyName);
		if (typeId == null) {
			// 效率极低，不过这套系统本就疯狂，本不该有人用它
			// this!
			LOGGER.error(
					"We are doing a highly inefficient lookup for a non-cached unit type based on its legacy string ID that I am pretty sure is not used by modding community: "
							+ jassLegacyName);
			for (final String key : this.unitData.keySet()) {
				final GameObject gameObject = this.unitData.get(key);
				if (jassLegacyName.equals(getLegacyName(gameObject).toLowerCase())) {
					return getUnitType(War3ID.fromString(gameObject.getId()));
				}
			}
		}
		return getUnitType(typeId);
	}
}
