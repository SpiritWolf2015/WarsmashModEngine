package com.etheller.warsmash.viewer5.handlers.w3x.simulation;
import static com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit.*;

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

	public  final class AutocastTargetFinderEnum implements CUnitEnumFunction {
		final static BooleanAbilityTargetCheckReceiver<CWidget> targetCheckReceiver = BooleanAbilityTargetCheckReceiver
				.<CWidget>getInstance();
		CSimulation game;
		CUnit source;
		CAutocastAbility ability;
		boolean disableMove;
		AutocastType type;

		CUnit currentUnitTarget;
		double comparisonValue;

		AutocastTargetFinderEnum reset(final CSimulation game, final CUnit source,
				final CAutocastAbility ability, final boolean disableMove) {
			this.game = game;
			this.source = source;
			this.ability = ability;
			this.disableMove = disableMove;
			this.type = ability.getAutocastType();

			this.currentUnitTarget = null;
			this.comparisonValue = Double.NaN;
			return this;
		}

		@Override
		public boolean call(final CUnit unit) {
			if (this.type != AutocastType.NONE) {
								{
					final Object _sw70 = this.type;
					final boolean _swMatched70 = ((((Enum<?>) _sw70).name().equals("ATTACKINGALLY")) || (((Enum<?>) _sw70).name().equals("ATTACKINGENEMY"))) || ((((Enum<?>) _sw70).name().equals("ATTACKTARGETING"))) || ((((Enum<?>) _sw70).name().equals("HIGESTHP"))) || ((((Enum<?>) _sw70).name().equals("LOWESTHP"))) || ((((Enum<?>) _sw70).name().equals("NEARESTVALID"))) || ((((Enum<?>) _sw70).name().equals("NEARESTENEMY"))) || ((((Enum<?>) _sw70).name().equals("NONE")) || (((Enum<?>) _sw70).name().equals("NOTARGET")));
					do {
						if (((((Enum<?>) _sw70).name().equals("ATTACKINGALLY")) || (((Enum<?>) _sw70).name().equals("ATTACKINGENEMY")))) {

												if ((unit.getCurrentBehavior() != null) && (unit.getCurrentBehavior() instanceof CRangedBehavior)) {
													final CRangedBehavior rbeh = (CRangedBehavior) unit.getCurrentBehavior();
													if (rbeh.getHighlightOrderId() == OrderIds.attack) {
														final AbilityTarget target = rbeh.getTarget();
														final CUnit targetUnit = target.visit(AbilityTargetVisitor.UNIT);
														if (targetUnit != null) {
															if (((this.type == AutocastType.ATTACKINGALLY)
																	&& this.game.getPlayer(this.source.getPlayerIndex())
																			.hasAlliance(targetUnit.getPlayerIndex(), CAllianceType.PASSIVE))
																	|| ((this.type == AutocastType.ATTACKINGENEMY)
																			&& !this.game.getPlayer(this.source.getPlayerIndex()).hasAlliance(
																					targetUnit.getPlayerIndex(), CAllianceType.PASSIVE))) {
																targetCheckReceiver.reset();
																this.ability.checkCanAutoTarget(this.game, this.source,
																		this.ability.getBaseOrderId(), unit, targetCheckReceiver);
																if (targetCheckReceiver.isTargetable()) {
																	if (this.currentUnitTarget == null) {
																		this.currentUnitTarget = unit;
																		this.comparisonValue = this.source.distance(unit);
																	}
																	else {
																		final double dist = this.source.distance(unit);
																		if (dist < this.comparisonValue) {
																			this.currentUnitTarget = unit;
																			this.comparisonValue = dist;
																		}
																	}
																}
															}
														}
													}
												}
												break;

						}
						if (((((Enum<?>) _sw70).name().equals("ATTACKINGALLY")) || (((Enum<?>) _sw70).name().equals("ATTACKINGENEMY"))) || ((((Enum<?>) _sw70).name().equals("ATTACKTARGETING")))) {

												if (!this.game.getPlayer(this.source.getPlayerIndex()).hasAlliance(unit.getPlayerIndex(),
														CAllianceType.PASSIVE) && !unit.isDead() && !unit.isInvulnerable()
														&& !unit.isUnitType(CUnitTypeJass.SLEEPING)) {
													for (final CUnitAttack attack : this.source.getCurrentAttacks()) {
														if (this.source.canReach(unit, this.source.acquisitionRange)
																&& unit.canBeTargetedBy(this.game, this.source, attack.getTargetsAllowed())
																&& (this.source.distance(unit) >= this.source.getUnitType()
																		.getMinimumAttackRange())) {
															targetCheckReceiver.reset();
															this.ability.checkCanAutoTarget(this.game, this.source, this.ability.getBaseOrderId(),
																	unit, targetCheckReceiver);
															if (targetCheckReceiver.isTargetable()) {
																if (this.currentUnitTarget == null) {
																	this.currentUnitTarget = unit;
																	this.comparisonValue = this.source.distance(unit);
																}
																else {
																	final double dist = this.source.distance(unit);
																	if (dist < this.comparisonValue) {
																		this.currentUnitTarget = unit;
																		this.comparisonValue = dist;
																	}
																}
															}
														}
													}
												}

												break;

						}
						if (((((Enum<?>) _sw70).name().equals("ATTACKINGALLY")) || (((Enum<?>) _sw70).name().equals("ATTACKINGENEMY"))) || ((((Enum<?>) _sw70).name().equals("ATTACKTARGETING"))) || ((((Enum<?>) _sw70).name().equals("HIGESTHP")))) {

												targetCheckReceiver.reset();
												this.ability.checkCanAutoTarget(this.game, this.source, this.ability.getBaseOrderId(), unit,
														targetCheckReceiver);
												if (targetCheckReceiver.isTargetable()) {
													if (this.currentUnitTarget == null) {
														this.currentUnitTarget = unit;
														this.comparisonValue = unit.getLife() / unit.getMaximumLife();
													}
													else {
														final double ratio = unit.getLife() / unit.getMaximumLife();
														if (ratio > this.comparisonValue) {
															this.currentUnitTarget = unit;
															this.comparisonValue = ratio;
														}
													}
												}
												break;

						}
						if (((((Enum<?>) _sw70).name().equals("ATTACKINGALLY")) || (((Enum<?>) _sw70).name().equals("ATTACKINGENEMY"))) || ((((Enum<?>) _sw70).name().equals("ATTACKTARGETING"))) || ((((Enum<?>) _sw70).name().equals("HIGESTHP"))) || ((((Enum<?>) _sw70).name().equals("LOWESTHP")))) {

												targetCheckReceiver.reset();
												this.ability.checkCanAutoTarget(this.game, this.source, this.ability.getBaseOrderId(), unit,
														targetCheckReceiver);
												if (targetCheckReceiver.isTargetable()) {
													if (unit.getLife() < unit.getMaximumLife()) {
														if (this.currentUnitTarget == null) {
															this.currentUnitTarget = unit;
															this.comparisonValue = unit.getLife() / unit.getMaximumLife();
														}
														else {
															final double ratio = unit.getLife() / unit.getMaximumLife();
															if (ratio < this.comparisonValue) {
																this.currentUnitTarget = unit;
																this.comparisonValue = ratio;
															}
														}
													}
												}
												break;

						}
						if (((((Enum<?>) _sw70).name().equals("ATTACKINGALLY")) || (((Enum<?>) _sw70).name().equals("ATTACKINGENEMY"))) || ((((Enum<?>) _sw70).name().equals("ATTACKTARGETING"))) || ((((Enum<?>) _sw70).name().equals("HIGESTHP"))) || ((((Enum<?>) _sw70).name().equals("LOWESTHP"))) || ((((Enum<?>) _sw70).name().equals("NEARESTVALID")))) {

												targetCheckReceiver.reset();
												this.ability.checkCanAutoTarget(this.game, this.source, this.ability.getBaseOrderId(), unit,
														targetCheckReceiver);
												if (targetCheckReceiver.isTargetable()) {
													if (this.currentUnitTarget == null) {
														this.currentUnitTarget = unit;
														this.comparisonValue = this.source.distance(unit);
													}
													else {
														final double dist = this.source.distance(unit);
														if (dist < this.comparisonValue) {
															this.currentUnitTarget = unit;
															this.comparisonValue = dist;
														}
													}
												}
												break;

						}
						if (((((Enum<?>) _sw70).name().equals("ATTACKINGALLY")) || (((Enum<?>) _sw70).name().equals("ATTACKINGENEMY"))) || ((((Enum<?>) _sw70).name().equals("ATTACKTARGETING"))) || ((((Enum<?>) _sw70).name().equals("HIGESTHP"))) || ((((Enum<?>) _sw70).name().equals("LOWESTHP"))) || ((((Enum<?>) _sw70).name().equals("NEARESTVALID"))) || ((((Enum<?>) _sw70).name().equals("NEARESTENEMY")))) {

												targetCheckReceiver.reset();
												this.ability.checkCanAutoTarget(this.game, this.source, this.ability.getBaseOrderId(), unit,
														targetCheckReceiver);
												if (targetCheckReceiver.isTargetable() && !this.game.getPlayer(this.source.getPlayerIndex())
														.hasAlliance(unit.getPlayerIndex(), CAllianceType.PASSIVE)) {
													if (this.currentUnitTarget == null) {
														this.currentUnitTarget = unit;
														this.comparisonValue = this.source.distance(unit);
													}
													else {
														final double dist = this.source.distance(unit);
														if (dist < this.comparisonValue) {
															this.currentUnitTarget = unit;
															this.comparisonValue = dist;
														}
													}
												}
												break;

						}
						if (((((Enum<?>) _sw70).name().equals("ATTACKINGALLY")) || (((Enum<?>) _sw70).name().equals("ATTACKINGENEMY"))) || ((((Enum<?>) _sw70).name().equals("ATTACKTARGETING"))) || ((((Enum<?>) _sw70).name().equals("HIGESTHP"))) || ((((Enum<?>) _sw70).name().equals("LOWESTHP"))) || ((((Enum<?>) _sw70).name().equals("NEARESTVALID"))) || ((((Enum<?>) _sw70).name().equals("NEARESTENEMY"))) || ((((Enum<?>) _sw70).name().equals("NONE")) || (((Enum<?>) _sw70).name().equals("NOTARGET"))) || !_swMatched70) {

												break;


						}
					} while (false);
				}
			}

			return false;
		}
	}
