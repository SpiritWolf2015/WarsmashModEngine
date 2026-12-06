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

public class CommonEnvironmentInitPart2 {
	public JassProgram jassProgramVisitor;
	public War3MapViewer war3MapViewer;
	public final CommonEnvironment outer;
	public CommonEnvironmentInitPart2(final CommonEnvironment outer, final JassProgram jassProgramVisitor, final War3MapViewer war3MapViewer) {
		this.outer = outer;
		this.jassProgramVisitor = jassProgramVisitor;
		this.war3MapViewer = war3MapViewer;

	}

	public void run() {
new CommonEnvironmentInitPart1(this.outer, jassProgramVisitor, war3MapViewer).run();
			jassProgramVisitor.getJassNativeManager().createNative("TimerGetTimeout",
					new JassNative956_TimerGetTimeout());
			jassProgramVisitor.getJassNativeManager().createNative("PauseTimer",
					new JassNative955_PauseTimer(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("ResumeTimer",
					new JassNative954_ResumeTimer(this.outer));

			// ============================================================================
			// Group API
			//
			jassProgramVisitor.getJassNativeManager().createNative("CreateGroup", new Jass2Anon703(this.outer.groupType));
			jassProgramVisitor.getJassNativeManager().createNative("DestroyGroup",
					new JassNative953_DestroyGroup());
			jassProgramVisitor.getJassNativeManager().createNative("GroupAddUnit",
					new JassNative952_GroupAddUnit());
			jassProgramVisitor.getJassNativeManager().createNative("GroupRemoveUnit",
					new JassNative951_GroupRemoveUnit());
			this.outer.groupAddGroupFast = new JassNative950_GroupRemoveUnit();
			jassProgramVisitor.getJassNativeManager().createNative("BlzGroupAddGroupFast", this.outer.groupAddGroupFast);
			jassProgramVisitor.getJassNativeManager().createNative("GroupAddGroupFast", this.outer.groupAddGroupFast);
			this.outer.groupRemoveGroupFast = new JassNative949_GroupAddGroupFast();
			jassProgramVisitor.getJassNativeManager().createNative("BlzGroupRemoveGroupFast", this.outer.groupRemoveGroupFast);
			jassProgramVisitor.getJassNativeManager().createNative("GroupRemoveGroupFast", this.outer.groupRemoveGroupFast);
			jassProgramVisitor.getJassNativeManager().createNative("GroupClear",
					new JassNative948_GroupClear());
			this.outer.groupGetSize = new JassNative947_GroupClear();
			jassProgramVisitor.getJassNativeManager().createNative("BlzGroupGetSize", this.outer.groupGetSize);
			jassProgramVisitor.getJassNativeManager().createNative("GroupGetSize", this.outer.groupGetSize);
			this.outer.groupGetUnitAt = new JassNative946_GroupGetSize(this.outer.unitType);
			jassProgramVisitor.getJassNativeManager().createNative("BlzGroupUnitAt", this.outer.groupGetUnitAt);
			jassProgramVisitor.getJassNativeManager().createNative("GroupUnitAt", this.outer.groupGetUnitAt);
			jassProgramVisitor.getJassNativeManager().createNative("GroupEnumUnitsOfType",
					new JassNative945_GroupEnumUnitsOfType(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("GroupEnumUnitsOfPlayer",
					new JassNative944_GroupEnumUnitsOfPlayer(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("IssuePointOrderLoc",
					new JassNative943_IssuePointOrderLoc(this.outer));
			this.outer.issuePointOrderById = new JassNative942_IssuePointOrderLoc(this.outer);
			jassProgramVisitor.getJassNativeManager().createNative("IssuePointOrderById", this.outer.issuePointOrderById);
			// TODO if BuildOrderById is actually different from PointOrderById then this.outer
			// needs to be fixed:
			jassProgramVisitor.getJassNativeManager().createNative("IssueBuildOrderById", this.outer.issuePointOrderById);
			jassProgramVisitor.getJassNativeManager().createNative("IssueTargetOrder",
					new JassNative941_IssueTargetOrder(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("IssueTargetOrderById",
					new JassNative940_IssueTargetOrderById(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("IssueImmediateOrder",
					new JassNative939_IssueImmediateOrder(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("IssueImmediateOrderById",
					new JassNative938_IssueImmediateOrderById(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("UnitDamageTarget",
					new JassNative937_UnitDamageTarget(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("GroupEnumUnitsOfTypeCounted",
					new JassNative936_GroupEnumUnitsOfTypeCounted(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("GroupEnumUnitsInRect",
					new JassNative935_GroupEnumUnitsInRect(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("GroupEnumUnitsInRectCounted",
					new JassNative934_GroupEnumUnitsInRectCounted(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("GroupEnumUnitsInRange",
					new JassNative933_GroupEnumUnitsInRange(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("GroupEnumUnitsInRangeOfLoc",
					new JassNative932_GroupEnumUnitsInRangeOfLoc(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("GroupEnumUnitsInRangeCounted",
					new JassNative931_GroupEnumUnitsInRangeCounted(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("GroupEnumUnitsInRangeOfLocCounted",
					new JassNative930_GroupEnumUnitsInRangeOfLocCounted(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("GroupImmediateOrder",
					new JassNative929_GroupImmediateOrder(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("GroupImmediateOrderById",
					new JassNative928_GroupImmediateOrderById(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("GroupPointOrder",
					new JassNative927_GroupPointOrder(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("GroupPointOrderLoc",
					new JassNative926_GroupPointOrderLoc(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("GroupPointOrderById",
					new JassNative925_GroupPointOrderById(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("GroupPointOrderByIdLoc",
					new JassNative924_GroupPointOrderByIdLoc(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("GroupTargetOrder",
					new JassNative923_GroupTargetOrder(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("GroupTargetOrderById",
					new JassNative922_GroupTargetOrderById(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("ForGroup",
					new JassNative921_ForGroup());
			jassProgramVisitor.getJassNativeManager().createNative("FirstOfGroup",
					new JassNative920_FirstOfGroup(this.outer.unitType));
			// ============================================================================
			// Force API
			//
			jassProgramVisitor.getJassNativeManager().createNative("CreateForce",
					new JassNative919_CreateForce(this.outer.forceType));
			jassProgramVisitor.getJassNativeManager().createNative("DestroyForce",
					new JassNative918_DestroyForce());
			jassProgramVisitor.getJassNativeManager().createNative("ForceAddPlayer",
					new JassNative917_ForceAddPlayer());
			jassProgramVisitor.getJassNativeManager().createNative("ForceRemovePlayer",
					new JassNative916_ForceRemovePlayer());
			jassProgramVisitor.getJassNativeManager().createNative("ForceClear",
					new JassNative915_ForceClear());
			jassProgramVisitor.getJassNativeManager().createNative("ForceEnumPlayers",
					new JassNative914_ForceEnumPlayers(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("ForceEnumPlayersCounted",
					new JassNative913_ForceEnumPlayersCounted(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("ForceEnumAllies",
					new JassNative912_ForceEnumAllies(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("ForceEnumEnemies",
					new JassNative911_ForceEnumEnemies(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("ForForce",
					new JassNative910_ForForce());
			// ============================================================================
			// Region and Location API
			//
			jassProgramVisitor.getJassNativeManager().createNative("Rect", new JassNative909_Rect(this.outer.rectType));
			jassProgramVisitor.getJassNativeManager().createNative("RectFromLoc",
					new JassNative908_RectFromLoc(this.outer.rectType));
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
			jassProgramVisitor.getJassNativeManager().createNative("GetRectCenterX", new Jass2Anon702());
			jassProgramVisitor.getJassNativeManager().createNative("GetRectCenterY", new Jass2Anon701());
			jassProgramVisitor.getJassNativeManager().createNative("GetRectMinX",
					new JassNative902_GetRectMinX());
			jassProgramVisitor.getJassNativeManager().createNative("GetRectMinY",
					new JassNative901_GetRectMinY());
			jassProgramVisitor.getJassNativeManager().createNative("GetRectMaxX",
					new JassNative900_GetRectMaxX());
			jassProgramVisitor.getJassNativeManager().createNative("GetRectMaxY",
					new JassNative899_GetRectMaxY());
			jassProgramVisitor.getJassNativeManager().createNative("CreateRegion",
					new JassNative898_CreateRegion(this.outer.regionType));
			jassProgramVisitor.getJassNativeManager().createNative("RemoveRegion",
					new JassNative897_RemoveRegion(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("RegionAddRect",
					new JassNative896_RegionAddRect(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("RegionClearRect",
					new JassNative895_RegionClearRect(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("RegionAddCell",
					new JassNative894_RegionAddCell(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("RegionAddCellAtLoc",
					new JassNative893_RegionAddCellAtLoc(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("RegionClearCell",
					new JassNative892_RegionClearCell(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("RegionClearCellAtLoc",
					new JassNative891_RegionClearCellAtLoc(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("Location",
					new JassNative890_Location(this.outer.locationType, this.outer));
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
					new JassNative883_IsPointInRegion(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("IsLocationInRegion",
					new JassNative882_IsLocationInRegion(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("GetWorldBounds",
					new JassNative881_GetWorldBounds(this.outer.rectType, this.outer));
			// ============================================================================
			// Native trigger interface
			//
			setupTriggerAPI(jassProgramVisitor, this.outer.triggerType, this.outer.triggeractionType, this.outer.triggerconditionType, this.outer.boolexprType,
					this.outer.conditionfuncType, this.outer.filterfuncType, this.outer.eventidType);
			jassProgramVisitor.getJassNativeManager().createNative("GetFilterUnit",
					new JassNative880_GetFilterUnit(this.outer.unitType));
			jassProgramVisitor.getJassNativeManager().createNative("GetEnumUnit",
					new JassNative879_GetEnumUnit(this.outer.unitType));
			jassProgramVisitor.getJassNativeManager().createNative("GetFilterDestructable",
					new JassNative878_GetFilterDestructable(this.outer.destructableType));
			jassProgramVisitor.getJassNativeManager().createNative("GetEnumDestructable",
					new JassNative877_GetEnumDestructable(this.outer.destructableType));
			jassProgramVisitor.getJassNativeManager().createNative("GetFilterItem",
					new JassNative876_GetFilterItem(this.outer.itemType));
			jassProgramVisitor.getJassNativeManager().createNative("GetEnumItem",
					new JassNative875_GetEnumItem(this.outer.itemType));

			// ============================================================================
			// Trigger Game Event API
			// ============================================================================
			jassProgramVisitor.getJassNativeManager().createNative("TriggerRegisterVariableEvent",
					new JassNative874_TriggerRegisterVariableEvent(this.outer.eventType));
			jassProgramVisitor.getJassNativeManager().createNative("TriggerRegisterTimerEvent",
					new JassNative873_TriggerRegisterTimerEvent(this.outer.eventType, this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("TriggerRegisterTimerExpireEvent",
					new JassNative872_TriggerRegisterTimerExpireEvent(this.outer.eventType));
	}
}
