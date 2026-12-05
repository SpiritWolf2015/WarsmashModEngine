package com.etheller.warsmash.parsers.jass;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.etheller.interpreter.ast.debug.JassException;
import com.etheller.interpreter.ast.execution.JassThread;
import com.etheller.interpreter.ast.function.JassFunction;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.scope.trigger.RemovableTriggerEvent;
import com.etheller.interpreter.ast.scope.trigger.Trigger;
import com.etheller.interpreter.ast.scope.trigger.TriggerBooleanExpression;
import com.etheller.interpreter.ast.scope.trigger.TriggerIntegerExpression;
import com.etheller.interpreter.ast.scope.variableevent.CLimitOp;
import com.etheller.interpreter.ast.util.CHandle;
import com.etheller.interpreter.ast.util.JassLog;
import com.etheller.interpreter.ast.util.JassProgram;
import com.etheller.interpreter.ast.util.JassSettings;
import com.etheller.interpreter.ast.value.BooleanJassValue;
import com.etheller.interpreter.ast.value.CodeJassValue;
import com.etheller.interpreter.ast.value.HandleJassType;
import com.etheller.interpreter.ast.value.HandleJassTypeConstructor;
import com.etheller.interpreter.ast.value.HandleJassValue;
import com.etheller.interpreter.ast.value.IntegerJassValue;
import com.etheller.interpreter.ast.value.JassType;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.JassValueVisitor;
import com.etheller.interpreter.ast.value.PrimitiveJassType;
import com.etheller.interpreter.ast.value.RealJassValue;
import com.etheller.interpreter.ast.value.StaticStructTypeJassValue;
import com.etheller.interpreter.ast.value.StringJassValue;
import com.etheller.interpreter.ast.value.visitor.BooleanJassValueVisitor;
import com.etheller.interpreter.ast.value.visitor.CodeJassValueVisitor;
import com.etheller.interpreter.ast.value.visitor.IntegerJassValueVisitor;
import com.etheller.interpreter.ast.value.visitor.JassTypeGettingValueVisitor;
import com.etheller.interpreter.ast.value.visitor.ObjectJassValueVisitor;
import com.etheller.interpreter.ast.value.visitor.RealJassValueVisitor;
import com.etheller.interpreter.ast.value.visitor.StaticStructTypeJassValueVisitor;
import com.etheller.interpreter.ast.value.visitor.StringJassValueVisitor;
import com.etheller.interpreter.ast.value.visitor.WrappedStringJassValueVisitor;
import com.etheller.warsmash.datasources.DataSource;
import com.etheller.warsmash.parsers.fdf.GameSkin;
import com.etheller.warsmash.parsers.fdf.GameUI;
import com.etheller.warsmash.parsers.fdf.datamodel.AnchorDefinition;
import com.etheller.warsmash.parsers.fdf.datamodel.FramePoint;
import com.etheller.warsmash.parsers.fdf.frames.SetPoint;
import com.etheller.warsmash.parsers.fdf.frames.StringFrame;
import com.etheller.warsmash.parsers.fdf.frames.UIFrame;
import com.etheller.warsmash.parsers.jass.scope.CommonTriggerExecutionScope;
import com.etheller.warsmash.parsers.jass.triggers.BoolExprAnd;
import com.etheller.warsmash.parsers.jass.triggers.BoolExprCondition;
import com.etheller.warsmash.parsers.jass.triggers.BoolExprFilter;
import com.etheller.warsmash.parsers.jass.triggers.BoolExprNot;
import com.etheller.warsmash.parsers.jass.triggers.BoolExprOr;
import com.etheller.warsmash.parsers.jass.triggers.EnumSetHandle;
import com.etheller.warsmash.parsers.jass.triggers.HandleList;
import com.etheller.warsmash.parsers.jass.triggers.IntExpr;
import com.etheller.warsmash.parsers.jass.triggers.LocationJass;
import com.etheller.warsmash.parsers.jass.triggers.StringList;
import com.etheller.warsmash.parsers.jass.triggers.TriggerAction;
import com.etheller.warsmash.parsers.jass.triggers.TriggerCondition;
import com.etheller.warsmash.parsers.jass.triggers.UnitGroup;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.units.GameObject;
import com.etheller.warsmash.units.manager.MutableObjectData.WorldEditorDataType;
import com.etheller.warsmash.util.RawcodeUtils;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.Bounds;
import com.etheller.warsmash.viewer5.Scene;
import com.etheller.warsmash.viewer5.handlers.mdx.Sequence;
import com.etheller.warsmash.viewer5.handlers.w3x.AnimationTokens.PrimaryTag;
import com.etheller.warsmash.viewer5.handlers.w3x.AnimationTokens.SecondaryTag;
import com.etheller.warsmash.viewer5.handlers.w3x.TextTag;
import com.etheller.warsmash.viewer5.handlers.w3x.UnitSound;
import com.etheller.warsmash.viewer5.handlers.w3x.War3MapViewer;
import com.etheller.warsmash.viewer5.handlers.w3x.camera.CustomCameraSetup;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingGrid;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderDestructable;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderSpellEffect;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.AbilityDataUI;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.IconUI;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.ItemUI;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.OrderButtonUI;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructableType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CItem;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CItemType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUpgradeType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.HandleIdAllocator;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityCategory;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityDisableType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.COrderButton;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.COrderButton.JassOrderButtonType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.GetAbilityByRawcodeVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.autocast.AutocastType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.CBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.CDestructableBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.CLevelingAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.GenericSingleIconActiveAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.harvest.CAbilityHarvest;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.hero.CAbilityHero;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.inventory.CAbilityInventory;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.jass.CAbilityJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.jass.CAbilityOrderButtonJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.jass.CBuffJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.mine.CAbilityBlightedGoldMine;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.neutral.CAbilityWayGate;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.util.CBuffStun;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.util.CBuffTimedLife;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityPointTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTargetVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTargetVisitorJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.CAbilityType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.jass.CAbilityTypeJassDefinition;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.jass.CodeJassValueBehaviorExpr;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.ability.AbilityBuilderAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.ability.AbilityBuilderActiveAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.ability.GetABAbilityByRawcodeVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.buff.ABDestructableBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.buff.ABPermanentPassiveBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.buff.ABTargetingBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.buff.ABTimedArtBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.buff.ABTimedBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.buff.ABTimedTargetingBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.buff.ABTimedTickingBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.buff.ABTimedTickingPausedBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.buff.ABTimedTickingPostDeathBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABAction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.event.ABTimeOfDayEvent;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.jass.ABActionJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.jass.ABConditionJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.AbilityBuilderConfiguration;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.AbilityBuilderDupe;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.AbilityBuilderParser;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.AbilityBuilderType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.template.DataFieldLetter;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.projectile.ABCollisionProjectileListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.projectile.ABProjectileListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.timer.ABTimer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.types.impl.CAbilityTypeAbilityBuilderLevelData;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai.AIDifficulty;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.BehaviorTargetVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehavior;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehaviorAttackListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehaviorCategory;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.jass.CAbstractRangedBehaviorJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.jass.CBehaviorJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.jass.CRangedBehaviorJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CAbilityProjectileListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CAttackProjectile;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CProjectile;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.config.CPlayerAPI;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.config.War3MapConfig;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.item.CItemTypeJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIdUtils;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CAllianceType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CMapControl;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CMapFlag;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CMapPlacement;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerColor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerGameResult;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerScore;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerState;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerUnitOrderExecutor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CRace;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CRacePreference;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CStartLocPrio;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.vision.CCircleFogModifier;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.vision.CFogModifierJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.vision.CFogModifierJassMulti;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.vision.CFogModifierJassSingle;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.vision.CRectFogModifier;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.region.CRegion;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.region.CRegionTriggerEnter;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.region.CRegionTriggerLeave;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.sound.CMIDISound;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.sound.CSound;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.sound.CSoundFilename;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.sound.CSoundFromLabel;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.state.CGameState;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.state.CUnitState;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.timers.CTimer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.timers.CTimerJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.timers.CTimerJassBase;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.timers.CTimerNativeEvent;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.timers.CTimerSleepAction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.JassGameEventsWar3;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CAttackTypeJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CBlendMode;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CCameraField;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CDamageType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CEffectType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CFogState;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CGameSpeed;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CGameType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CMapDensity;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CMapDifficulty;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CPathingTypeJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CPlayerSlotState;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CRarityControl;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CSoundType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CSoundVolumeGroup;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CTexMapFlags;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CVersion;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CWeaponSoundTypeJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.CUnitTypeJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.NonStackingStatBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.NonStackingStatBuffType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.StateModBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.StateModBuffType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.BooleanAbilityActivationReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.BooleanAbilityTargetCheckReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.CHashtable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.CWidgetAbilityTargetCheckReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.ExternStringMsgTargetCheckReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.PointAbilityTargetCheckReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.ResourceType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.SimulationRenderComponentLightning;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.SimulationRenderComponentLightningMovable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.TextTagConfigType;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.WarsmashUI;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.dialog.CScriptDialog;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.dialog.CScriptDialogButton;

import net.warsmash.parsers.jass.SmashJassParser;

public class Jass2 {
	static final Logger LOGGER = LogManager.getLogger(Jass2.class);

	public static final boolean REPORT_SYNTAX_ERRORS = true;

	public static CommonEnvironment loadCommon(final DataSource dataSource, final Viewport uiViewport,
			final Scene uiScene, final War3MapViewer war3MapViewer, final WarsmashUI meleeUI, final String... files) {

		final JassProgram jassProgramVisitor = new JassProgram();
		final CommonEnvironment environment = new CommonEnvironment(jassProgramVisitor, dataSource, uiViewport, uiScene,
				war3MapViewer, meleeUI, files);
		for (final String file : files) {
			String jassFilePath = file;
			if (!dataSource.has(jassFilePath)) {
				jassFilePath = jassFilePath
						.substring(Math.max(jassFilePath.lastIndexOf('/'), jassFilePath.lastIndexOf('\\')) + 1);
			}
			if (!dataSource.has(jassFilePath)) {
				final String lowerCaseDirectoryPath = file.toLowerCase(Locale.US);
				final String lowerCaseDirectoryPathLinux = file.toLowerCase(Locale.US).replace("\\", "/");

				final Collection<String> listfile = dataSource.getListfile();
				final Map<String, String> fixedListfile = new HashMap<>();
				for (final String path : listfile) {
					fixedListfile.put(path.toLowerCase(Locale.US), path);
				}
				for (final Map.Entry<String, String> pathAndPath : fixedListfile.entrySet()) {
					final String lowerCasePath = pathAndPath.getKey();
					final String realPath = pathAndPath.getValue();
					if (lowerCasePath.startsWith(lowerCaseDirectoryPath)
							|| lowerCasePath.startsWith(lowerCaseDirectoryPathLinux)) {
						try {
							readJassFile(dataSource, jassProgramVisitor, realPath);
						}
						catch (final Exception e) {
							LOGGER.catching(e);
							JassLog.report(e);
						}
					}
				}
			}
			else {
				readJassFile(dataSource, jassProgramVisitor, jassFilePath);
			}
		}
		try {
			jassProgramVisitor.initialize();
		}
		catch (final Exception e) {
			JassLog.report(e);
			new RuntimeException(e);
		}
		jassProgramVisitor.getJassNativeManager().checkUnregisteredNatives();
		return environment;
	}

	private static void readJassFile(final DataSource dataSource, final JassProgram jassProgramVisitor,
			final String jassFilePath) {
		final String jassFile = jassFilePath;
		try {
			try (InputStreamReader reader = new InputStreamReader(dataSource.getResourceAsStream(jassFile))) {
				final SmashJassParser smashJassParser = new SmashJassParser(reader);
				smashJassParser.scanAndParse(jassFile, jassProgramVisitor);
			}
		}
		catch (final Exception e) {
			LOGGER.catching(e);
			JassLog.report(e);
		}
	}

	public static ConfigEnvironment loadConfig(final DataSource dataSource, final Viewport uiViewport,
			final Scene uiScene, final GameUI gameUI, final War3MapConfig mapConfig, final String... files) {

		final JassProgram jassProgramVisitor = new JassProgram();
		final ConfigEnvironment environment = new ConfigEnvironment(jassProgramVisitor, dataSource, uiViewport, uiScene,
				gameUI, mapConfig);
		for (final String file : files) {
			String jassFilePath = file;
			if (!dataSource.has(jassFilePath)) {
				jassFilePath = jassFilePath
						.substring(Math.max(jassFilePath.lastIndexOf('/'), jassFilePath.lastIndexOf('\\')) + 1);
			}
			if (!dataSource.has(jassFilePath)) {
				final String lowerCaseDirectoryPath = file.toLowerCase(Locale.US);
				final String lowerCaseDirectoryPathLinux = file.toLowerCase(Locale.US).replace("\\", "/");

				final Collection<String> listfile = dataSource.getListfile();
				final Map<String, String> fixedListfile = new HashMap<>();
				for (final String path : listfile) {
					fixedListfile.put(path.toLowerCase(Locale.US), path);
				}
				for (final Map.Entry<String, String> pathAndPath : fixedListfile.entrySet()) {
					final String lowerCasePath = pathAndPath.getKey();
					final String realPath = pathAndPath.getValue();
					if (lowerCasePath.startsWith(lowerCaseDirectoryPath)
							|| lowerCasePath.startsWith(lowerCaseDirectoryPathLinux)) {
						try {
							readJassFile(dataSource, jassProgramVisitor, realPath);
						}
						catch (final Exception e) {
							LOGGER.catching(e);
							JassLog.report(e);
						}
					}
				}
			}
			else {
				readJassFile(dataSource, jassProgramVisitor, jassFilePath);
			}
		}
		try {
			jassProgramVisitor.initialize();
		}
		catch (final Exception e) {
			JassLog.report(e);
			new RuntimeException(e);
		}
		jassProgramVisitor.getJassNativeManager().checkUnregisteredNatives();
		return environment;
	}

	public static JUIEnvironment loadJUI(final DataSource dataSource, final Viewport uiViewport, final Scene uiScene,
			final War3MapViewer war3MapViewer, final RootFrameListener rootFrameListener, final String... files) {

		final JassProgram jassProgramVisitor = new JassProgram();
		final JUIEnvironment environment = new JUIEnvironment(jassProgramVisitor, dataSource, uiViewport, uiScene,
				war3MapViewer, rootFrameListener);
		for (final String jassFile : files) {
			try {
				try (InputStreamReader reader = new InputStreamReader(dataSource.getResourceAsStream(jassFile))) {
					final SmashJassParser smashJassParser = new SmashJassParser(reader);
					smashJassParser.scanAndParse(jassFile, jassProgramVisitor);
				}
			}
			catch (final Exception e) {
				LOGGER.catching(e);
			}
		}
		try {
			jassProgramVisitor.initialize();
		}
		catch (final Exception e) {
			JassLog.report(e);
			new RuntimeException(e);
		}
		jassProgramVisitor.getJassNativeManager().checkUnregisteredNatives();
		return environment;
	}

	public static interface RootFrameListener {
		void onCreate(GameUI rootFrame);
	}

	static final class JUIEnvironment {
		GameUI gameUI;
		Element skin;

