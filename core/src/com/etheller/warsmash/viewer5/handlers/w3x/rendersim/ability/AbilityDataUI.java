package com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.badlogic.gdx.graphics.Texture;
import com.etheller.warsmash.parsers.fdf.GameUI;
import com.etheller.warsmash.parsers.w3x.objectdata.Warcraft3MapRuntimeObjectData;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.units.GameObject;
import com.etheller.warsmash.units.ObjectData;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.War3MapViewer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.COrderButton;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AbilityDataUI {
	private static final Logger LOGGER = LogManager.getLogger(AbilityDataUI.class);

	// 标准技能图标字段
	private static final String ICON_NORMAL_XY = "Buttonpos"; // 由 'abpx' 替换而来
	private static final String ICON_NORMAL = "Art"; // 由 'aart' 替换而来
	private static final String ICON_TURN_OFF = "Unart"; // 由 'auar' 替换而来
	private static final String ICON_TURN_OFF_XY = "UnButtonpos"; // 由 'aubx' 替换而来
	private static final String ICON_RESEARCH = "ResearchArt"; // 由 'arar' 替换而来
	private static final String ICON_RESEARCH_XY = "Researchbuttonpos"; // 由 'arpx' 替换而来
	private static final String ABILITY_TIP = "Tip"; // 由 'atp1' 替换而来
	private static final String ABILITY_UBER_TIP = "Ubertip"; // 由 'aub1' 替换而来
	private static final String ABILITY_UN_TIP = "Untip"; // 由 'aut1' 替换而来
	private static final String ABILITY_UN_UBER_TIP = "Unubertip"; // 由 'auu1' 替换而来
	private static final String ABILITY_RESEARCH_TIP = "Researchtip"; // 由 'aret' 替换而来
	private static final String ABILITY_RESEARCH_UBER_TIP = "Researchubertip"; // 由 'arut' 替换而来
	private static final String ABILITY_EFFECT_SOUND = "Effectsound"; // 由 'aefs' 替换而来
	private static final String ABILITY_EFFECT_SOUND_LOOPED = "Effectsoundlooped"; // 由 'aefl' 替换而来

	private static final String ABILITY_HOTKEY_NORMAL = "Hotkey"; // 由 'ahky' 替换而来
	private static final String ABILITY_HOTKEY_TURNOFF = "Unhotkey"; // 由 'auhk' 替换而来
	private static final String ABILITY_HOTKEY_LEARN = "Researchhotkey"; // 由 'arhk' 替换而来

	private static final String CASTER_ART = "CasterArt"; // 由 'acat' 替换而来
	private static final String[] CASTER_ART_ATTACHMENT_POINT = { "Casterattach" // 由 'acap' 替换而来
			, "Casterattach1" }; // 由 'aca1' 替换而来
	private static final String CASTER_ART_ATTACHMENT_COUNT = "Casterattachcount"; // 由 'acac' 替换而来
	private static final String TARGET_ART = "TargetArt"; // 由 'atat' 替换而来
	private static final String[] TARGET_ART_ATTACHMENT_POINT = { "Targetattach", "Targetattach1"
			// 由 'ata0' 替换而来
			, "Targetattach2", "Targetattach3", "Targetattach4" // 由 'ata2' 替换而来
			, "Targetattach5" }; // 由 'ata5' 替换而来
	private static final String TARGET_ART_ATTACHMENT_COUNT = "Targetattachcount"; // 由 'atac' 替换而来
	private static final String SPECIAL_ART = "SpecialArt"; // 由 'asat' 替换而来
	private static final String SPECIAL_ART_ATTACHMENT_POINT = "Specialattach"; // 由 'aspt' 替换而来
	private static final String EFFECT_ART = "EffectArt"; // 由 'aeat' 替换而来
	private static final String AREA_EFFECT_ART = "Areaeffectart"; // 由 'aaea' 替换而来
	private static final String MISSILE_ART = "Missileart"; // 由 'amat' 替换而来
	private static final String MISSILE_ARC = "Missilearc"; // 由 'amac' 替换而来
	private static final String LIGHTNING_EFFECTS = "LightningEffect";

	// 标准 buff 图标字段
	private static final String BUFF_ICON_NORMAL = "Buffart"; // 由 'fart' 替换而来
	private static final String BUFF_ABILITY_TIP = "Bufftip"; // 由 'ftip' 替换而来
	private static final String BUFF_ABILITY_UBER_TIP = "Buffubertip"; // 由 'fube' 替换而来
	private static final String BUFF_ABILITY_EFFECT_SOUND = "Effectsound"; // 由 'fefs' 替换而来
	private static final String BUFF_ABILITY_EFFECT_SOUND_LOOPED = "Effectsoundlooped"; // 由 'fefl' 替换而来

	private static final String BUFF_TARGET_ART = "TargetArt"; // 由 'ftat' 替换而来
	private static final String[] BUFF_TARGET_ART_ATTACHMENT_POINT = { "Targetattach" // 由 'fta0' 替换而来
			, "Targetattach1", "Targetattach2", "Targetattach3", "Targetattach4" // 由 'fta1' 替换而来
			, "Targetattach5" }; // 由 'fta5' 替换而来
	private static final String BUFF_TARGET_ART_ATTACHMENT_COUNT = "Targetattachcount"; // 由 'ftac' 替换而来
	private static final String BUFF_SPECIAL_ART = "SpecialArt"; // 由 'fsat' 替换而来
	private static final String BUFF_SPECIAL_ART_ATTACHMENT_POINT = "Specialattach"; // 由 'fspt' 替换而来
	private static final String BUFF_EFFECT_ART = "EffectArt"; // 由 'feat' 替换而来
	private static final String BUFF_EFFECT_ART_ATTACHMENT_POINT = "Effectattach"; // 由 'feft' 替换而来
	private static final String BUFF_MISSILE_ART = "Missileart"; // 由 'fmat' 替换而来

	private static final String UNIT_ICON_NORMAL_XY = "Buttonpos"; // 由 'ubpx' 替换而来
	private static final String UNIT_ICON_NORMAL = "Art"; // 由 'uico' 替换而来
	private static final String UNIT_TIP = "Tip"; // 由 'utip' 替换而来
	private static final String UNIT_REVIVE_TIP = "Revivetip"; // 由 'utpr' 替换而来
	private static final String UNIT_AWAKEN_TIP = "Awakentip"; // 由 'uawt' 替换而来
	private static final String UNIT_UBER_TIP = "Ubertip"; // 由 'utub' 替换而来
	private static final String UNIT_HOTKEY = "Hotkey"; // 由 'uhot' 替换而来

	private static final String ITEM_ICON_NORMAL_XY = "Buttonpos"; // 由 'ubpx' 替换而来
	private static final String ITEM_ICON_NORMAL = "Art"; // 由 'iico' 替换而来
	private static final String ITEM_TIP = "Tip"; // 由 'utip' 替换而来
	private static final String ITEM_UBER_TIP = "Ubertip"; // 由 'utub' 替换而来
	private static final String ITEM_DESCRIPTION = "Description"; // 由 'ides' 替换而来
	private static final String ITEM_HOTKEY = "Hotkey"; // 由 'uhot' 替换而来

	private static final String UPGRADE_ICON_NORMAL_XY = "Buttonpos"; // 由 'gbpx' 替换而来
	private static final String UPGRADE_ICON_NORMAL = "Art"; // 由 'gar1' 替换而来
	private static final String UPGRADE_LEVELS = "maxlevel"; // 由 'glvl' 替换而来
	private static final String UPGRADE_TIP = "Tip"; // 由 'gtp1' 替换而来
	private static final String UPGRADE_UBER_TIP = "Ubertip"; // 由 'gub1' 替换而来
	private static final String UPGRADE_HOTKEY = "Hotkey"; // 由 'ghk1' 替换而来

	final Map<War3ID, AbilityUI> rawcodeToUI = new HashMap<>();
	private final Map<War3ID, BuffUI> rawcodeToBuffUI = new HashMap<>();
	private final Map<War3ID, UnitIconUI> rawcodeToUnitUI = new HashMap<>();
	private final Map<War3ID, ItemUI> rawcodeToItemUI = new HashMap<>();
	private final Map<War3ID, List<IconUI>> rawcodeToUpgradeUI = new HashMap<>();
	private final IconUI moveUI;
	private final IconUI stopUI;
	private final IconUI holdPosUI;
	private final IconUI patrolUI;
	private final IconUI attackUI;
	private final IconUI attackGroundUI;
	private final IconUI buildHumanUI;
	private final IconUI buildOrcUI;
	private final IconUI buildNightElfUI;
	private final IconUI buildUndeadUI;
	private final IconUI buildNeutralUI;
	private final IconUI buildNagaUI;
	private final IconUI cancelUI;
	private final IconUI cancelBuildUI;
	private final IconUI cancelTrainUI;
	private final IconUI rallyUI;
	private final IconUI selectSkillUI;
	private final IconUI neutralInteractUI;
	final String disabledPrefix;
	private final Map<COrderButton, OrderButtonUI> buttonToRenderPeer = new HashMap<>();

	public AbilityDataUI(final Warcraft3MapRuntimeObjectData allObjectData, final GameUI gameUI,
			final War3MapViewer viewer) {
		final ObjectData abilityData = allObjectData.getAbilities();
		final ObjectData buffData = allObjectData.getBuffs();
		final ObjectData unitData = allObjectData.getUnits();
		final ObjectData itemData = allObjectData.getItems();
		final ObjectData upgradeData = allObjectData.getUpgrades();
		this.disabledPrefix = gameUI.getSkinField("CommandButtonDisabledArtPath");
		for (final String alias : abilityData.keySet()) {
			final GameObject abilityTypeData = abilityData.get(alias);
			final var part = new com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.AbilityDataUIAbilityDataUIPart1(
					this, ICON_TURN_OFF, ICON_RESEARCH, gameUI, abilityTypeData, ICON_NORMAL);
			part.EFFECT_ART = EFFECT_ART;
			part.ABILITY_HOTKEY_LEARN = ABILITY_HOTKEY_LEARN;
			part.MISSILE_ARC = MISSILE_ARC;
			part.TARGET_ART_ATTACHMENT_POINT = TARGET_ART_ATTACHMENT_POINT;
			part.SPECIAL_ART = SPECIAL_ART;
			part.ABILITY_RESEARCH_UBER_TIP = ABILITY_RESEARCH_UBER_TIP;
			part.ABILITY_HOTKEY_TURNOFF = ABILITY_HOTKEY_TURNOFF;
			part.CASTER_ART_ATTACHMENT_POINT = CASTER_ART_ATTACHMENT_POINT;
			part.SPECIAL_ART_ATTACHMENT_POINT = SPECIAL_ART_ATTACHMENT_POINT;
			part.ABILITY_HOTKEY_NORMAL = ABILITY_HOTKEY_NORMAL;
			part.allObjectData = allObjectData;
			part.LIGHTNING_EFFECTS = LIGHTNING_EFFECTS;
			part.TARGET_ART_ATTACHMENT_COUNT = TARGET_ART_ATTACHMENT_COUNT;
			part.AREA_EFFECT_ART = AREA_EFFECT_ART;
			part.MISSILE_ART = MISSILE_ART;
			part.CASTER_ART = CASTER_ART;
			part.ABILITY_UN_TIP = ABILITY_UN_TIP;
			part.ABILITY_RESEARCH_TIP = ABILITY_RESEARCH_TIP;
			part.ABILITY_TIP = ABILITY_TIP;
			part.ABILITY_EFFECT_SOUND = ABILITY_EFFECT_SOUND;
			part.ICON_TURN_OFF_XY = ICON_TURN_OFF_XY;
			part.ICON_NORMAL_XY = ICON_NORMAL_XY;
			part.ABILITY_UN_UBER_TIP = ABILITY_UN_UBER_TIP;
			part.ICON_RESEARCH_XY = ICON_RESEARCH_XY;
			part.ABILITY_UBER_TIP = ABILITY_UBER_TIP;
			part.CASTER_ART_ATTACHMENT_COUNT = CASTER_ART_ATTACHMENT_COUNT;
			part.TARGET_ART = TARGET_ART;
			part.alias = alias;
			part.ABILITY_EFFECT_SOUND_LOOPED = ABILITY_EFFECT_SOUND_LOOPED;
			part.ICON_TURN_OFF = ICON_TURN_OFF;
			part.ICON_RESEARCH = ICON_RESEARCH;
			part.gameUI = gameUI;
			part.abilityTypeData = abilityTypeData;
			part.ICON_NORMAL = ICON_NORMAL;
			part.run();
		}
		for (final String alias : buffData.keySet()) {
			// 待办：基本可以确定 WC3 里 buff 与技能存在同一张
			// 表里，但我此前已经用了自己写的对象编辑器标签页模拟器，
			// 所以这里把它们分开了……
			final GameObject abilityTypeData = buffData.get(alias);
			final String iconNormalPath = gameUI.trySkinField(abilityTypeData.getFieldAsString(BUFF_ICON_NORMAL, 0));
			final String iconTip = abilityTypeData.getFieldAsString(BUFF_ABILITY_TIP, 0);
			final String iconUberTip = parseUbertip(allObjectData,
					abilityTypeData.getFieldAsString(BUFF_ABILITY_UBER_TIP, 0));
			final Texture iconNormal = gameUI.loadTexture(iconNormalPath);
			final Texture iconNormalDisabled = gameUI.loadTexture(disable(iconNormalPath, this.disabledPrefix));

			final List<EffectAttachmentUI> targetArt = new ArrayList<>();
			final List<String> targetArtPaths = abilityTypeData.getFieldAsList(BUFF_TARGET_ART);
			final int targetAttachmentCount = abilityTypeData.getFieldAsInteger(BUFF_TARGET_ART_ATTACHMENT_COUNT, 0);
			final int targetAttachmentIndexMax = Math.min(targetAttachmentCount - 1, targetArtPaths.size() - 1);
			final int targetIteratorCount = Math.max(targetAttachmentCount, targetArtPaths.size());
			for (int i = 0; i < targetIteratorCount; i++) {
				final String modelPath = targetArtPaths.isEmpty() ? ""
						: targetArtPaths.get(Math.max(0, Math.min(i, targetAttachmentIndexMax)));
				final String attachmentPointKey = tryGet(BUFF_TARGET_ART_ATTACHMENT_POINT, i);
				final List<String> attachmentPoints = abilityTypeData.getFieldAsList(attachmentPointKey);
				targetArt.add(new com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.EffectAttachmentUI(modelPath, attachmentPoints));
			}
			final List<EffectAttachmentUI> specialArt = new ArrayList<>();
			final List<String> specialArtPaths = Arrays
					.asList(abilityTypeData.getFieldAsString(BUFF_SPECIAL_ART, 0).split(","));
			for (int i = 0; i < specialArtPaths.size(); i++) {
				final String modelPath = specialArtPaths.get(i);
				final List<String> attachmentPoints = Arrays
						.asList(abilityTypeData.getFieldAsString(BUFF_SPECIAL_ART_ATTACHMENT_POINT, 0).split(","));
				specialArt.add(new com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.EffectAttachmentUI(modelPath, attachmentPoints));
			}
			final List<EffectAttachmentUI> effectArt = new ArrayList<>();
			final List<String> effectArtPaths = Arrays
					.asList(abilityTypeData.getFieldAsString(BUFF_EFFECT_ART, 0).split(","));
			for (int i = 0; i < effectArtPaths.size(); i++) {
				final String modelPath = effectArtPaths.get(i);
				// 待办：如果这里用于 buff 之类，就会因为
				// 在 buff 元数据上使用技能元数据，很多地方都不妥
				final String effectAttach = abilityTypeData.readSLKTag("Effectattach");
				final List<String> attachmentPoints = ((effectAttach == null) || effectAttach.isEmpty())
						? Collections.emptyList()
						: Arrays.asList(effectAttach);
				effectArt.add(new com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.EffectAttachmentUI(modelPath, attachmentPoints));
			}
			final List<EffectAttachmentUI> missileArt = new ArrayList<>();
			final List<String> missileArtPaths = Arrays
					.asList(abilityTypeData.getFieldAsString(BUFF_MISSILE_ART, 0).split(","));
			for (final String missileArtPath : missileArtPaths) {
				missileArt.add(new com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.EffectAttachmentUI(missileArtPath, Collections.emptyList()));
			}

			final String effectSound = abilityTypeData.getFieldAsString(BUFF_ABILITY_EFFECT_SOUND, 0);
			final String effectSoundLooped = abilityTypeData.getFieldAsString(BUFF_ABILITY_EFFECT_SOUND_LOOPED, 0);

			this.rawcodeToBuffUI.put(War3ID.fromString(alias),
					new com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.BuffUI(new com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.IconUI(iconNormal, iconNormalDisabled, 0, 0, iconTip, iconUberTip, '\0'), targetArt,
							specialArt, effectArt, missileArt, effectSound, effectSoundLooped));
		}
		for (final String alias : unitData.keySet()) {
			final GameObject abilityTypeData = unitData.get(alias);
			final String iconNormalPath = gameUI.trySkinField(abilityTypeData.getFieldAsString(UNIT_ICON_NORMAL, 0));
			final int iconNormalX = abilityTypeData.getFieldAsInteger(UNIT_ICON_NORMAL_XY, 0);
			final int iconNormalY = abilityTypeData.getFieldAsInteger(UNIT_ICON_NORMAL_XY, 1);
			final String iconTip = abilityTypeData.getFieldAsString(UNIT_TIP, 0);
			final String reviveTip = abilityTypeData.getFieldAsString(UNIT_REVIVE_TIP, 0);
			final String awakenTip = abilityTypeData.getFieldAsString(UNIT_AWAKEN_TIP, 0);
			final String iconUberTip = parseUbertip(allObjectData, abilityTypeData.getFieldAsString(UNIT_UBER_TIP, 0));
			final char iconHotkey = getHotkey(abilityTypeData, UNIT_HOTKEY);
			final Texture iconNormal = gameUI.loadTexture(iconNormalPath);
			final Texture iconNormalDisabled = gameUI.loadTexture(disable(iconNormalPath, this.disabledPrefix));
			this.rawcodeToUnitUI.put(War3ID.fromString(alias), new com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.UnitIconUI(iconNormal, iconNormalDisabled,
					iconNormalX, iconNormalY, iconTip, iconUberTip, iconHotkey, reviveTip, awakenTip));
		}
		for (final String alias : itemData.keySet()) {
			final GameObject abilityTypeData = itemData.get(alias);
			final String iconNormalPath = gameUI.trySkinField(abilityTypeData.getFieldAsString(ITEM_ICON_NORMAL, 0));
			final int iconNormalX = abilityTypeData.getFieldAsInteger(ITEM_ICON_NORMAL_XY, 0);
			final int iconNormalY = abilityTypeData.getFieldAsInteger(ITEM_ICON_NORMAL_XY, 1);
			final String iconTip = abilityTypeData.getFieldAsString(ITEM_TIP, 0);
			final String iconUberTip = parseUbertip(allObjectData, abilityTypeData.getFieldAsString(ITEM_UBER_TIP, 0));
			final String iconDescription = abilityTypeData.getFieldAsString(ITEM_DESCRIPTION, 0);
			final char iconHotkey = getHotkey(abilityTypeData, ITEM_HOTKEY);
			final Texture iconNormal = gameUI.loadTexture(iconNormalPath);
			final Texture iconNormalDisabled = gameUI.loadTexture(disable(iconNormalPath, this.disabledPrefix));
			this.rawcodeToItemUI
					.put(War3ID.fromString(alias),
							new com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.ItemUI(
									new com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.IconUI(iconNormal, iconNormalDisabled, iconNormalX, iconNormalY, iconTip,
											iconUberTip, iconHotkey),
									abilityTypeData.getName(), iconDescription, iconNormalPath));
		}
		for (final String alias : upgradeData.keySet()) {
			final GameObject upgradeTypeData = upgradeData.get(alias);
			final int upgradeLevels = upgradeTypeData.getFieldAsInteger(UPGRADE_LEVELS, 0);
			final int iconNormalX = upgradeTypeData.getFieldAsInteger(UPGRADE_ICON_NORMAL_XY, 0);
			final int iconNormalY = upgradeTypeData.getFieldAsInteger(UPGRADE_ICON_NORMAL_XY, 1);
			final List<IconUI> upgradeIconsByLevel = new ArrayList<>();
			for (int upgradeLevelValue = 0; upgradeLevelValue < upgradeLevels; upgradeLevelValue++) {
				final String iconTip = upgradeTypeData.getFieldAsString(UPGRADE_TIP, upgradeLevelValue);
				final String iconUberTip = parseUbertip(allObjectData,
						upgradeTypeData.getFieldAsString(UPGRADE_UBER_TIP, upgradeLevelValue));
				final String iconNormalPath = gameUI
						.trySkinField(upgradeTypeData.getFieldAsString(UPGRADE_ICON_NORMAL, upgradeLevelValue));
				final char iconHotkey = getHotkey(upgradeTypeData, UPGRADE_HOTKEY, upgradeLevelValue);
				final Texture iconNormal = gameUI.loadTexture(iconNormalPath);
				final Texture iconNormalDisabled = gameUI.loadTexture(disable(iconNormalPath, this.disabledPrefix));
				upgradeIconsByLevel.add(new com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.IconUI(iconNormal, iconNormalDisabled, iconNormalX, iconNormalY, iconTip,
						iconUberTip, iconHotkey));
			}
			this.rawcodeToUpgradeUI.put(War3ID.fromString(alias), upgradeIconsByLevel);
		}
		this.moveUI = createBuiltInIconUI(gameUI, "CmdMove", this.disabledPrefix);
		this.stopUI = createBuiltInIconUI(gameUI, "CmdStop", this.disabledPrefix);
		this.holdPosUI = createBuiltInIconUI(gameUI, "CmdHoldPos", this.disabledPrefix);
		this.patrolUI = createBuiltInIconUI(gameUI, "CmdPatrol", this.disabledPrefix);
		this.attackUI = createBuiltInIconUI(gameUI, "CmdAttack", this.disabledPrefix);
		this.buildHumanUI = createBuiltInIconUI(gameUI, "CmdBuildHuman", this.disabledPrefix);
		this.buildOrcUI = createBuiltInIconUI(gameUI, "CmdBuildOrc", this.disabledPrefix);
		this.buildNightElfUI = createBuiltInIconUI(gameUI, "CmdBuildNightElf", this.disabledPrefix);
		this.buildUndeadUI = createBuiltInIconUI(gameUI, "CmdBuildUndead", this.disabledPrefix);
		this.buildNagaUI = createBuiltInIconUISplit(gameUI, "CmdBuildNaga", "CmdBuildOrc",
				abilityData.get(War3ID.fromString("AGbu")), this.disabledPrefix);
		this.buildNeutralUI = createBuiltInIconUI(gameUI, "CmdBuild", this.disabledPrefix);
		this.attackGroundUI = createBuiltInIconUI(gameUI, "CmdAttackGround", this.disabledPrefix);
		this.cancelUI = createBuiltInIconUI(gameUI, "CmdCancel", this.disabledPrefix);
		this.cancelBuildUI = createBuiltInIconUI(gameUI, "CmdCancelBuild", this.disabledPrefix);
		this.cancelTrainUI = createBuiltInIconUI(gameUI, "CmdCancelTrain", this.disabledPrefix);
		this.rallyUI = createBuiltInIconUI(gameUI, "CmdRally", this.disabledPrefix);
		this.selectSkillUI = createBuiltInIconUI(gameUI, "CmdSelectSkill", this.disabledPrefix);
		this.neutralInteractUI = getUI(War3ID.fromString("Anei")).getOnIconUI(0);
	}

	static String parseUbertip(final Warcraft3MapRuntimeObjectData allObjectData, final String originalText) {
		String tooltipText = originalText;
		int openBracketIndex = tooltipText.indexOf('<');
		int closeBracketIndex = tooltipText.indexOf('>');
		while ((openBracketIndex < closeBracketIndex) && (openBracketIndex != -1)) {
			final String textBefore = tooltipText.substring(0, openBracketIndex);
			final String textAfter = tooltipText.substring(closeBracketIndex + 1);
			final String codeText = tooltipText.substring(openBracketIndex + 1, closeBracketIndex);
			final String[] codeTextParts = codeText.split(",");
			String valueText = "";
			boolean percent = false;
			if (((codeTextParts.length == 2)
					|| ((codeTextParts.length == 3) && (percent = "%".equals(codeTextParts[2]))))) {
				final String rawcode = codeTextParts[0];
				GameObject unit = allObjectData.getUnits().get(rawcode);
				if (unit == null) {
					unit = allObjectData.getItems().get(rawcode);
				}
				if (unit == null) {
					unit = allObjectData.getAbilities().get(rawcode);
				}
				if (unit != null) {
					if (percent) {
						valueText = Integer.toString((int) (unit.readSLKTagFloat(codeTextParts[1]) * 100f));
					} else {
						valueText = unit.readSLKTag(codeTextParts[1]);
					}
				} else {
					valueText = codeText + "{missing}";
				}
			}

			// 待办：若所有循环迭代共用一个
			// StringBuilder，可减少 java.lang.String 的内存分配
			tooltipText = textBefore + valueText + textAfter;

			openBracketIndex = tooltipText.indexOf('<');
			closeBracketIndex = tooltipText.indexOf('>');
		}
		return tooltipText;
	}

	char getHotkey(final GameObject abilityTypeData, final String abilityHotkeyNormal) {
		return getHotkey(abilityTypeData, abilityHotkeyNormal, 0);
	}

	char getHotkey(final GameObject abilityTypeData, final String abilityHotkeyNormal, final int index) {
		final String iconHotkeyString = abilityTypeData.getFieldAsString(abilityHotkeyNormal, index);
		final char itemHotkey = getHotkeyChar(iconHotkeyString);
		return itemHotkey;
	}

	IconUI createBuiltInIconUI(final GameUI gameUI, final String key, final String disabledPrefix) {
		final Element builtInAbility = gameUI.getSkinData().get(key);
		final String iconPath = gameUI.trySkinField(builtInAbility.getField("Art"));
		final Texture icon = gameUI.loadTexture(iconPath);
		final Texture iconDisabled = gameUI.loadTexture(disable(iconPath, disabledPrefix));
		final int buttonPositionX = builtInAbility.getFieldValue("Buttonpos", 0);
		final int buttonPositionY = builtInAbility.getFieldValue("Buttonpos", 1);
		final String tip = builtInAbility.getField("Tip");
		final String uberTip = builtInAbility.getField("UberTip");
		final String hotkeyString = builtInAbility.getField("Hotkey");
		final char hotkey = getHotkeyChar(hotkeyString);
		return new com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.IconUI(icon, iconDisabled, buttonPositionX, buttonPositionY, tip, uberTip, hotkey);
	}

	private IconUI createBuiltInIconUISplit(final GameUI gameUI, final String key, final String funckey,
			final GameObject worldEditorObject, final String disabledPrefix) {
		final Element builtInAbility = gameUI.getSkinData().get(key);
		final Element builtInAbilityFunc = gameUI.getSkinData().get(funckey);
		String iconPath = gameUI.trySkinField(builtInAbilityFunc.getField("Art"));
		final String worldEditorValue = worldEditorObject.getField("Art");
		if (worldEditorValue.length() > 0) {
			iconPath = worldEditorValue;
		}
		final Texture icon = gameUI.loadTexture(iconPath);
		final Texture iconDisabled = gameUI.loadTexture(disable(iconPath, disabledPrefix));
		final int buttonPositionX = builtInAbilityFunc.getFieldValue("Buttonpos", 0);
		final int buttonPositionY = builtInAbilityFunc.getFieldValue("Buttonpos", 1);
		final String tip = builtInAbility.getField("Tip");
		final String uberTip = builtInAbility.getField("UberTip");
		final String hotkeyString = builtInAbility.getField("Hotkey");
		final char hotkey = getHotkeyChar(hotkeyString);
		return new com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.IconUI(icon, iconDisabled, buttonPositionX, buttonPositionY, tip, uberTip, hotkey);
	}

	private char getHotkeyChar(final String hotkeyString) {
		if (hotkeyString.length() > 1) {
			boolean anyNonDigit = false;
			for (int i = 0; i < hotkeyString.length(); i++) {
				if (!Character.isDigit(hotkeyString.charAt(i))) {
					anyNonDigit = true;
				}
			}
			if (!anyNonDigit) {
				final int hotkeyInt = Integer.parseInt(hotkeyString);
				if (hotkeyInt == 512) {
					return WarsmashConstants.SPECIAL_ESCAPE_KEYCODE;
				}
				return (char) hotkeyInt;
			} else {
				String resultStr;
				try {
					resultStr = new java.lang.String(hotkeyString.getBytes(), "utf-8");
				}
				catch (final UnsupportedEncodingException e) {
					LOGGER.catching(e);
					return '\0';
				}
				final char result = resultStr.charAt(0);
				LOGGER.info("weird hotkey: " + result);
				return result;
			}
		}
		return hotkeyString.length() > 0 ? hotkeyString.charAt(0) : '\0';
	}

	public AbilityUI getUI(final War3ID rawcode) {
		return this.rawcodeToUI.get(rawcode);
	}

	public BuffUI getBuffUI(final War3ID rawcode) {
		return this.rawcodeToBuffUI.get(rawcode);
	}

	public UnitIconUI getUnitUI(final War3ID rawcode) {
		return this.rawcodeToUnitUI.get(rawcode);
	}

	public ItemUI getItemUI(final War3ID rawcode) {
		return this.rawcodeToItemUI.get(rawcode);
	}

	public IconUI getUpgradeUI(final War3ID rawcode, final int level) {
		final List<IconUI> upgradeUI = this.rawcodeToUpgradeUI.get(rawcode);
		if (upgradeUI != null) {
			if (level < upgradeUI.size()) {
				return upgradeUI.get(level);
			} else {
				return upgradeUI.get(upgradeUI.size() - 1);
			}
		}
		return null;
	}

	public static String disable(final String path, final String disabledPrefix) {
		final int slashIndex = path.lastIndexOf('\\');
		String name = path;
		if (slashIndex != -1) {
			name = path.substring(slashIndex + 1);
		}
		return disabledPrefix + "DIS" + name;
	}

	public IconUI getMoveUI() {
		return this.moveUI;
	}

	public IconUI getStopUI() {
		return this.stopUI;
	}

	public IconUI getHoldPosUI() {
		return this.holdPosUI;
	}

	public IconUI getPatrolUI() {
		return this.patrolUI;
	}

	public IconUI getAttackUI() {
		return this.attackUI;
	}

	public IconUI getAttackGroundUI() {
		return this.attackGroundUI;
	}

	public IconUI getBuildHumanUI() {
		return this.buildHumanUI;
	}

	public IconUI getBuildNightElfUI() {
		return this.buildNightElfUI;
	}

	public IconUI getBuildOrcUI() {
		return this.buildOrcUI;
	}

	public IconUI getBuildUndeadUI() {
		return this.buildUndeadUI;
	}

	public IconUI getBuildNagaUI() {
		return this.buildNagaUI;
	}

	public IconUI getBuildNeutralUI() {
		return this.buildNeutralUI;
	}

	public IconUI getCancelUI() {
		return this.cancelUI;
	}

	public IconUI getCancelBuildUI() {
		return this.cancelBuildUI;
	}

	public IconUI getCancelTrainUI() {
		return this.cancelTrainUI;
	}

	public IconUI getRallyUI() {
		return this.rallyUI;
	}

	public IconUI getSelectSkillUI() {
		return this.selectSkillUI;
	}

	public IconUI getNeutralInteractUI() {
		return this.neutralInteractUI;
	}

	public String getDisabledPrefix() {
		return this.disabledPrefix;
	}

	String tryGet(final String[] ids, final int index) {
		if ((index >= 0) && (index < ids.length)) {
			return ids[index];
		}
		return ids[ids.length - 1];
	}

	public OrderButtonUI getRenderPeer(final COrderButton orderButton) {
		return this.buttonToRenderPeer.get(orderButton);
	}

	public void createRenderPeer(final COrderButton orderButton) {
		this.buttonToRenderPeer.put(orderButton, new com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.OrderButtonUI());
	}

	public void removeRenderPeer(final COrderButton orderButton) {
		this.buttonToRenderPeer.remove(orderButton);
	}
}
