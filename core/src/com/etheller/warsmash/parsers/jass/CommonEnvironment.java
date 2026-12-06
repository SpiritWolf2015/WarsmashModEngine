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

	public  final class CommonEnvironment {

public GlobalScope globals;
public HandleJassType filterfuncType;
public HandleJassType alliancetypeType;
public HandleJassType racepreferenceType;
public HandleJassType gamestateType;
public HandleJassType igamestateType;
public HandleJassType fgamestateType;
public HandleJassType playerstateType;
public HandleJassType playerscoreType;
public HandleJassType playergameresultType;
public HandleJassType unitstateType;
public HandleJassType aidifficultyType;
public HandleJassType eventidType;
public HandleJassType gameeventType;
public HandleJassType playereventType;
public HandleJassType playeruniteventType;
public HandleJassType uniteventType;
public HandleJassType limitopType;
public HandleJassType widgeteventType;
public HandleJassType dialogeventType;
public HandleJassType unittypeType;
public HandleJassType gamespeedType;
public HandleJassType gamedifficultyType;
public HandleJassType gametypeType;
public HandleJassType mapflagType;
public HandleJassType mapvisibilityType;
public HandleJassType mapsettingType;
public HandleJassType mapdensityType;
public HandleJassType mapcontrolType;
public HandleJassType playerslotstateType;
public HandleJassType volumegroupType;
public HandleJassType camerafieldType;
public HandleJassType playercolorType;
public HandleJassType placementType;
public HandleJassType startlocprioType;
public HandleJassType raritycontrolType;
public HandleJassType blendmodeType;
public HandleJassType texmapflagsType;
public HandleJassType effecttypeType;
public HandleJassType weathereffectType;
public HandleJassType terraindeformationType;
public HandleJassType gamecacheType;
public HandleJassType attacktypeType;
public HandleJassType weapontypeType;
public HandleJassType soundtypeType;
public HandleJassType pathingtypeType;
public HandleJassType frameHandleType;
public HandleJassType minimapiconType;
public HandleJassType abilitytypeType;
public HandleJassType activeabilityType;
public HandleJassType abilityprojectileType;
public War3MapConfig mapConfig;
public JassFunction createTimerFxn;
public JassFunction groupAddGroupFast;
public JassFunction groupRemoveGroupFast;
public JassFunction groupGetSize;
public JassFunction groupGetUnitAt;
public JassFunction issuePointOrderById;
public JassFunction createUnitFxn;
public JassFunction flushParentLocalStore;
public JassFunction createAbilityFxn;
public JassFunction createJassAbilityFxn;
public JassFunction createJassBuffFxn;
public JassFunction getUnitAbilityByIndex;
public JassFunction getUnitAbilityById;
public JassFunction getAbilityAliasId;
public JassFunction endUnitAbilityCooldown;
public JassFunction startUnitAbilityCooldown;
public JassFunction getUnitAbilityCooldownRemaining;
public JassFunction getUnitArmor;
public JassFunction string2Rawcode;
public JassThread abilitiesThread;
public JassThread mainThread;

public HandleJassType abilityType;
public HandleJassType secondarytagsType;
public HandleJassType ubersplatType;
public HandleJassType destructableType;
public HandleJassType itemType;
public HandleJassType abilitybehaviorType;
public HandleJassType questType;
public HandleJassType camerasetupType;
public HandleJassType agentType;
public HandleJassType trackableType;
public HandleJassType effectType;
public HandleJassType datafieldletterType;
public HandleJassType autocasttypeType;
public HandleJassType unitType;
public HandleJassType texttagconfigtypeType;
public HandleJassType leaderboardType;
public HandleJassType abilitycategoryType;
public HandleJassType handleType;
public HandleJassType buffType;
public HandleJassType worldeditordatatypeType;
public HandleJassType gameobjectType;
public HandleJassType targettypeType;
public HandleJassType playerType;
public HandleJassType statemodtypeType;
public HandleJassType orderbuttontypeType;
public HandleJassType fogmodifierType;
public HandleJassType targettypesType;
public Rectangle tempRect;
public HandleJassType abilitybuilderconfigurationType;
public HandleJassType buttonType;
public HandleJassType primarytagsType;
public HandleJassType soundType;
public HandleJassType lightningType;
public HandleJassType locationType;
public HandleJassType nonstackingstatbufftypeType;
public HandleJassType defeatconditionType;
public HandleJassType resourcetypeType;
public HandleJassType triggeractionType;
public HandleJassType itempoolType;
public HandleJassType imageType;
public HandleJassType raceType;
public HandleJassType boolexprType;
public HandleJassType multiboarditemType;
public HandleJassType forceType;
public HandleJassType abtimerType;
public HandleJassType multiboardType;
public HandleJassType triggerconditionType;
public HandleJassType itemtypeType;
public HandleJassType rectType;
public HandleJassType abconftypeType;
public HandleJassType hashtableType;
public HandleJassType handlelistType;
public HandleJassType abtimeofdayeventType;
public HandleJassType secondarytagType;
public HandleJassType abilitytypeleveldataType;
public HandleJassType damagetypeType;
public HandleJassType behaviorcategoryType;
public HandleJassType timerType;
public HandleJassType behaviorexprType;
public HandleJassType abilitytargetvisitorType;
public HandleJassType stringlistType;
public HandleJassType iconuiType;
public HandleJassType localstoreType;
public HandleJassType rangedbehaviorType;
public HandleJassType projectileType;
public HandleJassType orderbuttonType;
public HandleJassType dialogType;
public HandleJassType eventType;
public HandleJassType primarytagType;
public HandleJassType intexprType;
public HandleJassType versionType;
public HandleJassType widgetType;
public HandleJassType regionType;
public HandleJassType unitpoolType;
public HandleJassType texttagType;
public HandleJassType abstractrangedbehaviorType;
public HandleJassType fogstateType;
public HandleJassType abilitydisabletypeType;
public HandleJassType abilitytargetType;
public HandleJassType statemodType;
public HandleJassType questitemType;
public HandleJassType groupType;
public HandleJassType timerdialogType;
public HandleJassType nonstackingstatbuffType;
public HandleJassType triggerType;
public HandleJassType destructablebuffType;
public HandleJassType conditionfuncType;


		GameUI gameUI;
		Element skin;
		final JassProgram jassProgramVisitor;
		CSimulation simulation;

		CommonEnvironment(final JassProgram jassProgramVisitor, final DataSource dataSource,
				final Viewport uiViewport, final Scene uiScene, final War3MapViewer war3MapViewer,
				final WarsmashUI meleeUI, final String[] originalFiles) {
			this.jassProgramVisitor = jassProgramVisitor;new CommonEnvironmentInitPart2(this, jassProgramVisitor, war3MapViewer).run();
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
					new JassNative850_GetClickedButton(buttonType));new CommonEnvironmentInitPart3(this, meleeUI, eventType, dialogType, destructableType, unitType, playerType, itemType, war3MapViewer, jassProgramVisitor, soundType, texttagType, itemtypeType, createUnitFxn).run();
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
					new JassNative_AddResourceAmount());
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
			jassProgramVisitor.getJassNativeManager().createNative("Preload", new Jass2Anon202(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("PreloadEnd", new Jass2Anon201());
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

			flushParentLocalStore = new JassNative372_LocalStoreContainsKey();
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

			createAbilityFxn = new JassNative343_RegisterABConf(abilityType, CommonEnvironment.this);
			jassProgramVisitor.getJassNativeManager().createNative("CreateAbility", createAbilityFxn);

			createJassAbilityFxn = new JassNative342_CreateAbility(abilityType, CommonEnvironment.this);
			jassProgramVisitor.getJassNativeManager().createNative("CreateJassAbility", createJassAbilityFxn);
			abilityType.setConstructorNative(new HandleJassTypeConstructor("CreateJassAbility"));

			createJassBuffFxn = new JassNative341_CreateJassAbility(buffType, CommonEnvironment.this);
			jassProgramVisitor.getJassNativeManager().createNative("CreateJassBuff", createJassBuffFxn);
			buffType.setConstructorNative(new HandleJassTypeConstructor("CreateJassBuff"));

			getUnitAbilityByIndex = new JassNative340_CreateJassBuff(abilityType);
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitAbilityByIndex", getUnitAbilityByIndex);
			jassProgramVisitor.getJassNativeManager().createNative("BlzGetUnitAbilityByIndex", getUnitAbilityByIndex);
			getUnitAbilityById = new JassNative339_BlzGetUnitAbilityByIndex(abilityType);
			jassProgramVisitor.getJassNativeManager().createNative("GetUnitAbility", getUnitAbilityById);
			jassProgramVisitor.getJassNativeManager().createNative("BlzGetUnitAbility", getUnitAbilityById);

			jassProgramVisitor.getJassNativeManager().createNative("AddUnitAbility",
					new JassNative338_AddUnitAbility(CommonEnvironment.this));

			jassProgramVisitor.getJassNativeManager().createNative("RemoveUnitAbility",
					new JassNative337_RemoveUnitAbility(CommonEnvironment.this));

			getAbilityAliasId = new JassNative336_RemoveUnitAbility();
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

			endUnitAbilityCooldown = new JassNative318_SetAbilityDisabled(CommonEnvironment.this);
			jassProgramVisitor.getJassNativeManager().createNative("EndUnitAbilityCooldown", endUnitAbilityCooldown);
			jassProgramVisitor.getJassNativeManager().createNative("BlzEndUnitAbilityCooldown", endUnitAbilityCooldown);

			jassProgramVisitor.getJassNativeManager().createNative("EndAbilityCooldown",
					new JassNative317_EndAbilityCooldown(CommonEnvironment.this));

			startUnitAbilityCooldown = new JassNative316_EndAbilityCooldown(CommonEnvironment.this);
			jassProgramVisitor.getJassNativeManager().createNative("StartUnitAbilityCooldown",
					startUnitAbilityCooldown);
			jassProgramVisitor.getJassNativeManager().createNative("BlzStartUnitAbilityCooldown",
					startUnitAbilityCooldown);

			jassProgramVisitor.getJassNativeManager().createNative("StartUnitAbilityDefaultCooldown",
					new JassNative315_StartUnitAbilityDefaultCooldown(CommonEnvironment.this));

			jassProgramVisitor.getJassNativeManager().createNative("StartAbilityDefaultCooldown",
					new JassNative314_StartAbilityDefaultCooldown(CommonEnvironment.this));

			getUnitAbilityCooldownRemaining = new JassNative313_StartAbilityDefaultCooldown(CommonEnvironment.this);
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
			getUnitArmor = new JassNative244_UnitGetTemporaryDefenseBonus();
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
			string2Rawcode = new JassNative160_Rawcode2String();
			jassProgramVisitor.getJassNativeManager().createNative("String2Rawcode", string2Rawcode);
			jassProgramVisitor.getJassNativeManager().createNative("FourCC", string2Rawcode);

			registerRandomNatives(jassProgramVisitor, this.simulation);
		}

		static void registerAbilityUserDataHandleNatives(final JassProgram jassProgramVisitor,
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
				abilitiesThread = this.jassProgramVisitor.getGlobals().createThread("abilities_main",
						Collections.emptyList(), TriggerExecutionScope.EMPTY);
				this.jassProgramVisitor.getGlobals().queueThread(abilitiesThread);
			}
			catch (final Exception exc) {
				LOGGER.catching(new JassException(this.jassProgramVisitor.getGlobals(),
						"Exception on Line " + this.jassProgramVisitor.getGlobals().getLineNumber(), exc)
						);
			}
			try {
				mainThread = this.jassProgramVisitor.getGlobals().createThread("main",
						Collections.emptyList(), TriggerExecutionScope.EMPTY);
				this.jassProgramVisitor.getGlobals().queueThread(mainThread);
			}
			catch (final Exception exc) {
				throw new JassException(this.jassProgramVisitor.getGlobals(),
						"Exception on Line " + this.jassProgramVisitor.getGlobals().getLineNumber(), exc);
			}
		}
	}
