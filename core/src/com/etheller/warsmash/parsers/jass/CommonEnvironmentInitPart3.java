package com.etheller.warsmash.parsers.jass;
import static com.etheller.warsmash.parsers.jass.Jass2.*;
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
import com.etheller.warsmash.units.manager.MutableObjectDataWorldEditorDataType;
import com.etheller.warsmash.util.RawcodeUtils;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.Bounds;
import com.etheller.warsmash.viewer5.Scene;
import com.etheller.warsmash.viewer5.handlers.mdx.Sequence;
import com.etheller.warsmash.viewer5.handlers.w3x.PrimaryTag;
import com.etheller.warsmash.viewer5.handlers.w3x.SecondaryTag;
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
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.JassOrderButtonType;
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

public class CommonEnvironmentInitPart3 {
	public WarsmashUI meleeUI;
	public HandleJassType eventType;
	public HandleJassType dialogType;
	public HandleJassType destructableType;
	public HandleJassType unitType;
	public HandleJassType playerType;
	public HandleJassType itemType;
	public War3MapViewer war3MapViewer;
	public JassProgram jassProgramVisitor;
	public HandleJassType soundType;
	public HandleJassType texttagType;
	public HandleJassType itemtypeType;
	public JassFunction createUnitFxn;
	public final CommonEnvironment outer;
	public CommonEnvironmentInitPart3(final CommonEnvironment outer, final WarsmashUI meleeUI, final HandleJassType eventType, final HandleJassType dialogType, final HandleJassType destructableType, final HandleJassType unitType, final HandleJassType playerType, final HandleJassType itemType, final War3MapViewer war3MapViewer, final JassProgram jassProgramVisitor, final HandleJassType soundType, final HandleJassType texttagType, final HandleJassType itemtypeType, final JassFunction createUnitFxn) {
		this.outer = outer;
		this.meleeUI = meleeUI;
		this.eventType = eventType;
		this.dialogType = dialogType;
		this.destructableType = destructableType;
		this.unitType = unitType;
		this.playerType = playerType;
		this.itemType = itemType;
		this.war3MapViewer = war3MapViewer;
		this.jassProgramVisitor = jassProgramVisitor;
		this.soundType = soundType;
		this.texttagType = texttagType;
		this.itemtypeType = itemtypeType;
		this.createUnitFxn = createUnitFxn;

	}

	public void run() {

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
			// TODO past this.outer point things are inconsistent about ordering
			jassProgramVisitor.getJassNativeManager().createNative("EnumDestructablesInRect",
					new JassNative842_EnumDestructablesInRect(this.outer));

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
					new JassNative830_GetFloatGameState(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("GetIntegerGameState",
					new JassNative829_GetIntegerGameState());
			jassProgramVisitor.getJassNativeManager().createNative("SetFloatGameState",
					new JassNative828_SetFloatGameState(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("StartSound",
					new JassNative827_StartSound());
			jassProgramVisitor.getJassNativeManager().createNative("SetMapMusic",
					new JassNative826_SetMapMusic(meleeUI, this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("PlayMusic",
					new JassNative825_PlayMusic(meleeUI, this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("PlayMusicEx",
					new JassNative824_PlayMusicEx(meleeUI, this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("StopMusic",
					new JassNative823_StopMusic(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("ResumeMusic",
					new JassNative822_ResumeMusic(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("PlayThematicMusic",
					new JassNative821_PlayThematicMusic(meleeUI, this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("PlayThematicMusicEx",
					new JassNative820_PlayThematicMusicEx(meleeUI, this.outer));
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
					new JassNative814_CreateTextTag(texttagType, this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("DestroyTextTag",
					new JassNative813_DestroyTextTag(this.outer));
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
					new JassNative801_CreateItem(itemType, this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("BlzCreateItemWithSkin",
					new JassNative800_BlzCreateItemWithSkin(itemType, this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("RemoveItem",
					new JassNative799_RemoveItem(meleeUI, this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("GetItemPlayer",
					new JassNative798_GetItemPlayer(playerType, this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("GetItemTypeId",
					new JassNative797_GetItemTypeId());
			jassProgramVisitor.getJassNativeManager().createNative("GetItemX",
					new JassNative796_GetItemX());
			jassProgramVisitor.getJassNativeManager().createNative("GetItemY",
					new JassNative795_GetItemY());
			jassProgramVisitor.getJassNativeManager().createNative("SetItemPosition",
					new JassNative794_SetItemPosition(this.outer));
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
					new JassNative783_IsItemIdPowerup(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("IsItemIdSellable",
					new JassNative782_IsItemIdSellable(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("IsItemIdPawnable",
					new JassNative781_IsItemIdPawnable(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("IsItemIdPerishable",
					new JassNative780_IsItemIdPerishable(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("EnumItemsInRect",
					new JassNative779_EnumItemsInRect(this.outer));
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
					new JassNative769_UnitAddItemById(itemType, this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("UnitAddItemToSlotById",
					new JassNative768_UnitAddItemToSlotById(itemType, this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("ChooseRandomItem",
					new JassNative767_ChooseRandomItem(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("ChooseRandomItemEx",
					new JassNative766_ChooseRandomItemEx(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("CreateDestructable",
					new JassNative765_CreateDestructable(destructableType, this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("BlzCreateDestructableWithSkin",
					new JassNative764_BlzCreateDestructableWithSkin(destructableType, this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("CreateDestructableZ",
					new JassNative763_CreateDestructableZ(destructableType, this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("KillDestructable",
					new JassNative762_KillDestructable(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("RemoveDestructable",
					new JassNative761_RemoveDestructable(this.outer));

			createUnitFxn = new JassNative760_RemoveDestructable(unitType, this.outer);
	}
}
