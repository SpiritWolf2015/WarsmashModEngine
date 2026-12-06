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

public class CommonEnvironmentInitPart1 {
	public JassProgram jassProgramVisitor;
	public War3MapViewer war3MapViewer;






















































































	public final CommonEnvironment outer;
	public CommonEnvironmentInitPart1(final CommonEnvironment outer, final JassProgram jassProgramVisitor, final War3MapViewer war3MapViewer) {
		this.outer = outer;
		this.jassProgramVisitor = jassProgramVisitor;
		this.war3MapViewer = war3MapViewer;

	}

	public void run() {

			this.outer.gameUI = war3MapViewer.getGameUI();
			this.outer.tempRect = new Rectangle();
			this.outer.simulation = war3MapViewer.simulation;
			this.outer.globals = jassProgramVisitor.getGlobalScope();
			this.outer.handleType = this.outer.globals.registerHandleType("handle");
			this.outer.agentType = this.outer.globals.registerHandleType("agent");
			this.outer.eventType = this.outer.globals.registerHandleType("event");
			this.outer.playerType = this.outer.globals.registerHandleType("player");
			this.outer.widgetType = this.outer.globals.registerHandleType("widget");
			this.outer.unitType = this.outer.globals.registerHandleType("unit");
			this.outer.destructableType = this.outer.globals.registerHandleType("destructable");
			this.outer.itemType = this.outer.globals.registerHandleType("item");
			this.outer.abilityType = this.outer.globals.registerHandleType("ability");
			this.outer.buffType = this.outer.globals.registerHandleType("buff");
			this.outer.forceType = this.outer.globals.registerHandleType("force");
			this.outer.groupType = this.outer.globals.registerHandleType("group");
			this.outer.triggerType = this.outer.globals.registerHandleType("trigger");
			this.outer.triggerconditionType = this.outer.globals.registerHandleType("triggercondition");
			this.outer.triggeractionType = this.outer.globals.registerHandleType("triggeraction");
			this.outer.timerType = this.outer.globals.registerHandleType("timer");
			this.outer.locationType = this.outer.globals.registerHandleType("location");
			this.outer.regionType = this.outer.globals.registerHandleType("region");
			this.outer.rectType = this.outer.globals.registerHandleType("rect");
			this.outer.boolexprType = this.outer.globals.registerHandleType("boolexpr");
			this.outer.soundType = this.outer.globals.registerHandleType("sound");
			this.outer.conditionfuncType = this.outer.globals.registerHandleType("conditionfunc");
			this.outer.filterfuncType = this.outer.globals.registerHandleType("filterfunc");
			this.outer.unitpoolType = this.outer.globals.registerHandleType("unitpool");
			this.outer.itempoolType = this.outer.globals.registerHandleType("itempool");
			this.outer.raceType = this.outer.globals.registerHandleType("race");
			this.outer.alliancetypeType = this.outer.globals.registerHandleType("alliancetype");
			this.outer.racepreferenceType = this.outer.globals.registerHandleType("racepreference");
			this.outer.gamestateType = this.outer.globals.registerHandleType("gamestate");
			this.outer.igamestateType = this.outer.globals.registerHandleType("igamestate");
			this.outer.fgamestateType = this.outer.globals.registerHandleType("fgamestate");
			this.outer.playerstateType = this.outer.globals.registerHandleType("playerstate");
			this.outer.playerscoreType = this.outer.globals.registerHandleType("playerscore");
			this.outer.playergameresultType = this.outer.globals.registerHandleType("playergameresult");
			this.outer.unitstateType = this.outer.globals.registerHandleType("unitstate");
			this.outer.aidifficultyType = this.outer.globals.registerHandleType("aidifficulty");
			this.outer.eventidType = this.outer.globals.registerHandleType("eventid");
			this.outer.gameeventType = this.outer.globals.registerHandleType("gameevent");
			this.outer.playereventType = this.outer.globals.registerHandleType("playerevent");
			this.outer.playeruniteventType = this.outer.globals.registerHandleType("playerunitevent");
			this.outer.uniteventType = this.outer.globals.registerHandleType("unitevent");
			this.outer.limitopType = this.outer.globals.registerHandleType("limitop");
			this.outer.widgeteventType = this.outer.globals.registerHandleType("widgetevent");
			this.outer.dialogeventType = this.outer.globals.registerHandleType("dialogevent");
			this.outer.unittypeType = this.outer.globals.registerHandleType("unittype");
			this.outer.gamespeedType = this.outer.globals.registerHandleType("gamespeed");
			this.outer.gamedifficultyType = this.outer.globals.registerHandleType("gamedifficulty");
			this.outer.gametypeType = this.outer.globals.registerHandleType("gametype");
			this.outer.mapflagType = this.outer.globals.registerHandleType("mapflag");
			this.outer.mapvisibilityType = this.outer.globals.registerHandleType("mapvisibility");
			this.outer.mapsettingType = this.outer.globals.registerHandleType("mapsetting");
			this.outer.mapdensityType = this.outer.globals.registerHandleType("mapdensity");
			this.outer.mapcontrolType = this.outer.globals.registerHandleType("mapcontrol");
			this.outer.playerslotstateType = this.outer.globals.registerHandleType("playerslotstate");
			this.outer.volumegroupType = this.outer.globals.registerHandleType("volumegroup");
			this.outer.camerafieldType = this.outer.globals.registerHandleType("camerafield");
			this.outer.camerasetupType = this.outer.globals.registerHandleType("camerasetup");
			this.outer.playercolorType = this.outer.globals.registerHandleType("playercolor");
			this.outer.placementType = this.outer.globals.registerHandleType("placement");
			this.outer.startlocprioType = this.outer.globals.registerHandleType("startlocprio");
			this.outer.raritycontrolType = this.outer.globals.registerHandleType("raritycontrol");
			this.outer.blendmodeType = this.outer.globals.registerHandleType("blendmode");
			this.outer.texmapflagsType = this.outer.globals.registerHandleType("texmapflags");
			this.outer.effectType = this.outer.globals.registerHandleType("effect");
			this.outer.effecttypeType = this.outer.globals.registerHandleType("effecttype");
			this.outer.weathereffectType = this.outer.globals.registerHandleType("weathereffect");
			this.outer.terraindeformationType = this.outer.globals.registerHandleType("terraindeformation");
			this.outer.fogstateType = this.outer.globals.registerHandleType("fogstate");
			this.outer.fogmodifierType = this.outer.globals.registerHandleType("fogmodifier");
			this.outer.dialogType = this.outer.globals.registerHandleType("dialog");
			this.outer.buttonType = this.outer.globals.registerHandleType("button");
			this.outer.questType = this.outer.globals.registerHandleType("quest");
			this.outer.questitemType = this.outer.globals.registerHandleType("questitem");
			this.outer.defeatconditionType = this.outer.globals.registerHandleType("defeatcondition");
			this.outer.timerdialogType = this.outer.globals.registerHandleType("timerdialog");
			this.outer.leaderboardType = this.outer.globals.registerHandleType("leaderboard");
			this.outer.multiboardType = this.outer.globals.registerHandleType("multiboard");
			this.outer.multiboarditemType = this.outer.globals.registerHandleType("multiboarditem");
			this.outer.trackableType = this.outer.globals.registerHandleType("trackable");
			this.outer.gamecacheType = this.outer.globals.registerHandleType("gamecache");
			this.outer.versionType = this.outer.globals.registerHandleType("version");
			this.outer.itemtypeType = this.outer.globals.registerHandleType("itemtype");
			this.outer.texttagType = this.outer.globals.registerHandleType("texttag");
			this.outer.attacktypeType = this.outer.globals.registerHandleType("attacktype");
			this.outer.damagetypeType = this.outer.globals.registerHandleType("damagetype");
			this.outer.weapontypeType = this.outer.globals.registerHandleType("weapontype");
			this.outer.soundtypeType = this.outer.globals.registerHandleType("soundtype");
			this.outer.lightningType = this.outer.globals.registerHandleType("lightning");
			this.outer.pathingtypeType = this.outer.globals.registerHandleType("pathingtype");
			this.outer.imageType = this.outer.globals.registerHandleType("image");
			this.outer.ubersplatType = this.outer.globals.registerHandleType("ubersplat");
			this.outer.hashtableType = this.outer.globals.registerHandleType("hashtable");
			this.outer.frameHandleType = this.outer.globals.registerHandleType("framehandle");
			this.outer.minimapiconType = this.outer.globals.registerHandleType("minimapicon");

			// Warsmash Ability API
			this.outer.abilitytypeType = this.outer.globals.registerHandleType("abilitytype");
			this.outer.orderbuttonType = this.outer.globals.registerHandleType("orderbutton");
			this.outer.orderbuttontypeType = this.outer.globals.registerHandleType("orderbuttontype");
			this.outer.abilitybehaviorType = this.outer.globals.registerHandleType("behavior");
			this.outer.behaviorexprType = this.outer.globals.registerHandleType("behaviorexpr");
			this.outer.iconuiType = this.outer.globals.registerHandleType("iconui");

			// Warsmash Ability API 2 "Ability Builder ported to Jass"
			this.outer.abilitytypeleveldataType = this.outer.globals.registerHandleType("abilitytypeleveldata");
			this.outer.targettypeType = this.outer.globals.registerHandleType("targettype");
			this.outer.targettypesType = this.outer.globals.registerHandleType("targettypes");
			this.outer.texttagconfigtypeType = this.outer.globals.registerHandleType("texttagconfigtype");
			this.outer.activeabilityType = this.outer.globals.registerHandleType("activeability");
			this.outer.localstoreType = this.outer.globals.registerHandleType("localstore");
			this.outer.destructablebuffType = this.outer.globals.registerHandleType("destructablebuff");
			this.outer.abtimeofdayeventType = this.outer.globals.registerHandleType("abtimeofdayevent");
			this.outer.worldeditordatatypeType = this.outer.globals.registerHandleType("worldeditordatatype");
			this.outer.gameobjectType = this.outer.globals.registerHandleType("gameobject");
			this.outer.projectileType = this.outer.globals.registerHandleType("projectile");
			this.outer.abilityprojectileType = this.outer.globals.registerHandleType("abilityprojectile");
			this.outer.nonstackingstatbuffType = this.outer.globals.registerHandleType("nonstackingstatbonus");
			this.outer.nonstackingstatbufftypeType = this.outer.globals.registerHandleType("nonstackingstatbonustype");
			this.outer.statemodType = this.outer.globals.registerHandleType("statemod");
			this.outer.statemodtypeType = this.outer.globals.registerHandleType("statemodtype");
			this.outer.datafieldletterType = this.outer.globals.registerHandleType("datafieldletter");
			this.outer.autocasttypeType = this.outer.globals.registerHandleType("autocasttype");
			this.outer.abconftypeType = this.outer.globals.registerHandleType("abconftype");
			this.outer.abilitybuilderconfigurationType = this.outer.globals
					.registerHandleType("abilitybuilderconfiguration");
			this.outer.abtimerType = this.outer.globals.registerHandleType("abtimer");
			this.outer.abilitydisabletypeType = this.outer.globals.registerHandleType("abilitydisabletype");
			this.outer.resourcetypeType = this.outer.globals.registerHandleType("resourcetype");
			this.outer.intexprType = this.outer.globals.registerHandleType("intexpr");

			// Warsmash Ability API 3
			this.outer.handlelistType = this.outer.globals.registerHandleType("handlelist");
			this.outer.behaviorcategoryType = this.outer.globals.registerHandleType("behaviorcategory");
			this.outer.abilitycategoryType = this.outer.globals.registerHandleType("abilitycategory");
			this.outer.stringlistType = this.outer.globals.registerHandleType("stringlist");
			this.outer.abilitytargetType = this.outer.globals.registerHandleType("abilitytarget");
			this.outer.abilitytargetvisitorType = this.outer.globals.registerHandleType("abilitytargetvisitor");

			this.outer.primarytagType = this.outer.globals.registerHandleType("primarytag");
			this.outer.primarytagsType = this.outer.globals.registerHandleType("primarytags");
			this.outer.secondarytagType = this.outer.globals.registerHandleType("secondarytag");
			this.outer.secondarytagsType = this.outer.globals.registerHandleType("secondarytags");

			this.outer.rangedbehaviorType = this.outer.globals.registerHandleType("rangedbehavior");
			this.outer.abstractrangedbehaviorType = this.outer.globals.registerHandleType("abstractrangedbehavior");

			registerTypingNatives(jassProgramVisitor, this.outer.raceType, this.outer.alliancetypeType, this.outer.racepreferenceType, this.outer.igamestateType,
					this.outer.fgamestateType, this.outer.playerstateType, this.outer.playerscoreType, this.outer.playergameresultType, this.outer.unitstateType,
					this.outer.aidifficultyType, this.outer.gameeventType, this.outer.playereventType, this.outer.playeruniteventType, this.outer.uniteventType, this.outer.limitopType,
					this.outer.widgeteventType, this.outer.dialogeventType, this.outer.unittypeType, this.outer.gamespeedType, this.outer.gamedifficultyType, this.outer.gametypeType,
					this.outer.mapflagType, this.outer.mapvisibilityType, this.outer.mapsettingType, this.outer.mapdensityType, this.outer.mapcontrolType, this.outer.playerslotstateType,
					this.outer.volumegroupType, this.outer.camerafieldType, this.outer.playercolorType, this.outer.placementType, this.outer.startlocprioType,
					this.outer.raritycontrolType, this.outer.blendmodeType, this.outer.texmapflagsType, this.outer.effecttypeType, this.outer.fogstateType, this.outer.versionType,
					this.outer.itemtypeType, this.outer.attacktypeType, this.outer.damagetypeType, this.outer.weapontypeType, this.outer.soundtypeType, this.outer.pathingtypeType);

			jassProgramVisitor.getJassNativeManager().createNative("ConvertOrderButtonType",
					new JassNative968_ConvertOrderButtonType(this.outer.orderbuttontypeType));

			jassProgramVisitor.getJassNativeManager().createNative("UnitId", new JassNative967_UnitId(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("UnitId2String",
					new JassNative966_UnitId2String(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("AbilityId",
					new JassNative965_AbilityId());
			jassProgramVisitor.getJassNativeManager().createNative("AbilityId2String",
					new JassNative964_AbilityId2String());
			jassProgramVisitor.getJassNativeManager().createNative("GetObjectName",
					new JassNative963_GetObjectName(war3MapViewer, this.outer));

			jassProgramVisitor.getJassNativeManager().createNative("GetUnitName",
					new JassNative962_GetUnitName());
			registerConversionAndStringNatives(jassProgramVisitor, war3MapViewer.getGameUI());
			this.outer.mapConfig = war3MapViewer.getMapConfig();
			registerConfigNatives(jassProgramVisitor, this.outer.mapConfig, this.outer.startlocprioType, this.outer.gametypeType, this.outer.placementType,
					this.outer.gamespeedType, this.outer.gamedifficultyType, this.outer.mapdensityType, this.outer.locationType, this.outer.playerType, this.outer.playercolorType,
					this.outer.mapcontrolType, this.outer.playerslotstateType, this.outer.simulation, this.outer.simulation.getHandleIdAllocator());

			// ============================================================================
			// Timer API
			//
			this.outer.createTimerFxn = new JassNative961_GetUnitName(this.outer.timerType, this.outer);
			jassProgramVisitor.getJassNativeManager().createNative("CreateTimer", this.outer.createTimerFxn);
			this.outer.timerType.setConstructorNative(new HandleJassTypeConstructor("CreateTimer"));
			jassProgramVisitor.getJassNativeManager().createNative("DestroyTimer",
					new JassNative960_DestroyTimer(this.outer));
			this.outer.timerType.setDestructorNative(new HandleJassTypeConstructor("DestroyTimer"));
			jassProgramVisitor.getJassNativeManager().createNative("TimerStart",
					new JassNative959_TimerStart(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("TimerGetElapsed",
					new JassNative958_TimerGetElapsed(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("TimerGetRemaining",
					new JassNative957_TimerGetRemaining(this.outer));
	}
}
