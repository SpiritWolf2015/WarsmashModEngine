package com.etheller.warsmash.viewer5.handlers.w3x.simulation.data;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import com.etheller.warsmash.units.GameObject;
import com.etheller.warsmash.units.ObjectData;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingGrid;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.MovementType;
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
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CDefenseType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CRegenType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CUpgradeClass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CWeaponType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttack;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttackInstant;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttackMissile;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttackMissileBounce;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttackMissileLine;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttackMissileSplash;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttackNormal;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.pathing.CBuildingPathingType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.SimulationRenderController;

public class CUnitDataGetUnitTypeInstancePart1 {
	public String GOLD_REPAIR_COST;
	public String DEFENSE_TYPE;
	public GameObject unitType;
	public String GOLD_COST;
	public String ARMOR_TYPE;
	public String REPAIR_TIME;
	public String BUILD_TIME;
	public String DEATH_TIME;
	public String FOOD_USED;
	public String LUMBER_REPAIR_COST;
	public String LUMBER_COST;
	public String DEATH_TYPE;
	public String PROJECTILE_IMPACT_Z;
	public String REQUIRES_TIER_COUNT;
	public String POINT_VALUE;
	public List<String> abilityListString;
	public BufferedImage buildingPathingPixelMap;
	public EnumSet<CUnitClassification> classifications;
	public String ITEMS_SOLD;
	public int manaInitial;
	public int attacksEnabled;
	public String unitName;
	public String GOLD_BOUNTY_AWARDED_SIDES;
	public String UNITS_TRAINED;
	public CRegenType lifeRegenType;
	public int unitLevel;
	public CUnitType unitTypeInstance;
	public String GOLD_BOUNTY_AWARDED_BASE;
	public String FOOD_MADE;
	public String UPGRADES_USED;
	public int strength;
	public String REVIVES_HEROES;
	public String REQUIRES;
	public String[] REQUIRES_TIER_X;
	public String REQUIRE_PLACE;
	public War3ID typeId;
	public int defense;
	public String LUMBER_BOUNTY_AWARDED_SIDES;
	public boolean isBldg;
	public int agility;
	public String GOLD_BOUNTY_AWARDED_DICE;
	public String UPGRADES_TO;
	public List<String> heroAbilityListString;
	public String SIGHT_RADIUS_NIGHT;
	public String properNames;
	public String NEUTRAL_BUILDING_SHOW_ICON;
	public float lifeRegen;
	public float turnRate;
	public String STRUCTURES_BUILT;
	public String CAST_BACKSWING_POINT;
	public List<CUnitAttack> attacks;
	public float moveHeight;
	public String EXTENDED_LOS;
	public float manaRegen;
	public String UNIT_RACE;
	public String REQUIRES_AMOUNT;
	public String legacyName;
	public String ITEMS_MADE;
	public float minimumAttackRange;
	public String LUMBER_BOUNTY_AWARDED_DICE;
	public int manaMaximum;
	public float propWindow;
	public String RESEARCHES_AVAILABLE;
	public String SIGHT_RADIUS_DAY;
	public MovementType movementType;
	public int life;
	public EnumSet<CTargetType> targetedAs;
	public float acquisitionRange;
	public String defaultAutocastAbility;
	public String PREVENT_PLACE;
	public int speed;
	public float collisionSize;
	public float strPlus;
	public String CAST_POINT;
	public String LUMBER_BOUNTY_AWARDED_BASE;
	public CPrimaryAttribute primaryAttribute;
	public int properNamesCount;
	public boolean canFlee;
	public float agiPlus;
	public boolean canBuildOnMe;
	public int intelligence;
	public float intPlus;
	public int priority;
	public boolean canBeBuiltOnThem;
	public int defenseUpgradeBonus;
	public final CUnitData outer;
	public CUnitDataGetUnitTypeInstancePart1(final CUnitData outer, final String GOLD_REPAIR_COST, final String DEFENSE_TYPE, final GameObject unitType, final String GOLD_COST, final String ARMOR_TYPE, final String REPAIR_TIME, final String BUILD_TIME, final String DEATH_TIME, final String FOOD_USED, final String LUMBER_REPAIR_COST, final String LUMBER_COST, final String DEATH_TYPE, final String PROJECTILE_IMPACT_Z) {
		this.outer = outer;
		this.primaryAttribute = primaryAttribute;
		this.properNamesCount = properNamesCount;
		this.canFlee = canFlee;
		this.agiPlus = agiPlus;
		this.canBuildOnMe = canBuildOnMe;
		this.intelligence = intelligence;
		this.intPlus = intPlus;
		this.priority = priority;
		this.canBeBuiltOnThem = canBeBuiltOnThem;
		this.defenseUpgradeBonus = defenseUpgradeBonus;

		this.REQUIRES_TIER_COUNT = REQUIRES_TIER_COUNT;
		this.POINT_VALUE = POINT_VALUE;
		this.abilityListString = abilityListString;
		this.buildingPathingPixelMap = buildingPathingPixelMap;
		this.classifications = classifications;
		this.ITEMS_SOLD = ITEMS_SOLD;
		this.manaInitial = manaInitial;
		this.attacksEnabled = attacksEnabled;
		this.unitName = unitName;
		this.GOLD_BOUNTY_AWARDED_SIDES = GOLD_BOUNTY_AWARDED_SIDES;
		this.UNITS_TRAINED = UNITS_TRAINED;
		this.lifeRegenType = lifeRegenType;
		this.unitLevel = unitLevel;
		this.unitTypeInstance = unitTypeInstance;
		this.GOLD_BOUNTY_AWARDED_BASE = GOLD_BOUNTY_AWARDED_BASE;
		this.FOOD_MADE = FOOD_MADE;
		this.UPGRADES_USED = UPGRADES_USED;
		this.strength = strength;
		this.REVIVES_HEROES = REVIVES_HEROES;
		this.REQUIRES = REQUIRES;
		this.REQUIRES_TIER_X = REQUIRES_TIER_X;
		this.REQUIRE_PLACE = REQUIRE_PLACE;
		this.typeId = typeId;
		this.defense = defense;
		this.LUMBER_BOUNTY_AWARDED_SIDES = LUMBER_BOUNTY_AWARDED_SIDES;
		this.isBldg = isBldg;
		this.agility = agility;
		this.GOLD_BOUNTY_AWARDED_DICE = GOLD_BOUNTY_AWARDED_DICE;
		this.UPGRADES_TO = UPGRADES_TO;
		this.heroAbilityListString = heroAbilityListString;
		this.SIGHT_RADIUS_NIGHT = SIGHT_RADIUS_NIGHT;
		this.properNames = properNames;
		this.NEUTRAL_BUILDING_SHOW_ICON = NEUTRAL_BUILDING_SHOW_ICON;
		this.lifeRegen = lifeRegen;
		this.turnRate = turnRate;
		this.STRUCTURES_BUILT = STRUCTURES_BUILT;
		this.CAST_BACKSWING_POINT = CAST_BACKSWING_POINT;
		this.attacks = attacks;
		this.moveHeight = moveHeight;
		this.EXTENDED_LOS = EXTENDED_LOS;
		this.manaRegen = manaRegen;
		this.UNIT_RACE = UNIT_RACE;
		this.REQUIRES_AMOUNT = REQUIRES_AMOUNT;
		this.legacyName = legacyName;
		this.ITEMS_MADE = ITEMS_MADE;
		this.minimumAttackRange = minimumAttackRange;
		this.LUMBER_BOUNTY_AWARDED_DICE = LUMBER_BOUNTY_AWARDED_DICE;
		this.manaMaximum = manaMaximum;
		this.propWindow = propWindow;
		this.RESEARCHES_AVAILABLE = RESEARCHES_AVAILABLE;
		this.SIGHT_RADIUS_DAY = SIGHT_RADIUS_DAY;
		this.movementType = movementType;
		this.life = life;
		this.targetedAs = targetedAs;
		this.acquisitionRange = acquisitionRange;
		this.defaultAutocastAbility = defaultAutocastAbility;
		this.PREVENT_PLACE = PREVENT_PLACE;
		this.speed = speed;
		this.collisionSize = collisionSize;
		this.strPlus = strPlus;
		this.CAST_POINT = CAST_POINT;
		this.LUMBER_BOUNTY_AWARDED_BASE = LUMBER_BOUNTY_AWARDED_BASE;

		this.GOLD_REPAIR_COST = GOLD_REPAIR_COST;
		this.DEFENSE_TYPE = DEFENSE_TYPE;
		this.unitType = unitType;
		this.GOLD_COST = GOLD_COST;
		this.ARMOR_TYPE = ARMOR_TYPE;
		this.REPAIR_TIME = REPAIR_TIME;
		this.BUILD_TIME = BUILD_TIME;
		this.DEATH_TIME = DEATH_TIME;
		this.FOOD_USED = FOOD_USED;
		this.LUMBER_REPAIR_COST = LUMBER_REPAIR_COST;
		this.LUMBER_COST = LUMBER_COST;
		this.DEATH_TYPE = DEATH_TYPE;
		this.PROJECTILE_IMPACT_Z = PROJECTILE_IMPACT_Z;

	}