		public JUIEnvironment(final JassProgram jassProgramVisitor, final DataSource dataSource,
				final Viewport uiViewport, final Scene uiScene, final War3MapViewer war3MapViewer,
				final RootFrameListener rootFrameListener) {
			final GlobalScope globals = jassProgramVisitor.getGlobalScope();
			final HandleJassType frameHandleType = globals.registerHandleType("framehandle");
			final HandleJassType framePointType = globals.registerHandleType("framepointtype");
			final HandleJassType triggerType = globals.registerHandleType("trigger");
			final HandleJassType triggerActionType = globals.registerHandleType("triggeraction");
			final HandleJassType triggerConditionType = globals.registerHandleType("triggercondition");
			final HandleJassType boolExprType = globals.registerHandleType("boolexpr");
			final HandleJassType conditionFuncType = globals.registerHandleType("conditionfunc");
			final HandleJassType filterType = globals.registerHandleType("filterfunc");
			final HandleJassType eventidType = globals.registerHandleType("eventid");
			jassProgramVisitor.getJassNativeManager().createNative("LogError",
					new JassNative983_LogError());
			jassProgramVisitor.getJassNativeManager().createNative("ConvertFramePointType",
					new JassNative982_ConvertFramePointType(framePointType));
			jassProgramVisitor.getJassNativeManager().createNative("CreateRootFrame",
					new JassNative981_CreateRootFrame(dataSource, frameHandleType, rootFrameListener, uiScene, uiViewport, war3MapViewer, JUIEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("LoadTOCFile",
					new JassNative980_LoadTOCFile(JUIEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("CreateSimpleFrame",
					new JassNative979_CreateSimpleFrame(frameHandleType, JUIEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("CreateFrame",
					new JassNative978_CreateFrame(frameHandleType, JUIEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GetFrameByName",
					new JassNative977_GetFrameByName(frameHandleType, JUIEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("FrameSetAnchor",
					new JassNative976_FrameSetAnchor(uiViewport));
			jassProgramVisitor.getJassNativeManager().createNative("FrameSetAbsPoint",
					new JassNative975_FrameSetAbsPoint(uiViewport));
			jassProgramVisitor.getJassNativeManager().createNative("FrameSetPoint",
					new JassNative974_FrameSetPoint(uiViewport));
			jassProgramVisitor.getJassNativeManager().createNative("FrameSetText",
					new JassNative973_FrameSetText(JUIEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("FrameSetTextColor",
					new JassNative972_FrameSetTextColor());
			jassProgramVisitor.getJassNativeManager().createNative("ConvertColor",
					new JassNative971_ConvertColor());
			jassProgramVisitor.getJassNativeManager().createNative("FramePositionBounds",
					new JassNative970_FramePositionBounds(uiViewport, JUIEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("SkinGetField",
					new JassNative969_SkinGetField(JUIEnvironment.this));
			setupTriggerAPI(jassProgramVisitor, triggerType, triggerActionType, triggerConditionType, boolExprType,
					conditionFuncType, filterType, eventidType);
		}
	}

	public static final class CommonEnvironment {

		GameUI gameUI;
		Element skin;
		private final JassProgram jassProgramVisitor;
		CSimulation simulation;

		private CommonEnvironment(final JassProgram jassProgramVisitor, final DataSource dataSource,
				final Viewport uiViewport, final Scene uiScene, final War3MapViewer war3MapViewer,
				final WarsmashUI meleeUI, final String[] originalFiles) {
			this.jassProgramVisitor = jassProgramVisitor;
			this.gameUI = war3MapViewer.getGameUI();
			final Rectangle tempRect = new Rectangle();
			this.simulation = war3MapViewer.simulation;
			final GlobalScope globals = jassProgramVisitor.getGlobalScope();
			final HandleJassType handleType = globals.registerHandleType("handle");
			final HandleJassType agentType = globals.registerHandleType("agent");
			final HandleJassType eventType = globals.registerHandleType("event");
			final HandleJassType playerType = globals.registerHandleType("player");
			final HandleJassType widgetType = globals.registerHandleType("widget");
			final HandleJassType unitType = globals.registerHandleType("unit");
			final HandleJassType destructableType = globals.registerHandleType("destructable");
			final HandleJassType itemType = globals.registerHandleType("item");
			final HandleJassType abilityType = globals.registerHandleType("ability");
			final HandleJassType buffType = globals.registerHandleType("buff");
			final HandleJassType forceType = globals.registerHandleType("force");
			final HandleJassType groupType = globals.registerHandleType("group");
			final HandleJassType triggerType = globals.registerHandleType("trigger");
			final HandleJassType triggerconditionType = globals.registerHandleType("triggercondition");
			final HandleJassType triggeractionType = globals.registerHandleType("triggeraction");
			final HandleJassType timerType = globals.registerHandleType("timer");
			final HandleJassType locationType = globals.registerHandleType("location");
			final HandleJassType regionType = globals.registerHandleType("region");
			final HandleJassType rectType = globals.registerHandleType("rect");
			final HandleJassType boolexprType = globals.registerHandleType("boolexpr");
			final HandleJassType soundType = globals.registerHandleType("sound");
			final HandleJassType conditionfuncType = globals.registerHandleType("conditionfunc");
			final HandleJassType filterfuncType = globals.registerHandleType("filterfunc");
			final HandleJassType unitpoolType = globals.registerHandleType("unitpool");
			final HandleJassType itempoolType = globals.registerHandleType("itempool");
			final HandleJassType raceType = globals.registerHandleType("race");
			final HandleJassType alliancetypeType = globals.registerHandleType("alliancetype");
			final HandleJassType racepreferenceType = globals.registerHandleType("racepreference");
			final HandleJassType gamestateType = globals.registerHandleType("gamestate");
			final HandleJassType igamestateType = globals.registerHandleType("igamestate");
			final HandleJassType fgamestateType = globals.registerHandleType("fgamestate");
			final HandleJassType playerstateType = globals.registerHandleType("playerstate");
			final HandleJassType playerscoreType = globals.registerHandleType("playerscore");
			final HandleJassType playergameresultType = globals.registerHandleType("playergameresult");
			final HandleJassType unitstateType = globals.registerHandleType("unitstate");
			final HandleJassType aidifficultyType = globals.registerHandleType("aidifficulty");
			final HandleJassType eventidType = globals.registerHandleType("eventid");
			final HandleJassType gameeventType = globals.registerHandleType("gameevent");
			final HandleJassType playereventType = globals.registerHandleType("playerevent");
			final HandleJassType playeruniteventType = globals.registerHandleType("playerunitevent");
			final HandleJassType uniteventType = globals.registerHandleType("unitevent");
			final HandleJassType limitopType = globals.registerHandleType("limitop");
			final HandleJassType widgeteventType = globals.registerHandleType("widgetevent");
			final HandleJassType dialogeventType = globals.registerHandleType("dialogevent");
			final HandleJassType unittypeType = globals.registerHandleType("unittype");
			final HandleJassType gamespeedType = globals.registerHandleType("gamespeed");
			final HandleJassType gamedifficultyType = globals.registerHandleType("gamedifficulty");
			final HandleJassType gametypeType = globals.registerHandleType("gametype");
			final HandleJassType mapflagType = globals.registerHandleType("mapflag");
			final HandleJassType mapvisibilityType = globals.registerHandleType("mapvisibility");
			final HandleJassType mapsettingType = globals.registerHandleType("mapsetting");
			final HandleJassType mapdensityType = globals.registerHandleType("mapdensity");
			final HandleJassType mapcontrolType = globals.registerHandleType("mapcontrol");
			final HandleJassType playerslotstateType = globals.registerHandleType("playerslotstate");
			final HandleJassType volumegroupType = globals.registerHandleType("volumegroup");
			final HandleJassType camerafieldType = globals.registerHandleType("camerafield");
			final HandleJassType camerasetupType = globals.registerHandleType("camerasetup");
			final HandleJassType playercolorType = globals.registerHandleType("playercolor");
			final HandleJassType placementType = globals.registerHandleType("placement");
			final HandleJassType startlocprioType = globals.registerHandleType("startlocprio");
			final HandleJassType raritycontrolType = globals.registerHandleType("raritycontrol");
			final HandleJassType blendmodeType = globals.registerHandleType("blendmode");
			final HandleJassType texmapflagsType = globals.registerHandleType("texmapflags");
			final HandleJassType effectType = globals.registerHandleType("effect");
			final HandleJassType effecttypeType = globals.registerHandleType("effecttype");
			final HandleJassType weathereffectType = globals.registerHandleType("weathereffect");
			final HandleJassType terraindeformationType = globals.registerHandleType("terraindeformation");
			final HandleJassType fogstateType = globals.registerHandleType("fogstate");
			final HandleJassType fogmodifierType = globals.registerHandleType("fogmodifier");
			final HandleJassType dialogType = globals.registerHandleType("dialog");
			final HandleJassType buttonType = globals.registerHandleType("button");
			final HandleJassType questType = globals.registerHandleType("quest");
			final HandleJassType questitemType = globals.registerHandleType("questitem");
			final HandleJassType defeatconditionType = globals.registerHandleType("defeatcondition");
			final HandleJassType timerdialogType = globals.registerHandleType("timerdialog");
			final HandleJassType leaderboardType = globals.registerHandleType("leaderboard");
			final HandleJassType multiboardType = globals.registerHandleType("multiboard");
			final HandleJassType multiboarditemType = globals.registerHandleType("multiboarditem");
			final HandleJassType trackableType = globals.registerHandleType("trackable");
			final HandleJassType gamecacheType = globals.registerHandleType("gamecache");
			final HandleJassType versionType = globals.registerHandleType("version");
			final HandleJassType itemtypeType = globals.registerHandleType("itemtype");
			final HandleJassType texttagType = globals.registerHandleType("texttag");
			final HandleJassType attacktypeType = globals.registerHandleType("attacktype");
			final HandleJassType damagetypeType = globals.registerHandleType("damagetype");
			final HandleJassType weapontypeType = globals.registerHandleType("weapontype");
			final HandleJassType soundtypeType = globals.registerHandleType("soundtype");
			final HandleJassType lightningType = globals.registerHandleType("lightning");
			final HandleJassType pathingtypeType = globals.registerHandleType("pathingtype");
			final HandleJassType imageType = globals.registerHandleType("image");
			final HandleJassType ubersplatType = globals.registerHandleType("ubersplat");
			final HandleJassType hashtableType = globals.registerHandleType("hashtable");
			final HandleJassType frameHandleType = globals.registerHandleType("framehandle");
			final HandleJassType minimapiconType = globals.registerHandleType("minimapicon");

			// Warsmash Ability API
			final HandleJassType abilitytypeType = globals.registerHandleType("abilitytype");
			final HandleJassType orderbuttonType = globals.registerHandleType("orderbutton");
			final HandleJassType orderbuttontypeType = globals.registerHandleType("orderbuttontype");
			final HandleJassType abilitybehaviorType = globals.registerHandleType("behavior");
			final HandleJassType behaviorexprType = globals.registerHandleType("behaviorexpr");
			final HandleJassType iconuiType = globals.registerHandleType("iconui");

			// Warsmash Ability API 2 "Ability Builder ported to Jass"
			final HandleJassType abilitytypeleveldataType = globals.registerHandleType("abilitytypeleveldata");
			final HandleJassType targettypeType = globals.registerHandleType("targettype");
			final HandleJassType targettypesType = globals.registerHandleType("targettypes");
			final HandleJassType texttagconfigtypeType = globals.registerHandleType("texttagconfigtype");
			final HandleJassType activeabilityType = globals.registerHandleType("activeability");
			final HandleJassType localstoreType = globals.registerHandleType("localstore");
			final HandleJassType destructablebuffType = globals.registerHandleType("destructablebuff");
			final HandleJassType abtimeofdayeventType = globals.registerHandleType("abtimeofdayevent");
			final HandleJassType worldeditordatatypeType = globals.registerHandleType("worldeditordatatype");
			final HandleJassType gameobjectType = globals.registerHandleType("gameobject");
			final HandleJassType projectileType = globals.registerHandleType("projectile");
			final HandleJassType abilityprojectileType = globals.registerHandleType("abilityprojectile");
			final HandleJassType nonstackingstatbuffType = globals.registerHandleType("nonstackingstatbonus");
			final HandleJassType nonstackingstatbufftypeType = globals.registerHandleType("nonstackingstatbonustype");
			final HandleJassType statemodType = globals.registerHandleType("statemod");
			final HandleJassType statemodtypeType = globals.registerHandleType("statemodtype");
			final HandleJassType datafieldletterType = globals.registerHandleType("datafieldletter");
			final HandleJassType autocasttypeType = globals.registerHandleType("autocasttype");
			final HandleJassType abconftypeType = globals.registerHandleType("abconftype");
			final HandleJassType abilitybuilderconfigurationType = globals
					.registerHandleType("abilitybuilderconfiguration");
			final HandleJassType abtimerType = globals.registerHandleType("abtimer");
			final HandleJassType abilitydisabletypeType = globals.registerHandleType("abilitydisabletype");
			final HandleJassType resourcetypeType = globals.registerHandleType("resourcetype");
			final HandleJassType intexprType = globals.registerHandleType("intexpr");

			// Warsmash Ability API 3
			final HandleJassType handlelistType = globals.registerHandleType("handlelist");
			final HandleJassType behaviorcategoryType = globals.registerHandleType("behaviorcategory");
			final HandleJassType abilitycategoryType = globals.registerHandleType("abilitycategory");
			final HandleJassType stringlistType = globals.registerHandleType("stringlist");
			final HandleJassType abilitytargetType = globals.registerHandleType("abilitytarget");
			final HandleJassType abilitytargetvisitorType = globals.registerHandleType("abilitytargetvisitor");

			final HandleJassType primarytagType = globals.registerHandleType("primarytag");
			final HandleJassType primarytagsType = globals.registerHandleType("primarytags");
			final HandleJassType secondarytagType = globals.registerHandleType("secondarytag");
			final HandleJassType secondarytagsType = globals.registerHandleType("secondarytags");

			final HandleJassType rangedbehaviorType = globals.registerHandleType("rangedbehavior");
			final HandleJassType abstractrangedbehaviorType = globals.registerHandleType("abstractrangedbehavior");

			registerTypingNatives(jassProgramVisitor, raceType, alliancetypeType, racepreferenceType, igamestateType,
					fgamestateType, playerstateType, playerscoreType, playergameresultType, unitstateType,
					aidifficultyType, gameeventType, playereventType, playeruniteventType, uniteventType, limitopType,
					widgeteventType, dialogeventType, unittypeType, gamespeedType, gamedifficultyType, gametypeType,
					mapflagType, mapvisibilityType, mapsettingType, mapdensityType, mapcontrolType, playerslotstateType,
					volumegroupType, camerafieldType, playercolorType, placementType, startlocprioType,
					raritycontrolType, blendmodeType, texmapflagsType, effecttypeType, fogstateType, versionType,
					itemtypeType, attacktypeType, damagetypeType, weapontypeType, soundtypeType, pathingtypeType);

			jassProgramVisitor.getJassNativeManager().createNative("ConvertOrderButtonType",
					new JassNative968_ConvertOrderButtonType(orderbuttontypeType));

			jassProgramVisitor.getJassNativeManager().createNative("UnitId", new JassNative967_UnitId(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("UnitId2String",
					new JassNative966_UnitId2String(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("AbilityId",
					new JassNative965_AbilityId());
			jassProgramVisitor.getJassNativeManager().createNative("AbilityId2String",
					new JassNative964_AbilityId2String());
			jassProgramVisitor.getJassNativeManager().createNative("GetObjectName",
					new JassNative963_GetObjectName(war3MapViewer, CommonEnvironment.this));

			jassProgramVisitor.getJassNativeManager().createNative("GetUnitName",
					new JassNative962_GetUnitName());
			registerConversionAndStringNatives(jassProgramVisitor, war3MapViewer.getGameUI());
			final War3MapConfig mapConfig = war3MapViewer.getMapConfig();
			registerConfigNatives(jassProgramVisitor, mapConfig, startlocprioType, gametypeType, placementType,
					gamespeedType, gamedifficultyType, mapdensityType, locationType, playerType, playercolorType,
					mapcontrolType, playerslotstateType, this.simulation, this.simulation.getHandleIdAllocator());

			// ============================================================================
			// Timer API
			//
			final JassFunction createTimerFxn = new JassNative961_GetUnitName(timerType, CommonEnvironment.this);
			jassProgramVisitor.getJassNativeManager().createNative("CreateTimer", createTimerFxn);
			timerType.setConstructorNative(new HandleJassTypeConstructor("CreateTimer"));
			jassProgramVisitor.getJassNativeManager().createNative("DestroyTimer",
					new JassNative960_DestroyTimer(CommonEnvironment.this));
			timerType.setDestructorNative(new HandleJassTypeConstructor("DestroyTimer"));
			jassProgramVisitor.getJassNativeManager().createNative("TimerStart",
					new JassNative959_TimerStart(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("TimerGetElapsed",
					new JassNative958_TimerGetElapsed(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("TimerGetRemaining",
					new JassNative957_TimerGetRemaining(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("TimerGetTimeout",
					new JassNative956_TimerGetTimeout());
			jassProgramVisitor.getJassNativeManager().createNative("PauseTimer",
					new JassNative955_PauseTimer(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("ResumeTimer",
					new JassNative954_ResumeTimer(CommonEnvironment.this));

			// ============================================================================
			// Group API
			//
			jassProgramVisitor.getJassNativeManager().createNative("CreateGroup", new JassFunction() {
				int stupidGroupHandleId = 0x100000;

				@Override
				public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
						final TriggerExecutionScope triggerScope) {
					return new HandleJassValue(groupType, new UnitGroup(this.stupidGroupHandleId++));
				}
			});
			jassProgramVisitor.getJassNativeManager().createNative("DestroyGroup",
					new JassNative953_DestroyGroup());
			jassProgramVisitor.getJassNativeManager().createNative("GroupAddUnit",
					new JassNative952_GroupAddUnit());
			jassProgramVisitor.getJassNativeManager().createNative("GroupRemoveUnit",
					new JassNative951_GroupRemoveUnit());
			final JassFunction groupAddGroupFast = new JassNative950_GroupRemoveUnit();
			jassProgramVisitor.getJassNativeManager().createNative("BlzGroupAddGroupFast", groupAddGroupFast);
			jassProgramVisitor.getJassNativeManager().createNative("GroupAddGroupFast", groupAddGroupFast);
			final JassFunction groupRemoveGroupFast = new JassNative949_GroupAddGroupFast();
			jassProgramVisitor.getJassNativeManager().createNative("BlzGroupRemoveGroupFast", groupRemoveGroupFast);
			jassProgramVisitor.getJassNativeManager().createNative("GroupRemoveGroupFast", groupRemoveGroupFast);
			jassProgramVisitor.getJassNativeManager().createNative("GroupClear",
					new JassNative948_GroupClear());
			final JassFunction groupGetSize = new JassNative947_GroupClear();
			jassProgramVisitor.getJassNativeManager().createNative("BlzGroupGetSize", groupGetSize);
			jassProgramVisitor.getJassNativeManager().createNative("GroupGetSize", groupGetSize);
			final JassFunction groupGetUnitAt = new JassNative946_GroupGetSize(unitType);
			jassProgramVisitor.getJassNativeManager().createNative("BlzGroupUnitAt", groupGetUnitAt);
			jassProgramVisitor.getJassNativeManager().createNative("GroupUnitAt", groupGetUnitAt);
			jassProgramVisitor.getJassNativeManager().createNative("GroupEnumUnitsOfType",
					new JassNative945_GroupEnumUnitsOfType(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GroupEnumUnitsOfPlayer",
					new JassNative944_GroupEnumUnitsOfPlayer(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("IssuePointOrderLoc",
					new JassNative943_IssuePointOrderLoc(CommonEnvironment.this));
			final JassFunction issuePointOrderById = new JassNative942_IssuePointOrderLoc(CommonEnvironment.this);
			jassProgramVisitor.getJassNativeManager().createNative("IssuePointOrderById", issuePointOrderById);
			// TODO if BuildOrderById is actually different from PointOrderById then this
			// needs to be fixed:
			jassProgramVisitor.getJassNativeManager().createNative("IssueBuildOrderById", issuePointOrderById);
			jassProgramVisitor.getJassNativeManager().createNative("IssueTargetOrder",
					new JassNative941_IssueTargetOrder(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("IssueTargetOrderById",
					new JassNative940_IssueTargetOrderById(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("IssueImmediateOrder",
					new JassNative939_IssueImmediateOrder(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("IssueImmediateOrderById",
					new JassNative938_IssueImmediateOrderById(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("UnitDamageTarget",
					new JassNative937_UnitDamageTarget(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GroupEnumUnitsOfTypeCounted",
					new JassNative936_GroupEnumUnitsOfTypeCounted(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GroupEnumUnitsInRect",
					new JassNative935_GroupEnumUnitsInRect(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GroupEnumUnitsInRectCounted",
					new JassNative934_GroupEnumUnitsInRectCounted(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GroupEnumUnitsInRange",
					new JassNative933_GroupEnumUnitsInRange(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GroupEnumUnitsInRangeOfLoc",
					new JassNative932_GroupEnumUnitsInRangeOfLoc(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GroupEnumUnitsInRangeCounted",
					new JassNative931_GroupEnumUnitsInRangeCounted(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GroupEnumUnitsInRangeOfLocCounted",
					new JassNative930_GroupEnumUnitsInRangeOfLocCounted(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GroupImmediateOrder",
					new JassNative929_GroupImmediateOrder(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GroupImmediateOrderById",
					new JassNative928_GroupImmediateOrderById(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GroupPointOrder",
					new JassNative927_GroupPointOrder(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GroupPointOrderLoc",
					new JassNative926_GroupPointOrderLoc(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GroupPointOrderById",
					new JassNative925_GroupPointOrderById(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GroupPointOrderByIdLoc",
					new JassNative924_GroupPointOrderByIdLoc(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GroupTargetOrder",
					new JassNative923_GroupTargetOrder(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GroupTargetOrderById",
					new JassNative922_GroupTargetOrderById(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("ForGroup",
					new JassNative921_ForGroup());
			jassProgramVisitor.getJassNativeManager().createNative("FirstOfGroup",
					new JassNative920_FirstOfGroup(unitType));
			// ============================================================================
			// Force API
			//
			jassProgramVisitor.getJassNativeManager().createNative("CreateForce",
					new JassNative919_CreateForce(forceType));
			jassProgramVisitor.getJassNativeManager().createNative("DestroyForce",
					new JassNative918_DestroyForce());
			jassProgramVisitor.getJassNativeManager().createNative("ForceAddPlayer",
					new JassNative917_ForceAddPlayer());
			jassProgramVisitor.getJassNativeManager().createNative("ForceRemovePlayer",
					new JassNative916_ForceRemovePlayer());
			jassProgramVisitor.getJassNativeManager().createNative("ForceClear",
					new JassNative915_ForceClear());
			jassProgramVisitor.getJassNativeManager().createNative("ForceEnumPlayers",
					new JassNative914_ForceEnumPlayers(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("ForceEnumPlayersCounted",
					new JassNative913_ForceEnumPlayersCounted(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("ForceEnumAllies",
					new JassNative912_ForceEnumAllies(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("ForceEnumEnemies",
					new JassNative911_ForceEnumEnemies(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("ForForce",
					new JassNative910_ForForce());
			// ============================================================================
			// Region and Location API
			//
			jassProgramVisitor.getJassNativeManager().createNative("Rect", new JassNative909_Rect(rectType));
			jassProgramVisitor.getJassNativeManager().createNative("RectFromLoc",
					new JassNative908_RectFromLoc(rectType));
			jassProgramVisitor.getJassNativeManager().createNative("RemoveRect",
					new JassNative907_RemoveRect());
			jassProgramVisitor.getJassNativeManager().createNative("SetRect",
					new JassNative906_SetRect());
			jassProgramVisitor.getJassNativeManager().createNative("SetRectFromLoc",
					new JassNative905_SetRectFromLoc());
			jassProgramVisitor.getJassNativeManager().createNative("MoveRectTo",
					new JassNative904_MoveRectTo());
			jassProgramVisitor.getJassNativeManager().createNative("MoveRectToLoc",
					new JassNative903_MoveRectToLoc());
			jassProgramVisitor.getJassNativeManager().createNative("GetRectCenterX", new JassFunction() {
				Vector2 centerHeap = new Vector2();

				@Override
				public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
						final TriggerExecutionScope triggerScope) {
					final Rectangle rect = nullable(arguments, 0, ObjectJassValueVisitor.<Rectangle>getInstance());
					if (rect == null) {
						return RealJassValue.ZERO;
					}
					return RealJassValue.of(rect.getCenter(this.centerHeap).x);
				}
			});
			jassProgramVisitor.getJassNativeManager().createNative("GetRectCenterY", new JassFunction() {
				Vector2 centerHeap = new Vector2();

				@Override
				public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
						final TriggerExecutionScope triggerScope) {
					final Rectangle rect = nullable(arguments, 0, ObjectJassValueVisitor.<Rectangle>getInstance());
					if (rect == null) {
						return RealJassValue.ZERO;
					}
					return RealJassValue.of(rect.getCenter(this.centerHeap).y);
				}
			});
			jassProgramVisitor.getJassNativeManager().createNative("GetRectMinX",
					new JassNative902_GetRectMinX());
			jassProgramVisitor.getJassNativeManager().createNative("GetRectMinY",
					new JassNative901_GetRectMinY());
			jassProgramVisitor.getJassNativeManager().createNative("GetRectMaxX",
					new JassNative900_GetRectMaxX());
			jassProgramVisitor.getJassNativeManager().createNative("GetRectMaxY",
					new JassNative899_GetRectMaxY());
			jassProgramVisitor.getJassNativeManager().createNative("CreateRegion",
					new JassNative898_CreateRegion(regionType));
			jassProgramVisitor.getJassNativeManager().createNative("RemoveRegion",
					new JassNative897_RemoveRegion(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("RegionAddRect",
					new JassNative896_RegionAddRect(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("RegionClearRect",
					new JassNative895_RegionClearRect(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("RegionAddCell",
					new JassNative894_RegionAddCell(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("RegionAddCellAtLoc",
					new JassNative893_RegionAddCellAtLoc(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("RegionClearCell",
					new JassNative892_RegionClearCell(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("RegionClearCellAtLoc",
					new JassNative891_RegionClearCellAtLoc(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("Location",
					new JassNative890_Location(locationType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("RemoveLocation",
					new JassNative889_RemoveLocation());
			jassProgramVisitor.getJassNativeManager().createNative("MoveLocation",
					new JassNative888_MoveLocation());
			jassProgramVisitor.getJassNativeManager().createNative("GetLocationX",
					new JassNative887_GetLocationX());
			jassProgramVisitor.getJassNativeManager().createNative("GetLocationY",
					new JassNative886_GetLocationY());
			jassProgramVisitor.getJassNativeManager().createNative("GetLocationZ",
					new JassNative885_GetLocationZ(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("IsUnitInRegion",
					new JassNative884_IsUnitInRegion());
			jassProgramVisitor.getJassNativeManager().createNative("IsPointInRegion",
					new JassNative883_IsPointInRegion(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("IsLocationInRegion",
					new JassNative882_IsLocationInRegion(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GetWorldBounds",
					new JassNative881_GetWorldBounds(rectType, CommonEnvironment.this));
			// ============================================================================
			// Native trigger interface
			//
			setupTriggerAPI(jassProgramVisitor, triggerType, triggeractionType, triggerconditionType, boolexprType,
					conditionfuncType, filterfuncType, eventidType);
			jassProgramVisitor.getJassNativeManager().createNative("GetFilterUnit",
					new JassNative880_GetFilterUnit(unitType));
			jassProgramVisitor.getJassNativeManager().createNative("GetEnumUnit",
					new JassNative879_GetEnumUnit(unitType));
			jassProgramVisitor.getJassNativeManager().createNative("GetFilterDestructable",
					new JassNative878_GetFilterDestructable(destructableType));
			jassProgramVisitor.getJassNativeManager().createNative("GetEnumDestructable",
					new JassNative877_GetEnumDestructable(destructableType));
			jassProgramVisitor.getJassNativeManager().createNative("GetFilterItem",
					new JassNative876_GetFilterItem(itemType));
			jassProgramVisitor.getJassNativeManager().createNative("GetEnumItem",
					new JassNative875_GetEnumItem(itemType));

			// ============================================================================
			// Trigger Game Event API
			// ============================================================================
			jassProgramVisitor.getJassNativeManager().createNative("TriggerRegisterVariableEvent",
					new JassNative874_TriggerRegisterVariableEvent(eventType));
			jassProgramVisitor.getJassNativeManager().createNative("TriggerRegisterTimerEvent",
					new JassNative873_TriggerRegisterTimerEvent(eventType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("TriggerRegisterTimerExpireEvent",
					new JassNative872_TriggerRegisterTimerExpireEvent(eventType));
			jassProgramVisitor.getJassNativeManager().createNative("TriggerRegisterGameStateEvent",
					new JassNative871_TriggerRegisterGameStateEvent(eventType, CommonEnvironment.this));
			if (JassSettings.CONTINUE_EXECUTING_ON_ERROR) {
				jassProgramVisitor.getJassNativeManager().createNative("TriggerRegisterUnitStateEvent",
						new JassNative870_TriggerRegisterUnitStateEvent(eventType));
			}
			jassProgramVisitor.getJassNativeManager().createNative("DialogCreate",
					new JassNative869_DialogCreate(dialogType, meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("DialogDestroy",
					new JassNative868_DialogDestroy(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("DialogClear",
					new JassNative867_DialogClear(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("DialogSetMessage",
					new JassNative866_DialogSetMessage(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("DialogAddButton",
					new JassNative865_DialogAddButton(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("DialogDisplay",
					new JassNative864_DialogDisplay(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("TriggerRegisterDialogEvent",
					new JassNative863_TriggerRegisterDialogEvent(eventType));
			jassProgramVisitor.getJassNativeManager().createNative("TriggerRegisterDialogButtonEvent",
					new JassNative862_TriggerRegisterDialogButtonEvent(eventType));
			jassProgramVisitor.getJassNativeManager().createNative("GetEventGameState",
					new JassNative861_GetEventGameState());
			jassProgramVisitor.getJassNativeManager().createNative("TriggerRegisterGameEvent",
					new JassNative860_TriggerRegisterGameEvent(eventType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GetWinningPlayer",
					new JassNative859_GetWinningPlayer());
			jassProgramVisitor.getJassNativeManager().createNative("TriggerRegisterEnterRegion",
					new JassNative858_TriggerRegisterEnterRegion(eventType));
			jassProgramVisitor.getJassNativeManager().createNative("GetTriggeringRegion",
					new JassNative857_GetTriggeringRegion(regionType));
			jassProgramVisitor.getJassNativeManager().createNative("GetEnteringUnit",
					new JassNative856_GetEnteringUnit(unitType));
			jassProgramVisitor.getJassNativeManager().createNative("TriggerRegisterLeaveRegion",
					new JassNative855_TriggerRegisterLeaveRegion(eventType));
			jassProgramVisitor.getJassNativeManager().createNative("GetLeavingUnit",
					new JassNative854_GetLeavingUnit(unitType));
			jassProgramVisitor.getJassNativeManager().createNative("TriggerRegisterTrackableHitEvent",
					new JassNative853_TriggerRegisterTrackableHitEvent());
			jassProgramVisitor.getJassNativeManager().createNative("TriggerRegisterTrackableTrackEvent",
					new JassNative852_TriggerRegisterTrackableTrackEvent());
			jassProgramVisitor.getJassNativeManager().createNative("GetTriggeringTrackable",
					new JassNative851_GetTriggeringTrackable());
			jassProgramVisitor.getJassNativeManager().createNative("GetClickedButton",
					new JassNative850_GetClickedButton(buttonType));
			jassProgramVisitor.getJassNativeManager().createNative("GetClickedDialog",
					new JassNative849_GetClickedDialog(dialogType));
			jassProgramVisitor.getJassNativeManager().createNative("GetTournamentFinishSoonTimeRemaining",
					new JassNative848_GetTournamentFinishSoonTimeRemaining());
			jassProgramVisitor.getJassNativeManager().createNative("GetTournamentFinishNowRule",
					new JassNative847_GetTournamentFinishNowRule());
			jassProgramVisitor.getJassNativeManager().createNative("GetTournamentFinishNowPlayer",
					new JassNative846_GetTournamentFinishNowPlayer());
			jassProgramVisitor.getJassNativeManager().createNative("GetTournamentScore",
					new JassNative845_GetTournamentScore());
			jassProgramVisitor.getJassNativeManager().createNative("GetSaveBasicFilename",
					new JassNative844_GetSaveBasicFilename());
			jassProgramVisitor.getJassNativeManager().createNative("TriggerRegisterPlayerEvent",
					new JassNative843_TriggerRegisterPlayerEvent(eventType));
			// TODO past this point things are inconsistent about ordering
			jassProgramVisitor.getJassNativeManager().createNative("EnumDestructablesInRect",
					new JassNative842_EnumDestructablesInRect(CommonEnvironment.this));

			jassProgramVisitor.getJassNativeManager().createNative("GetCameraMargin",
					new JassNative841_GetCameraMargin(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("GetCameraBoundMinX",
					new JassNative840_GetCameraBoundMinX(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("GetCameraBoundMinY",
					new JassNative839_GetCameraBoundMinY(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("GetCameraBoundMaxX",
					new JassNative838_GetCameraBoundMaxX(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("GetCameraBoundMaxY",
					new JassNative837_GetCameraBoundMaxY(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("SetCameraBounds",
					new JassNative836_SetCameraBounds(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("SetDayNightModels",
					new JassNative835_SetDayNightModels(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("SetTerrainFogEx",
					new JassNative834_SetTerrainFogEx(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("ResetTerrainFog",
					new JassNative833_ResetTerrainFog(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("NewSoundEnvironment",
					new JassNative832_NewSoundEnvironment());
			jassProgramVisitor.getJassNativeManager().createNative("CreateMIDISound",
					new JassNative831_CreateMIDISound(soundType));
			jassProgramVisitor.getJassNativeManager().createNative("GetFloatGameState",
					new JassNative830_GetFloatGameState(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GetIntegerGameState",
					new JassNative829_GetIntegerGameState());
			jassProgramVisitor.getJassNativeManager().createNative("SetFloatGameState",
					new JassNative828_SetFloatGameState(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("StartSound",
					new JassNative827_StartSound());
			jassProgramVisitor.getJassNativeManager().createNative("SetMapMusic",
					new JassNative826_SetMapMusic(meleeUI, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("PlayMusic",
					new JassNative825_PlayMusic(meleeUI, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("PlayMusicEx",
					new JassNative824_PlayMusicEx(meleeUI, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("StopMusic",
					new JassNative823_StopMusic(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("ResumeMusic",
					new JassNative822_ResumeMusic(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("PlayThematicMusic",
					new JassNative821_PlayThematicMusic(meleeUI, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("PlayThematicMusicEx",
					new JassNative820_PlayThematicMusicEx(meleeUI, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("EndThematicMusic",
					new JassNative819_EndThematicMusic(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("SetMusicVolume",
					new JassNative818_SetMusicVolume(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("SetMusicPlayPosition",
					new JassNative817_SetMusicPlayPosition(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("SetThematicMusicPlayPosition",
					new JassNative816_SetThematicMusicPlayPosition(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("GetSoundDuration",
					new JassNative815_GetSoundDuration());

			// text tags
			jassProgramVisitor.getJassNativeManager().createNative("CreateTextTag",
					new JassNative814_CreateTextTag(texttagType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("DestroyTextTag",
					new JassNative813_DestroyTextTag(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("SetTextTagText",
					new JassNative812_SetTextTagText(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("SetTextTagPos",
					new JassNative811_SetTextTagPos(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("SetTextTagPosUnit",
					new JassNative810_SetTextTagPosUnit(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("SetTextTagColor",
					new JassNative809_SetTextTagColor());
			jassProgramVisitor.getJassNativeManager().createNative("SetTextTagVelocity",
					new JassNative808_SetTextTagVelocity());
			jassProgramVisitor.getJassNativeManager().createNative("SetTextTagVisibility",
					new JassNative807_SetTextTagVisibility());
			jassProgramVisitor.getJassNativeManager().createNative("SetTextTagSuspended",
					new JassNative806_SetTextTagSuspended());
			jassProgramVisitor.getJassNativeManager().createNative("SetTextTagPermanent",
					new JassNative805_SetTextTagPermanent());
			jassProgramVisitor.getJassNativeManager().createNative("SetTextTagAge",
					new JassNative804_SetTextTagAge());
			jassProgramVisitor.getJassNativeManager().createNative("SetTextTagLifespan",
					new JassNative803_SetTextTagLifespan());
			jassProgramVisitor.getJassNativeManager().createNative("SetTextTagFadepoint",
					new JassNative802_SetTextTagFadepoint());

			jassProgramVisitor.getJassNativeManager().createNative("CreateItem",
					new JassNative801_CreateItem(itemType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("BlzCreateItemWithSkin",
					new JassNative800_BlzCreateItemWithSkin(itemType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("RemoveItem",
					new JassNative799_RemoveItem(meleeUI, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GetItemPlayer",
					new JassNative798_GetItemPlayer(playerType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GetItemTypeId",
					new JassNative797_GetItemTypeId());
			jassProgramVisitor.getJassNativeManager().createNative("GetItemX",
					new JassNative796_GetItemX());
			jassProgramVisitor.getJassNativeManager().createNative("GetItemY",
					new JassNative795_GetItemY());
			jassProgramVisitor.getJassNativeManager().createNative("SetItemPosition",
					new JassNative794_SetItemPosition(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("SetItemDropOnDeath",
					new JassNative793_SetItemDropOnDeath());
			jassProgramVisitor.getJassNativeManager().createNative("SetItemDroppable",
					new JassNative792_SetItemDroppable());
			jassProgramVisitor.getJassNativeManager().createNative("SetItemPawnable",
					new JassNative791_SetItemPawnable());
			jassProgramVisitor.getJassNativeManager().createNative("SetItemInvulnerable",
					new JassNative790_SetItemInvulnerable());
			jassProgramVisitor.getJassNativeManager().createNative("IsItemInvulnerable",
					new JassNative789_IsItemInvulnerable());
			jassProgramVisitor.getJassNativeManager().createNative("SetItemVisible",
					new JassNative788_SetItemVisible());
			jassProgramVisitor.getJassNativeManager().createNative("IsItemVisible",
					new JassNative787_IsItemVisible());
			jassProgramVisitor.getJassNativeManager().createNative("IsItemPowerup",
					new JassNative786_IsItemPowerup());
			jassProgramVisitor.getJassNativeManager().createNative("IsItemSellable",
					new JassNative785_IsItemSellable());
			jassProgramVisitor.getJassNativeManager().createNative("IsItemPawnable",
					new JassNative784_IsItemPawnable());
			jassProgramVisitor.getJassNativeManager().createNative("IsItemIdPowerup",
					new JassNative783_IsItemIdPowerup(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("IsItemIdSellable",
					new JassNative782_IsItemIdSellable(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("IsItemIdPawnable",
					new JassNative781_IsItemIdPawnable(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("IsItemIdPerishable",
					new JassNative780_IsItemIdPerishable(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("EnumItemsInRect",
					new JassNative779_EnumItemsInRect(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GetItemLevel",
					new JassNative778_GetItemLevel());
			jassProgramVisitor.getJassNativeManager().createNative("GetItemType",
					new JassNative777_GetItemType(itemtypeType));
			jassProgramVisitor.getJassNativeManager().createNative("SetItemDropID",
					new JassNative776_SetItemDropID());
			jassProgramVisitor.getJassNativeManager().createNative("GetItemDropID",
					new JassNative775_GetItemDropID());
			jassProgramVisitor.getJassNativeManager().createNative("GetItemName",
					new JassNative774_GetItemName(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("GetItemCharges",
					new JassNative773_GetItemCharges());
			jassProgramVisitor.getJassNativeManager().createNative("SetItemCharges",
					new JassNative772_SetItemCharges());
			jassProgramVisitor.getJassNativeManager().createNative("GetItemUserData",
					new JassNative771_GetItemUserData());
			jassProgramVisitor.getJassNativeManager().createNative("SetItemUserData",
					new JassNative770_SetItemUserData());
			jassProgramVisitor.getJassNativeManager().createNative("UnitAddItemById",
					new JassNative769_UnitAddItemById(itemType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("UnitAddItemToSlotById",
					new JassNative768_UnitAddItemToSlotById(itemType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("ChooseRandomItem",
					new JassNative767_ChooseRandomItem(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("ChooseRandomItemEx",
					new JassNative766_ChooseRandomItemEx(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("CreateDestructable",
					new JassNative765_CreateDestructable(destructableType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("BlzCreateDestructableWithSkin",
					new JassNative764_BlzCreateDestructableWithSkin(destructableType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("CreateDestructableZ",
					new JassNative763_CreateDestructableZ(destructableType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("KillDestructable",
					new JassNative762_KillDestructable(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("RemoveDestructable",
					new JassNative761_RemoveDestructable(CommonEnvironment.this));

			final JassFunction createUnitFxn = new JassNative760_RemoveDestructable(unitType, CommonEnvironment.this);
			jassProgramVisitor.getJassNativeManager().createNative("CreateUnit", createUnitFxn);
			unitType.setConstructorNative(new HandleJassTypeConstructor("CreateUnit"));
			jassProgramVisitor.getJassNativeManager().createNative("CreateUnitByName",
					new JassNative759_CreateUnitByName(unitType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("CreateUnitAtLoc",
					new JassNative758_CreateUnitAtLoc(unitType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("CreateUnitAtLocByName",
					new JassNative757_CreateUnitAtLocByName(unitType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("CreateCorpse",
					new JassNative756_CreateCorpse(unitType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("BlzCreateUnitWithSkin",
					new JassNative755_BlzCreateUnitWithSkin(unitType, CommonEnvironment.this));

			jassProgramVisitor.getJassNativeManager().createNative("KillUnit",
					new JassNative754_KillUnit(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("RemoveUnit",
					new JassNative753_RemoveUnit(meleeUI, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("ShowUnit",
					new JassNative752_ShowUnit());

			jassProgramVisitor.getJassNativeManager().createNative("SetUnitState",
					new JassNative751_SetUnitState(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("SetUnitX",
					new JassNative750_SetUnitX(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("SetUnitY",
					new JassNative749_SetUnitY(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("SetUnitPosition",
					new JassNative748_SetUnitPosition(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("SetUnitPositionLoc",
					new JassNative747_SetUnitPositionLoc(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("SetUnitFacing",
					new JassNative746_SetUnitFacing());
			jassProgramVisitor.getJassNativeManager().createNative("SetUnitFacingTimed",
					new JassNative745_SetUnitFacingTimed());
			jassProgramVisitor.getJassNativeManager().createNative("SetUnitMoveSpeed",
					new JassNative744_SetUnitMoveSpeed());
			jassProgramVisitor.getJassNativeManager().createNative("SetUnitFlyHeight",
					new JassNative743_SetUnitFlyHeight());
			jassProgramVisitor.getJassNativeManager().createNative("SetUnitTurnSpeed",
					new JassNative742_SetUnitTurnSpeed());
			jassProgramVisitor.getJassNativeManager().createNative("SetUnitPropWindow",
					new JassNative741_SetUnitPropWindow());
			jassProgramVisitor.getJassNativeManager().createNative("SetUnitAcquireRange",
					new JassNative740_SetUnitAcquireRange());
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitAcquireRange",
					new JassNative739_GetUnitAcquireRange());
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitTurnSpeed",
					new JassNative738_GetUnitTurnSpeed());
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitPropWindow",
					new JassNative737_GetUnitPropWindow());
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitFlyHeight",
					new JassNative736_GetUnitFlyHeight());
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitDefaultAcquireRange",
					new JassNative735_GetUnitDefaultAcquireRange());
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitDefaultTurnSpeed",
					new JassNative734_GetUnitDefaultTurnSpeed());
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitDefaultPropWindow",
					new JassNative733_GetUnitDefaultPropWindow());
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitDefaultFlyHeight",
					new JassNative732_GetUnitDefaultFlyHeight());
			jassProgramVisitor.getJassNativeManager().createNative("SetUnitOwner",
					new JassNative731_SetUnitOwner(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("SetUnitColor",
					new JassNative730_SetUnitColor(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("SetUnitScale",
					new JassNative729_SetUnitScale(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("SetUnitTimeScale",
					new JassNative728_SetUnitTimeScale(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("SetUnitBlendTime",
					new JassNative727_SetUnitBlendTime(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("SetUnitVertexColor",
					new JassNative726_SetUnitVertexColor(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("QueueUnitAnimation",
					new JassNative725_QueueUnitAnimation(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("SetUnitAnimation",
					new JassNative724_SetUnitAnimation(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("SetUnitAnimationByIndex",
					new JassNative723_SetUnitAnimationByIndex(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("SetUnitAnimationWithRarity",
					new JassNative722_SetUnitAnimationWithRarity(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("AddUnitAnimationProperties",
					new JassNative721_AddUnitAnimationProperties(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("SetUnitLookAt",
					new JassNative720_SetUnitLookAt(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("ResetUnitLookAt",
					new JassNative719_ResetUnitLookAt(war3MapViewer));

			jassProgramVisitor.getJassNativeManager().createNative("CreateBlightedGoldmine",
					new JassNative718_CreateBlightedGoldmine(unitType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("SetResourceAmount",
					new JassNative717_SetResourceAmount());
			jassProgramVisitor.getJassNativeManager().createNative("AddResourceAmount",
					(final List<JassValue> arguments, final GlobalScope globalScope,
							final TriggerExecutionScope triggerScope) -> {
						final CUnit whichUnit = arguments.get(0).visit(ObjectJassValueVisitor.getInstance());
						final int resourceAmount = arguments.get(1).visit(IntegerJassValueVisitor.getInstance());
						whichUnit.setGold(whichUnit.getGold() + resourceAmount);
						return null;
					});
			jassProgramVisitor.getJassNativeManager().createNative("GetResourceAmount",
					new JassNative716_GetResourceAmount());
			jassProgramVisitor.getJassNativeManager().createNative("WaygateGetDestinationX",
					new JassNative715_WaygateGetDestinationX());
			jassProgramVisitor.getJassNativeManager().createNative("WaygateGetDestinationY",
					new JassNative714_WaygateGetDestinationY());
			jassProgramVisitor.getJassNativeManager().createNative("WaygateSetDestination",
					new JassNative713_WaygateSetDestination());
			jassProgramVisitor.getJassNativeManager().createNative("WaygateActivate",
					new JassNative712_WaygateActivate());
			jassProgramVisitor.getJassNativeManager().createNative("WaygateIsActive",
					new JassNative711_WaygateIsActive());
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitState",
					new JassNative710_GetUnitState(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("AddHeroXP",
					new JassNative709_AddHeroXP(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("SetHeroXP",
					new JassNative708_SetHeroXP(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("SetHeroLevel",
					new JassNative707_SetHeroLevel(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("SelectHeroSkill",
					new JassNative706_SelectHeroSkill(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("SetHeroStr",
					new JassNative705_SetHeroStr(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("SetHeroAgi",
					new JassNative704_SetHeroAgi(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("SetHeroInt",
					new JassNative703_SetHeroInt(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("IsUnitType",
					new JassNative702_IsUnitType());
			jassProgramVisitor.getJassNativeManager().createNative("SetPlayerState",
					new JassNative701_SetPlayerState(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("RemovePlayer",
					new JassNative700_RemovePlayer(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("GetPlayerState",
					new JassNative699_GetPlayerState(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitFoodUsed",
					new JassNative698_GetUnitFoodUsed());
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitFoodMade",
					new JassNative697_GetUnitFoodMade());
			jassProgramVisitor.getJassNativeManager().createNative("GetFoodMade",
					new JassNative696_GetFoodMade(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GetFoodUsed",
					new JassNative695_GetFoodUsed(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitFacing",
					new JassNative694_GetUnitFacing());
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitMoveSpeed",
					new JassNative693_GetUnitMoveSpeed());
			jassProgramVisitor.getJassNativeManager().createNative("IsUnitRace",
					new JassNative692_IsUnitRace());
			jassProgramVisitor.getJassNativeManager().createNative("IsUnit", new JassNative691_IsUnit());
			jassProgramVisitor.getJassNativeManager().createNative("IsUnitInRange",
					new JassNative690_IsUnitInRange());
			jassProgramVisitor.getJassNativeManager().createNative("IsUnitInRangeXY",
					new JassNative689_IsUnitInRangeXY());
			jassProgramVisitor.getJassNativeManager().createNative("IsUnitInRangeLoc",
					new JassNative688_IsUnitInRangeLoc());

			// Bit Operations
			jassProgramVisitor.getJassNativeManager().createNative("BlzBitOr",
					new JassNative687_BlzBitOr());
			jassProgramVisitor.getJassNativeManager().createNative("BlzBitAnd",
					new JassNative686_BlzBitAnd());
			jassProgramVisitor.getJassNativeManager().createNative("BlzBitXor",
					new JassNative685_BlzBitXor());
			jassProgramVisitor.getJassNativeManager().createNative("GetPlayerTechResearched",
					new JassNative684_GetPlayerTechResearched());
			jassProgramVisitor.getJassNativeManager().createNative("GetPlayerTechCount",
					new JassNative683_GetPlayerTechCount());
			jassProgramVisitor.getJassNativeManager().createNative("SetPlayerTechResearched",
					new JassNative682_SetPlayerTechResearched(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("AddPlayerTechResearched",
					new JassNative681_AddPlayerTechResearched(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("SetPlayerTechMaxAllowed",
					new JassNative680_SetPlayerTechMaxAllowed());
			jassProgramVisitor.getJassNativeManager().createNative("GetPlayerTechMaxAllowed",
					new JassNative679_GetPlayerTechMaxAllowed());
			jassProgramVisitor.getJassNativeManager().createNative("SetPlayerAbilityAvailable",
					new JassNative678_SetPlayerAbilityAvailable(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("SetFogStateRect",
					new JassNative677_SetFogStateRect(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("SetFogStateRadius",
					new JassNative676_SetFogStateRadius(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("SetFogStateRadiusLoc",
					new JassNative675_SetFogStateRadiusLoc(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("FogMaskEnable",
					new JassNative674_FogMaskEnable(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("FogEnable",
					new JassNative673_FogEnable(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("IsFogEnabled",
					new JassNative672_IsFogEnabled(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("IsFogMaskEnabled",
					new JassNative671_IsFogMaskEnabled(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("CreateFogModifierRect",
					new JassNative670_CreateFogModifierRect(fogmodifierType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("CreateFogModifierRadius",
					new JassNative669_CreateFogModifierRadius(fogmodifierType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("CreateFogModifierRadiusLoc",
					new JassNative668_CreateFogModifierRadiusLoc(fogmodifierType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("DestroyFogModifier",
					new JassNative667_DestroyFogModifier(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("FogModifierStart",
					new JassNative666_FogModifierStart());
			jassProgramVisitor.getJassNativeManager().createNative("FogModifierStop",
					new JassNative665_FogModifierStop());
			jassProgramVisitor.getJassNativeManager().createNative("GetTerrainCliffLevel",
					new JassNative664_GetTerrainCliffLevel(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("SetWaterBaseColor",
					new JassNative663_SetWaterBaseColor(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("CreateSoundFromLabel",
					new JassNative662_CreateSoundFromLabel(meleeUI, soundType, war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("CreateSound",
					new JassNative661_CreateSound(meleeUI, soundType, war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("SetSoundParamsFromLabel",
					new JassNative660_SetSoundParamsFromLabel());
			jassProgramVisitor.getJassNativeManager().createNative("VersionGet",
					new JassNative659_VersionGet(versionType));
			jassProgramVisitor.getJassNativeManager().createNative("SetAllItemTypeSlots",
					new JassNative658_SetAllItemTypeSlots(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("SetAllUnitTypeSlots",
					new JassNative657_SetAllUnitTypeSlots(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("TriggerRegisterPlayerUnitEvent",
					new JassNative656_TriggerRegisterPlayerUnitEvent(eventType));
			jassProgramVisitor.getJassNativeManager().createNative("TriggerEvaluate",
					new JassNative655_TriggerEvaluate());
			jassProgramVisitor.getJassNativeManager().createNative("TriggerExecute",
					new JassNative654_TriggerExecute());
			jassProgramVisitor.getJassNativeManager().createNative("TriggerExecuteWait",
					new JassNative653_TriggerExecuteWait());
			jassProgramVisitor.getJassNativeManager().createNative("Preload", new JassFunction() {
				@Override
				public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
						final TriggerExecutionScope triggerScope) {
					final String filename = nullable(arguments, 0, StringJassValueVisitor.getInstance());
					if (filename != null) {
						try {
							war3MapViewer.load(filename.trim(), war3MapViewer.mapPathSolver,
									war3MapViewer.solverParams);
						}
						catch (final Exception exc) {
							LOGGER.error("Preload(\"" + filename + "\") failed!");
							LOGGER.catching(exc);
						}
					}
					return null;
				}
			});
			jassProgramVisitor.getJassNativeManager().createNative("PreloadEnd", new JassFunction() {
				@Override
				public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
						final TriggerExecutionScope triggerScope) {
					final float timeout = arguments.get(0).visit(RealJassValueVisitor.getInstance()).floatValue();
					return null;
				}
			});
			jassProgramVisitor.getJassNativeManager().createNative("Preloader",
					new JassNative652_Preloader(dataSource, jassProgramVisitor, meleeUI, originalFiles, uiScene, uiViewport, war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("CreateTimerDialog",
					new JassNative651_CreateTimerDialog(meleeUI, timerdialogType));
			jassProgramVisitor.getJassNativeManager().createNative("IsPlayerObserver",
					new JassNative650_IsPlayerObserver());
			jassProgramVisitor.getJassNativeManager().createNative("SetSoundParamsFromLabel",
					new JassNative649_SetSoundParamsFromLabel());
			jassProgramVisitor.getJassNativeManager().createNative("SetSoundDuration",
					new JassNative648_SetSoundDuration());
			jassProgramVisitor.getJassNativeManager().createNative("SetSoundPitch",
					new JassNative647_SetSoundPitch());
			jassProgramVisitor.getJassNativeManager().createNative("SetSoundVolume",
					new JassNative646_SetSoundVolume());
			jassProgramVisitor.getJassNativeManager().createNative("AddWeatherEffect",
					new JassNative645_AddWeatherEffect());
			jassProgramVisitor.getJassNativeManager().createNative("EnableWeatherEffect",
					new JassNative644_EnableWeatherEffect());
			jassProgramVisitor.getJassNativeManager().createNative("TriggerRegisterDeathEvent",
					new JassNative643_TriggerRegisterDeathEvent(eventType));
			jassProgramVisitor.getJassNativeManager().createNative("TriggerRegisterUnitEvent",
					new JassNative642_TriggerRegisterUnitEvent(eventType));
			jassProgramVisitor.getJassNativeManager().createNative("IsUnitHidden",
					new JassNative641_IsUnitHidden());
			jassProgramVisitor.getJassNativeManager().createNative("PauseUnit",
					new JassNative640_PauseUnit());
			jassProgramVisitor.getJassNativeManager().createNative("SetPlayerHandicapXP",
					new JassNative639_SetPlayerHandicapXP());
			jassProgramVisitor.getJassNativeManager().createNative("GetChangingUnit",
					new JassNative638_GetChangingUnit(unitType));
			jassProgramVisitor.getJassNativeManager().createNative("GetChangingUnitPrevOwner",
					new JassNative637_GetChangingUnitPrevOwner(playerType));
			jassProgramVisitor.getJassNativeManager().createNative("GetWidgetX",
					new JassNative636_GetWidgetX());
			jassProgramVisitor.getJassNativeManager().createNative("GetWidgetY",
					new JassNative635_GetWidgetY());
			jassProgramVisitor.getJassNativeManager().createNative("GetDestructableX",
					new JassNative634_GetDestructableX());
			jassProgramVisitor.getJassNativeManager().createNative("GetDestructableY",
					new JassNative633_GetDestructableY());
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitX",
					new JassNative632_GetUnitX());
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitY",
					new JassNative631_GetUnitY());
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitPointValue",
					new JassNative630_GetUnitPointValue());
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitPointValueByType",
					new JassNative629_GetUnitPointValueByType(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitLoc",
					new JassNative628_GetUnitLoc(locationType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitAbilityLevel",
					new JassNative627_GetUnitAbilityLevel());
			jassProgramVisitor.getJassNativeManager().createNative("IncUnitAbilityLevel",
					new JassNative626_IncUnitAbilityLevel(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("SetUnitAbilityLevel",
					new JassNative625_SetUnitAbilityLevel(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("SetAbilityLevel",
					new JassNative624_SetAbilityLevel(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GetAbilityLevel",
					new JassNative623_GetAbilityLevel());
			jassProgramVisitor.getJassNativeManager().createNative("GetPlayerHandicap",
					new JassNative622_GetPlayerHandicap());
			jassProgramVisitor.getJassNativeManager().createNative("GetHandleId",
					new JassNative621_GetHandleId());
			jassProgramVisitor.getJassNativeManager().createNative("TriggerSleepAction",
					new JassNative620_TriggerSleepAction(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("TriggerWaitForSound",
					new JassNative619_TriggerWaitForSound(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("AddSpecialEffectTarget",
					new JassNative618_AddSpecialEffectTarget(effectType, war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("AddSpecialEffectLoc",
					new JassNative617_AddSpecialEffectLoc(effectType, war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("AddSpecialEffect",
					new JassNative616_AddSpecialEffect(effectType, war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("AddSpellEffectById",
					new JassNative615_AddSpellEffectById(effectType, war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("AddSpellEffectTargetById",
					new JassNative614_AddSpellEffectTargetById(effectType, war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("AddSpellEffectByIdLoc",
					new JassNative613_AddSpellEffectByIdLoc(effectType, war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("AddLightning",
					new JassNative612_AddLightning(lightningType, war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("AddLightningEx",
					new JassNative611_AddLightningEx(lightningType, war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("MoveLightning",
					new JassNative610_MoveLightning());
			jassProgramVisitor.getJassNativeManager().createNative("MoveLightningEx",
					new JassNative609_MoveLightningEx());
			jassProgramVisitor.getJassNativeManager().createNative("DestroyLightning",
					new JassNative608_DestroyLightning());
			jassProgramVisitor.getJassNativeManager().createNative("SetLightningColor",
					new JassNative607_SetLightningColor());
			jassProgramVisitor.getJassNativeManager().createNative("GetAbilityEffectById",
					new JassNative606_GetAbilityEffectById(war3MapViewer));

			jassProgramVisitor.getJassNativeManager().createNative("BlzSetUnitFacingEx",
					new JassNative605_BlzSetUnitFacingEx(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("DestroyEffect",
					new JassNative604_DestroyEffect());
			jassProgramVisitor.getJassNativeManager().createNative("SetDestructableInvulnerable",
					new JassNative603_SetDestructableInvulnerable());
			jassProgramVisitor.getJassNativeManager().createNative("SuspendTimeOfDay",
					new JassNative602_SuspendTimeOfDay(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("UnitAddItem",
					new JassNative601_UnitAddItem(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("UnitRemoveItem",
					new JassNative600_UnitRemoveItem(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("UnitAddType",
					new JassNative599_UnitAddType(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("UnitRemoveType",
					new JassNative598_UnitRemoveType(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("UnitAddAbility",
					new JassNative597_UnitAddAbility(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("UnitRemoveAbility",
					new JassNative596_UnitRemoveAbility(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("UnitItemInSlot",
					new JassNative595_UnitItemInSlot(itemType));
			jassProgramVisitor.getJassNativeManager().createNative("SetCameraTargetController",
					new JassNative594_SetCameraTargetController(meleeUI, war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("SetCameraPosition",
					new JassNative593_SetCameraPosition(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("PanCameraTo",
					new JassNative592_PanCameraTo(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("PanCameraToTimed",
					new JassNative591_PanCameraToTimed(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("PanCameraToWithZ",
					new JassNative590_PanCameraToWithZ(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("PanCameraToTimedWithZ",
					new JassNative589_PanCameraToTimedWithZ(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("CreateCameraSetup",
					new JassNative588_CreateCameraSetup(camerasetupType));
			jassProgramVisitor.getJassNativeManager().createNative("CameraSetupGetField",
					new JassNative587_CameraSetupGetField());
			jassProgramVisitor.getJassNativeManager().createNative("CameraSetupSetField",
					new JassNative586_CameraSetupSetField());
			jassProgramVisitor.getJassNativeManager().createNative("CameraSetupSetDestPosition",
					new JassNative585_CameraSetupSetDestPosition());
			jassProgramVisitor.getJassNativeManager().createNative("CameraSetupGetDestPositionLoc",
					new JassNative584_CameraSetupGetDestPositionLoc(locationType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("CameraSetupGetDestPositionX",
					new JassNative583_CameraSetupGetDestPositionX());
			jassProgramVisitor.getJassNativeManager().createNative("CameraSetupGetDestPositionY",
					new JassNative582_CameraSetupGetDestPositionY());
			jassProgramVisitor.getJassNativeManager().createNative("CameraSetupApply",
					new JassNative581_CameraSetupApply(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("CameraSetupApplyWithZ",
					new JassNative580_CameraSetupApplyWithZ(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("CameraSetupApplyForceDuration",
					new JassNative579_CameraSetupApplyForceDuration(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("CameraSetupApplyForceDurationWithZ",
					new JassNative578_CameraSetupApplyForceDurationWithZ(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("ResetToGameCamera",
					new JassNative577_ResetToGameCamera(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("LeaderboardGetItemCount",
					new JassNative576_LeaderboardGetItemCount());
			jassProgramVisitor.getJassNativeManager().createNative("LeaderboardGetPlayerIndex",
					new JassNative575_LeaderboardGetPlayerIndex());
			jassProgramVisitor.getJassNativeManager().createNative("SetUnitInvulnerable",
					new JassNative574_SetUnitInvulnerable());
			jassProgramVisitor.getJassNativeManager().createNative("SetUnitExploded",
					new JassNative573_SetUnitExploded());
			jassProgramVisitor.getJassNativeManager().createNative("GetTriggerWidget",
					new JassNative572_GetTriggerWidget(widgetType));
			jassProgramVisitor.getJassNativeManager().createNative("GetPlayerRace",
					new JassNative571_GetPlayerRace(raceType));
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitUserData",
					new JassNative570_GetUnitUserData());
			jassProgramVisitor.getJassNativeManager().createNative("SetUnitUserData",
					new JassNative569_SetUnitUserData());
			jassProgramVisitor.getJassNativeManager().createNative("GetDestructableLife",
					new JassNative568_GetDestructableLife());
			jassProgramVisitor.getJassNativeManager().createNative("SetDestructableLife",
					new JassNative567_SetDestructableLife(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GetDestructableMaxLife",
					new JassNative566_GetDestructableMaxLife());
			jassProgramVisitor.getJassNativeManager().createNative("SetDestructableAnimation",
					new JassNative565_SetDestructableAnimation(war3MapViewer, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("DestructableRestoreLife",
					new JassNative564_DestructableRestoreLife(war3MapViewer, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("DisplayTimedTextToPlayer",
					new JassNative563_DisplayTimedTextToPlayer(meleeUI, war3MapViewer, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("DisplayTextToPlayer",
					new JassNative562_DisplayTextToPlayer(meleeUI, war3MapViewer, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("ClearTextMessages",
					new JassNative561_ClearTextMessages(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("ShowInterface",
					new JassNative560_ShowInterface(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("EnableUserControl",
					new JassNative559_EnableUserControl(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("SetCinematicScene",
					new JassNative558_SetCinematicScene(meleeUI, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("EndCinematicScene",
					new JassNative557_EndCinematicScene(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("ForceCinematicSubtitles",
					new JassNative556_ForceCinematicSubtitles(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("IsPlayerInForce",
					new JassNative555_IsPlayerInForce());
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitTypeId",
					new JassNative554_GetUnitTypeId());
			jassProgramVisitor.getJassNativeManager().createNative("GetOwningPlayer",
					new JassNative553_GetOwningPlayer(playerType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GetFilterPlayer",
					new JassNative552_GetFilterPlayer(playerType));
			jassProgramVisitor.getJassNativeManager().createNative("GetDyingUnit",
					new JassNative551_GetDyingUnit(unitType));
			jassProgramVisitor.getJassNativeManager().createNative("GetAttacker",
					new JassNative550_GetAttacker(unitType));
			jassProgramVisitor.getJassNativeManager().createNative("GetKillingUnit",
					new JassNative549_GetKillingUnit(unitType));
			jassProgramVisitor.getJassNativeManager().createNative("GetTriggerUnit",
					new JassNative548_GetTriggerUnit(unitType));
			jassProgramVisitor.getJassNativeManager().createNative("GetTriggerPlayer",
					new JassNative547_GetTriggerPlayer(playerType));
			jassProgramVisitor.getJassNativeManager().createNative("GetTriggerDestructable",
					new JassNative546_GetTriggerDestructable(destructableType));
			jassProgramVisitor.getJassNativeManager().createNative("GetOrderedUnit",
					new JassNative545_GetOrderedUnit(unitType));
			jassProgramVisitor.getJassNativeManager().createNative("GetManipulatedItem",
					new JassNative544_GetManipulatedItem(itemType));
			jassProgramVisitor.getJassNativeManager().createNative("GetManipulatingUnit",
					new JassNative543_GetManipulatingUnit(unitType));
			jassProgramVisitor.getJassNativeManager().createNative("GetIssuedOrderId",
					new JassNative542_GetIssuedOrderId());
			jassProgramVisitor.getJassNativeManager().createNative("GetOrderPointX",
					new JassNative541_GetOrderPointX());
			jassProgramVisitor.getJassNativeManager().createNative("GetOrderPointY",
					new JassNative540_GetOrderPointY());
			jassProgramVisitor.getJassNativeManager().createNative("GetOrderPointLoc",
					new JassNative539_GetOrderPointLoc(locationType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GetOrderTarget",
					new JassNative538_GetOrderTarget(widgetType));
			jassProgramVisitor.getJassNativeManager().createNative("GetOrderTargetDestructable",
					new JassNative537_GetOrderTargetDestructable(destructableType));
			jassProgramVisitor.getJassNativeManager().createNative("GetOrderTargetItem",
					new JassNative536_GetOrderTargetItem(itemType));
			jassProgramVisitor.getJassNativeManager().createNative("GetOrderTargetUnit",
					new JassNative535_GetOrderTargetUnit(unitType));
			jassProgramVisitor.getJassNativeManager().createNative("GetSpellAbilityUnit",
					new JassNative534_GetSpellAbilityUnit(unitType));
			jassProgramVisitor.getJassNativeManager().createNative("GetSpellTargetUnit",
					new JassNative533_GetSpellTargetUnit(unitType));
			jassProgramVisitor.getJassNativeManager().createNative("GetSpellTargetPoint",
					new JassNative532_GetSpellTargetPoint(locationType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GetSpellTargetX",
					new JassNative531_GetSpellTargetX());
			jassProgramVisitor.getJassNativeManager().createNative("GetSpellTargetY",
					new JassNative530_GetSpellTargetY());
			jassProgramVisitor.getJassNativeManager().createNative("GetSpellTargetLoc",
					new JassNative529_GetSpellTargetLoc(locationType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GetSpellAbilityId",
					new JassNative528_GetSpellAbilityId());
			jassProgramVisitor.getJassNativeManager().createNative("GetEnumPlayer",
					new JassNative527_GetEnumPlayer(playerType));
			jassProgramVisitor.getJassNativeManager().createNative("GetConstructedStructure",
					new JassNative526_GetConstructedStructure(unitType));
			jassProgramVisitor.getJassNativeManager().createNative("GetResearchingUnit",
					new JassNative525_GetResearchingUnit(unitType));
			jassProgramVisitor.getJassNativeManager().createNative("GetResearched",
					new JassNative524_GetResearched());
			jassProgramVisitor.getJassNativeManager().createNative("GetTrainedUnit",
					new JassNative523_GetTrainedUnit(unitType));
			jassProgramVisitor.getJassNativeManager().createNative("GetTrainedUnitType",
					new JassNative522_GetTrainedUnitType());
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitRallyPoint",
					new JassNative521_GetUnitRallyPoint(locationType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitRallyUnit",
					new JassNative520_GetUnitRallyUnit(unitType));
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitRallyDestructable",
					new JassNative519_GetUnitRallyDestructable(destructableType));
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitCurrentOrder",
					new JassNative518_GetUnitCurrentOrder());
			jassProgramVisitor.getJassNativeManager().createNative("SetBlightLoc",
					new JassNative517_SetBlightLoc(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("GetLocalPlayer",
					new JassNative516_GetLocalPlayer(playerType, war3MapViewer, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("IsUnitInGroup",
					new JassNative515_IsUnitInGroup());

			// Patch 1.23+ crap
			// jassProgramVisitor.getJassNativeManager().createNative("InitHashtable", new
			// JassFunction() {
			// @Override
			// public JassValue call(final List<JassValue> arguments, final GlobalScope
			// globalScope,
			// final TriggerExecutionScope triggerScope) {
			// return new HandleJassValue(hashtableType, new CHashtable());
			// }
			// });
			jassProgramVisitor.getJassNativeManager().createNative("InitHashtable",
					new JassNative514_InitHashtable(hashtableType));
			jassProgramVisitor.getJassNativeManager().createNative("SaveInteger", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveReal", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveBoolean", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveStr", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SavePlayerHandle", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveWidgetHandle", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveDestructableHandle",
					new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveItemHandle", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveUnitHandle", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveAbilityHandle", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveTimerHandle", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveTriggerHandle", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveTriggerConditionHandle",
					new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveTriggerActionHandle",
					new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveTriggerEventHandle",
					new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveForceHandle", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveGroupHandle", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveLocationHandle", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveRectHandle", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveBooleanExprHandle",
					new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveSoundHandle", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveEffectHandle", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveUnitPoolHandle", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveItemPoolHandle", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveQuestHandle", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveQuestItemHandle", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveDefeatConditionHandle",
					new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveTimerDialogHandle",
					new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveLeaderboardHandle",
					new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveMultiboardHandle",
					new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveMultiboardItemHandle",
					new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveTrackableHandle", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveDialogHandle", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveButtonHandle", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveTextTagHandle", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveLightningHandle", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveImageHandle", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveUbersplatHandle", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveRegionHandle", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveFogStateHandle", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveFogModifierHandle",
					new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveAgentHandle", new SaveHashtableValueFunc());
			jassProgramVisitor.getJassNativeManager().createNative("SaveHashtableHandle", new SaveHashtableValueFunc());

			jassProgramVisitor.getJassNativeManager().createNative("LoadInteger",
					new LoadHashtableValueFunc(IntegerJassValue.ZERO));
			jassProgramVisitor.getJassNativeManager().createNative("LoadReal",
					new LoadHashtableValueFunc(RealJassValue.ZERO));
			jassProgramVisitor.getJassNativeManager().createNative("LoadBoolean",
					new LoadHashtableValueFunc(BooleanJassValue.FALSE));
			jassProgramVisitor.getJassNativeManager().createNative("LoadStr",
					new LoadHashtableValueFunc(StringJassValue.EMPTY_STRING));
			jassProgramVisitor.getJassNativeManager().createNative("LoadPlayerHandle",
					new LoadHashtableValueFunc(playerType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadWidgetHandle",
					new LoadHashtableValueFunc(widgetType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadDestructableHandle",
					new LoadHashtableValueFunc(destructableType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadItemHandle",
					new LoadHashtableValueFunc(itemType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadUnitHandle",
					new LoadHashtableValueFunc(unitType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadAbilityHandle",
					new LoadHashtableValueFunc(abilityType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadTimerHandle",
					new LoadHashtableValueFunc(timerType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadTriggerHandle",
					new LoadHashtableValueFunc(triggerType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadTriggerConditionHandle",
					new LoadHashtableValueFunc(triggerconditionType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadTriggerActionHandle",
					new LoadHashtableValueFunc(triggeractionType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadTriggerEventHandle",
					new LoadHashtableValueFunc(eventType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadForceHandle",
					new LoadHashtableValueFunc(forceType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadGroupHandle",
					new LoadHashtableValueFunc(groupType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadLocationHandle",
					new LoadHashtableValueFunc(locationType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadRectHandle",
					new LoadHashtableValueFunc(rectType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadBooleanExprHandle",
					new LoadHashtableValueFunc(boolexprType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadSoundHandle",
					new LoadHashtableValueFunc(soundType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadEffectHandle",
					new LoadHashtableValueFunc(effectType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadUnitPoolHandle",
					new LoadHashtableValueFunc(unitpoolType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadItemPoolHandle",
					new LoadHashtableValueFunc(itempoolType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadQuestHandle",
					new LoadHashtableValueFunc(questType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadQuestItemHandle",
					new LoadHashtableValueFunc(questitemType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadDefeatConditionHandle",
					new LoadHashtableValueFunc(defeatconditionType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadTimerDialogHandle",
					new LoadHashtableValueFunc(timerdialogType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadLeaderboardHandle",
					new LoadHashtableValueFunc(leaderboardType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadMultiboardHandle",
					new LoadHashtableValueFunc(multiboardType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadMultiboardItemHandle",
					new LoadHashtableValueFunc(multiboarditemType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadTrackableHandle",
					new LoadHashtableValueFunc(trackableType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadDialogHandle",
					new LoadHashtableValueFunc(dialogType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadButtonHandle",
					new LoadHashtableValueFunc(buttonType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadTextTagHandle",
					new LoadHashtableValueFunc(texttagType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadLightningHandle",
					new LoadHashtableValueFunc(lightningType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadImageHandle",
					new LoadHashtableValueFunc(imageType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadUbersplatHandle",
					new LoadHashtableValueFunc(ubersplatType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadRegionHandle",
					new LoadHashtableValueFunc(regionType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadFogStateHandle",
					new LoadHashtableValueFunc(fogstateType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadFogModifierHandle",
					new LoadHashtableValueFunc(fogmodifierType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadHashtableHandle",
					new LoadHashtableValueFunc(hashtableType.getNullValue()));
			jassProgramVisitor.getJassNativeManager().createNative("LoadAgentHandle",
					new LoadHashtableValueFunc(agentType.getNullValue()));

			jassProgramVisitor.getJassNativeManager().createNative("HaveSavedInteger",
					new HaveSavedHashtableValueFunc(JassType.INTEGER));
			jassProgramVisitor.getJassNativeManager().createNative("HaveSavedReal",
					new HaveSavedHashtableValueFunc(JassType.REAL));
			jassProgramVisitor.getJassNativeManager().createNative("HaveSavedBoolean",
					new HaveSavedHashtableValueFunc(JassType.BOOLEAN));
			jassProgramVisitor.getJassNativeManager().createNative("HaveSavedString",
					new HaveSavedHashtableValueFunc(JassType.STRING));
			jassProgramVisitor.getJassNativeManager().createNative("HaveSavedHandle",
					new HaveSavedHashtableValueFunc(agentType));

			jassProgramVisitor.getJassNativeManager().createNative("GetExpiredTimer",
					new JassNative513_GetExpiredTimer(timerType));
			jassProgramVisitor.getJassNativeManager().createNative("GetPlayerStructureCount",
					new JassNative512_GetPlayerStructureCount(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GetPlayerTypedUnitCount",
					new JassNative511_GetPlayerTypedUnitCount(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("IsUnitEnemy",
					new JassNative510_IsUnitEnemy());
			jassProgramVisitor.getJassNativeManager().createNative("IsUnitAlly",
					new JassNative509_IsUnitAlly());
			jassProgramVisitor.getJassNativeManager().createNative("IsNoVictoryCheat",
					new JassNative508_IsNoVictoryCheat());
			jassProgramVisitor.getJassNativeManager().createNative("IsNoDefeatCheat",
					new JassNative507_IsNoDefeatCheat());

			// Warsmash Ability API
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitMoveFollowBehavior",
					new JassNative506_GetUnitMoveFollowBehavior(abilitybehaviorType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitMovePointBehavior",
					new JassNative505_GetUnitMovePointBehavior(abilitybehaviorType));
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitMovePointBehaviorLoc",
					new JassNative504_GetUnitMovePointBehaviorLoc(abilitybehaviorType));
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitAttackMovePointBehavior",
					new JassNative503_GetUnitAttackMovePointBehavior(abilitybehaviorType));
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitAttackMovePointBehaviorLoc",
					new JassNative502_GetUnitAttackMovePointBehaviorLoc(abilitybehaviorType));
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitAttackWidgetBehavior",
					new JassNative501_GetUnitAttackWidgetBehavior(abilitybehaviorType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitAttackGroundBehavior",
					new JassNative500_GetUnitAttackGroundBehavior(abilitybehaviorType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitAttackGroundBehaviorLoc",
					new JassNative499_GetUnitAttackGroundBehaviorLoc(abilitybehaviorType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("UnitPollNextOrderBehavior",
					new JassNative498_UnitPollNextOrderBehavior(abilitybehaviorType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("CreateAbilityBehavior",
					new JassNative497_CreateAbilityBehavior(abilitybehaviorType));
			jassProgramVisitor.getJassNativeManager().createNative("DestroyAbilityBehavior",
					new JassNative496_DestroyAbilityBehavior());
			abilitybehaviorType.setConstructorNative(new HandleJassTypeConstructor("CreateAbilityBehavior"));
			abilitybehaviorType.setDestructorNative(new HandleJassTypeConstructor("DestroyAbilityBehavior"));
			jassProgramVisitor.getJassNativeManager().createNative("CreateRangedBehavior",
					new JassNative495_CreateRangedBehavior(rangedbehaviorType));
			jassProgramVisitor.getJassNativeManager().createNative("DestroyRangedBehavior",
					new JassNative494_DestroyRangedBehavior());
			rangedbehaviorType.setConstructorNative(new HandleJassTypeConstructor("CreateRangedBehavior"));
			rangedbehaviorType.setDestructorNative(new HandleJassTypeConstructor("DestroyRangedBehavior"));

			jassProgramVisitor.getJassNativeManager().createNative("CreateAbstractRangedBehavior",
					new JassNative493_CreateAbstractRangedBehavior(abstractrangedbehaviorType));
			jassProgramVisitor.getJassNativeManager().createNative("DestroyAbstractRangedBehavior",
					new JassNative492_DestroyAbstractRangedBehavior());
			abstractrangedbehaviorType
					.setConstructorNative(new HandleJassTypeConstructor("CreateAbstractRangedBehavior"));
			abstractrangedbehaviorType
					.setDestructorNative(new HandleJassTypeConstructor("DestroyAbstractRangedBehavior"));
			jassProgramVisitor.getJassNativeManager().createNative("AbstractRangedBehaviorResetI",
					new JassNative491_AbstractRangedBehaviorResetI(abilitybehaviorType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("AbstractRangedBehaviorResetII",
					new JassNative490_AbstractRangedBehaviorResetII(abilitybehaviorType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GetRangedBehaviorTarget",
					new JassNative489_GetRangedBehaviorTarget(abilitytargetType));
			jassProgramVisitor.getJassNativeManager().createNative("GetAbstractRangedBehaviorSourceUnit",
					new JassNative488_GetAbstractRangedBehaviorSourceUnit(unitType));
			jassProgramVisitor.getJassNativeManager().createNative("UnitCanReach",
					new JassNative487_UnitCanReach());

			jassProgramVisitor.getJassNativeManager().createNative("CreateBehaviorExpr",
					new JassNative486_CreateBehaviorExpr(behaviorexprType));
			jassProgramVisitor.getJassNativeManager().createNative("GetSpellAbilityOrderId",
					new JassNative485_GetSpellAbilityOrderId());
			jassProgramVisitor.getJassNativeManager().createNative("GetSpellAbilityOrderButton",
					new JassNative484_GetSpellAbilityOrderButton());
			jassProgramVisitor.getJassNativeManager().createNative("GetSpellTargetType",
					new JassNative483_GetSpellTargetType(orderbuttontypeType));
			jassProgramVisitor.getJassNativeManager().createNative("RegisterAbilityType",
					new JassNative482_RegisterAbilityType(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("RegisterAbilityStructType",
					new JassNative481_RegisterAbilityStructType(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitIconUI",
					new JassNative480_GetUnitIconUI(iconuiType, war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("GetAbilityOnIconUI",
					new JassNative479_GetAbilityOnIconUI(iconuiType, war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("GetAbilityOffIconUI",
					new JassNative478_GetAbilityOffIconUI(iconuiType, war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("GetAbilityLearnIconUI",
					new JassNative477_GetAbilityLearnIconUI(iconuiType, war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("GetItemIconUI",
					new JassNative476_GetItemIconUI(iconuiType, war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("CreateOrderButton",
					new JassNative475_CreateOrderButton(orderbuttonType, war3MapViewer, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("DestroyOrderButton",
					new JassNative474_DestroyOrderButton(war3MapViewer));
			orderbuttonType.setConstructorNative(new HandleJassTypeConstructor("CreateOrderButton"));
			orderbuttonType.setDestructorNative(new HandleJassTypeConstructor("DestroyOrderButton"));
			jassProgramVisitor.getJassNativeManager().createNative("AbilityAddOrderButton",
					new JassNative473_AbilityAddOrderButton());
			jassProgramVisitor.getJassNativeManager().createNative("AbilityRemoveOrderButton",
					new JassNative472_AbilityRemoveOrderButton());
			jassProgramVisitor.getJassNativeManager().createNative("SetOrderButtonAutoCastOrderId",
					new JassNative471_SetOrderButtonAutoCastOrderId());
			jassProgramVisitor.getJassNativeManager().createNative("SetOrderButtonUnAutoCastOrderId",
					new JassNative470_SetOrderButtonUnAutoCastOrderId());
			jassProgramVisitor.getJassNativeManager().createNative("SetOrderButtonContainerMenuOrderId",
					new JassNative469_SetOrderButtonContainerMenuOrderId());
			jassProgramVisitor.getJassNativeManager().createNative("SetOrderButtonDisabled",
					new JassNative468_SetOrderButtonDisabled());
			jassProgramVisitor.getJassNativeManager().createNative("SetOrderButtonManaCost",
					new JassNative467_SetOrderButtonManaCost());
			jassProgramVisitor.getJassNativeManager().createNative("SetOrderButtonGoldCost",
					new JassNative466_SetOrderButtonGoldCost());
			jassProgramVisitor.getJassNativeManager().createNative("SetOrderButtonLumberCost",
					new JassNative465_SetOrderButtonLumberCost());
			jassProgramVisitor.getJassNativeManager().createNative("SetOrderButtonFoodCost",
					new JassNative464_SetOrderButtonFoodCost());
			jassProgramVisitor.getJassNativeManager().createNative("SetOrderButtonCharges",
					new JassNative463_SetOrderButtonCharges());
			jassProgramVisitor.getJassNativeManager().createNative("SetOrderButtonAutoCastActive",
					new JassNative462_SetOrderButtonAutoCastActive());
			jassProgramVisitor.getJassNativeManager().createNative("SetOrderButtonHidden",
					new JassNative461_SetOrderButtonHidden());
			jassProgramVisitor.getJassNativeManager().createNative("SetOrderButtonIconPath",
					new JassNative460_SetOrderButtonIconPath(war3MapViewer, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("SetOrderButtonButtonPositionX",
					new JassNative459_SetOrderButtonButtonPositionX(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("SetOrderButtonButtonPositionY",
					new JassNative458_SetOrderButtonButtonPositionY(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("SetOrderButtonToolTip",
					new JassNative457_SetOrderButtonToolTip(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("SetOrderButtonUberTip",
					new JassNative456_SetOrderButtonUberTip(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("SetOrderButtonHotKey",
					new JassNative455_SetOrderButtonHotKey(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("SetOrderButtonByIconUI",
					new JassNative454_SetOrderButtonByIconUI(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("SetOrderButtonPreviewBuildUnitId",
					new JassNative453_SetOrderButtonPreviewBuildUnitId(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("SetOrderButtonAOE",
					new JassNative452_SetOrderButtonAOE(war3MapViewer));

			jassProgramVisitor.getJassNativeManager().createNative("GetOrderButtonOrderId",
					new JassNative451_GetOrderButtonOrderId());
			jassProgramVisitor.getJassNativeManager().createNative("GetOrderButtonAutoCastOrderId",
					new JassNative450_GetOrderButtonAutoCastOrderId());
			jassProgramVisitor.getJassNativeManager().createNative("GetOrderButtonUnAutoCastOrderId",
					new JassNative449_GetOrderButtonUnAutoCastOrderId());
			jassProgramVisitor.getJassNativeManager().createNative("GetOrderButtonContainerMenuOrderId",
					new JassNative448_GetOrderButtonContainerMenuOrderId());
			jassProgramVisitor.getJassNativeManager().createNative("IsOrderButtonDisabled",
					new JassNative447_IsOrderButtonDisabled());
			jassProgramVisitor.getJassNativeManager().createNative("GetOrderButtonManaCost",
					new JassNative446_GetOrderButtonManaCost());
			jassProgramVisitor.getJassNativeManager().createNative("GetOrderButtonGoldCost",
					new JassNative445_GetOrderButtonGoldCost());
			jassProgramVisitor.getJassNativeManager().createNative("GetOrderButtonLumberCost",
					new JassNative444_GetOrderButtonLumberCost());
			jassProgramVisitor.getJassNativeManager().createNative("GetOrderButtonFoodCost",
					new JassNative443_GetOrderButtonFoodCost());
			jassProgramVisitor.getJassNativeManager().createNative("GetOrderButtonCharges",
					new JassNative442_GetOrderButtonCharges());
			jassProgramVisitor.getJassNativeManager().createNative("IsOrderButtonAutoCastActive",
					new JassNative441_IsOrderButtonAutoCastActive());
			jassProgramVisitor.getJassNativeManager().createNative("GetOrderButtonButtonPositionX",
					new JassNative440_GetOrderButtonButtonPositionX(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("GetOrderButtonButtonPositionY",
					new JassNative439_GetOrderButtonButtonPositionY(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("GetOrderButtonToolTip",
					new JassNative438_GetOrderButtonToolTip(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("GetOrderButtonUberTip",
					new JassNative437_GetOrderButtonUberTip(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("GetOrderButtonHotKey",
					new JassNative436_GetOrderButtonHotKey(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("GetOrderButtonPreviewBuildUnitId",
					new JassNative435_GetOrderButtonPreviewBuildUnitId(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("GetOrderButtonAOE",
					new JassNative434_GetOrderButtonAOE(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("FailUsableCheckOnRequirement",
					new JassNative433_FailUsableCheckOnRequirement());
			jassProgramVisitor.getJassNativeManager().createNative("FailUsableCheckOnHeroLevelRequirement",
					new JassNative432_FailUsableCheckOnHeroLevelRequirement());
			jassProgramVisitor.getJassNativeManager().createNative("FailUsableCheckOnCooldown",
					new JassNative431_FailUsableCheckOnCooldown());
			jassProgramVisitor.getJassNativeManager().createNative("FailUsableCheckWithMessage",
					new JassNative430_FailUsableCheckWithMessage());
			jassProgramVisitor.getJassNativeManager().createNative("FailTargetCheckWithMessage",
					new JassNative429_FailTargetCheckWithMessage());
			jassProgramVisitor.getJassNativeManager().createNative("PassTargetCheck",
					new JassNative428_PassTargetCheck());
			jassProgramVisitor.getJassNativeManager().createNative("PassUsableCheck",
					new JassNative427_PassUsableCheck());

			jassProgramVisitor.getJassNativeManager().createNative("ConvertAbilityCategory",
					new JassNative426_ConvertAbilityCategory(abilitycategoryType));

			jassProgramVisitor.getJassNativeManager().createNative("ConvertBehaviorCategory",
					new JassNative425_ConvertBehaviorCategory(behaviorcategoryType));

			jassProgramVisitor.getJassNativeManager().createNative("CreateHandleList",
					new JassNative424_CreateHandleList(handlelistType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("HandleListAdd",
					new JassNative423_HandleListAdd());
			jassProgramVisitor.getJassNativeManager().createNative("HandleListRemove",
					new JassNative422_HandleListRemove());
			jassProgramVisitor.getJassNativeManager().createNative("HandleListSize",
					new JassNative421_HandleListSize());
			jassProgramVisitor.getJassNativeManager().createNative("HandleListGet",
					new JassNative420_HandleListGet(handleType));

			jassProgramVisitor.getJassNativeManager().createNative("CreateStringList",
					new JassNative419_CreateStringList(stringlistType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("StringListAdd",
					new JassNative418_StringListAdd());
			jassProgramVisitor.getJassNativeManager().createNative("StringListRemove",
					new JassNative417_StringListRemove());
			jassProgramVisitor.getJassNativeManager().createNative("StringListSize",
					new JassNative416_StringListSize());
			jassProgramVisitor.getJassNativeManager().createNative("StringListGet",
					new JassNative415_StringListGet());
			// Script file natives
			jassProgramVisitor.getJassNativeManager().createNative("LoadScriptFile",
					new JassNative414_LoadScriptFile(dataSource, jassProgramVisitor, meleeUI, originalFiles, uiScene, uiViewport, war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("ForFiles",
					new JassNative413_ForFiles(dataSource));
			jassProgramVisitor.getJassNativeManager().createNative("GetEnumFilePath",
					new JassNative412_GetEnumFilePath());

			// Ability Builder from jass natives:
			jassProgramVisitor.getJassNativeManager().createNative("IntExpr",
					new JassNative411_IntExpr(intexprType));
			jassProgramVisitor.getJassNativeManager().createNative("DestroyIntExpr",
					new JassNative410_DestroyIntExpr());

			jassProgramVisitor.getJassNativeManager().createNative("ConvertTargetType",
					new JassNative409_ConvertTargetType(targettypeType));

			jassProgramVisitor.getJassNativeManager().createNative("AbilityTypeLevelDataAddTargetAllowed",
					new JassNative408_AbilityTypeLevelDataAddTargetAllowed());
			jassProgramVisitor.getJassNativeManager().createNative("AbilityTypeLevelDataRemoveTargetAllowed",
					new JassNative407_AbilityTypeLevelDataRemoveTargetAllowed());
			jassProgramVisitor.getJassNativeManager().createNative("ConvertDataFieldLetter",
					new JassNative406_ConvertDataFieldLetter(datafieldletterType));
			jassProgramVisitor.getJassNativeManager().createNative("GetAbilityTypeLevelDataReal",
					new JassNative405_GetAbilityTypeLevelDataReal());
			jassProgramVisitor.getJassNativeManager().createNative("GetAbilityTypeLevelDataInteger",
					new JassNative404_GetAbilityTypeLevelDataInteger());
			jassProgramVisitor.getJassNativeManager().createNative("GetAbilityTypeLevelDataAsID",
					new JassNative403_GetAbilityTypeLevelDataAsID());
			jassProgramVisitor.getJassNativeManager().createNative("GetAbilityTypeLevelDataBoolean",
					new JassNative402_GetAbilityTypeLevelDataBoolean());
			jassProgramVisitor.getJassNativeManager().createNative("GetAbilityTypeLevelDataString",
					new JassNative401_GetAbilityTypeLevelDataString());
			jassProgramVisitor.getJassNativeManager().createNative("GetAbilityTypeLevelDataFirstBuffId",
					new JassNative400_GetAbilityTypeLevelDataFirstBuffId());
			jassProgramVisitor.getJassNativeManager().createNative("GetAbilityTypeLevelDataDurationNormal",
					new JassNative399_GetAbilityTypeLevelDataDurationNormal());
			jassProgramVisitor.getJassNativeManager().createNative("GetAbilityTypeLevelDataDurationHero",
					new JassNative398_GetAbilityTypeLevelDataDurationHero());
			jassProgramVisitor.getJassNativeManager().createNative("GetAbilityTypeLevelDataCastTime",
					new JassNative397_GetAbilityTypeLevelDataCastTime());
			jassProgramVisitor.getJassNativeManager().createNative("GetAbilityTypeLevelUnitID",
					new JassNative396_GetAbilityTypeLevelUnitID());
			jassProgramVisitor.getJassNativeManager().createNative("GetAbilityUserDataString",
					new JassNative395_GetAbilityUserDataString());
			jassProgramVisitor.getJassNativeManager().createNative("GetAbilityUserDataInteger",
					new JassNative394_GetAbilityUserDataInteger());
			jassProgramVisitor.getJassNativeManager().createNative("GetAbilityUserDataBoolean",
					new JassNative393_GetAbilityUserDataBoolean());
			registerAbilityUserDataHandleNatives(jassProgramVisitor, abilitytypeleveldataType, "AbilityTypeLevelData");
			registerAbilityUserDataHandleNatives(jassProgramVisitor, abilityType, "Ability");
			registerAbilityUserDataHandleNatives(jassProgramVisitor, buffType, "Buff");
			registerAbilityUserDataHandleNatives(jassProgramVisitor, unitType, "Unit");
			registerAbilityUserDataHandleNatives(jassProgramVisitor, destructableType, "Destructable");
			registerAbilityUserDataHandleNatives(jassProgramVisitor, destructablebuffType, "DestructableBuff");
			registerAbilityUserDataHandleNatives(jassProgramVisitor, abtimeofdayeventType, "ABTimeOfDayEvent");
			registerAbilityUserDataHandleNatives(jassProgramVisitor, gameobjectType, "GameObject");
			registerAbilityUserDataHandleNatives(jassProgramVisitor, nonstackingstatbuffType, "NonStackingStatBonus");
			registerAbilityUserDataHandleNatives(jassProgramVisitor, projectileType, "Projectile");
			registerAbilityUserDataHandleNatives(jassProgramVisitor, locationType, "Location");
			registerAbilityUserDataHandleNatives(jassProgramVisitor, timerType, "Timer");
			registerAbilityUserDataHandleNatives(jassProgramVisitor, abtimerType, "ABTimer");
			registerAbilityUserDataHandleNatives(jassProgramVisitor, localstoreType, "LocalStore");
			// TODO below is overwriting what already exists
			jassProgramVisitor.getJassNativeManager().createNative("GetLocalStoreLocationHandle",
					new JassNative392_GetLocalStoreLocationHandle(locationType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("SetLocalStoreHandle",
					new JassNative391_SetLocalStoreHandle());
			jassProgramVisitor.getJassNativeManager().createNative("SetAbilityUserDataString",
					new JassNative390_SetAbilityUserDataString());
			jassProgramVisitor.getJassNativeManager().createNative("SetAbilityUserDataInteger",
					new JassNative389_SetAbilityUserDataInteger());
			jassProgramVisitor.getJassNativeManager().createNative("SetAbilityUserDataBoolean",
					new JassNative388_SetAbilityUserDataBoolean());
			jassProgramVisitor.getJassNativeManager().createNative("HasAbilityUserData",
					new JassNative387_HasAbilityUserData());
			jassProgramVisitor.getJassNativeManager().createNative("FlushParentAbilityUserData",
					new JassNative386_FlushParentAbilityUserData());
			jassProgramVisitor.getJassNativeManager().createNative("FlushChildAbilityUserData",
					new JassNative385_FlushChildAbilityUserData());

			// ===== local store =====
			jassProgramVisitor.getJassNativeManager().createNative("CreateLocalStore",
					new JassNative384_CreateLocalStore(localstoreType));
			jassProgramVisitor.getJassNativeManager().createNative("GetLocalStoreString",
					new JassNative383_GetLocalStoreString());
			jassProgramVisitor.getJassNativeManager().createNative("GetLocalStoreInteger",
					new JassNative382_GetLocalStoreInteger());
			jassProgramVisitor.getJassNativeManager().createNative("GetLocalStoreReal",
					new JassNative381_GetLocalStoreReal());
			jassProgramVisitor.getJassNativeManager().createNative("GetLocalStoreCode",
					new JassNative380_GetLocalStoreCode());
			jassProgramVisitor.getJassNativeManager().createNative("GetLocalStoreBoolean",
					new JassNative379_GetLocalStoreBoolean());
			jassProgramVisitor.getJassNativeManager().createNative("SetLocalStoreString",
					new JassNative378_SetLocalStoreString());
			jassProgramVisitor.getJassNativeManager().createNative("SetLocalStoreInteger",
					new JassNative377_SetLocalStoreInteger());
			jassProgramVisitor.getJassNativeManager().createNative("SetLocalStoreReal",
					new JassNative376_SetLocalStoreReal());
			jassProgramVisitor.getJassNativeManager().createNative("SetLocalStoreBoolean",
					new JassNative375_SetLocalStoreBoolean());
			jassProgramVisitor.getJassNativeManager().createNative("SetLocalStoreCode",
					new JassNative374_SetLocalStoreCode());
			jassProgramVisitor.getJassNativeManager().createNative("LocalStoreContainsKey",
					new JassNative373_LocalStoreContainsKey());

			final JassFunction flushParentLocalStore = new JassNative372_LocalStoreContainsKey();
			jassProgramVisitor.getJassNativeManager().createNative("FlushParentLocalStore", flushParentLocalStore);
			jassProgramVisitor.getJassNativeManager().createNative("DestroyLocalStore", flushParentLocalStore);
			jassProgramVisitor.getJassNativeManager().createNative("FlushChildLocalStore",
					new JassNative371_FlushChildLocalStore());

			jassProgramVisitor.getJassNativeManager().createNative("LocalStoreCleanUpCastInstance",
					new JassNative370_LocalStoreCleanUpCastInstance());
			jassProgramVisitor.getJassNativeManager().createNative("GetAbilityLocalStore",
					new JassNative369_GetAbilityLocalStore(localstoreType));

			jassProgramVisitor.getJassNativeManager().createNative("GetTriggerLocalStore",
					new JassNative368_GetTriggerLocalStore(localstoreType));
			// ==== end of local store ====

			// Ability Builder Configuration
			jassProgramVisitor.getJassNativeManager().createNative("CreateAbilityBuilderConfiguration",
					new JassNative367_CreateAbilityBuilderConfiguration(abilitybuilderconfigurationType));

			jassProgramVisitor.getJassNativeManager().createNative("SetABConfCastId",
					new JassNative366_SetABConfCastId());
			jassProgramVisitor.getJassNativeManager().createNative("SetABConfUncastId",
					new JassNative365_SetABConfUncastId());
			jassProgramVisitor.getJassNativeManager().createNative("SetABConfAutoCastOnId",
					new JassNative364_SetABConfAutoCastOnId());
			jassProgramVisitor.getJassNativeManager().createNative("SetABConfAutoCastOffId",
					new JassNative363_SetABConfAutoCastOffId());
			jassProgramVisitor.getJassNativeManager().createNative("SetABConfAutoCastType",
					new JassNative362_SetABConfAutoCastType());
			jassProgramVisitor.getJassNativeManager().createNative("SetABConfType",
					new JassNative361_SetABConfType());
			jassProgramVisitor.getJassNativeManager().createNative("ConvertAutocastType",
					new JassNative360_ConvertAutocastType(autocasttypeType));
			jassProgramVisitor.getJassNativeManager().createNative("ConvertABConfType",
					new JassNative359_ConvertABConfType(abconftypeType));
			// ==Begin section of generated code (these were all the same and not created
			// manually)===
			jassProgramVisitor.getJassNativeManager().createNative("AddABConfAddAbilityAction",
					new JassNative358_AddABConfAddAbilityAction());

			jassProgramVisitor.getJassNativeManager().createNative("AddABConfAddDisabledAbilityAction",
					new JassNative357_AddABConfAddDisabledAbilityAction());

			jassProgramVisitor.getJassNativeManager().createNative("AddABConfRemoveAbilityAction",
					new JassNative356_AddABConfRemoveAbilityAction());

			jassProgramVisitor.getJassNativeManager().createNative("AddABConfRemoveDisabledAbilityAction",
					new JassNative355_AddABConfRemoveDisabledAbilityAction());

			jassProgramVisitor.getJassNativeManager().createNative("AddABConfDeathPreCastAction",
					new JassNative354_AddABConfDeathPreCastAction());

			jassProgramVisitor.getJassNativeManager().createNative("AddABConfCancelPreCastAction",
					new JassNative353_AddABConfCancelPreCastAction());

			jassProgramVisitor.getJassNativeManager().createNative("AddABConfOrderIssuedAction",
					new JassNative352_AddABConfOrderIssuedAction());

			jassProgramVisitor.getJassNativeManager().createNative("AddABConfActivateAction",
					new JassNative351_AddABConfActivateAction());

			jassProgramVisitor.getJassNativeManager().createNative("AddABConfDeactivateAction",
					new JassNative350_AddABConfDeactivateAction());

			jassProgramVisitor.getJassNativeManager().createNative("AddABConfLevelChangeAction",
					new JassNative349_AddABConfLevelChangeAction());

			jassProgramVisitor.getJassNativeManager().createNative("AddABConfBeginCastingAction",
					new JassNative348_AddABConfBeginCastingAction());

			jassProgramVisitor.getJassNativeManager().createNative("AddABConfEndCastingAction",
					new JassNative347_AddABConfEndCastingAction());

			jassProgramVisitor.getJassNativeManager().createNative("AddABConfChannelTickAction",
					new JassNative346_AddABConfChannelTickAction());

			jassProgramVisitor.getJassNativeManager().createNative("AddABConfEndChannelAction",
					new JassNative345_AddABConfEndChannelAction());
			// ==== end section of generated code ===

			jassProgramVisitor.getJassNativeManager().createNative("RegisterABConf",
					new JassNative344_RegisterABConf(CommonEnvironment.this));

			final JassFunction createAbilityFxn = new JassNative343_RegisterABConf(abilityType, CommonEnvironment.this);
			jassProgramVisitor.getJassNativeManager().createNative("CreateAbility", createAbilityFxn);

			final JassFunction createJassAbilityFxn = new JassNative342_CreateAbility(abilityType, CommonEnvironment.this);
			jassProgramVisitor.getJassNativeManager().createNative("CreateJassAbility", createJassAbilityFxn);
			abilityType.setConstructorNative(new HandleJassTypeConstructor("CreateJassAbility"));

			final JassFunction createJassBuffFxn = new JassNative341_CreateJassAbility(buffType, CommonEnvironment.this);
			jassProgramVisitor.getJassNativeManager().createNative("CreateJassBuff", createJassBuffFxn);
			buffType.setConstructorNative(new HandleJassTypeConstructor("CreateJassBuff"));

			final JassFunction getUnitAbilityByIndex = new JassNative340_CreateJassBuff(abilityType);
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitAbilityByIndex", getUnitAbilityByIndex);
			jassProgramVisitor.getJassNativeManager().createNative("BlzGetUnitAbilityByIndex", getUnitAbilityByIndex);
			final JassFunction getUnitAbilityById = new JassNative339_BlzGetUnitAbilityByIndex(abilityType);
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitAbility", getUnitAbilityById);
			jassProgramVisitor.getJassNativeManager().createNative("BlzGetUnitAbility", getUnitAbilityById);

			jassProgramVisitor.getJassNativeManager().createNative("AddUnitAbility",
					new JassNative338_AddUnitAbility(CommonEnvironment.this));

			jassProgramVisitor.getJassNativeManager().createNative("RemoveUnitAbility",
					new JassNative337_RemoveUnitAbility(CommonEnvironment.this));

			final JassFunction getAbilityAliasId = new JassNative336_RemoveUnitAbility();
			jassProgramVisitor.getJassNativeManager().createNative("GetAbilityAliasId", getAbilityAliasId);
			jassProgramVisitor.getJassNativeManager().createNative("BlzGetAbilityId", getAbilityAliasId);
			jassProgramVisitor.getJassNativeManager().createNative("GetAbilityCodeId",
					new JassNative335_GetAbilityCodeId());
			jassProgramVisitor.getJassNativeManager().createNative("GetAbilityLevel",
					new JassNative334_GetAbilityLevel());

			jassProgramVisitor.getJassNativeManager().createNative("SetAbilityIconShowing",
					new JassNative333_SetAbilityIconShowing());

			jassProgramVisitor.getJassNativeManager().createNative("SetAbilityPermanent",
					new JassNative332_SetAbilityPermanent());
			jassProgramVisitor.getJassNativeManager().createNative("SetAbilityPhysical",
					new JassNative331_SetAbilityPhysical());
			jassProgramVisitor.getJassNativeManager().createNative("SetAbilityUniversal",
					new JassNative330_SetAbilityUniversal());

			jassProgramVisitor.getJassNativeManager().createNative("IsAbilityPermanent",
					new JassNative329_IsAbilityPermanent());
			jassProgramVisitor.getJassNativeManager().createNative("IsAbilityPhysical",
					new JassNative328_IsAbilityPhysical());
			jassProgramVisitor.getJassNativeManager().createNative("IsAbilityUniversal",
					new JassNative327_IsAbilityUniversal());

			jassProgramVisitor.getJassNativeManager().createNative("SetAbilityEnabledWhileUpgrading",
					new JassNative326_SetAbilityEnabledWhileUpgrading());
			jassProgramVisitor.getJassNativeManager().createNative("SetAbilityEnabledWhileUnderConstruction",
					new JassNative325_SetAbilityEnabledWhileUnderConstruction());
			jassProgramVisitor.getJassNativeManager().createNative("TriggerRegisterOnTick",
					new JassNative324_TriggerRegisterOnTick(eventType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("TriggerRegisterOnUnitTick",
					new JassNative323_TriggerRegisterOnUnitTick(eventType));
			jassProgramVisitor.getJassNativeManager().createNative("ShowInterfaceError",
					new JassNative322_ShowInterfaceError(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("RemoveTriggerEvent",
					new JassNative321_RemoveTriggerEvent());

			jassProgramVisitor.getJassNativeManager().createNative("ConvertAbilityDisableType",
					new JassNative320_ConvertAbilityDisableType(abilitydisabletypeType));
			jassProgramVisitor.getJassNativeManager().createNative("SetAbilityDisabled",
					new JassNative319_SetAbilityDisabled(CommonEnvironment.this));

			final JassFunction endUnitAbilityCooldown = new JassNative318_SetAbilityDisabled(CommonEnvironment.this);
			jassProgramVisitor.getJassNativeManager().createNative("EndUnitAbilityCooldown", endUnitAbilityCooldown);
			jassProgramVisitor.getJassNativeManager().createNative("BlzEndUnitAbilityCooldown", endUnitAbilityCooldown);

			jassProgramVisitor.getJassNativeManager().createNative("EndAbilityCooldown",
					new JassNative317_EndAbilityCooldown(CommonEnvironment.this));

			final JassFunction startUnitAbilityCooldown = new JassNative316_EndAbilityCooldown(CommonEnvironment.this);
			jassProgramVisitor.getJassNativeManager().createNative("StartUnitAbilityCooldown",
					startUnitAbilityCooldown);
			jassProgramVisitor.getJassNativeManager().createNative("BlzStartUnitAbilityCooldown",
					startUnitAbilityCooldown);

			jassProgramVisitor.getJassNativeManager().createNative("StartUnitAbilityDefaultCooldown",
					new JassNative315_StartUnitAbilityDefaultCooldown(CommonEnvironment.this));

			jassProgramVisitor.getJassNativeManager().createNative("StartAbilityDefaultCooldown",
					new JassNative314_StartAbilityDefaultCooldown(CommonEnvironment.this));

			final JassFunction getUnitAbilityCooldownRemaining = new JassNative313_StartAbilityDefaultCooldown(CommonEnvironment.this);
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitAbilityCooldownRemaining",
					getUnitAbilityCooldownRemaining);
			jassProgramVisitor.getJassNativeManager().createNative("BlzGetUnitAbilityCooldownRemaining",
					getUnitAbilityCooldownRemaining);

			jassProgramVisitor.getJassNativeManager().createNative("GetUnitAbilityCooldownLengthDisplay",
					new JassNative312_GetUnitAbilityCooldownLengthDisplay(CommonEnvironment.this));

			jassProgramVisitor.getJassNativeManager().createNative("GetTriggerCastId",
					new JassNative311_GetTriggerCastId());

			jassProgramVisitor.getJassNativeManager().createNative("GetAbilityItem",
					new JassNative310_GetAbilityItem(itemType));

			jassProgramVisitor.getJassNativeManager().createNative("AbilityActivate",
					new JassNative309_AbilityActivate(CommonEnvironment.this));

			jassProgramVisitor.getJassNativeManager().createNative("AbilityDeactivate",
					new JassNative308_AbilityDeactivate(CommonEnvironment.this));

			jassProgramVisitor.getJassNativeManager().createNative("IsToggleAbilityActive",
					new JassNative307_IsToggleAbilityActive());

			jassProgramVisitor.getJassNativeManager().createNative("SetAbilityCastRange",
					new JassNative306_SetAbilityCastRange());
			// projectile api
			jassProgramVisitor.getJassNativeManager().createNative("CreateLocationTargetedCollisionProjectile",
					new JassNative305_CreateLocationTargetedCollisionProjectil(projectileType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("CreateLocationTargetedProjectile",
					new JassNative304_CreateLocationTargetedProjectile(projectileType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("CreateLocationTargetedPseudoProjectile",
					new JassNative303_CreateLocationTargetedPseudoProjectile(projectileType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("CreateUnitTargetedCollisionProjectile",
					new JassNative302_CreateUnitTargetedCollisionProjectile(projectileType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("CreateUnitTargetedProjectile",
					new JassNative301_CreateUnitTargetedProjectile(projectileType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("SetAttackProjectileDamage",
					new JassNative300_SetAttackProjectileDamage());
			jassProgramVisitor.getJassNativeManager().createNative("SetProjectileDone",
					new JassNative299_SetProjectileDone());
			jassProgramVisitor.getJassNativeManager().createNative("SetProjectileReflected",
					new JassNative298_SetProjectileReflected());
			jassProgramVisitor.getJassNativeManager().createNative("SetProjectileTargetUnit",
					new JassNative297_SetProjectileTargetUnit());
			jassProgramVisitor.getJassNativeManager().createNative("SetProjectileTargetLoc",
					new JassNative296_SetProjectileTargetLoc());
			jassProgramVisitor.getJassNativeManager().createNative("IsProjectileReflected",
					new JassNative295_IsProjectileReflected());
			jassProgramVisitor.getJassNativeManager().createNative("GetProjectileX",
					new JassNative294_GetProjectileX());
			jassProgramVisitor.getJassNativeManager().createNative("GetProjectileY",
					new JassNative293_GetProjectileY());
			jassProgramVisitor.getJassNativeManager().createNative("GetProjectileSource",
					new JassNative292_GetProjectileSource(unitType));
			jassProgramVisitor.getJassNativeManager().createNative("CreateJassProjectile",
					new JassNative291_CreateJassProjectile(projectileType, CommonEnvironment.this));
			projectileType.setConstructorNative(new HandleJassTypeConstructor("CreateJassProjectile"));
			projectileType.setDestructorNative(new HandleJassTypeConstructor("SetProjectileDone"));

			// buff api
			jassProgramVisitor.getJassNativeManager().createNative("AddUnitNonStackingDisplayBuff",
					new JassNative290_AddUnitNonStackingDisplayBuff(CommonEnvironment.this));

			jassProgramVisitor.getJassNativeManager().createNative("RemoveUnitNonStackingDisplayBuff",
					new JassNative289_RemoveUnitNonStackingDisplayBuff(CommonEnvironment.this));

			jassProgramVisitor.getJassNativeManager().createNative("CreatePassiveBuff",
					new JassNative288_CreatePassiveBuff(buffType, CommonEnvironment.this));

			jassProgramVisitor.getJassNativeManager().createNative("CreateTargetingBuff",
					new JassNative287_CreateTargetingBuff(buffType, CommonEnvironment.this));

			jassProgramVisitor.getJassNativeManager().createNative("CreateTimedArtBuff",
					new JassNative286_CreateTimedArtBuff(buffType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("CreateTimedBuff",
					new JassNative285_CreateTimedBuff(buffType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("CreateTimedLifeBuff",
					new JassNative284_CreateTimedLifeBuff(buffType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("CreateTimedTargetingBuff",
					new JassNative283_CreateTimedTargetingBuff(buffType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("CreateTimedTickingBuff",
					new JassNative282_CreateTimedTickingBuff(buffType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("CreateTimedTickingPausedBuff",
					new JassNative281_CreateTimedTickingPausedBuff(buffType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("CreateTimedTickingPostDeathBuff",
					new JassNative280_CreateTimedTickingPostDeathBuff(buffType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("CreateStunBuff",
					new JassNative279_CreateStunBuff(buffType, CommonEnvironment.this));

			jassProgramVisitor.getJassNativeManager().createNative("AddDestructableBuff",
					new JassNative278_AddDestructableBuff(CommonEnvironment.this));

			jassProgramVisitor.getJassNativeManager().createNative("RemoveDestructableBuff",
					new JassNative277_RemoveDestructableBuff(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("CreateDestructableBuff",
					new JassNative276_CreateDestructableBuff(destructablebuffType, CommonEnvironment.this));

			// abtimeofdayeventType
			jassProgramVisitor.getJassNativeManager().createNative("CreateABTimeOfDayEvent",
					new JassNative275_CreateABTimeOfDayEvent(abtimeofdayeventType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("RegisterABTimeOfDayEvent",
					new JassNative274_RegisterABTimeOfDayEvent(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("RegisterABTimeOfDayEvent",
					new JassNative273_RegisterABTimeOfDayEvent(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("UnregisterABTimeOfDayEvent",
					new JassNative272_UnregisterABTimeOfDayEvent(CommonEnvironment.this));

			// AB floating text
			jassProgramVisitor.getJassNativeManager().createNative("SetTextTagCentered",
					new JassNative271_SetTextTagCentered());
			jassProgramVisitor.getJassNativeManager().createNative("ConvertTextTagConfigType",
					new JassNative270_ConvertTextTagConfigType(texttagconfigtypeType));
			jassProgramVisitor.getJassNativeManager().createNative("CreateTextTagFromConfig",
					new JassNative269_CreateTextTagFromConfig(texttagType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("CreateIntTextTagFromConfig",
					new JassNative268_CreateIntTextTagFromConfig(texttagType, CommonEnvironment.this));

			jassProgramVisitor.getJassNativeManager().createNative("SetFalseTimeOfDay",
					new JassNative267_SetFalseTimeOfDay(CommonEnvironment.this));

			jassProgramVisitor.getJassNativeManager().createNative("GetGameTurnTick",
					new JassNative266_GetGameTurnTick(CommonEnvironment.this));

			jassProgramVisitor.getJassNativeManager().createNative("GetSimulationStepTime",
					new JassNative265_GetSimulationStepTime());

			// SLK and game objects
			jassProgramVisitor.getJassNativeManager().createNative("ConvertWorldEditorDataType",
					new JassNative264_ConvertWorldEditorDataType(worldeditordatatypeType));
			jassProgramVisitor.getJassNativeManager().createNative("GetGameObjectById",
					new JassNative263_GetGameObjectById(gameobjectType, war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("GetGameObjectFieldAsString",
					new JassNative262_GetGameObjectFieldAsString());
			jassProgramVisitor.getJassNativeManager().createNative("GetGameObjectFieldAsInteger",
					new JassNative261_GetGameObjectFieldAsInteger());
			jassProgramVisitor.getJassNativeManager().createNative("GetGameObjectFieldAsReal",
					new JassNative260_GetGameObjectFieldAsReal());
			jassProgramVisitor.getJassNativeManager().createNative("GetGameObjectFieldAsBoolean",
					new JassNative259_GetGameObjectFieldAsBoolean());
			jassProgramVisitor.getJassNativeManager().createNative("GetGameObjectFieldAsID",
					new JassNative258_GetGameObjectFieldAsID());
			jassProgramVisitor.getJassNativeManager().createNative("GetGameObjectFieldAsStringList",
					new JassNative257_GetGameObjectFieldAsStringList(stringlistType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GetGameObjectField",
					new JassNative256_GetGameObjectField());
			jassProgramVisitor.getJassNativeManager().createNative("ParseTargetTypes",
					new JassNative255_ParseTargetTypes(targettypesType));
			jassProgramVisitor.getJassNativeManager().createNative("ParseTargetType",
					new JassNative254_ParseTargetType(targettypeType));

			// unit api
			jassProgramVisitor.getJassNativeManager().createNative("CheckUnitForAbilityEffectReaction",
					new JassNative253_CheckUnitForAbilityEffectReaction(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("CheckUnitForAbilityProjReaction",
					new JassNative252_CheckUnitForAbilityProjReaction(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("IsUnitValidTarget",
					new JassNative251_IsUnitValidTarget(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitTargetError",
					new JassNative250_GetUnitTargetError(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("IsValidTarget",
					new JassNative249_IsValidTarget(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GetTargetError",
					new JassNative248_GetTargetError(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("UnitAddDefenseBonus",
					new JassNative247_UnitAddDefenseBonus());
			jassProgramVisitor.getJassNativeManager().createNative("UnitSetTemporaryDefenseBonus",
					new JassNative246_UnitSetTemporaryDefenseBonus());
			jassProgramVisitor.getJassNativeManager().createNative("UnitGetTemporaryDefenseBonus",
					new JassNative245_UnitGetTemporaryDefenseBonus());
			final JassFunction getUnitArmor = new JassNative244_UnitGetTemporaryDefenseBonus();
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitDefense", getUnitArmor);
			jassProgramVisitor.getJassNativeManager().createNative("BlzGetUnitArmor", getUnitArmor);

			jassProgramVisitor.getJassNativeManager().createNative("HealUnit",
					new JassNative243_HealUnit(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("DoStopOrder",
					new JassNative242_DoStopOrder(CommonEnvironment.this));

			jassProgramVisitor.getJassNativeManager().createNative("UnitInstantReturnResources",
					new JassNative241_UnitInstantReturnResources(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("SetPreferredSelectionReplacement",
					new JassNative240_SetPreferredSelectionReplacement(CommonEnvironment.this));

			jassProgramVisitor.getJassNativeManager().createNative("ResurrectUnit",
					new JassNative239_ResurrectUnit(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("UnitAlive",
					new JassNative238_UnitAlive());
			jassProgramVisitor.getJassNativeManager().createNative("WidgetAlive",
					new JassNative237_WidgetAlive());
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitGoldCost",
					new JassNative236_GetUnitGoldCost());
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitWoodCost",
					new JassNative235_GetUnitWoodCost());

			jassProgramVisitor.getJassNativeManager().createNative("ConvertResourceType",
					new JassNative234_ConvertResourceType(resourcetypeType));
			jassProgramVisitor.getJassNativeManager().createNative("SendUnitBackToWork",
					new JassNative233_SendUnitBackToWork(resourcetypeType, CommonEnvironment.this));

			jassProgramVisitor.getJassNativeManager().createNative("SetUnitMovementTypeNoCollision",
					new JassNative232_SetUnitMovementTypeNoCollision());
			jassProgramVisitor.getJassNativeManager().createNative("SetUnitExplodeOnDeathBuffId",
					new JassNative231_SetUnitExplodeOnDeathBuffId());
			jassProgramVisitor.getJassNativeManager().createNative("UnsetUnitExplodeOnDeathBuffId",
					new JassNative230_UnsetUnitExplodeOnDeathBuffId());
			jassProgramVisitor.getJassNativeManager().createNative("StartSacrificingUnit",
					new JassNative229_StartSacrificingUnit(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("StartTrainingUnit",
					new JassNative228_StartTrainingUnit(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("UnitLoopSpellSoundEffect",
					new JassNative227_UnitLoopSpellSoundEffect(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("UnitSpellSoundEffect",
					new JassNative226_UnitSpellSoundEffect(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("UnitStopSpellSoundEffect",
					new JassNative225_UnitStopSpellSoundEffect(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("IsUnitMovementDisabled",
					new JassNative224_IsUnitMovementDisabled());
			jassProgramVisitor.getJassNativeManager().createNative("SetUnitAnimationByTag",
					new JassNative223_SetUnitAnimationByTag());
			jassProgramVisitor.getJassNativeManager().createNative("SetUnitAnimationByTagWithDuration",
					new JassNative222_SetUnitAnimationByTagWithDuration());
			jassProgramVisitor.getJassNativeManager().createNative("SetUnitAnimationToWalk",
					new JassNative221_SetUnitAnimationToWalk());
			jassProgramVisitor.getJassNativeManager().createNative("QueueUnitAnimationByTag",
					new JassNative220_QueueUnitAnimationByTag());
			jassProgramVisitor.getJassNativeManager().createNative("AddUnitAnimationSecondaryTag",
					new JassNative219_AddUnitAnimationSecondaryTag());
			jassProgramVisitor.getJassNativeManager().createNative("RemoveUnitAnimationSecondaryTag",
					new JassNative218_RemoveUnitAnimationSecondaryTag());
			jassProgramVisitor.getJassNativeManager().createNative("ForceResetUnitCurrentAnimation",
					new JassNative217_ForceResetUnitCurrentAnimation());
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitCastPoint",
					new JassNative216_GetUnitCastPoint());
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitCastBackswingPoint",
					new JassNative215_GetUnitCastBackswingPoint());

			jassProgramVisitor.getJassNativeManager().createNative("String2DamageType",
					new JassNative214_String2DamageType(damagetypeType));
			// unit group extensions
			jassProgramVisitor.getJassNativeManager().createNative("GroupEnumUnitsInRangeOfUnit",
					new JassNative213_GroupEnumUnitsInRangeOfUnit(tempRect, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("GroupEnumUnitsInRangeOfUnitCounted",
					new JassNative212_GroupEnumUnitsInRangeOfUnitCounted(tempRect, CommonEnvironment.this));

			// non stacking stat buffs
			jassProgramVisitor.getJassNativeManager().createNative("String2NonStackingStatBonusType",
					new JassNative211_String2NonStackingStatBonusType(nonstackingstatbuffType));
			jassProgramVisitor.getJassNativeManager().createNative("ConvertNonStackingStatBonusType",
					new JassNative210_ConvertNonStackingStatBonusType(nonstackingstatbufftypeType));
			jassProgramVisitor.getJassNativeManager().createNative("CreateNonStackingStatBonus",
					new JassNative209_CreateNonStackingStatBonus(nonstackingstatbuffType));
			jassProgramVisitor.getJassNativeManager().createNative("AddUnitNonStackingStatBonus",
					new JassNative208_AddUnitNonStackingStatBonus());
			jassProgramVisitor.getJassNativeManager().createNative("RemoveUnitNonStackingStatBonus",
					new JassNative207_RemoveUnitNonStackingStatBonus());
			jassProgramVisitor.getJassNativeManager().createNative("RecomputeStatBonusesOnUnit",
					new JassNative206_RecomputeStatBonusesOnUnit());
			jassProgramVisitor.getJassNativeManager().createNative("UpdateNonStackingStatBonus",
					new JassNative205_UpdateNonStackingStatBonus());
			jassProgramVisitor.getJassNativeManager().createNative("GetNonStackingStatBonusType",
					new JassNative204_GetNonStackingStatBonusType(nonstackingstatbufftypeType));

			// state mod buffs
			jassProgramVisitor.getJassNativeManager().createNative("String2StateModType",
					new JassNative203_String2StateModType(statemodtypeType));
			jassProgramVisitor.getJassNativeManager().createNative("ConvertStateModType",
					new JassNative202_ConvertStateModType(statemodtypeType));
			jassProgramVisitor.getJassNativeManager().createNative("CreateStateMod",
					new JassNative201_CreateStateMod(statemodType));
			jassProgramVisitor.getJassNativeManager().createNative("AddUnitStateMod",
					new JassNative200_AddUnitStateMod());
			jassProgramVisitor.getJassNativeManager().createNative("RemoveUnitStateMod",
					new JassNative199_RemoveUnitStateMod());
			jassProgramVisitor.getJassNativeManager().createNative("RecomputeStateModsOnUnit",
					new JassNative198_RecomputeStateModsOnUnit(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("UpdateStateMod",
					new JassNative197_UpdateStateMod());

			// code api
			jassProgramVisitor.getJassNativeManager().createNative("StartThread",
					new JassNative196_StartThread());
			jassProgramVisitor.getJassNativeManager().createNative("StartAbilityBuilderThread",
					new JassNative195_StartAbilityBuilderThread());

			jassProgramVisitor.getJassNativeManager().createNative("CreateABTimer",
					new JassNative194_CreateABTimer(abtimerType));
			jassProgramVisitor.getJassNativeManager().createNative("ABTimerSetRepeats",
					new JassNative193_ABTimerSetRepeats());
			jassProgramVisitor.getJassNativeManager().createNative("ABTimerSetTimeoutTime",
					new JassNative192_ABTimerSetTimeoutTime());
			jassProgramVisitor.getJassNativeManager().createNative("ABTimerStartRepeatingTimerWithDelay",
					new JassNative191_ABTimerStartRepeatingTimerWithDelay(CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("ABTimerStart",
					new JassNative190_ABTimerStart(CommonEnvironment.this));

			// TargetTypes
			jassProgramVisitor.getJassNativeManager().createNative("CreateTargetTypes",
					new JassNative189_CreateTargetTypes(targettypesType));
			jassProgramVisitor.getJassNativeManager().createNative("TargetTypesAdd",
					new JassNative188_TargetTypesAdd());
			jassProgramVisitor.getJassNativeManager().createNative("TargetTypesRemove",
					new JassNative187_TargetTypesRemove());
			jassProgramVisitor.getJassNativeManager().createNative("TargetTypesContains",
					new JassNative186_TargetTypesContains());

			// PrimaryTags
			jassProgramVisitor.getJassNativeManager().createNative("ConvertPrimaryTag",
					new JassNative185_ConvertPrimaryTag(primarytagType));
			jassProgramVisitor.getJassNativeManager().createNative("CreatePrimaryTags",
					new JassNative184_CreatePrimaryTags(primarytagsType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("PrimaryTagsAdd",
					new JassNative183_PrimaryTagsAdd());
			jassProgramVisitor.getJassNativeManager().createNative("PrimaryTagsRemove",
					new JassNative182_PrimaryTagsRemove());
			jassProgramVisitor.getJassNativeManager().createNative("PrimaryTagsContains",
					new JassNative181_PrimaryTagsContains());
			jassProgramVisitor.getJassNativeManager().createNative("PrimaryTagsSize",
					new JassNative180_PrimaryTagsSize());
			jassProgramVisitor.getJassNativeManager().createNative("PrimaryTagsAny",
					new JassNative179_PrimaryTagsAny(primarytagType));
			jassProgramVisitor.getJassNativeManager().createNative("DestroyPrimaryTags",
					new JassNative178_DestroyPrimaryTags());
			primarytagsType.setConstructorNative(new HandleJassTypeConstructor("CreatePrimaryTags"));
			primarytagsType.setDestructorNative(new HandleJassTypeConstructor("DestroyPrimaryTags"));

			// SecondaryTags
			jassProgramVisitor.getJassNativeManager().createNative("ConvertSecondaryTag",
					new JassNative177_ConvertSecondaryTag(secondarytagType));
			jassProgramVisitor.getJassNativeManager().createNative("CreateSecondaryTags",
					new JassNative176_CreateSecondaryTags(secondarytagsType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("SecondaryTagsAdd",
					new JassNative175_SecondaryTagsAdd());
			jassProgramVisitor.getJassNativeManager().createNative("SecondaryTagsRemove",
					new JassNative174_SecondaryTagsRemove());
			jassProgramVisitor.getJassNativeManager().createNative("SecondaryTagsContains",
					new JassNative173_SecondaryTagsContains());
			jassProgramVisitor.getJassNativeManager().createNative("SecondaryTagsSize",
					new JassNative172_SecondaryTagsSize());
			jassProgramVisitor.getJassNativeManager().createNative("SecondaryTagsAny",
					new JassNative171_SecondaryTagsAny(secondarytagType));
			jassProgramVisitor.getJassNativeManager().createNative("DestroySecondaryTags",
					new JassNative170_DestroySecondaryTags());
			secondarytagsType.setConstructorNative(new HandleJassTypeConstructor("CreateSecondaryTags"));
			secondarytagsType.setDestructorNative(new HandleJassTypeConstructor("DestroySecondaryTags"));

			jassProgramVisitor.getJassNativeManager().createNative("PopulateTags",
					new JassNative169_PopulateTags());

			jassProgramVisitor.getJassNativeManager().createNative("GetAbilityTargetX",
					new JassNative168_GetAbilityTargetX());
			jassProgramVisitor.getJassNativeManager().createNative("GetAbilityTargetY",
					new JassNative167_GetAbilityTargetY());
			jassProgramVisitor.getJassNativeManager().createNative("CreateAbilityTargetVisitor",
					new JassNative166_CreateAbilityTargetVisitor(abilitytargetvisitorType, CommonEnvironment.this));
			jassProgramVisitor.getJassNativeManager().createNative("DestroyAbilityTargetVisitor",
					new JassNative165_DestroyAbilityTargetVisitor());
			jassProgramVisitor.getJassNativeManager().createNative("AbilityTargetAcceptVisitor",
					new JassNative164_AbilityTargetAcceptVisitor());
			abilitytargetvisitorType.setConstructorNative(new HandleJassTypeConstructor("CreateAbilityTargetVisitor"));
			abilitytargetvisitorType.setDestructorNative(new HandleJassTypeConstructor("DestroyAbilityTargetVisitor"));

			jassProgramVisitor.getJassNativeManager().createNative("WarsmashGetAbilityClassName",
					new JassNative163_WarsmashGetAbilityClassName());
			jassProgramVisitor.getJassNativeManager().createNative("WarsmashGetRawcode2String",
					new JassNative162_WarsmashGetRawcode2String());
			jassProgramVisitor.getJassNativeManager().createNative("Rawcode2String",
					new JassNative161_Rawcode2String());
			final JassFunction string2Rawcode = new JassNative160_Rawcode2String();
			jassProgramVisitor.getJassNativeManager().createNative("String2Rawcode", string2Rawcode);
			jassProgramVisitor.getJassNativeManager().createNative("FourCC", string2Rawcode);

			registerRandomNatives(jassProgramVisitor, this.simulation);
		}

		private static void registerAbilityUserDataHandleNatives(final JassProgram jassProgramVisitor,
				final HandleJassType handleType, final String nameSuffix) {
			jassProgramVisitor.getJassNativeManager().createNative("GetAbilityUserData" + nameSuffix + "Handle",
					new JassNative159_FourCC(handleType));
			jassProgramVisitor.getJassNativeManager().createNative("SetAbilityUserData" + nameSuffix + "Handle",
					new JassNative158_FourCC());

			jassProgramVisitor.getJassNativeManager().createNative("GetLocalStore" + nameSuffix + "Handle",
					new JassNative157_FourCC(handleType));
			jassProgramVisitor.getJassNativeManager().createNative("SetLocalStore" + nameSuffix + "Handle",
					new JassNative156_FourCC());
		}

		public void main() {
			this.simulation.setGlobalScope(this.jassProgramVisitor.getGlobals());
			try {
				final JassThread abilitiesThread = this.jassProgramVisitor.getGlobals().createThread("abilities_main",
						Collections.emptyList(), TriggerExecutionScope.EMPTY);
				this.jassProgramVisitor.getGlobals().queueThread(abilitiesThread);
			}
			catch (final Exception exc) {
				LOGGER.catching(new JassException(this.jassProgramVisitor.getGlobals(),
						"Exception on Line " + this.jassProgramVisitor.getGlobals().getLineNumber(), exc)
						);
			}
			try {
				final JassThread mainThread = this.jassProgramVisitor.getGlobals().createThread("main",
						Collections.emptyList(), TriggerExecutionScope.EMPTY);
				this.jassProgramVisitor.getGlobals().queueThread(mainThread);
			}
			catch (final Exception exc) {
				throw new JassException(this.jassProgramVisitor.getGlobals(),
						"Exception on Line " + this.jassProgramVisitor.getGlobals().getLineNumber(), exc);
			}
		}
	}

	public static final class ConfigEnvironment {

		final GameUI gameUI;
		Element skin;
		private final JassProgram jassProgramVisitor;

		private ConfigEnvironment(final JassProgram jassProgramVisitor, final DataSource dataSource,
				final Viewport uiViewport, final Scene uiScene, final GameUI gameUI, final War3MapConfig mapConfig) {
			this.jassProgramVisitor = jassProgramVisitor;
			this.gameUI = gameUI;
			final Rectangle tempRect = new Rectangle();
			final GlobalScope globals = jassProgramVisitor.getGlobalScope();
			final HandleJassType agentType = globals.registerHandleType("agent");
			final HandleJassType eventType = globals.registerHandleType("event");
			final HandleJassType playerType = globals.registerHandleType("player");
			final HandleJassType widgetType = globals.registerHandleType("widget");
			final HandleJassType unitType = globals.registerHandleType("unit");
			final HandleJassType destructableType = globals.registerHandleType("destructable");
			final HandleJassType itemType = globals.registerHandleType("item");
			final HandleJassType abilityType = globals.registerHandleType("ability");
			final HandleJassType buffType = globals.registerHandleType("buff");
			final HandleJassType forceType = globals.registerHandleType("force");
			final HandleJassType groupType = globals.registerHandleType("group");
			final HandleJassType triggerType = globals.registerHandleType("trigger");
			final HandleJassType triggerconditionType = globals.registerHandleType("triggercondition");
			final HandleJassType triggeractionType = globals.registerHandleType("triggeraction");
			final HandleJassType timerType = globals.registerHandleType("timer");
			final HandleJassType locationType = globals.registerHandleType("location");
			final HandleJassType regionType = globals.registerHandleType("region");
			final HandleJassType rectType = globals.registerHandleType("rect");
			final HandleJassType boolexprType = globals.registerHandleType("boolexpr");
			final HandleJassType soundType = globals.registerHandleType("sound");
			final HandleJassType conditionfuncType = globals.registerHandleType("conditionfunc");
			final HandleJassType filterfuncType = globals.registerHandleType("filterfunc");
			final HandleJassType unitpoolType = globals.registerHandleType("unitpool");
			final HandleJassType itempoolType = globals.registerHandleType("itempool");
			final HandleJassType raceType = globals.registerHandleType("race");
			final HandleJassType alliancetypeType = globals.registerHandleType("alliancetype");
			final HandleJassType racepreferenceType = globals.registerHandleType("racepreference");
			final HandleJassType gamestateType = globals.registerHandleType("gamestate");
			final HandleJassType igamestateType = globals.registerHandleType("igamestate");
			final HandleJassType fgamestateType = globals.registerHandleType("fgamestate");
			final HandleJassType playerstateType = globals.registerHandleType("playerstate");
			final HandleJassType playerscoreType = globals.registerHandleType("playerscore");
			final HandleJassType playergameresultType = globals.registerHandleType("playergameresult");
			final HandleJassType unitstateType = globals.registerHandleType("unitstate");
			final HandleJassType aidifficultyType = globals.registerHandleType("aidifficulty");
			final HandleJassType eventidType = globals.registerHandleType("eventid");
			final HandleJassType gameeventType = globals.registerHandleType("gameevent");
			final HandleJassType playereventType = globals.registerHandleType("playerevent");
			final HandleJassType playeruniteventType = globals.registerHandleType("playerunitevent");
			final HandleJassType uniteventType = globals.registerHandleType("unitevent");
			final HandleJassType limitopType = globals.registerHandleType("limitop");
			final HandleJassType widgeteventType = globals.registerHandleType("widgetevent");
			final HandleJassType dialogeventType = globals.registerHandleType("dialogevent");
			final HandleJassType unittypeType = globals.registerHandleType("unittype");
			final HandleJassType gamespeedType = globals.registerHandleType("gamespeed");
			final HandleJassType gamedifficultyType = globals.registerHandleType("gamedifficulty");
			final HandleJassType gametypeType = globals.registerHandleType("gametype");
			final HandleJassType mapflagType = globals.registerHandleType("mapflag");
			final HandleJassType mapvisibilityType = globals.registerHandleType("mapvisibility");
			final HandleJassType mapsettingType = globals.registerHandleType("mapsetting");
			final HandleJassType mapdensityType = globals.registerHandleType("mapdensity");
			final HandleJassType mapcontrolType = globals.registerHandleType("mapcontrol");
			final HandleJassType playerslotstateType = globals.registerHandleType("playerslotstate");
			final HandleJassType volumegroupType = globals.registerHandleType("volumegroup");
			final HandleJassType camerafieldType = globals.registerHandleType("camerafield");
			final HandleJassType camerasetupType = globals.registerHandleType("camerasetup");
			final HandleJassType playercolorType = globals.registerHandleType("playercolor");
			final HandleJassType placementType = globals.registerHandleType("placement");
			final HandleJassType startlocprioType = globals.registerHandleType("startlocprio");
			final HandleJassType raritycontrolType = globals.registerHandleType("raritycontrol");
			final HandleJassType blendmodeType = globals.registerHandleType("blendmode");
			final HandleJassType texmapflagsType = globals.registerHandleType("texmapflags");
			final HandleJassType effectType = globals.registerHandleType("effect");
			final HandleJassType effecttypeType = globals.registerHandleType("effecttype");
			final HandleJassType weathereffectType = globals.registerHandleType("weathereffect");
			final HandleJassType terraindeformationType = globals.registerHandleType("terraindeformation");
			final HandleJassType fogstateType = globals.registerHandleType("fogstate");
			final HandleJassType fogmodifierType = globals.registerHandleType("fogmodifier");
			final HandleJassType dialogType = globals.registerHandleType("dialog");
			final HandleJassType buttonType = globals.registerHandleType("button");
			final HandleJassType questType = globals.registerHandleType("quest");
			final HandleJassType questitemType = globals.registerHandleType("questitem");
			final HandleJassType defeatconditionType = globals.registerHandleType("defeatcondition");
			final HandleJassType timerdialogType = globals.registerHandleType("timerdialog");
			final HandleJassType leaderboardType = globals.registerHandleType("leaderboard");
			final HandleJassType multiboardType = globals.registerHandleType("multiboard");
			final HandleJassType multiboarditemType = globals.registerHandleType("multiboarditem");
			final HandleJassType trackableType = globals.registerHandleType("trackable");
			final HandleJassType gamecacheType = globals.registerHandleType("gamecache");
			final HandleJassType versionType = globals.registerHandleType("version");
			final HandleJassType itemtypeType = globals.registerHandleType("itemtype");
			final HandleJassType texttagType = globals.registerHandleType("texttag");
			final HandleJassType attacktypeType = globals.registerHandleType("attacktype");
			final HandleJassType damagetypeType = globals.registerHandleType("damagetype");
			final HandleJassType weapontypeType = globals.registerHandleType("weapontype");
			final HandleJassType soundtypeType = globals.registerHandleType("soundtype");
			final HandleJassType lightningType = globals.registerHandleType("lightning");
			final HandleJassType pathingtypeType = globals.registerHandleType("pathingtype");
			final HandleJassType imageType = globals.registerHandleType("image");
			final HandleJassType ubersplatType = globals.registerHandleType("ubersplat");
			final HandleJassType hashtableType = globals.registerHandleType("hashtable");
			final HandleJassType frameHandleType = globals.registerHandleType("framehandle");
			final HandleJassType minimapiconType = globals.registerHandleType("minimapicon");

			// Warsmash Ability API
			final HandleJassType abilitytypeType = globals.registerHandleType("abilitytype");
			final HandleJassType orderbuttonType = globals.registerHandleType("orderbutton");
			final HandleJassType orderbuttontypeType = globals.registerHandleType("orderbuttontype");
			final HandleJassType abilitybehaviorType = globals.registerHandleType("behavior");
			final HandleJassType behaviorexprType = globals.registerHandleType("behaviorexpr");
			final HandleJassType iconuiType = globals.registerHandleType("iconui");

			// Warsmash Ability API 2 "Ability Builder ported to Jass"
			final HandleJassType abilitytypeleveldataType = globals.registerHandleType("abilitytypeleveldata");
			final HandleJassType targettypeType = globals.registerHandleType("targettype");
			final HandleJassType targettypesType = globals.registerHandleType("targettypes");
			final HandleJassType texttagconfigtypeType = globals.registerHandleType("texttagconfigtype");
			final HandleJassType activeabilityType = globals.registerHandleType("activeability");
			final HandleJassType localstoreType = globals.registerHandleType("localstore");
			final HandleJassType destructablebuffType = globals.registerHandleType("destructablebuff");
			final HandleJassType abtimeofdayeventType = globals.registerHandleType("abtimeofdayevent");
			final HandleJassType worldeditordatatypeType = globals.registerHandleType("worldeditordatatype");
			final HandleJassType gameobjectType = globals.registerHandleType("gameobject");
			final HandleJassType projectileType = globals.registerHandleType("projectile");
			final HandleJassType nonstackingstatbuffType = globals.registerHandleType("nonstackingstatbuff");
			final HandleJassType nonstackingstatbufftypeType = globals.registerHandleType("nonstackingstatbufftype");
			final HandleJassType datafieldletterType = globals.registerHandleType("datafieldletter");
			final HandleJassType autocasttypeType = globals.registerHandleType("autocasttype");
			final HandleJassType abconftypeType = globals.registerHandleType("abconftype");
			final HandleJassType abilitybuilderconfigurationType = globals
					.registerHandleType("abilitybuilderconfiguration");
			final HandleJassType abtimerType = globals.registerHandleType("abtimer");
			final HandleJassType abilitydisabletypeType = globals.registerHandleType("abilitydisabletype");
			final HandleJassType resourcetypeType = globals.registerHandleType("resourcetype");
			final HandleJassType intexprType = globals.registerHandleType("intexpr");

			// Warsmash Ability API 3
			final HandleJassType handlelistType = globals.registerHandleType("handlelist");
			final HandleJassType behaviorcategoryType = globals.registerHandleType("behaviorcategory");
			final HandleJassType abilitycategoryType = globals.registerHandleType("abilitycategory");
			final HandleJassType stringlistType = globals.registerHandleType("stringlist");
			final HandleJassType abilitytargetType = globals.registerHandleType("abilitytarget");
			final HandleJassType abilitytargetvisitorType = globals.registerHandleType("abilitytargetvisitor");

			final HandleJassType primarytagType = globals.registerHandleType("primarytag");
			final HandleJassType primarytagsType = globals.registerHandleType("primarytags");
			final HandleJassType secondarytagType = globals.registerHandleType("secondarytag");
			final HandleJassType secondarytagsType = globals.registerHandleType("secondarytags");

			final HandleJassType rangedbehaviorType = globals.registerHandleType("rangedbehavior");
			final HandleJassType abstractrangedbehaviorType = globals.registerHandleType("abstractrangedbehavior");

			registerTypingNatives(jassProgramVisitor, raceType, alliancetypeType, racepreferenceType, igamestateType,
					fgamestateType, playerstateType, playerscoreType, playergameresultType, unitstateType,
					aidifficultyType, gameeventType, playereventType, playeruniteventType, uniteventType, limitopType,
					widgeteventType, dialogeventType, unittypeType, gamespeedType, gamedifficultyType, gametypeType,
					mapflagType, mapvisibilityType, mapsettingType, mapdensityType, mapcontrolType, playerslotstateType,
					volumegroupType, camerafieldType, playercolorType, placementType, startlocprioType,
					raritycontrolType, blendmodeType, texmapflagsType, effecttypeType, fogstateType, versionType,
					itemtypeType, attacktypeType, damagetypeType, weapontypeType, soundtypeType, pathingtypeType);
			registerConversionAndStringNatives(jassProgramVisitor, gameUI);
			registerConfigNatives(jassProgramVisitor, mapConfig, startlocprioType, gametypeType, placementType,
					gamespeedType, gamedifficultyType, mapdensityType, locationType, playerType, playercolorType,
					mapcontrolType, playerslotstateType, mapConfig, new HandleIdAllocator());

		}

		public void config() {
			try {
				final JassThread configThread = this.jassProgramVisitor.getGlobals().createThread("config",
						Collections.emptyList(), TriggerExecutionScope.EMPTY);
				this.jassProgramVisitor.getGlobals().runThreadUntilCompletion(configThread);
			}
			catch (final Exception exc) {
				throw new JassException(this.jassProgramVisitor.getGlobals(),
						"Exception on Line " + this.jassProgramVisitor.getGlobals().getLineNumber(), exc);
			}
		}

	}

	private static void setupTriggerAPI(final JassProgram jassProgramVisitor, final HandleJassType triggerType,
			final HandleJassType triggeractionType, final HandleJassType triggerconditionType,
			final HandleJassType boolexprType, final HandleJassType conditionfuncType,
			final HandleJassType filterfuncType, final HandleJassType eventidType) {
		// ============================================================================
		// Native trigger interface
		//
		jassProgramVisitor.getJassNativeManager().createNative("CreateTrigger",
				new JassNative155_CreateTrigger(triggerType));
		jassProgramVisitor.getJassNativeManager().createNative("DestroyTrigger",
				new JassNative154_DestroyTrigger());
		jassProgramVisitor.getJassNativeManager().createNative("ResetTrigger",
				new JassNative153_ResetTrigger());
		jassProgramVisitor.getJassNativeManager().createNative("EnableTrigger",
				new JassNative152_EnableTrigger());
		jassProgramVisitor.getJassNativeManager().createNative("DisableTrigger",
				new JassNative151_DisableTrigger());
		jassProgramVisitor.getJassNativeManager().createNative("IsTriggerEnabled",
				new JassNative150_IsTriggerEnabled());
		jassProgramVisitor.getJassNativeManager().createNative("TriggerWaitOnSleeps",
				new JassNative149_TriggerWaitOnSleeps());
		jassProgramVisitor.getJassNativeManager().createNative("IsTriggerWaitOnSleeps",
				new JassNative148_IsTriggerWaitOnSleeps());
		jassProgramVisitor.getJassNativeManager().createNative("GetTriggeringTrigger",
				new JassNative147_GetTriggeringTrigger(triggerType));
		jassProgramVisitor.getJassNativeManager().createNative("GetTriggerEventId",
				new JassNative146_GetTriggerEventId(eventidType));
		jassProgramVisitor.getJassNativeManager().createNative("GetTriggerEvalCount",
				new JassNative145_GetTriggerEvalCount());
		jassProgramVisitor.getJassNativeManager().createNative("GetTriggerExecCount",
				new JassNative144_GetTriggerExecCount());
		jassProgramVisitor.getJassNativeManager().createNative("ExecuteFunc",
				new JassNative143_ExecuteFunc());

		// ============================================================================
		// Boolean Expr API ( for compositing trigger conditions and unit filter
		// funcs...)
		// ============================================================================
		jassProgramVisitor.getJassNativeManager().createNative("And", new JassNative142_And(boolexprType));
		jassProgramVisitor.getJassNativeManager().createNative("Or", new JassNative141_Or(boolexprType));
		jassProgramVisitor.getJassNativeManager().createNative("Not", new JassNative140_Not(boolexprType));
		jassProgramVisitor.getJassNativeManager().createNative("Condition", new JassNative139_Condition(conditionfuncType));
		jassProgramVisitor.getJassNativeManager().createNative("DestroyCondition",
				new JassNative138_DestroyCondition());
		jassProgramVisitor.getJassNativeManager().createNative("Filter", new JassNative137_Filter(filterfuncType));
		jassProgramVisitor.getJassNativeManager().createNative("DestroyFilter",
				new JassNative136_DestroyFilter());
		jassProgramVisitor.getJassNativeManager().createNative("DestroyBoolExpr",
				new JassNative135_DestroyBoolExpr());
		jassProgramVisitor.getJassNativeManager().createNative("TriggerAddCondition",
				new JassNative134_TriggerAddCondition(triggerconditionType));
		jassProgramVisitor.getJassNativeManager().createNative("TriggerRemoveCondition",
				new JassNative133_TriggerRemoveCondition());
		jassProgramVisitor.getJassNativeManager().createNative("TriggerClearConditions",
				new JassNative132_TriggerClearConditions());
		jassProgramVisitor.getJassNativeManager().createNative("TriggerAddAction",
				new JassNative131_TriggerAddAction(triggeractionType));
	}

	public static void registerRandomNatives(final JassProgram jassProgramVisitor, final CSimulation simulation) {
		jassProgramVisitor.getJassNativeManager().createNative("GetRandomReal",
				new JassNative130_GetRandomReal(simulation));
		jassProgramVisitor.getJassNativeManager().createNative("GetRandomInt",
				new JassNative129_GetRandomInt(simulation));
	}

	static <T> T nullable(final List<JassValue> arguments, final int index, final JassValueVisitor<T> visitor) {
		final JassValue arg = arguments.get(index);
		if (arg == null) {
			return null;
		}
		return arg.visit(visitor);
	}

	static void doPreloadScript(final DataSource dataSource, final Viewport uiViewport, final Scene uiScene,
			final War3MapViewer war3MapViewer, final String filename, final WarsmashUI meleeUI,
			final String[] originalFiles, final JassProgram jassProgramVisitor, final String mainFunction) {
		final Integer prevPtr = jassProgramVisitor.getGlobals().getUserFunctionInstructionPtr(mainFunction);
		try {
			try (InputStreamReader reader = new InputStreamReader(dataSource.getResourceAsStream(filename))) {
				final SmashJassParser smashJassParser = new SmashJassParser(reader);
				smashJassParser.scanAndParse(filename, jassProgramVisitor);
			}
			jassProgramVisitor.initialize();
		}
		catch (final Exception e) {
			LOGGER.catching(e);
			JassLog.report(e);
		}
		final Integer loadedPtr = jassProgramVisitor.getGlobals().getUserFunctionInstructionPtr(mainFunction);
		if (prevPtr != loadedPtr) {
			// else we didn't actually load a new fxn
			try {
				final JassThread preloadThread = jassProgramVisitor.getGlobals().createThread(mainFunction,
						Collections.emptyList(), TriggerExecutionScope.EMPTY);
				jassProgramVisitor.getGlobals().queueThread(preloadThread);
			}
			catch (final Exception e) {
				throw new JassException(jassProgramVisitor.getGlobals(), "Unable to run: " + filename, e);
			}
		}
	}

	private static final class SaveHashtableValueFunc implements JassFunction {
		@Override
		public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
				final TriggerExecutionScope triggerScope) {
			final CHashtable table = nullable(arguments, 0, ObjectJassValueVisitor.getInstance());
			final Integer parentKey = arguments.get(1).visit(IntegerJassValueVisitor.getInstance());
			final Integer childKey = arguments.get(2).visit(IntegerJassValueVisitor.getInstance());
			if (table == null) {
				return BooleanJassValue.FALSE;
			}
			table.save(parentKey, childKey, arguments.get(3));
			return BooleanJassValue.TRUE;
		}
	}

	private static final class LoadHashtableValueFunc implements JassFunction {
		private final JassValue nullValue;

		public LoadHashtableValueFunc(final JassValue nullValue) {
			this.nullValue = nullValue;
		}

		@Override
		public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
				final TriggerExecutionScope triggerScope) {
			final CHashtable table = arguments.get(0).visit(ObjectJassValueVisitor.getInstance());
			final Integer parentKey = arguments.get(1).visit(IntegerJassValueVisitor.getInstance());
			final Integer childKey = arguments.get(2).visit(IntegerJassValueVisitor.getInstance());
			if (table == null) {
				return this.nullValue;
			}
			final Object loadedValue = table.load(parentKey, childKey);
			if (loadedValue == null) {
				return this.nullValue;
			}
			return (JassValue) loadedValue;
		}
	}

	private static final class HaveSavedHashtableValueFunc implements JassFunction {
		private final JassType jassType;

		public HaveSavedHashtableValueFunc(final JassType jassType) {
			this.jassType = jassType;
		}

		@Override
		public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
				final TriggerExecutionScope triggerScope) {
			final CHashtable table = arguments.get(0).visit(ObjectJassValueVisitor.getInstance());
			final Integer parentKey = arguments.get(1).visit(IntegerJassValueVisitor.getInstance());
			final Integer childKey = arguments.get(2).visit(IntegerJassValueVisitor.getInstance());
			final Object loadedValue = table.load(parentKey, childKey);
			if (loadedValue != null) {
				if (loadedValue instanceof JassValue) {
					final JassValue loadedJassValue = (JassValue) loadedValue;
					final JassType type = loadedJassValue.visit(JassTypeGettingValueVisitor.getInstance());
					if (this.jassType.isAssignableFrom(type)) {
						return BooleanJassValue.TRUE;
					}
				}
			}
			return BooleanJassValue.FALSE;
		}
	}

	public static void registerConfigNatives(final JassProgram jassProgramVisitor, final War3MapConfig mapConfig,
			final HandleJassType startlocprioType, final HandleJassType gametypeType,
			final HandleJassType placementType, final HandleJassType gamespeedType,
			final HandleJassType gamedifficultyType, final HandleJassType mapdensityType,
			final HandleJassType locationType, final HandleJassType playerType, final HandleJassType playercolorType,
			final HandleJassType mapcontrolType, final HandleJassType playerslotstateType, final CPlayerAPI playerAPI,
			final HandleIdAllocator handleIdAllocator) {
		jassProgramVisitor.getJassNativeManager().createNative("SetMapName", new JassNative128_SetMapName(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("SetMapDescription",
				new JassNative127_SetMapDescription(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("SetTeams", new JassNative126_SetTeams(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("SetPlayers", new JassNative125_SetPlayers(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("DefineStartLocation",
				new JassNative124_DefineStartLocation(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("DefineStartLocationLoc",
				new JassNative123_DefineStartLocationLoc(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("SetStartLocPrioCount",
				new JassNative122_SetStartLocPrioCount(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("SetStartLocPrio",
				new JassNative121_SetStartLocPrio(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("GetStartLocPrioSlot",
				new JassNative120_GetStartLocPrioSlot(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("GetStartLocPrio",
				new JassNative119_GetStartLocPrio(mapConfig, startlocprioType));
		jassProgramVisitor.getJassNativeManager().createNative("SetGameTypeSupported",
				new JassNative118_SetGameTypeSupported(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("SetMapFlag", new JassNative117_SetMapFlag(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("SetGamePlacement",
				new JassNative116_SetGamePlacement(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("SetGameSpeed",
				new JassNative115_SetGameSpeed(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("SetGameDifficulty",
				new JassNative114_SetGameDifficulty(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("SetResourceDensity",
				new JassNative113_SetResourceDensity(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("SetCreatureDensity",
				new JassNative112_SetCreatureDensity(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("GetTeams", new JassNative111_GetTeams(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("GetPlayers", new JassNative110_GetPlayers(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("IsGameTypeSupported",
				new JassNative109_IsGameTypeSupported(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("GetGameTypeSelected",
				new JassNative108_GetGameTypeSelected(gametypeType, mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("IsMapFlagSet",
				new JassNative107_IsMapFlagSet(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("GetGamePlacement",
				new JassNative106_GetGamePlacement(mapConfig, placementType));
		jassProgramVisitor.getJassNativeManager().createNative("GetGameSpeed",
				new JassNative105_GetGameSpeed(gamespeedType, mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("GetGameDifficulty",
				new JassNative104_GetGameDifficulty(gamedifficultyType, mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("GetResourceDensity",
				new JassNative103_GetResourceDensity(mapConfig, mapdensityType));
		jassProgramVisitor.getJassNativeManager().createNative("GetCreatureDensity",
				new JassNative102_GetCreatureDensity(mapConfig, mapdensityType));
		jassProgramVisitor.getJassNativeManager().createNative("GetStartLocationX",
				new JassNative101_GetStartLocationX(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("GetStartLocationY",
				new JassNative100_GetStartLocationY(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("GetStartLocationLoc",
				new JassNative99_GetStartLocationLoc(handleIdAllocator, locationType, mapConfig));
		// PlayerAPI

		jassProgramVisitor.getJassNativeManager().createNative("SetPlayerTeam",
				new JassNative98_SetPlayerTeam());
		jassProgramVisitor.getJassNativeManager().createNative("SetPlayerStartLocation",
				new JassNative97_SetPlayerStartLocation());
		jassProgramVisitor.getJassNativeManager().createNative("ForcePlayerStartLocation",
				new JassNative96_ForcePlayerStartLocation());
		jassProgramVisitor.getJassNativeManager().createNative("SetPlayerColor",
				new JassNative95_SetPlayerColor(playerAPI));
		jassProgramVisitor.getJassNativeManager().createNative("SetPlayerAlliance",
				new JassNative94_SetPlayerAlliance());
		jassProgramVisitor.getJassNativeManager().createNative("GetPlayerAlliance",
				new JassNative93_GetPlayerAlliance());
		jassProgramVisitor.getJassNativeManager().createNative("SetPlayerTaxRate",
				new JassNative92_SetPlayerTaxRate());
		jassProgramVisitor.getJassNativeManager().createNative("SetPlayerRacePreference",
				new JassNative91_SetPlayerRacePreference());
		jassProgramVisitor.getJassNativeManager().createNative("SetPlayerRaceSelectable",
				new JassNative90_SetPlayerRaceSelectable());
		jassProgramVisitor.getJassNativeManager().createNative("SetPlayerController",
				new JassNative89_SetPlayerController());
		jassProgramVisitor.getJassNativeManager().createNative("SetPlayerName",
				new JassNative88_SetPlayerName());
		jassProgramVisitor.getJassNativeManager().createNative("SetPlayerOnScoreScreen",
				new JassNative87_SetPlayerOnScoreScreen());
		jassProgramVisitor.getJassNativeManager().createNative("GetPlayerTeam",
				new JassNative86_GetPlayerTeam());
		jassProgramVisitor.getJassNativeManager().createNative("GetPlayerStartLocation",
				new JassNative85_GetPlayerStartLocation());
		jassProgramVisitor.getJassNativeManager().createNative("GetPlayerColor",
				new JassNative84_GetPlayerColor(playercolorType));
		jassProgramVisitor.getJassNativeManager().createNative("GetPlayerSelectable",
				new JassNative83_GetPlayerSelectable());
		jassProgramVisitor.getJassNativeManager().createNative("GetPlayerController",
				new JassNative82_GetPlayerController(mapcontrolType));
		jassProgramVisitor.getJassNativeManager().createNative("GetPlayerSlotState",
				new JassNative81_GetPlayerSlotState(playerslotstateType));
		jassProgramVisitor.getJassNativeManager().createNative("GetPlayerTaxRate",
				new JassNative80_GetPlayerTaxRate());
		jassProgramVisitor.getJassNativeManager().createNative("IsPlayerRacePrefSet",
				new JassNative79_IsPlayerRacePrefSet());
		jassProgramVisitor.getJassNativeManager().createNative("GetPlayerName",
				new JassNative78_GetPlayerName());

		jassProgramVisitor.getJassNativeManager().createNative("Player", new JassNative77_Player(playerAPI, playerType));
		jassProgramVisitor.getJassNativeManager().createNative("GetPlayerId",
				new JassNative76_GetPlayerId());

		jassProgramVisitor.getJassNativeManager().createNative("GetPlayerNeutralAggressive",
				new JassNative75_GetPlayerNeutralAggressive());
		jassProgramVisitor.getJassNativeManager().createNative("GetBJPlayerNeutralVictim",
				new JassNative74_GetBJPlayerNeutralVictim());
		jassProgramVisitor.getJassNativeManager().createNative("GetBJPlayerNeutralExtra",
				new JassNative73_GetBJPlayerNeutralExtra());
		jassProgramVisitor.getJassNativeManager().createNative("GetPlayerNeutralPassive",
				new JassNative72_GetPlayerNeutralPassive());
		jassProgramVisitor.getJassNativeManager().createNative("GetBJMaxPlayers",
				new JassNative71_GetBJMaxPlayers());
		jassProgramVisitor.getJassNativeManager().createNative("GetBJMaxPlayerSlots",
				new JassNative70_GetBJMaxPlayerSlots());
	}

	public static void registerTypingNatives(final JassProgram jassProgramVisitor, final HandleJassType raceType,
			final HandleJassType alliancetypeType, final HandleJassType racepreferenceType,
			final HandleJassType igamestateType, final HandleJassType fgamestateType,
			final HandleJassType playerstateType, final HandleJassType playerscoreType,
			final HandleJassType playergameresultType, final HandleJassType unitstateType,
			final HandleJassType aidifficultyType, final HandleJassType gameeventType,
			final HandleJassType playereventType, final HandleJassType playeruniteventType,
			final HandleJassType uniteventType, final HandleJassType limitopType, final HandleJassType widgeteventType,
			final HandleJassType dialogeventType, final HandleJassType unittypeType, final HandleJassType gamespeedType,
			final HandleJassType gamedifficultyType, final HandleJassType gametypeType,
			final HandleJassType mapflagType, final HandleJassType mapvisibilityType,
			final HandleJassType mapsettingType, final HandleJassType mapdensityType,
			final HandleJassType mapcontrolType, final HandleJassType playerslotstateType,
			final HandleJassType volumegroupType, final HandleJassType camerafieldType,
			final HandleJassType playercolorType, final HandleJassType placementType,
			final HandleJassType startlocprioType, final HandleJassType raritycontrolType,
			final HandleJassType blendmodeType, final HandleJassType texmapflagsType,
			final HandleJassType effecttypeType, final HandleJassType fogstateType, final HandleJassType versionType,
			final HandleJassType itemtypeType, final HandleJassType attacktypeType, final HandleJassType damagetypeType,
			final HandleJassType weapontypeType, final HandleJassType soundtypeType,
			final HandleJassType pathingtypeType) {
		jassProgramVisitor.getJassNativeManager().createNative("ConvertRace",
				new JassNative69_ConvertRace(raceType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertAllianceType",
				new JassNative68_ConvertAllianceType(alliancetypeType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertRacePref",
				new JassNative67_ConvertRacePref(racepreferenceType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertIGameState",
				new JassNative66_ConvertIGameState(igamestateType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertFGameState",
				new JassNative65_ConvertFGameState(fgamestateType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertPlayerState",
				new JassNative64_ConvertPlayerState(playerstateType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertPlayerScore",
				new JassNative63_ConvertPlayerScore(playerscoreType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertPlayerGameResult",
				new JassNative62_ConvertPlayerGameResult(playergameresultType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertUnitState",
				new JassNative61_ConvertUnitState(unitstateType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertAIDifficulty",
				new JassNative60_ConvertAIDifficulty(aidifficultyType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertGameEvent",
				new JassNative59_ConvertGameEvent(gameeventType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertPlayerEvent",
				new JassNative58_ConvertPlayerEvent(playereventType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertPlayerUnitEvent",
				new JassNative57_ConvertPlayerUnitEvent(playeruniteventType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertWidgetEvent",
				new JassNative56_ConvertWidgetEvent(widgeteventType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertDialogEvent",
				new JassNative55_ConvertDialogEvent(dialogeventType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertUnitEvent",
				new JassNative54_ConvertUnitEvent(uniteventType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertLimitOp",
				new JassNative53_ConvertLimitOp(limitopType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertUnitType",
				new JassNative52_ConvertUnitType(unittypeType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertGameSpeed",
				new JassNative51_ConvertGameSpeed(gamespeedType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertPlacement",
				new JassNative50_ConvertPlacement(placementType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertStartLocPrio",
				new JassNative49_ConvertStartLocPrio(startlocprioType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertGameDifficulty",
				new JassNative48_ConvertGameDifficulty(gamedifficultyType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertGameType",
				new JassNative47_ConvertGameType(gametypeType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertMapFlag",
				new JassNative46_ConvertMapFlag(mapflagType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertMapVisibility",
				new JassNative45_ConvertMapVisibility(mapvisibilityType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertMapSetting",
				new JassNative44_ConvertMapSetting(mapsettingType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertMapDensity",
				new JassNative43_ConvertMapDensity(mapdensityType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertMapControl",
				new JassNative42_ConvertMapControl(mapcontrolType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertPlayerColor",
				new JassNative41_ConvertPlayerColor(playercolorType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertPlayerSlotState",
				new JassNative40_ConvertPlayerSlotState(playerslotstateType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertVolumeGroup",
				new JassNative39_ConvertVolumeGroup(volumegroupType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertCameraField",
				new JassNative38_ConvertCameraField(camerafieldType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertBlendMode",
				new JassNative37_ConvertBlendMode(blendmodeType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertRarityControl",
				new JassNative36_ConvertRarityControl(raritycontrolType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertTexMapFlags",
				new JassNative35_ConvertTexMapFlags(texmapflagsType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertFogState",
				new JassNative34_ConvertFogState(fogstateType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertEffectType",
				(arguments, globalScope, triggerType) -> {
					final int i = arguments.get(0).visit(IntegerJassValueVisitor.getInstance());
					return new HandleJassValue(effecttypeType, CEffectType.VALUES[i]);
				});
		jassProgramVisitor.getJassNativeManager().createNative("ConvertVersion",
				new JassNative33_ConvertVersion(versionType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertItemType",
				new JassNative32_ConvertItemType(itemtypeType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertAttackType",
				new JassNative31_ConvertAttackType(attacktypeType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertDamageType",
				new JassNative30_ConvertDamageType(damagetypeType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertWeaponType",
				new JassNative29_ConvertWeaponType(weapontypeType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertSoundType",
				new JassNative28_ConvertSoundType(soundtypeType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertPathingType",
				new JassNative27_ConvertPathingType(pathingtypeType));
		jassProgramVisitor.getJassNativeManager().createNative("OrderId", new JassNative26_OrderId());
		jassProgramVisitor.getJassNativeManager().createNative("OrderId2String",
				new JassNative25_OrderId2String());
	}

	public static void registerConversionAndStringNatives(final JassProgram jassProgramVisitor, final GameUI gameUI) {
		jassProgramVisitor.getJassNativeManager().createNative("Deg2Rad", new JassNative24_Deg2Rad());
		jassProgramVisitor.getJassNativeManager().createNative("Rad2Deg", new JassNative23_Rad2Deg());
		jassProgramVisitor.getJassNativeManager().createNative("Sin", new JassNative22_Sin());
		jassProgramVisitor.getJassNativeManager().createNative("Cos", new JassNative21_Cos());
		jassProgramVisitor.getJassNativeManager().createNative("Tan", new JassNative20_Tan());
		jassProgramVisitor.getJassNativeManager().createNative("Asin", new JassNative19_Asin());
		jassProgramVisitor.getJassNativeManager().createNative("Acos", new JassNative18_Acos());
		jassProgramVisitor.getJassNativeManager().createNative("Atan", new JassNative17_Atan());
		jassProgramVisitor.getJassNativeManager().createNative("Atan2", new JassNative16_Atan2());
		jassProgramVisitor.getJassNativeManager().createNative("SquareRoot", new JassNative15_SquareRoot());
		jassProgramVisitor.getJassNativeManager().createNative("Pow", new JassNative14_Pow());
		jassProgramVisitor.getJassNativeManager().createNative("I2R", new JassNative13_I2R());
		jassProgramVisitor.getJassNativeManager().createNative("R2I", new JassNative12_R2I());
		jassProgramVisitor.getJassNativeManager().createNative("I2S", new JassNative11_I2S());
		jassProgramVisitor.getJassNativeManager().createNative("R2S", new JassNative10_R2S());
		jassProgramVisitor.getJassNativeManager().createNative("R2SW", new JassNative9_R2SW());
		jassProgramVisitor.getJassNativeManager().createNative("S2I", new JassNative8_S2I());
		jassProgramVisitor.getJassNativeManager().createNative("S2R", new JassNative7_S2R());
		jassProgramVisitor.getJassNativeManager().createNative("SubString", new JassNative6_SubString());
		jassProgramVisitor.getJassNativeManager().createNative("StringLength",
				new JassNative5_StringLength());
		jassProgramVisitor.getJassNativeManager().createNative("StringCase", new JassNative4_StringCase());
		jassProgramVisitor.getJassNativeManager().createNative("StringHash", new JassNative3_StringHash());
		jassProgramVisitor.getJassNativeManager().createNative("GetLocalizedString",
				new JassNative2_GetLocalizedString(gameUI));
		jassProgramVisitor.getJassNativeManager().createNative("GetLocalizedHotkey",
				new JassNative1_GetLocalizedHotkey(gameUI));
	}
}
