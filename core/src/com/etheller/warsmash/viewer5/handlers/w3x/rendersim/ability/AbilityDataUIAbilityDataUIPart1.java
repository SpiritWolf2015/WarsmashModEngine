package com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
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
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbilityFields;

public class AbilityDataUIAbilityDataUIPart1 {
	public String ICON_TURN_OFF;
	public String ICON_RESEARCH;
	public GameUI gameUI;
	public GameObject abilityTypeData;
	public String ICON_NORMAL;
	public String EFFECT_ART;
	public String ABILITY_HOTKEY_LEARN;
	public String MISSILE_ARC;
	public String[] TARGET_ART_ATTACHMENT_POINT;
	public String SPECIAL_ART;
	public String ABILITY_RESEARCH_UBER_TIP;
	public String ABILITY_HOTKEY_TURNOFF;
	public String[] CASTER_ART_ATTACHMENT_POINT;
	public String SPECIAL_ART_ATTACHMENT_POINT;
	public String ABILITY_HOTKEY_NORMAL;
	public Warcraft3MapRuntimeObjectData allObjectData;
	public String LIGHTNING_EFFECTS;
	public String TARGET_ART_ATTACHMENT_COUNT;
	public String AREA_EFFECT_ART;
	public String MISSILE_ART;
	public String CASTER_ART;
	public String ABILITY_UN_TIP;
	public String ABILITY_RESEARCH_TIP;
	public String ABILITY_TIP;
	public String ABILITY_EFFECT_SOUND;
	public String ICON_TURN_OFF_XY;
	public String ICON_NORMAL_XY;
	public String ABILITY_UN_UBER_TIP;
	public String ICON_RESEARCH_XY;
	public String ABILITY_UBER_TIP;
	public String CASTER_ART_ATTACHMENT_COUNT;
	public String TARGET_ART;
	public String alias;
	public String ABILITY_EFFECT_SOUND_LOOPED;
	public final AbilityDataUI outer;
	public AbilityDataUIAbilityDataUIPart1(final AbilityDataUI outer, final String ICON_TURN_OFF, final String ICON_RESEARCH, final GameUI gameUI, final GameObject abilityTypeData, final String ICON_NORMAL) {
		this.outer = outer;
		this.EFFECT_ART = EFFECT_ART;
		this.ABILITY_HOTKEY_LEARN = ABILITY_HOTKEY_LEARN;
		this.MISSILE_ARC = MISSILE_ARC;
		this.TARGET_ART_ATTACHMENT_POINT = TARGET_ART_ATTACHMENT_POINT;
		this.SPECIAL_ART = SPECIAL_ART;
		this.ABILITY_RESEARCH_UBER_TIP = ABILITY_RESEARCH_UBER_TIP;
		this.ABILITY_HOTKEY_TURNOFF = ABILITY_HOTKEY_TURNOFF;
		this.CASTER_ART_ATTACHMENT_POINT = CASTER_ART_ATTACHMENT_POINT;
		this.SPECIAL_ART_ATTACHMENT_POINT = SPECIAL_ART_ATTACHMENT_POINT;
		this.ABILITY_HOTKEY_NORMAL = ABILITY_HOTKEY_NORMAL;
		this.allObjectData = allObjectData;
		this.LIGHTNING_EFFECTS = LIGHTNING_EFFECTS;
		this.TARGET_ART_ATTACHMENT_COUNT = TARGET_ART_ATTACHMENT_COUNT;
		this.AREA_EFFECT_ART = AREA_EFFECT_ART;
		this.MISSILE_ART = MISSILE_ART;
		this.CASTER_ART = CASTER_ART;
		this.ABILITY_UN_TIP = ABILITY_UN_TIP;
		this.ABILITY_RESEARCH_TIP = ABILITY_RESEARCH_TIP;
		this.ABILITY_TIP = ABILITY_TIP;
		this.ABILITY_EFFECT_SOUND = ABILITY_EFFECT_SOUND;
		this.ICON_TURN_OFF_XY = ICON_TURN_OFF_XY;
		this.ICON_NORMAL_XY = ICON_NORMAL_XY;
		this.ABILITY_UN_UBER_TIP = ABILITY_UN_UBER_TIP;
		this.ICON_RESEARCH_XY = ICON_RESEARCH_XY;
		this.ABILITY_UBER_TIP = ABILITY_UBER_TIP;
		this.CASTER_ART_ATTACHMENT_COUNT = CASTER_ART_ATTACHMENT_COUNT;
		this.TARGET_ART = TARGET_ART;
		this.alias = alias;
		this.ABILITY_EFFECT_SOUND_LOOPED = ABILITY_EFFECT_SOUND_LOOPED;

		this.ICON_TURN_OFF = ICON_TURN_OFF;
		this.ICON_RESEARCH = ICON_RESEARCH;
		this.gameUI = gameUI;
		this.abilityTypeData = abilityTypeData;
		this.ICON_NORMAL = ICON_NORMAL;

	}