	public void run() {

			final int deathType = unitType.getFieldAsInteger(DEATH_TYPE, 0);
			final boolean raise = (deathType & 0x1) != 0;
			final boolean decay = (deathType & 0x2) != 0;
			final String armorType = unitType.getFieldAsString(ARMOR_TYPE, 0);
			final float impactZ = unitType.getFieldAsFloat(PROJECTILE_IMPACT_Z, 0);
			final CDefenseType defenseType = CDefenseType.parseDefenseType(unitType.getFieldAsString(DEFENSE_TYPE, 0));
			final float deathTime = unitType.getFieldAsFloat(DEATH_TIME, 0);
			final int goldCost = unitType.getFieldAsInteger(GOLD_COST, 0);
			final int lumberCost = unitType.getFieldAsInteger(LUMBER_COST, 0);
			final int buildTime = (int) Math
					.ceil(unitType.getFieldAsInteger(BUILD_TIME, 0) * WarsmashConstants.GAME_SPEED_TIME_FACTOR);
			final int goldRepairCost = unitType.getFieldAsInteger(GOLD_REPAIR_COST, 0);
			final int lumberRepairCost = unitType.getFieldAsInteger(LUMBER_REPAIR_COST, 0);
			final int repairTime = (int) Math
					.ceil(unitType.getFieldAsInteger(REPAIR_TIME, 0) * WarsmashConstants.GAME_SPEED_TIME_FACTOR);
			final int foodUsed = unitType.getFieldAsInteger(FOOD_USED, 0);
			final int foodMade = unitType.getFieldAsInteger(FOOD_MADE, 0);

			final float castBackswingPoint = unitType.getFieldAsFloat(CAST_BACKSWING_POINT, 0);
			final float castPoint = unitType.getFieldAsFloat(CAST_POINT, 0);

			final int pointValue = unitType.getFieldAsInteger(POINT_VALUE, 0);

			final int sightRadiusDay = unitType.getFieldAsInteger(SIGHT_RADIUS_DAY, 0);
			final int sightRadiusNight = unitType.getFieldAsInteger(SIGHT_RADIUS_NIGHT, 0);
			final boolean extendedLineOfSight = unitType.getFieldAsBoolean(EXTENDED_LOS, 0);

			final int goldBountyAwardedBase = unitType.getFieldAsInteger(GOLD_BOUNTY_AWARDED_BASE, 0);
			final int goldBountyAwardedDice = unitType.getFieldAsInteger(GOLD_BOUNTY_AWARDED_DICE, 0);
			final int goldBountyAwardedSides = unitType.getFieldAsInteger(GOLD_BOUNTY_AWARDED_SIDES, 0);

			final int lumberBountyAwardedBase = unitType.getFieldAsInteger(LUMBER_BOUNTY_AWARDED_BASE, 0);
			final int lumberBountyAwardedDice = unitType.getFieldAsInteger(LUMBER_BOUNTY_AWARDED_DICE, 0);
			final int lumberBountyAwardedSides = unitType.getFieldAsInteger(LUMBER_BOUNTY_AWARDED_SIDES, 0);

			final boolean revivesHeroes = unitType.getFieldAsBoolean(REVIVES_HEROES, 0);

			final List<War3ID> unitsTrained = this.outer.parseIDList(unitType.getFieldAsList(UNITS_TRAINED));

			final List<War3ID> upgradesTo = this.outer.parseIDList(unitType.getFieldAsList(UPGRADES_TO));

			final List<War3ID> researchesAvailable = this.outer.parseIDList(unitType.getFieldAsList(RESEARCHES_AVAILABLE));

			final List<War3ID> upgradesUsed = this.outer.parseIDList(unitType.getFieldAsList(UPGRADES_USED));
			final EnumMap<CUpgradeClass, War3ID> upgradeClassToType = new EnumMap<>(CUpgradeClass.class);
			for (final War3ID upgradeUsed : upgradesUsed) {
				final CUpgradeType upgradeType = this.outer.upgradeData.getType(upgradeUsed);
				if (upgradeType != null) {
					final CUpgradeClass upgradeClass = upgradeType.getUpgradeClass();
					if (upgradeClass != null) {
						upgradeClassToType.put(upgradeClass, upgradeUsed);
					}
				}
			}

			final List<War3ID> structuresBuilt = this.outer.parseIDList(unitType.getFieldAsList(STRUCTURES_BUILT));

			final List<War3ID> itemsSold = this.outer.parseIDList(unitType.getFieldAsList(ITEMS_SOLD));
			final List<War3ID> itemsMade = this.outer.parseIDList(unitType.getFieldAsList(ITEMS_MADE));

			final War3ID defaultAutocastAbilityId;
			if ((defaultAutocastAbility != null) && !defaultAutocastAbility.isEmpty()
					&& !defaultAutocastAbility.equals("_")) {
				defaultAutocastAbilityId = War3ID.fromString(defaultAutocastAbility);
			}
			else {
				defaultAutocastAbilityId = null;
			}
			final List<War3ID> heroAbilityList = this.outer.parseIDList(heroAbilityListString);
			final List<War3ID> abilityList = this.outer.parseIDList(abilityListString);

			final List<String> requirementsString = unitType.getFieldAsList(REQUIRES);
			final List<String> requirementsLevelsString = unitType.getFieldAsList(REQUIRES_AMOUNT);
			final List<CUnitTypeRequirement> requirements = this.outer.parseRequirements(requirementsString,
					requirementsLevelsString);
			final int requirementsTiersCount = unitType.getFieldAsInteger(REQUIRES_TIER_COUNT, 0);
			final List<List<CUnitTypeRequirement>> requirementTiers = new ArrayList<>();
			for (int i = 1; i <= requirementsTiersCount; i++) {
				final List<String> requirementsTierString = unitType.getFieldAsList(REQUIRES_TIER_X[i - 1]);
				final List<CUnitTypeRequirement> tierRequirements = this.outer.parseRequirements(requirementsTierString,
						Collections.emptyList());
				requirementTiers.add(tierRequirements);
			}

			final EnumSet<CBuildingPathingType> preventedPathingTypes = CBuildingPathingType
					.parsePathingTypeListSet(unitType.getFieldAsString(PREVENT_PLACE, 0));
			final EnumSet<CBuildingPathingType> requiredPathingTypes = CBuildingPathingType
					.parsePathingTypeListSet(unitType.getFieldAsString(REQUIRE_PLACE, 0));

			final String raceString = unitType.getFieldAsString(UNIT_RACE, 0);
			final CUnitRace unitRace = CUnitRace.parseRace(raceString);

			final boolean hero = Character.isUpperCase(typeId.charAt(0));

			final List<String> heroProperNames = Arrays.asList(properNames.split(","));

			final boolean neutralBuildingShowMinimapIcon = unitType.getFieldAsBoolean(NEUTRAL_BUILDING_SHOW_ICON, 0);

			unitTypeInstance = new CUnitType(unitName, legacyName, typeId, life, lifeRegen, manaRegen, lifeRegenType,
					manaInitial, manaMaximum, speed, defense, defaultAutocastAbilityId, abilityList, isBldg,
					movementType, moveHeight, collisionSize, classifications, attacks, attacksEnabled, armorType, raise,
					decay, defenseType, impactZ, buildingPathingPixelMap, deathTime, targetedAs, acquisitionRange,
					minimumAttackRange, structuresBuilt, unitsTrained, researchesAvailable, upgradesUsed,
					upgradeClassToType, upgradesTo, itemsSold, itemsMade, unitRace, goldCost, lumberCost, foodUsed,
					foodMade, buildTime, goldRepairCost, lumberRepairCost, repairTime, preventedPathingTypes,
					requiredPathingTypes, propWindow, turnRate, requirements, requirementTiers, unitLevel, hero,
					strength, strPlus, agility, agiPlus, intelligence, intPlus, primaryAttribute, heroAbilityList,
					heroProperNames, properNamesCount, canFlee, priority, revivesHeroes, pointValue, castBackswingPoint,
					castPoint, canBeBuiltOnThem, canBuildOnMe, defenseUpgradeBonus, sightRadiusDay, sightRadiusNight,
					extendedLineOfSight, goldBountyAwardedBase, goldBountyAwardedDice, goldBountyAwardedSides,
					lumberBountyAwardedBase, lumberBountyAwardedDice, lumberBountyAwardedSides,
					neutralBuildingShowMinimapIcon);
			this.outer.unitIdToUnitType.put(typeId, unitTypeInstance);
			this.outer.jassLegacyNameToUnitId.put(legacyName, typeId);
	}
}
