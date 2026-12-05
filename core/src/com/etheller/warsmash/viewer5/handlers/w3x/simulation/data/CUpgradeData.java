package com.etheller.warsmash.viewer5.handlers.w3x.simulation.data;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.GameObject;
import com.etheller.warsmash.units.ObjectData;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CGameplayConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitTypeRequirement;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUpgradeType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CUpgradeClass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.upgrade.CUpgradeEffect;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.upgrade.CUpgradeEffectAttackDamage;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.upgrade.CUpgradeEffectAttackDice;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.upgrade.CUpgradeEffectAttackRange;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.upgrade.CUpgradeEffectAttackSpeed;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.upgrade.CUpgradeEffectDefenseUpgradeBonus;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.upgrade.CUpgradeEffectHitPointRegen;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.upgrade.CUpgradeEffectHitPoints;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.upgrade.CUpgradeEffectHitPointsPcnt;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.upgrade.CUpgradeEffectManaPoints;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.upgrade.CUpgradeEffectManaPointsPcnt;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.upgrade.CUpgradeEffectManaRegen;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.upgrade.CUpgradeEffectMovementSpeed;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.upgrade.CUpgradeEffectMovementSpeedPcnt;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.upgrade.CUpgradeEffectSpellLevel;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.upgrade.CUpgradeEffectTechMaxAllowed;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.UpgradeLevel;

public class CUpgradeData {
	private static final Logger LOGGER = LogManager.getLogger(CUpgradeData.class);

	private static final String APPLIES_TO_ALL_UNITS = "global"; // replaced from 'glob'
	private static final String CLASS = "class"; // replaced from 'gcls'
	private static final String GOLD_BASE = "goldbase"; // replaced from 'gglb'
	private static final String GOLD_INCREMENT = "goldmod"; // replaced from 'gglm'
	private static final String LEVELS = "maxlevel"; // replaced from 'glvl'
	private static final String LUMBER_BASE = "lumberbase"; // replaced from 'glmb'
	private static final String LUMBER_INCREMENT = "lumbermod"; // replaced from 'glmm'
	private static final String RACE = "race"; // replaced from 'grac'
	private static final String TIME_BASE = "timebase"; // replaced from 'gtib'
	private static final String TIME_INCREMENT = "timemod"; // replaced from 'gtim'
	private static final String TRANSFER_WITH_UNIT_OWNERSHIP = "inherit"; // replaced from 'ginh'
	private static final String REQUIREMENTS = "Requires"; // replaced from 'greq'
	private static final String REQUIREMENTS_LEVELS = "Requiresamount"; // replaced from 'grqc'
	private static final String NAME = "Name"; // replaced from 'gnam'

	private static final String[] EFFECT = { "effect1", "effect2", // replaced from 'gef1'
			"effect3", "effect4", }; // replaced from 'gef3'
	private static final String[] EFFECT_BASE = { "base1", "base2", // replaced from 'gba1'
			"base3", "base4", }; // replaced from 'gba3'
	private static final String[] EFFECT_MOD = { "mod1", "mod2", // replaced from 'gmo1'
			"mod3", "mod4", }; // replaced from 'gmo3'
	private static final String[] EFFECT_CODE = { "code1", "code2", // replaced from 'gco1'
			"code3", "code4", }; // replaced from 'gco3'

	private final CGameplayConstants gameplayConstants;
	private final ObjectData upgradeData;
	private final DataTable standardUpgradeEffectMeta;
	private final Map<War3ID, CUpgradeType> idToType = new HashMap<>();

	public CUpgradeData(final CGameplayConstants gameplayConstants, final ObjectData upgradeData,
			final DataTable standardUpgradeEffectMeta) {
		this.gameplayConstants = gameplayConstants;
		this.upgradeData = upgradeData;
		this.standardUpgradeEffectMeta = standardUpgradeEffectMeta;
	}

	public CUpgradeType getType(final War3ID typeId) {
		final GameObject upgradeType = this.upgradeData.get(typeId);
		if (upgradeType == null) {
			return null;
		}
		return getUpgradeTypeInstance(typeId, upgradeType);
	}

