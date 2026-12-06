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

public class CUnitMethodsPart1 {
	public Logger LOGGER;
	public final CUnit outer;
	public CUnitMethodsPart1(final CUnit outer, final Logger LOGGER) {
		this.outer = outer;
		this.LOGGER = LOGGER;

	}

	public boolean run(final CSimulation game) {

		for (final StateListenerUpdate update : this.outer.stateListenersUpdates) {
						{
				final Object _sw74 = update.getUpdateType();
					if ((((Enum<?>) _sw74).name().equals("ADD"))) {

										this.outer.stateNotifier.subscribe(update.listener);


					}
					else if ((((Enum<?>) _sw74).name().equals("REMOVE"))) {

										this.outer.stateNotifier.unsubscribe(update.listener);


					}
			}
		}
		this.outer.stateListenersUpdates.clear();
		if (this.outer.isDead()) {
			if (!this.outer.falseDeath) {
				final int gameTurnTick = game.getGameTurnTick();
				if (!this.outer.corpse) {
					if (this.outer.collisionRectangle != null) {
						// Moved this.outer here because doing it on "kill" was able to happen in some cases
						// while also iterating over the units that are in the collision system, and
						// then it hit the "writing while iterating" problem.
						game.getWorldCollision().removeUnit(this.outer);
					}
					if (gameTurnTick > (this.outer.deathTurnTick
							+ (int) (this.outer.unitType.getDeathTime() / WarsmashConstants.SIMULATION_STEP_TIME))) {
						this.outer.corpse = true;
						if (!this.outer.isRaisable()) {
							this.outer.boneCorpse = true;
							// start final phase immediately for "cant raise" case
						}
						if (!this.outer.unitType.isHero()) {
							if (!this.outer.isDecays()) {
								// if we dont raise AND dont decay, then now that death anim is over
								// we just delete the unit
								return true;
							}
						}
						else {
							game.heroDeathEvent(this.outer);
						}
						this.outer.deathTurnTick = gameTurnTick;
					}
				}
				else if (!this.outer.boneCorpse) {
					if (game.getGameTurnTick() > (this.outer.deathTurnTick + (int) (game.getGameplayConstants().getDecayTime()
							/ WarsmashConstants.SIMULATION_STEP_TIME))) {
						this.outer.boneCorpse = true;
						this.outer.deathTurnTick = gameTurnTick;

						if (this.outer.isRaisable()) {
							game.getWorldCollision().addUnit(this.outer);
						}
					}
				}
				else if (game.getGameTurnTick() > (this.outer.deathTurnTick
						+ (int) (this.outer.getEndingDecayTime(game) / WarsmashConstants.SIMULATION_STEP_TIME))) {
					if (this.outer.unitType.isHero()) {
						if (!this.outer.getHeroData().isAwaitingRevive()) {
							this.outer.setHidden(true);
							this.outer.getHeroData().setAwaitingRevive(true);
							game.heroDissipateEvent(this.outer);
						}
						return false;
					}
					return true;
				}
			}
		}
		else {
			if (!this.outer.paused) {
				if ((this.outer.rallyPoint != this.outer) && (this.outer.rallyPoint instanceof CUnit)
						&& ((CUnit) this.outer.rallyPoint).isDead()) {
					this.outer.setRallyPoint(this.outer);
				}
				if (this.outer.constructing) {
					if (!this.outer.constructingPaused) {
						this.outer.constructionProgress += WarsmashConstants.SIMULATION_STEP_TIME;
					}
					final int buildTime;
					final boolean upgrading = this.outer.isUpgrading();
					if (!upgrading) {
						buildTime = this.outer.unitType.getBuildTime();
						if (!this.outer.constructingPaused) {
							final float healthGain = (WarsmashConstants.SIMULATION_STEP_TIME / buildTime)
									* (this.outer.maximumLife * (1.0f - WarsmashConstants.BUILDING_CONSTRUCT_START_LIFE));
							this.outer.setLife(game, Math.min(this.outer.life + healthGain, this.outer.maximumLife));
						}
					}
					else {
						buildTime = game.getUnitData().getUnitType(this.outer.upgradeIdType).getBuildTime();
					}
					if (this.outer.constructionProgress >= buildTime) {
						this.outer.constructing = false;final CUnitUpdatePart1 _s45h5 = new CUnitUpdatePart1(this.outer, game, upgrading);
_s45h5.run();
CPlayer player = _s45h5.player;
					}
				}
				else {
					final War3ID queuedRawcode = this.outer.buildQueue[0];final CUnitUpdatePart7 _s45h = new CUnitUpdatePart7(this.outer, LOGGER, queuedRawcode, game);
_s45h.run();
GlobalScope globalScope = _s45h.globalScope;
					for (int i = this.outer.onTickTriggers.size() - 1; i >= 0; i--) {
						final Trigger trigger = this.outer.onTickTriggers.get(i);
						final TriggerExecutionScope triggerExecutionScope = CommonTriggerExecutionScope
								.unitTriggerScope(null, trigger, this.outer);
						if (trigger.evaluate(globalScope, triggerExecutionScope)) {
							trigger.execute(globalScope, triggerExecutionScope);
						}
					}
				}
			}
			else if (!this.outer.constructing) {
				// Paused units only allow passives to function. Buffs don't tick (except a few)
				// Base and bonus life/mana regen function, but regen from Str/Int doesn't
				if ((this.outer.life < this.outer.maximumLife)
						|| ((this.outer.currentLifeRegenPerTick - this.outer.lifeRegenStrengthBonus) < 0)) {
					final CRegenType lifeRegenType = this.outer.getUnitType().getLifeRegenType();
					boolean active = false;
										{
						final Object _sw72 = lifeRegenType;
							if ((((Enum<?>) _sw72).name().equals("ALWAYS"))) {

														active = true;


							}
							else if ((((Enum<?>) _sw72).name().equals("DAY"))) {

														active = game.isDay();


							}
							else if ((((Enum<?>) _sw72).name().equals("NIGHT"))) {

														active = game.isNight();


							}
							else if ((((Enum<?>) _sw72).name().equals("BLIGHT"))) {

														active = PathingFlags.isPathingFlag(game.getPathingGrid().getPathing(this.outer.getX(), this.outer.getY()),
																PathingFlags.BLIGHTED);


							}
							else {

														active = false;

							}
					}
					if (active) {
						float lifePlusRegen = (this.outer.life + this.outer.currentLifeRegenPerTick)
								- (this.outer.lifeRegenStrengthBonus * WarsmashConstants.SIMULATION_STEP_TIME);new CUnitUpdatePart5(this.outer, lifePlusRegen).run();
					}
				}
				if ((this.outer.mana < this.outer.maximumMana)
						|| ((this.outer.currentManaRegenPerTick - this.outer.manaRegenIntelligenceBonus) < 0)) {
					float manaPlusRegen = (this.outer.mana + this.outer.currentManaRegenPerTick)
							- (this.outer.manaRegenIntelligenceBonus * WarsmashConstants.SIMULATION_STEP_TIME);new CUnitUpdatePart6(this.outer, manaPlusRegen).run();
				}

				// try to remove the below line of code, once all the abilities are on tick
				// triggers and none of them just magically assume tick to be called on all
				// abilities regardless of what they are (just add this.outer stuff as global,
				// non-unit tick triggers)
				for (int i = this.outer.abilities.size() - 1; i >= 0; i--) {
					// okay if it removes self from this.outer during onTick() because of reverse
					// iteration order
					if ((this.outer.abilities.get(i) instanceof AbilityGenericSingleIconPassiveAbility)
							|| (this.outer.abilities.get(i) instanceof ABTimedTickingPausedBuff)) {
						this.outer.abilities.get(i).onTick(game, this.outer);
					}
				}
			}
		}
		return false;


	}
}
