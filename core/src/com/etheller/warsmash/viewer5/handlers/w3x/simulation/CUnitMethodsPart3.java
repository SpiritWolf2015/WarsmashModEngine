package com.etheller.warsmash.viewer5.handlers.w3x.simulation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.IntIntMap;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.scope.trigger.Trigger;
import com.etheller.warsmash.parsers.jass.scope.CommonTriggerExecutionScope;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.PrimaryTag;
import com.etheller.warsmash.viewer5.handlers.w3x.SequenceUtils;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingGrid;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.MovementType;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingFlags;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingGridRemovablePathingMapInstance;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitStateNotifier;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityAttack;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityCategory;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityDisableType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.GetAbilityByRawcodeVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.autocast.AutocastType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.autocast.CAutocastAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.CAbilityBuildInProgress;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.cargohold.CAbilityCargoHold;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.AbilityGenericSingleIconPassiveAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.CBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.CLevelingAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.harvest.CAbilityHarvest;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.hero.CAbilityHero;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.inventory.CAbilityInventory;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.item.shop.CAbilityNeutralBuilding;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.listeners.CUnitAbilityEffectReactionListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.mine.CAbilityGoldMinable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.mine.CAbilityOverlayedMine;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.nightelf.root.CAbilityRoot;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityPointTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTargetVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.buff.ABGenericTimedBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.buff.ABTimedTickingPausedBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.BehaviorAbilityVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.BehaviorTargetUnitVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehavior;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehaviorAttack;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehaviorAttackListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehaviorAttackMove;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehaviorBoardTransport;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehaviorFollow;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehaviorHoldPosition;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehaviorMove;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehaviorPatrol;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehaviorStop;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehaviorStun;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CRangedBehavior;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.build.AbilityDisableWhileUpgradingVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.harvest.CBehaviorReturnResources;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CDefenseType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CRegenType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CWeaponType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttack;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackDamageTakenListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackDamageTakenModificationListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackDamageTakenModificationListenerDamageModResult;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackEvasionListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackFinalDamageTakenModificationListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackPostDamageListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackPreDamageListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackPreDamageListenerPriority;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitDeathReplacementEffect;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitDeathReplacementEffectPriority;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitDeathReplacementResult;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitDeathReplacementStacking;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitDefaultAccuracyCheckListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitDefaultEtherealDamageModListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitDefaultLifestealListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitDefaultMagicImmuneDamageModListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitDefaultSleepListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitDefaultThornsListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CAttackProjectile;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CProjectile;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.listeners.CUnitAbilityProjReactionListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.listeners.CUnitAttackProjReactionListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.COrder;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.COrderNoTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.COrderTargetPoint;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.COrderTargetWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CAllianceType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerState;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.vision.CPlayerFogOfWar;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.vision.CUnitAttackVisionFogModifier;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.vision.CUnitDeathVisionFogModifier;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.region.CRegion;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.region.CRegionEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.region.CRegionManager;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.state.CUnitState;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.timers.CTimer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.JassGameEventsWar3;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CDamageType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CEffectType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CFogState;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.CUnitBehaviorChangeListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.CUnitTypeJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.CWidgetEvent;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.NonStackingFx;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.NonStackingStatBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.NonStackingStatBuffType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.StateModBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.StateModBuffType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.AbilityTargetCheckReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.BooleanAbilityActivationReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.BooleanAbilityTargetCheckReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.CommandStringErrorKeys;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.ResourceType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.SimulationRenderComponent;

public class CUnitMethodsPart3 {
	public final CUnit outer;
	public CUnitMethodsPart3(final CUnit outer) {
		this.outer = outer;
	}

