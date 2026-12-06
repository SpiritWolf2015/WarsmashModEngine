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

	private static final String APPLIES_TO_ALL_UNITS = "global"; // 由 'glob' 替换而来
	private static final String CLASS = "class"; // 由 'gcls' 替换而来
	private static final String GOLD_BASE = "goldbase"; // 由 'gglb' 替换而来
	private static final String GOLD_INCREMENT = "goldmod"; // 由 'gglm' 替换而来
	private static final String LEVELS = "maxlevel"; // 由 'glvl' 替换而来
	private static final String LUMBER_BASE = "lumberbase"; // 由 'glmb' 替换而来
	private static final String LUMBER_INCREMENT = "lumbermod"; // 由 'glmm' 替换而来
	private static final String RACE = "race"; // 由 'grac' 替换而来
	private static final String TIME_BASE = "timebase"; // 由 'gtib' 替换而来
	private static final String TIME_INCREMENT = "timemod"; // 由 'gtim' 替换而来
	private static final String TRANSFER_WITH_UNIT_OWNERSHIP = "inherit"; // 由 'ginh' 替换而来
	private static final String REQUIREMENTS = "Requires"; // 由 'greq' 替换而来
	private static final String REQUIREMENTS_LEVELS = "Requiresamount"; // 由 'grqc' 替换而来
	private static final String NAME = "Name"; // 由 'gnam' 替换而来

	private static final String[] EFFECT = { "effect1", "effect2", // 由 'gef1' 替换而来
			"effect3", "effect4", }; // 由 'gef3' 替换而来
	private static final String[] EFFECT_BASE = { "base1", "base2", // 由 'gba1' 替换而来
			"base3", "base4", }; // 由 'gba3' 替换而来
	private static final String[] EFFECT_MOD = { "mod1", "mod2", // 由 'gmo1' 替换而来
			"mod3", "mod4", }; // 由 'gmo3' 替换而来
	private static final String[] EFFECT_CODE = { "code1", "code2", // 由 'gco1' 替换而来
			"code3", "code4", }; // 由 'gco3' 替换而来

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

				/* 该 effectId 定义升级提供何种收益 */
				final String effectIdString = upgradeType.getFieldAsString(effectMetaKey, 0);
				if (effectIdString.length() == 4) {
					final War3ID effectId = War3ID.fromString(effectIdString);
					// 注意：字符串 switch 也许性能不佳，若成为问题以后
					// 再改，但写法挺漂亮，而且计算有缓存、每次升级
					// 只跑一次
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