	private CUpgradeType getUpgradeTypeInstance(final War3ID typeId, final GameObject upgradeType) {
		CUpgradeType upgradeTypeInstance = this.idToType.get(typeId);
		if (upgradeTypeInstance == null) {
			final List<CUpgradeEffect> upgradeEffects = new ArrayList<>();
			for (int i = 0; i < EFFECT.length; i++) {
				final String effectMetaKey = EFFECT[i];
				final String effectBaseMetaKey = EFFECT_BASE[i];
				final String effectModMetaKey = EFFECT_MOD[i];
				final String effectCodeMetaKey = EFFECT_CODE[i];

				/* This effectId defines what type of benefit the upgrade will provide */
				final String effectIdString = upgradeType.getFieldAsString(effectMetaKey, 0);
				if (effectIdString.length() == 4) {
					final War3ID effectId = War3ID.fromString(effectIdString);
					// NOTE: maybe a string switch is not performant, if it's a problem maybe change
					// it later but the syntax is pretty nice and the calculation is cached and only
					// runs once per upgrade
										{
						final Object _sw110 = effectId.toString();
							if (("ratd".equals(_sw110))) {

														upgradeEffects
																.add(new CUpgradeEffectAttackDice(upgradeType.getFieldAsInteger(effectBaseMetaKey, 0),
																		upgradeType.getFieldAsInteger(effectModMetaKey, 0)));


							}
							else if (("rlev".equals(_sw110))) {

														final String spellIdField = upgradeType.getFieldAsString(effectCodeMetaKey, 0);
														if (spellIdField.length() == 4) {
															upgradeEffects.add(
																	new CUpgradeEffectSpellLevel(upgradeType.getFieldAsInteger(effectBaseMetaKey, 0),
																			upgradeType.getFieldAsInteger(effectModMetaKey, 0),
																			War3ID.fromString(spellIdField)));
														}


							}
							else if (("rhpx".equals(_sw110))) {

														upgradeEffects
																.add(new CUpgradeEffectHitPoints(upgradeType.getFieldAsInteger(effectBaseMetaKey, 0),
																		upgradeType.getFieldAsInteger(effectModMetaKey, 0)));


							}
							else if (("rmnx".equals(_sw110))) {

														upgradeEffects
																.add(new CUpgradeEffectManaPoints(upgradeType.getFieldAsInteger(effectBaseMetaKey, 0),
																		upgradeType.getFieldAsInteger(effectModMetaKey, 0)));


							}
							else if (("rmvx".equals(_sw110))) {

														upgradeEffects.add(
																new CUpgradeEffectMovementSpeed(upgradeType.getFieldAsInteger(effectBaseMetaKey, 0),
																		upgradeType.getFieldAsInteger(effectModMetaKey, 0)));


							}
							else if (("rmnr".equals(_sw110))) {

														upgradeEffects
																.add(new CUpgradeEffectManaRegen(upgradeType.getFieldAsFloat(effectBaseMetaKey, 0),
																		upgradeType.getFieldAsFloat(effectModMetaKey, 0)));


							}
							else if (("rhpo".equals(_sw110))) {

														upgradeEffects
																.add(new CUpgradeEffectHitPointsPcnt(upgradeType.getFieldAsFloat(effectBaseMetaKey, 0),
																		upgradeType.getFieldAsFloat(effectModMetaKey, 0)));


							}
							else if (("rman".equals(_sw110))) {

														upgradeEffects
																.add(new CUpgradeEffectManaPointsPcnt(upgradeType.getFieldAsFloat(effectBaseMetaKey, 0),
																		upgradeType.getFieldAsFloat(effectModMetaKey, 0)));


							}
							else if (("rmov".equals(_sw110))) {

														upgradeEffects.add(
																new CUpgradeEffectMovementSpeedPcnt(upgradeType.getFieldAsFloat(effectBaseMetaKey, 0),
																		upgradeType.getFieldAsFloat(effectModMetaKey, 0)));


							}
							else if (("ratx".equals(_sw110))) {

														upgradeEffects
																.add(new CUpgradeEffectAttackDamage(upgradeType.getFieldAsInteger(effectBaseMetaKey, 0),
																		upgradeType.getFieldAsInteger(effectModMetaKey, 0)));


							}
							else if (("ratr".equals(_sw110))) {

														upgradeEffects
																.add(new CUpgradeEffectAttackRange(upgradeType.getFieldAsInteger(effectBaseMetaKey, 0),
																		upgradeType.getFieldAsInteger(effectModMetaKey, 0)));


							}
							else if (("rats".equals(_sw110))) {

														upgradeEffects
																.add(new CUpgradeEffectAttackSpeed(upgradeType.getFieldAsFloat(effectBaseMetaKey, 0),
																		upgradeType.getFieldAsFloat(effectModMetaKey, 0)));


							}
							else if (("rhpr".equals(_sw110))) {

														upgradeEffects
																.add(new CUpgradeEffectHitPointRegen(upgradeType.getFieldAsFloat(effectBaseMetaKey, 0),
																		upgradeType.getFieldAsFloat(effectModMetaKey, 0)));


							}
							else if (("rtma".equals(_sw110))) {

														upgradeEffects.add(
																new CUpgradeEffectTechMaxAllowed(upgradeType.getFieldAsInteger(effectBaseMetaKey, 0),
																		War3ID.fromString(upgradeType.getFieldAsString(effectCodeMetaKey, 0))));


							}
							else if (("rarm".equals(_sw110))) {

														upgradeEffects.add(new CUpgradeEffectDefenseUpgradeBonus());


							}
							else {

														LOGGER.error("No such UpgradeEffect: " + effectIdString);


							}
					}
				}
				else {
					if (!"_".equals(effectIdString)) {
						LOGGER.error("Not 4 len: " + effectIdString);
					}
				}
			}

			final boolean appliesToAllUnits = upgradeType.getFieldAsBoolean(APPLIES_TO_ALL_UNITS, 0);

			final String classString = upgradeType.getFieldAsString(CLASS, 0);
			final CUpgradeClass upgradeClass = CUpgradeClass.parseUpgradeClass(classString);

			final int goldBase = upgradeType.getFieldAsInteger(GOLD_BASE, 0);
			final int goldIncrement = upgradeType.getFieldAsInteger(GOLD_INCREMENT, 0);

			final int levelCount = upgradeType.getFieldAsInteger(LEVELS, 0);

			final int lumberBase = upgradeType.getFieldAsInteger(LUMBER_BASE, 0);
			final int lumberIncrement = upgradeType.getFieldAsInteger(LUMBER_INCREMENT, 0);

			final String raceString = upgradeType.getFieldAsString(RACE, 0);
			final CUnitRace unitRace = CUnitRace.parseRace(raceString);

			final int timeBase = (int) Math
					.ceil(upgradeType.getFieldAsInteger(TIME_BASE, 0) * WarsmashConstants.GAME_SPEED_TIME_FACTOR);
			final int timeIncrement = (int) Math
					.ceil(upgradeType.getFieldAsInteger(TIME_INCREMENT, 0) * WarsmashConstants.GAME_SPEED_TIME_FACTOR);

			final boolean transferWithUnitOwnership = upgradeType.getFieldAsBoolean(TRANSFER_WITH_UNIT_OWNERSHIP, 0);

			final List<UpgradeLevel> upgradeLevels = new ArrayList<>();
			for (int i = 0; i < levelCount; i++) {
				String suffix = "";
				if (i > 0) {
					suffix = Integer.toString(i);
				}
				final List<String> requirementsTierString = upgradeType.getFieldAsList(REQUIREMENTS + suffix);
				final List<String> requirementsLevelsString = upgradeType.getFieldAsList(REQUIREMENTS_LEVELS + suffix);
				final List<CUnitTypeRequirement> tierRequirements = CUnitData.parseRequirements(requirementsTierString,
						requirementsLevelsString);
				final String levelName = upgradeType.getFieldAsString(NAME, i);
				upgradeLevels.add(new UpgradeLevel(levelName, tierRequirements));
			}

			upgradeTypeInstance = new CUpgradeType(typeId, upgradeEffects, appliesToAllUnits, upgradeClass, goldBase,
					goldIncrement, levelCount, lumberBase, lumberIncrement, unitRace, timeBase, timeIncrement,
					transferWithUnitOwnership, upgradeLevels);
			this.idToType.put(typeId, upgradeTypeInstance);
		}
		return upgradeTypeInstance;
	}

}