	public void run(final CSimulation game, final StateModBuffType type) {

				{
			final Object _sw76 = type;
			final boolean _swMatched76 = ((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_ATTACK"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_CAST"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_ASSIST_ALLY"))) || ((((Enum<?>) _sw76).name().equals("MAGIC_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("MORPH_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("RESISTANT"))) || ((((Enum<?>) _sw76).name().equals("SLEEPING")) || (((Enum<?>) _sw76).name().equals("STUN"))) || ((((Enum<?>) _sw76).name().equals("SNARED"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_UNIT_COLLISION"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_BUILDING_COLLISION"))) || ((((Enum<?>) _sw76).name().equals("INVULNERABLE"))) || ((((Enum<?>) _sw76).name().equals("DETECTOR"))) || ((((Enum<?>) _sw76).name().equals("INVISIBLE")) || (((Enum<?>) _sw76).name().equals("DETECTED")));
			do {
				if (((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL")))) {

								boolean isDisableAttack = false;final CUnitComputeUnitStatePart1 _s45h1 = new CUnitComputeUnitStatePart1(this.outer, isDisableAttack);
_s45h1.run();
boolean isEthereal = _s45h1.isEthereal;

								if (isEthereal) {
									if (!this.outer.damageTakenModificationListeners.contains(CUnitDefaultEtherealDamageModListener.INSTANCE)) {
										this.outer.addDamageTakenModificationListener(CUnitDefaultEtherealDamageModListener.INSTANCE);
									}
									game.changeUnitVertexColor(this.outer, RenderUnit.ETHEREAL);
								}
								else {
									if (this.outer.damageTakenModificationListeners.contains(CUnitDefaultEtherealDamageModListener.INSTANCE)) {
										this.outer.removeDamageTakenModificationListener(CUnitDefaultEtherealDamageModListener.INSTANCE);
										game.changeUnitVertexColor(this.outer, RenderUnit.DEFAULT);
									}
								}
								break;

				}
				if (((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_ATTACK")))) {

								boolean isDisableAutoAttack = false;new CUnitComputeUnitStatePart5(this.outer, isDisableAutoAttack).run();
								break;

				}
				if (((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_ATTACK"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_CAST")))) {

								boolean isDisableAutoCast = false;new CUnitComputeUnitStatePart6(this.outer, isDisableAutoCast).run();
								break;

				}
				if (((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_ATTACK"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_CAST"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_ASSIST_ALLY")))) {

								boolean isDisableAssistAlly = false;
								for (final StateModBuff buff : this.outer.stateModBuffs) {
									if (buff.getBuffType() == StateModBuffType.DISABLE_ASSIST_ALLY) {
										if (buff.getValue() != 0) {
											isDisableAssistAlly = true;
										}
									}
								}
								this.outer.assistAlly = !isDisableAssistAlly;
								break;

				}
				if (((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_ATTACK"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_CAST"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_ASSIST_ALLY"))) || ((((Enum<?>) _sw76).name().equals("MAGIC_IMMUNE")))) {

								boolean isMagicImmune = false;
								for (final StateModBuff buff : this.outer.stateModBuffs) {
									if (buff.getBuffType() == StateModBuffType.MAGIC_IMMUNE) {
										if (buff.getValue() != 0) {
											isMagicImmune = true;
										}
									}
								}
								this.outer.setMagicImmune(isMagicImmune);
								if (isMagicImmune) {
									if (!this.outer.finalDamageTakenModificationListeners
											.contains(CUnitDefaultMagicImmuneDamageModListener.INSTANCE)) {
										this.outer.addFinalDamageTakenModificationListener(CUnitDefaultMagicImmuneDamageModListener.INSTANCE);
									}
								}
								else {
									if (this.outer.finalDamageTakenModificationListeners
											.contains(CUnitDefaultMagicImmuneDamageModListener.INSTANCE)) {
										this.outer.removeFinalDamageTakenModificationListener(CUnitDefaultMagicImmuneDamageModListener.INSTANCE);
									}
								}
								break;

				}
				if (((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_ATTACK"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_CAST"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_ASSIST_ALLY"))) || ((((Enum<?>) _sw76).name().equals("MAGIC_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("MORPH_IMMUNE")))) {

								boolean isMorphImmune = false;
								for (final StateModBuff buff : this.outer.stateModBuffs) {
									if (buff.getBuffType() == StateModBuffType.MORPH_IMMUNE) {
										if (buff.getValue() != 0) {
											isMorphImmune = true;
										}
									}
								}
								this.outer.morphImmune = isMorphImmune;
								break;

				}
				if (((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_ATTACK"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_CAST"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_ASSIST_ALLY"))) || ((((Enum<?>) _sw76).name().equals("MAGIC_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("MORPH_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("RESISTANT")))) {

								boolean isResistant = false;
								for (final StateModBuff buff : this.outer.stateModBuffs) {
									if (buff.getBuffType() == StateModBuffType.RESISTANT) {
										if (buff.getValue() != 0) {
											isResistant = true;
										}
									}
								}
								this.outer.resistant = isResistant;
								break;

				}
				if (((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_ATTACK"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_CAST"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_ASSIST_ALLY"))) || ((((Enum<?>) _sw76).name().equals("MAGIC_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("MORPH_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("RESISTANT"))) || ((((Enum<?>) _sw76).name().equals("SLEEPING")) || (((Enum<?>) _sw76).name().equals("STUN")))) {

								boolean isSleeping = false;final CUnitComputeUnitStatePart4 _s45e1 = new CUnitComputeUnitStatePart4(this.outer, isSleeping, game);
_s45e1.run();
if (_s45e1.s45Broken) { break; }


				}
				if (((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_ATTACK"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_CAST"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_ASSIST_ALLY"))) || ((((Enum<?>) _sw76).name().equals("MAGIC_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("MORPH_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("RESISTANT"))) || ((((Enum<?>) _sw76).name().equals("SLEEPING")) || (((Enum<?>) _sw76).name().equals("STUN"))) || ((((Enum<?>) _sw76).name().equals("SNARED")))) {

								boolean isSnared = false;
								for (final StateModBuff buff : this.outer.stateModBuffs) {
									if (buff.getBuffType() == StateModBuffType.SNARED) {
										if (buff.getValue() != 0) {
											isSnared = true;
										}
									}
								}
								if (isSnared) {
									this.outer.setFlyHeight(0);
									this.outer.moveDisabled = true;
								}
								else {
									if (this.outer.moveDisabled) {
										this.outer.setFlyHeight(this.outer.unitType.getDefaultFlyingHeight());
										this.outer.moveDisabled = false;
									}
								}
								break;

				}
				if (((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_ATTACK"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_CAST"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_ASSIST_ALLY"))) || ((((Enum<?>) _sw76).name().equals("MAGIC_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("MORPH_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("RESISTANT"))) || ((((Enum<?>) _sw76).name().equals("SLEEPING")) || (((Enum<?>) _sw76).name().equals("STUN"))) || ((((Enum<?>) _sw76).name().equals("SNARED"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_UNIT_COLLISION")))) {

								boolean isDisableCollision = false;
								for (final StateModBuff buff : this.outer.stateModBuffs) {
									if (buff.getBuffType() == StateModBuffType.DISABLE_UNIT_COLLISION) {
										if (buff.getValue() != 0) {
											isDisableCollision = true;
										}
									}
								}
								if (isDisableCollision) {
									if (!this.outer.noUnitCollision) {
										this.outer.noUnitCollision = true;
									}
								}
								else {
									if (this.outer.noUnitCollision) {
										this.outer.noUnitCollision = false;
									}
								}
								break;

				}
				if (((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_ATTACK"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_CAST"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_ASSIST_ALLY"))) || ((((Enum<?>) _sw76).name().equals("MAGIC_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("MORPH_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("RESISTANT"))) || ((((Enum<?>) _sw76).name().equals("SLEEPING")) || (((Enum<?>) _sw76).name().equals("STUN"))) || ((((Enum<?>) _sw76).name().equals("SNARED"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_UNIT_COLLISION"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_BUILDING_COLLISION")))) {

								boolean isDisableBuildCollision = false;
								for (final StateModBuff buff : this.outer.stateModBuffs) {
									if (buff.getBuffType() == StateModBuffType.DISABLE_BUILDING_COLLISION) {
										if (buff.getValue() != 0) {
											isDisableBuildCollision = true;
										}
									}
								}
								if (isDisableBuildCollision) {
									if (!this.outer.noBuildingCollision) {
										this.outer.noBuildingCollision = true;
									}
								}
								else {
									if (this.outer.noBuildingCollision) {
										this.outer.noBuildingCollision = false;
									}
								}
								break;

				}
				if (((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_ATTACK"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_CAST"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_ASSIST_ALLY"))) || ((((Enum<?>) _sw76).name().equals("MAGIC_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("MORPH_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("RESISTANT"))) || ((((Enum<?>) _sw76).name().equals("SLEEPING")) || (((Enum<?>) _sw76).name().equals("STUN"))) || ((((Enum<?>) _sw76).name().equals("SNARED"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_UNIT_COLLISION"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_BUILDING_COLLISION"))) || ((((Enum<?>) _sw76).name().equals("INVULNERABLE")))) {

								boolean isInvuln = false;new CUnitComputeUnitStatePart3(this.outer, isInvuln).run();
								break;

				}
				if (((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_ATTACK"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_CAST"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_ASSIST_ALLY"))) || ((((Enum<?>) _sw76).name().equals("MAGIC_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("MORPH_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("RESISTANT"))) || ((((Enum<?>) _sw76).name().equals("SLEEPING")) || (((Enum<?>) _sw76).name().equals("STUN"))) || ((((Enum<?>) _sw76).name().equals("SNARED"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_UNIT_COLLISION"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_BUILDING_COLLISION"))) || ((((Enum<?>) _sw76).name().equals("INVULNERABLE"))) || ((((Enum<?>) _sw76).name().equals("DETECTOR")))) {

								this.outer.detectorLevels.clear();
								for (final StateModBuff buff : this.outer.stateModBuffs) {
									if (buff.getBuffType() == StateModBuffType.DETECTOR) {
										if (buff.getValue() != 0) {
											this.outer.detectorLevels.add((int) buff.getValue());
										}
									}
								}
								break;

				}
				if (((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_ATTACK"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_CAST"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_ASSIST_ALLY"))) || ((((Enum<?>) _sw76).name().equals("MAGIC_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("MORPH_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("RESISTANT"))) || ((((Enum<?>) _sw76).name().equals("SLEEPING")) || (((Enum<?>) _sw76).name().equals("STUN"))) || ((((Enum<?>) _sw76).name().equals("SNARED"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_UNIT_COLLISION"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_BUILDING_COLLISION"))) || ((((Enum<?>) _sw76).name().equals("INVULNERABLE"))) || ((((Enum<?>) _sw76).name().equals("DETECTOR"))) || ((((Enum<?>) _sw76).name().equals("INVISIBLE")) || (((Enum<?>) _sw76).name().equals("DETECTED")))) {

								byte invisLevels = 0;new CUnitComputeUnitStatePart2(this.outer, invisLevels).run();
								break;

				}
				if (((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_ATTACK"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_CAST"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_ASSIST_ALLY"))) || ((((Enum<?>) _sw76).name().equals("MAGIC_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("MORPH_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("RESISTANT"))) || ((((Enum<?>) _sw76).name().equals("SLEEPING")) || (((Enum<?>) _sw76).name().equals("STUN"))) || ((((Enum<?>) _sw76).name().equals("SNARED"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_UNIT_COLLISION"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_BUILDING_COLLISION"))) || ((((Enum<?>) _sw76).name().equals("INVULNERABLE"))) || ((((Enum<?>) _sw76).name().equals("DETECTOR"))) || ((((Enum<?>) _sw76).name().equals("INVISIBLE")) || (((Enum<?>) _sw76).name().equals("DETECTED"))) || !_swMatched76) {

								break;

				}
			} while (false);
		}

	}
}
