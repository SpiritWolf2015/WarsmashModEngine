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

public class CUnitMethodsPart6 {
	public final CUnit outer;
	public CUnitMethodsPart6(final CUnit outer) {
		this.outer = outer;
	}

	public boolean run(final CUnitTypeJass whichUnitType) {

				{
			final Object _sw64 = whichUnitType;new CUnitIsUnitTypePart1(this.outer, _sw64).run();
			do {
				if (((((Enum<?>) _sw64).name().equals("HERO")))) {

								return this.outer.isHero();

				}
				if (((((Enum<?>) _sw64).name().equals("HERO"))) || ((((Enum<?>) _sw64).name().equals("DEAD")))) {

								return this.outer.isDead();

				}
				if (((((Enum<?>) _sw64).name().equals("HERO"))) || ((((Enum<?>) _sw64).name().equals("DEAD"))) || ((((Enum<?>) _sw64).name().equals("STRUCTURE")))) {

								return this.outer.isBuilding();


				}
				if (((((Enum<?>) _sw64).name().equals("HERO"))) || ((((Enum<?>) _sw64).name().equals("DEAD"))) || ((((Enum<?>) _sw64).name().equals("STRUCTURE"))) || ((((Enum<?>) _sw64).name().equals("FLYING")))) {

								return this.outer.targetedAs.contains(CTargetType.AIR);

				}
				if (((((Enum<?>) _sw64).name().equals("HERO"))) || ((((Enum<?>) _sw64).name().equals("DEAD"))) || ((((Enum<?>) _sw64).name().equals("STRUCTURE"))) || ((((Enum<?>) _sw64).name().equals("FLYING"))) || ((((Enum<?>) _sw64).name().equals("GROUND")))) {

								return this.outer.targetedAs.contains(CTargetType.GROUND);


				}
				if (((((Enum<?>) _sw64).name().equals("HERO"))) || ((((Enum<?>) _sw64).name().equals("DEAD"))) || ((((Enum<?>) _sw64).name().equals("STRUCTURE"))) || ((((Enum<?>) _sw64).name().equals("FLYING"))) || ((((Enum<?>) _sw64).name().equals("GROUND"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_FLYING")))) {

								for (final CUnitAttack attack : this.outer.getCurrentAttacks()) {
									if (attack.getTargetsAllowed().contains(CTargetType.AIR)) {
										return true;
									}
								}
								return false;

				}
				if (((((Enum<?>) _sw64).name().equals("HERO"))) || ((((Enum<?>) _sw64).name().equals("DEAD"))) || ((((Enum<?>) _sw64).name().equals("STRUCTURE"))) || ((((Enum<?>) _sw64).name().equals("FLYING"))) || ((((Enum<?>) _sw64).name().equals("GROUND"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_FLYING"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_GROUND")))) {

								for (final CUnitAttack attack : this.outer.getCurrentAttacks()) {
									if (attack.getTargetsAllowed().contains(CTargetType.GROUND)) {
										return true;
									}
								}
								return false;


				}
				if (((((Enum<?>) _sw64).name().equals("HERO"))) || ((((Enum<?>) _sw64).name().equals("DEAD"))) || ((((Enum<?>) _sw64).name().equals("STRUCTURE"))) || ((((Enum<?>) _sw64).name().equals("FLYING"))) || ((((Enum<?>) _sw64).name().equals("GROUND"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_FLYING"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_GROUND"))) || ((((Enum<?>) _sw64).name().equals("MELEE_ATTACKER")))) {

								boolean hasAttacks = false;
								for (final CUnitAttack attack : this.outer.getCurrentAttacks()) {
									if (attack.getWeaponType() != CWeaponType.NORMAL) {
										return false;
									}
									hasAttacks = true;
								}
								return hasAttacks;


				}
				if (((((Enum<?>) _sw64).name().equals("HERO"))) || ((((Enum<?>) _sw64).name().equals("DEAD"))) || ((((Enum<?>) _sw64).name().equals("STRUCTURE"))) || ((((Enum<?>) _sw64).name().equals("FLYING"))) || ((((Enum<?>) _sw64).name().equals("GROUND"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_FLYING"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_GROUND"))) || ((((Enum<?>) _sw64).name().equals("MELEE_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("RANGED_ATTACKER")))) {

								for (final CUnitAttack attack : this.outer.getCurrentAttacks()) {
									if (attack.getWeaponType() != CWeaponType.NORMAL) {
										return true;
									}
								}
								return false;


				}
				if (((((Enum<?>) _sw64).name().equals("HERO"))) || ((((Enum<?>) _sw64).name().equals("DEAD"))) || ((((Enum<?>) _sw64).name().equals("STRUCTURE"))) || ((((Enum<?>) _sw64).name().equals("FLYING"))) || ((((Enum<?>) _sw64).name().equals("GROUND"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_FLYING"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_GROUND"))) || ((((Enum<?>) _sw64).name().equals("MELEE_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("RANGED_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("GIANT")))) {

								return this.outer.classifications.contains(CUnitClassification.GIANT);

				}
				if (((((Enum<?>) _sw64).name().equals("HERO"))) || ((((Enum<?>) _sw64).name().equals("DEAD"))) || ((((Enum<?>) _sw64).name().equals("STRUCTURE"))) || ((((Enum<?>) _sw64).name().equals("FLYING"))) || ((((Enum<?>) _sw64).name().equals("GROUND"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_FLYING"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_GROUND"))) || ((((Enum<?>) _sw64).name().equals("MELEE_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("RANGED_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("GIANT"))) || ((((Enum<?>) _sw64).name().equals("SUMMONED")))) {

								return this.outer.classifications.contains(CUnitClassification.SUMMONED);

				}
				if (((((Enum<?>) _sw64).name().equals("HERO"))) || ((((Enum<?>) _sw64).name().equals("DEAD"))) || ((((Enum<?>) _sw64).name().equals("STRUCTURE"))) || ((((Enum<?>) _sw64).name().equals("FLYING"))) || ((((Enum<?>) _sw64).name().equals("GROUND"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_FLYING"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_GROUND"))) || ((((Enum<?>) _sw64).name().equals("MELEE_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("RANGED_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("GIANT"))) || ((((Enum<?>) _sw64).name().equals("SUMMONED"))) || ((((Enum<?>) _sw64).name().equals("STUNNED")))) {

								return this.outer.getCurrentBehavior().getHighlightOrderId() == OrderIds.stunned;

				}
				if (((((Enum<?>) _sw64).name().equals("HERO"))) || ((((Enum<?>) _sw64).name().equals("DEAD"))) || ((((Enum<?>) _sw64).name().equals("STRUCTURE"))) || ((((Enum<?>) _sw64).name().equals("FLYING"))) || ((((Enum<?>) _sw64).name().equals("GROUND"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_FLYING"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_GROUND"))) || ((((Enum<?>) _sw64).name().equals("MELEE_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("RANGED_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("GIANT"))) || ((((Enum<?>) _sw64).name().equals("SUMMONED"))) || ((((Enum<?>) _sw64).name().equals("STUNNED"))) || ((((Enum<?>) _sw64).name().equals("PLAGUED")))) {

								throw new UnsupportedOperationException(
										"cannot ask engine if unit is plagued: plague is not yet implemented");

				}
				if (((((Enum<?>) _sw64).name().equals("HERO"))) || ((((Enum<?>) _sw64).name().equals("DEAD"))) || ((((Enum<?>) _sw64).name().equals("STRUCTURE"))) || ((((Enum<?>) _sw64).name().equals("FLYING"))) || ((((Enum<?>) _sw64).name().equals("GROUND"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_FLYING"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_GROUND"))) || ((((Enum<?>) _sw64).name().equals("MELEE_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("RANGED_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("GIANT"))) || ((((Enum<?>) _sw64).name().equals("SUMMONED"))) || ((((Enum<?>) _sw64).name().equals("STUNNED"))) || ((((Enum<?>) _sw64).name().equals("PLAGUED"))) || ((((Enum<?>) _sw64).name().equals("SNARED")))) {

								boolean isSnared = false;
								for (final StateModBuff buff : this.outer.stateModBuffs) {
									if (buff.getBuffType() == StateModBuffType.SNARED) {
										if (buff.getValue() != 0) {
											isSnared = true;
										}
									}
								}
								return isSnared;

				}
				if (((((Enum<?>) _sw64).name().equals("HERO"))) || ((((Enum<?>) _sw64).name().equals("DEAD"))) || ((((Enum<?>) _sw64).name().equals("STRUCTURE"))) || ((((Enum<?>) _sw64).name().equals("FLYING"))) || ((((Enum<?>) _sw64).name().equals("GROUND"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_FLYING"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_GROUND"))) || ((((Enum<?>) _sw64).name().equals("MELEE_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("RANGED_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("GIANT"))) || ((((Enum<?>) _sw64).name().equals("SUMMONED"))) || ((((Enum<?>) _sw64).name().equals("STUNNED"))) || ((((Enum<?>) _sw64).name().equals("PLAGUED"))) || ((((Enum<?>) _sw64).name().equals("SNARED"))) || ((((Enum<?>) _sw64).name().equals("UNDEAD")))) {

								return this.outer.classifications.contains(CUnitClassification.UNDEAD);

				}
				if (((((Enum<?>) _sw64).name().equals("HERO"))) || ((((Enum<?>) _sw64).name().equals("DEAD"))) || ((((Enum<?>) _sw64).name().equals("STRUCTURE"))) || ((((Enum<?>) _sw64).name().equals("FLYING"))) || ((((Enum<?>) _sw64).name().equals("GROUND"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_FLYING"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_GROUND"))) || ((((Enum<?>) _sw64).name().equals("MELEE_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("RANGED_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("GIANT"))) || ((((Enum<?>) _sw64).name().equals("SUMMONED"))) || ((((Enum<?>) _sw64).name().equals("STUNNED"))) || ((((Enum<?>) _sw64).name().equals("PLAGUED"))) || ((((Enum<?>) _sw64).name().equals("SNARED"))) || ((((Enum<?>) _sw64).name().equals("UNDEAD"))) || ((((Enum<?>) _sw64).name().equals("MECHANICAL")))) {

								return this.outer.classifications.contains(CUnitClassification.MECHANICAL);

				}
				if (((((Enum<?>) _sw64).name().equals("HERO"))) || ((((Enum<?>) _sw64).name().equals("DEAD"))) || ((((Enum<?>) _sw64).name().equals("STRUCTURE"))) || ((((Enum<?>) _sw64).name().equals("FLYING"))) || ((((Enum<?>) _sw64).name().equals("GROUND"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_FLYING"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_GROUND"))) || ((((Enum<?>) _sw64).name().equals("MELEE_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("RANGED_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("GIANT"))) || ((((Enum<?>) _sw64).name().equals("SUMMONED"))) || ((((Enum<?>) _sw64).name().equals("STUNNED"))) || ((((Enum<?>) _sw64).name().equals("PLAGUED"))) || ((((Enum<?>) _sw64).name().equals("SNARED"))) || ((((Enum<?>) _sw64).name().equals("UNDEAD"))) || ((((Enum<?>) _sw64).name().equals("MECHANICAL"))) || ((((Enum<?>) _sw64).name().equals("PEON")))) {

								return this.outer.classifications.contains(CUnitClassification.PEON);

				}
				if (((((Enum<?>) _sw64).name().equals("HERO"))) || ((((Enum<?>) _sw64).name().equals("DEAD"))) || ((((Enum<?>) _sw64).name().equals("STRUCTURE"))) || ((((Enum<?>) _sw64).name().equals("FLYING"))) || ((((Enum<?>) _sw64).name().equals("GROUND"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_FLYING"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_GROUND"))) || ((((Enum<?>) _sw64).name().equals("MELEE_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("RANGED_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("GIANT"))) || ((((Enum<?>) _sw64).name().equals("SUMMONED"))) || ((((Enum<?>) _sw64).name().equals("STUNNED"))) || ((((Enum<?>) _sw64).name().equals("PLAGUED"))) || ((((Enum<?>) _sw64).name().equals("SNARED"))) || ((((Enum<?>) _sw64).name().equals("UNDEAD"))) || ((((Enum<?>) _sw64).name().equals("MECHANICAL"))) || ((((Enum<?>) _sw64).name().equals("PEON"))) || ((((Enum<?>) _sw64).name().equals("SAPPER")))) {

								return this.outer.classifications.contains(CUnitClassification.SAPPER);

				}
				if (((((Enum<?>) _sw64).name().equals("HERO"))) || ((((Enum<?>) _sw64).name().equals("DEAD"))) || ((((Enum<?>) _sw64).name().equals("STRUCTURE"))) || ((((Enum<?>) _sw64).name().equals("FLYING"))) || ((((Enum<?>) _sw64).name().equals("GROUND"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_FLYING"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_GROUND"))) || ((((Enum<?>) _sw64).name().equals("MELEE_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("RANGED_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("GIANT"))) || ((((Enum<?>) _sw64).name().equals("SUMMONED"))) || ((((Enum<?>) _sw64).name().equals("STUNNED"))) || ((((Enum<?>) _sw64).name().equals("PLAGUED"))) || ((((Enum<?>) _sw64).name().equals("SNARED"))) || ((((Enum<?>) _sw64).name().equals("UNDEAD"))) || ((((Enum<?>) _sw64).name().equals("MECHANICAL"))) || ((((Enum<?>) _sw64).name().equals("PEON"))) || ((((Enum<?>) _sw64).name().equals("SAPPER"))) || ((((Enum<?>) _sw64).name().equals("TOWNHALL")))) {

								return this.outer.classifications.contains(CUnitClassification.TOWNHALL);

				}
				if (((((Enum<?>) _sw64).name().equals("HERO"))) || ((((Enum<?>) _sw64).name().equals("DEAD"))) || ((((Enum<?>) _sw64).name().equals("STRUCTURE"))) || ((((Enum<?>) _sw64).name().equals("FLYING"))) || ((((Enum<?>) _sw64).name().equals("GROUND"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_FLYING"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_GROUND"))) || ((((Enum<?>) _sw64).name().equals("MELEE_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("RANGED_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("GIANT"))) || ((((Enum<?>) _sw64).name().equals("SUMMONED"))) || ((((Enum<?>) _sw64).name().equals("STUNNED"))) || ((((Enum<?>) _sw64).name().equals("PLAGUED"))) || ((((Enum<?>) _sw64).name().equals("SNARED"))) || ((((Enum<?>) _sw64).name().equals("UNDEAD"))) || ((((Enum<?>) _sw64).name().equals("MECHANICAL"))) || ((((Enum<?>) _sw64).name().equals("PEON"))) || ((((Enum<?>) _sw64).name().equals("SAPPER"))) || ((((Enum<?>) _sw64).name().equals("TOWNHALL"))) || ((((Enum<?>) _sw64).name().equals("ANCIENT")))) {

								return this.outer.classifications.contains(CUnitClassification.ANCIENT);


				}
				if (((((Enum<?>) _sw64).name().equals("HERO"))) || ((((Enum<?>) _sw64).name().equals("DEAD"))) || ((((Enum<?>) _sw64).name().equals("STRUCTURE"))) || ((((Enum<?>) _sw64).name().equals("FLYING"))) || ((((Enum<?>) _sw64).name().equals("GROUND"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_FLYING"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_GROUND"))) || ((((Enum<?>) _sw64).name().equals("MELEE_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("RANGED_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("GIANT"))) || ((((Enum<?>) _sw64).name().equals("SUMMONED"))) || ((((Enum<?>) _sw64).name().equals("STUNNED"))) || ((((Enum<?>) _sw64).name().equals("PLAGUED"))) || ((((Enum<?>) _sw64).name().equals("SNARED"))) || ((((Enum<?>) _sw64).name().equals("UNDEAD"))) || ((((Enum<?>) _sw64).name().equals("MECHANICAL"))) || ((((Enum<?>) _sw64).name().equals("PEON"))) || ((((Enum<?>) _sw64).name().equals("SAPPER"))) || ((((Enum<?>) _sw64).name().equals("TOWNHALL"))) || ((((Enum<?>) _sw64).name().equals("ANCIENT"))) || ((((Enum<?>) _sw64).name().equals("TAUREN")))) {

								return this.outer.classifications.contains(CUnitClassification.TAUREN);

				}
				if (((((Enum<?>) _sw64).name().equals("HERO"))) || ((((Enum<?>) _sw64).name().equals("DEAD"))) || ((((Enum<?>) _sw64).name().equals("STRUCTURE"))) || ((((Enum<?>) _sw64).name().equals("FLYING"))) || ((((Enum<?>) _sw64).name().equals("GROUND"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_FLYING"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_GROUND"))) || ((((Enum<?>) _sw64).name().equals("MELEE_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("RANGED_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("GIANT"))) || ((((Enum<?>) _sw64).name().equals("SUMMONED"))) || ((((Enum<?>) _sw64).name().equals("STUNNED"))) || ((((Enum<?>) _sw64).name().equals("PLAGUED"))) || ((((Enum<?>) _sw64).name().equals("SNARED"))) || ((((Enum<?>) _sw64).name().equals("UNDEAD"))) || ((((Enum<?>) _sw64).name().equals("MECHANICAL"))) || ((((Enum<?>) _sw64).name().equals("PEON"))) || ((((Enum<?>) _sw64).name().equals("SAPPER"))) || ((((Enum<?>) _sw64).name().equals("TOWNHALL"))) || ((((Enum<?>) _sw64).name().equals("ANCIENT"))) || ((((Enum<?>) _sw64).name().equals("TAUREN"))) || ((((Enum<?>) _sw64).name().equals("POISONED")))) {

								throw new UnsupportedOperationException(
										"cannot ask engine if unit is poisoned: poison is not yet implemented");

				}
				if (((((Enum<?>) _sw64).name().equals("HERO"))) || ((((Enum<?>) _sw64).name().equals("DEAD"))) || ((((Enum<?>) _sw64).name().equals("STRUCTURE"))) || ((((Enum<?>) _sw64).name().equals("FLYING"))) || ((((Enum<?>) _sw64).name().equals("GROUND"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_FLYING"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_GROUND"))) || ((((Enum<?>) _sw64).name().equals("MELEE_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("RANGED_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("GIANT"))) || ((((Enum<?>) _sw64).name().equals("SUMMONED"))) || ((((Enum<?>) _sw64).name().equals("STUNNED"))) || ((((Enum<?>) _sw64).name().equals("PLAGUED"))) || ((((Enum<?>) _sw64).name().equals("SNARED"))) || ((((Enum<?>) _sw64).name().equals("UNDEAD"))) || ((((Enum<?>) _sw64).name().equals("MECHANICAL"))) || ((((Enum<?>) _sw64).name().equals("PEON"))) || ((((Enum<?>) _sw64).name().equals("SAPPER"))) || ((((Enum<?>) _sw64).name().equals("TOWNHALL"))) || ((((Enum<?>) _sw64).name().equals("ANCIENT"))) || ((((Enum<?>) _sw64).name().equals("TAUREN"))) || ((((Enum<?>) _sw64).name().equals("POISONED"))) || ((((Enum<?>) _sw64).name().equals("POLYMORPHED")))) {

								throw new UnsupportedOperationException(
										"cannot ask engine if unit is POLYMORPHED: POLYMORPHED is not yet implemented");

				}
				if (((((Enum<?>) _sw64).name().equals("HERO"))) || ((((Enum<?>) _sw64).name().equals("DEAD"))) || ((((Enum<?>) _sw64).name().equals("STRUCTURE"))) || ((((Enum<?>) _sw64).name().equals("FLYING"))) || ((((Enum<?>) _sw64).name().equals("GROUND"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_FLYING"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_GROUND"))) || ((((Enum<?>) _sw64).name().equals("MELEE_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("RANGED_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("GIANT"))) || ((((Enum<?>) _sw64).name().equals("SUMMONED"))) || ((((Enum<?>) _sw64).name().equals("STUNNED"))) || ((((Enum<?>) _sw64).name().equals("PLAGUED"))) || ((((Enum<?>) _sw64).name().equals("SNARED"))) || ((((Enum<?>) _sw64).name().equals("UNDEAD"))) || ((((Enum<?>) _sw64).name().equals("MECHANICAL"))) || ((((Enum<?>) _sw64).name().equals("PEON"))) || ((((Enum<?>) _sw64).name().equals("SAPPER"))) || ((((Enum<?>) _sw64).name().equals("TOWNHALL"))) || ((((Enum<?>) _sw64).name().equals("ANCIENT"))) || ((((Enum<?>) _sw64).name().equals("TAUREN"))) || ((((Enum<?>) _sw64).name().equals("POISONED"))) || ((((Enum<?>) _sw64).name().equals("POLYMORPHED"))) || ((((Enum<?>) _sw64).name().equals("SLEEPING")))) {

								boolean isSleeping = false;
								for (final StateModBuff buff : this.outer.stateModBuffs) {
									if (buff.getBuffType() == StateModBuffType.SLEEPING) {
										if (buff.getValue() != 0) {
											isSleeping = true;
										}
									}
								}
								return isSleeping;

				}
				if (((((Enum<?>) _sw64).name().equals("HERO"))) || ((((Enum<?>) _sw64).name().equals("DEAD"))) || ((((Enum<?>) _sw64).name().equals("STRUCTURE"))) || ((((Enum<?>) _sw64).name().equals("FLYING"))) || ((((Enum<?>) _sw64).name().equals("GROUND"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_FLYING"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_GROUND"))) || ((((Enum<?>) _sw64).name().equals("MELEE_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("RANGED_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("GIANT"))) || ((((Enum<?>) _sw64).name().equals("SUMMONED"))) || ((((Enum<?>) _sw64).name().equals("STUNNED"))) || ((((Enum<?>) _sw64).name().equals("PLAGUED"))) || ((((Enum<?>) _sw64).name().equals("SNARED"))) || ((((Enum<?>) _sw64).name().equals("UNDEAD"))) || ((((Enum<?>) _sw64).name().equals("MECHANICAL"))) || ((((Enum<?>) _sw64).name().equals("PEON"))) || ((((Enum<?>) _sw64).name().equals("SAPPER"))) || ((((Enum<?>) _sw64).name().equals("TOWNHALL"))) || ((((Enum<?>) _sw64).name().equals("ANCIENT"))) || ((((Enum<?>) _sw64).name().equals("TAUREN"))) || ((((Enum<?>) _sw64).name().equals("POISONED"))) || ((((Enum<?>) _sw64).name().equals("POLYMORPHED"))) || ((((Enum<?>) _sw64).name().equals("SLEEPING"))) || ((((Enum<?>) _sw64).name().equals("RESISTANT")))) {

								return this.outer.resistant;

				}
				if (((((Enum<?>) _sw64).name().equals("HERO"))) || ((((Enum<?>) _sw64).name().equals("DEAD"))) || ((((Enum<?>) _sw64).name().equals("STRUCTURE"))) || ((((Enum<?>) _sw64).name().equals("FLYING"))) || ((((Enum<?>) _sw64).name().equals("GROUND"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_FLYING"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_GROUND"))) || ((((Enum<?>) _sw64).name().equals("MELEE_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("RANGED_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("GIANT"))) || ((((Enum<?>) _sw64).name().equals("SUMMONED"))) || ((((Enum<?>) _sw64).name().equals("STUNNED"))) || ((((Enum<?>) _sw64).name().equals("PLAGUED"))) || ((((Enum<?>) _sw64).name().equals("SNARED"))) || ((((Enum<?>) _sw64).name().equals("UNDEAD"))) || ((((Enum<?>) _sw64).name().equals("MECHANICAL"))) || ((((Enum<?>) _sw64).name().equals("PEON"))) || ((((Enum<?>) _sw64).name().equals("SAPPER"))) || ((((Enum<?>) _sw64).name().equals("TOWNHALL"))) || ((((Enum<?>) _sw64).name().equals("ANCIENT"))) || ((((Enum<?>) _sw64).name().equals("TAUREN"))) || ((((Enum<?>) _sw64).name().equals("POISONED"))) || ((((Enum<?>) _sw64).name().equals("POLYMORPHED"))) || ((((Enum<?>) _sw64).name().equals("SLEEPING"))) || ((((Enum<?>) _sw64).name().equals("RESISTANT"))) || ((((Enum<?>) _sw64).name().equals("ETHEREAL")))) {

								boolean isEthereal = false;
								for (final StateModBuff buff : this.outer.stateModBuffs) {
									if (buff.getBuffType() == StateModBuffType.ETHEREAL) {
										if (buff.getValue() != 0) {
											isEthereal = true;
										}
									}
								}
								return isEthereal;

				}
				if (((((Enum<?>) _sw64).name().equals("HERO"))) || ((((Enum<?>) _sw64).name().equals("DEAD"))) || ((((Enum<?>) _sw64).name().equals("STRUCTURE"))) || ((((Enum<?>) _sw64).name().equals("FLYING"))) || ((((Enum<?>) _sw64).name().equals("GROUND"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_FLYING"))) || ((((Enum<?>) _sw64).name().equals("ATTACKS_GROUND"))) || ((((Enum<?>) _sw64).name().equals("MELEE_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("RANGED_ATTACKER"))) || ((((Enum<?>) _sw64).name().equals("GIANT"))) || ((((Enum<?>) _sw64).name().equals("SUMMONED"))) || ((((Enum<?>) _sw64).name().equals("STUNNED"))) || ((((Enum<?>) _sw64).name().equals("PLAGUED"))) || ((((Enum<?>) _sw64).name().equals("SNARED"))) || ((((Enum<?>) _sw64).name().equals("UNDEAD"))) || ((((Enum<?>) _sw64).name().equals("MECHANICAL"))) || ((((Enum<?>) _sw64).name().equals("PEON"))) || ((((Enum<?>) _sw64).name().equals("SAPPER"))) || ((((Enum<?>) _sw64).name().equals("TOWNHALL"))) || ((((Enum<?>) _sw64).name().equals("ANCIENT"))) || ((((Enum<?>) _sw64).name().equals("TAUREN"))) || ((((Enum<?>) _sw64).name().equals("POISONED"))) || ((((Enum<?>) _sw64).name().equals("POLYMORPHED"))) || ((((Enum<?>) _sw64).name().equals("SLEEPING"))) || ((((Enum<?>) _sw64).name().equals("RESISTANT"))) || ((((Enum<?>) _sw64).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw64).name().equals("MAGIC_IMMUNE")))) {

								return this.outer.isMagicImmune();

				}
			} while (false);
		}
		return false;

	}
}