	public void run() {

			final String iconResearchPath = gameUI.trySkinField(abilityTypeData.getFieldAsString(ICON_RESEARCH, 0));
			final String iconNormalPath = gameUI.trySkinField(abilityTypeData.getFieldAsString(ICON_NORMAL, 0));
			final String iconTurnOffPath = gameUI.trySkinField(abilityTypeData.getFieldAsString(ICON_TURN_OFF, 0));
			final char iconHotkey = this.outer.getHotkey(abilityTypeData, ABILITY_HOTKEY_NORMAL);
			final char iconTurnOffHotkey = this.outer.getHotkey(abilityTypeData, ABILITY_HOTKEY_TURNOFF);
			final String iconResearchTip = abilityTypeData.getFieldAsString(ABILITY_RESEARCH_TIP, 0);
			final String iconResearchUberTip = this.outer.parseUbertip(allObjectData,
					abilityTypeData.getFieldAsString(ABILITY_RESEARCH_UBER_TIP, 0));
			final char iconResearchHotkey = this.outer.getHotkey(abilityTypeData, ABILITY_HOTKEY_LEARN);
			final int iconResearchX = abilityTypeData.getFieldAsInteger(ICON_RESEARCH_XY, 0);
			final int iconResearchY = abilityTypeData.getFieldAsInteger(ICON_RESEARCH_XY, 1);
			final int iconNormalX = abilityTypeData.getFieldAsInteger(ICON_NORMAL_XY, 0);
			final int iconNormalY = abilityTypeData.getFieldAsInteger(ICON_NORMAL_XY, 1);
			final int iconTurnOffX = abilityTypeData.getFieldAsInteger(ICON_TURN_OFF_XY, 0);
			final int iconTurnOffY = abilityTypeData.getFieldAsInteger(ICON_TURN_OFF_XY, 1);
			final Texture iconResearch = gameUI.loadTexture(iconResearchPath);
			final Texture iconResearchDisabled = gameUI.loadTexture(this.outer.disable(iconResearchPath, this.outer.disabledPrefix));
			final Texture iconNormal = gameUI.loadTexture(iconNormalPath);
			final Texture iconNormalDisabled = gameUI.loadTexture(this.outer.disable(iconNormalPath, this.outer.disabledPrefix));
			final Texture iconTurnOff = gameUI.loadTexture(iconTurnOffPath);
			final Texture iconTurnOffDisabled = gameUI.loadTexture(this.outer.disable(iconTurnOffPath, this.outer.disabledPrefix));

			final List<IconUI> turnOffIconUIs = new ArrayList<>();
			final List<IconUI> normalIconUIs = new ArrayList<>();
			final int levels = Math.max(1, abilityTypeData.getFieldAsInteger(AbilityFields.LEVELS, 0));
			for (int i = 0; i < levels; i++) {
				final String iconTip = abilityTypeData.getFieldAsString(ABILITY_TIP, i);
				final String iconUberTip = this.outer.parseUbertip(allObjectData,
						abilityTypeData.getFieldAsString(ABILITY_UBER_TIP, i));
				final String iconTurnOffTip = abilityTypeData.getFieldAsString(ABILITY_UN_TIP, i);
				final String iconTurnOffUberTip = this.outer.parseUbertip(allObjectData,
						abilityTypeData.getFieldAsString(ABILITY_UN_UBER_TIP, i));

				normalIconUIs.add(new IconUI(iconNormal, iconNormalDisabled, iconNormalX, iconNormalY, iconTip,
						iconUberTip, iconHotkey));
				turnOffIconUIs.add(new IconUI(iconTurnOff, iconTurnOffDisabled, iconTurnOffX, iconTurnOffY,
						iconTurnOffTip, iconTurnOffUberTip, iconTurnOffHotkey));
			}

			final List<EffectAttachmentUI> casterArt = new ArrayList<>();
			final List<String> casterArtPaths = abilityTypeData.getFieldAsList(CASTER_ART);
			final int casterAttachmentCount = abilityTypeData.getFieldAsInteger(CASTER_ART_ATTACHMENT_COUNT, 0);
			final int casterAttachmentIndexMax = Math.min(casterAttachmentCount - 1, casterArtPaths.size() - 1);
			final int casterIteratorCount = Math.max(casterAttachmentCount, casterArtPaths.size());
			for (int i = 0; i < casterIteratorCount; i++) {
				final String modelPath = casterArtPaths.isEmpty() ? ""
						: casterArtPaths.get(Math.max(0, Math.min(i, casterAttachmentIndexMax)));
				final String attachmentPointKey = this.outer.tryGet(CASTER_ART_ATTACHMENT_POINT, i);
				final List<String> attachmentPoints = abilityTypeData.getFieldAsList(attachmentPointKey);
				casterArt.add(new EffectAttachmentUI(modelPath, attachmentPoints));
			}
			final List<EffectAttachmentUI> targetArt = new ArrayList<>();
			final List<String> targetArtPaths = abilityTypeData.getFieldAsList(TARGET_ART);
			final int targetAttachmentCount = abilityTypeData.getFieldAsInteger(TARGET_ART_ATTACHMENT_COUNT, 0);
			final int targetAttachmentIndexMax = Math.min(targetAttachmentCount - 1, targetArtPaths.size() - 1);
			final int targetIteratorCount = Math.max(targetAttachmentCount, targetArtPaths.size());
			for (int i = 0; i < targetIteratorCount; i++) {
				final String modelPath = targetArtPaths.get(Math.max(0, Math.min(i, targetAttachmentIndexMax)));
				final String attachmentPointKey = this.outer.tryGet(TARGET_ART_ATTACHMENT_POINT, i);
				final List<String> attachmentPoints = abilityTypeData.getFieldAsList(attachmentPointKey);
				targetArt.add(new EffectAttachmentUI(modelPath, attachmentPoints));
			}
			final List<EffectAttachmentUI> specialArt = new ArrayList<>();
			final List<String> specialArtPaths = Arrays
					.asList(abilityTypeData.getFieldAsString(SPECIAL_ART, 0).split(","));
			for (int i = 0; i < specialArtPaths.size(); i++) {
				final String modelPath = specialArtPaths.get(i);
				final List<String> attachmentPoints = Arrays
						.asList(abilityTypeData.getFieldAsString(SPECIAL_ART_ATTACHMENT_POINT, 0).split(","));
				specialArt.add(new EffectAttachmentUI(modelPath, attachmentPoints));
			}
			final List<EffectAttachmentUI> effectArt = new ArrayList<>();
			final List<String> effectArtPaths = Arrays
					.asList(abilityTypeData.getFieldAsString(EFFECT_ART, 0).split(","));
			for (int i = 0; i < effectArtPaths.size(); i++) {
				final String modelPath = effectArtPaths.get(i);
				// TODO so if this.outer is used with buffs or whatever, it would break because of
				// using ability meta on buff meta, just bad in a lot of ways
				final String effectAttach = abilityTypeData.readSLKTag("Effectattach");
				final List<String> attachmentPoints = ((effectAttach == null) || effectAttach.isEmpty())
						? Collections.emptyList()
						: Arrays.asList(effectAttach);
				effectArt.add(new EffectAttachmentUI(modelPath, attachmentPoints));
			}
			final List<EffectAttachmentUI> areaEffectArt = new ArrayList<>();
			final List<String> areaEffectArtPaths = Arrays
					.asList(abilityTypeData.getFieldAsString(AREA_EFFECT_ART, 0).split(","));
			for (final String areaEffectArtPath : areaEffectArtPaths) {
				areaEffectArt.add(new EffectAttachmentUI(areaEffectArtPath, Collections.emptyList()));
			}
			final List<EffectAttachmentUIMissile> missileArt = new ArrayList<>();
			final List<String> missileArtPaths = Arrays
					.asList(abilityTypeData.getFieldAsString(MISSILE_ART, 0).split(","));

			final float missileArc = abilityTypeData.getFieldAsFloat(MISSILE_ARC, 0);
			for (final String missileArtPath : missileArtPaths) {
				missileArt.add(new EffectAttachmentUIMissile(missileArtPath, Collections.emptyList(), missileArc));
			}

			final List<String> LightningEffectList = Arrays
					.asList(abilityTypeData.getFieldAsString(LIGHTNING_EFFECTS, 0).split(","));
			final List<War3ID> LightningEffects = new ArrayList<>();

			for (final String lightning : LightningEffectList) {
				if ((lightning != null) && !lightning.isBlank()) {
					LightningEffects.add(War3ID.fromString(lightning));
				}
			}

			final String effectSound = abilityTypeData.getFieldAsString(ABILITY_EFFECT_SOUND, 0);
			final String effectSoundLooped = abilityTypeData.getFieldAsString(ABILITY_EFFECT_SOUND_LOOPED, 0);

			this.outer.rawcodeToUI.put(War3ID.fromString(alias),
					new AbilityUI(
							new IconUI(iconResearch, iconResearchDisabled, iconResearchX, iconResearchY,
									iconResearchTip, iconResearchUberTip, iconResearchHotkey),
							normalIconUIs, turnOffIconUIs, casterArt, targetArt, specialArt, effectArt, areaEffectArt,
							missileArt, LightningEffects, effectSound, effectSoundLooped));
	}
}
