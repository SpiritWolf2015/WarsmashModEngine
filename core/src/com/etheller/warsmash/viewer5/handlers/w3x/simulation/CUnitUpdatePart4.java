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

public class CUnitUpdatePart4 {
	public CSimulation game;
	public Logger LOGGER;
	public War3ID queuedRawcode;
	public GlobalScope globalScope;
	public CUnitType trainedUnitType;
	public CPlayer player;
	public final CUnit outer;
	public CUnitUpdatePart4(final CUnit outer, final CSimulation game, final Logger LOGGER, final War3ID queuedRawcode) {
		this.outer = outer;
		this.game = game;
		this.LOGGER = LOGGER;
		this.queuedRawcode = queuedRawcode;

	}

	public void run() {

					if (queuedRawcode != null) {
						// queue step forward
						if (this.outer.queuedUnitFoodPaid) {
							this.outer.constructionProgress += WarsmashConstants.SIMULATION_STEP_TIME;
						}
						else {
							if (this.outer.buildQueueTypes[0] == QueueItemType.UNIT) {
								player = game.getPlayer(this.outer.playerIndex);
								trainedUnitType = game.getUnitData().getUnitType(queuedRawcode);
								if (trainedUnitType.getFoodUsed() != 0) {
									final int newFoodUsed = player.getFoodUsed() + trainedUnitType.getFoodUsed();
									if (newFoodUsed <= player.getFoodCap()) {
										player.setFoodUsed(newFoodUsed);
										this.outer.queuedUnitFoodPaid = true;
									}
								}
								else {
									this.outer.queuedUnitFoodPaid = true;
								}
							}
							else if (this.outer.buildQueueTypes[0] == QueueItemType.SACRIFICE) {
								this.outer.queuedUnitFoodPaid = true;
							}
							else if (this.outer.buildQueueTypes[0] == QueueItemType.HERO_REVIVE) {
								player = game.getPlayer(this.outer.playerIndex);
								trainedUnitType = game.getUnit(queuedRawcode.getValue()).getUnitType();
								final int newFoodUsed = player.getFoodUsed() + trainedUnitType.getFoodUsed();
								if (newFoodUsed <= player.getFoodCap()) {
									player.setFoodUsed(newFoodUsed);
									this.outer.queuedUnitFoodPaid = true;
								}
							}
							else {
								this.outer.queuedUnitFoodPaid = true;
								LOGGER.error(
										"Unpaid food for non unit queue item ???? Attempting to correct this.outer by setting paid=true");
							}
						}
						if (this.outer.buildQueueTypes[0] == QueueItemType.UNIT) {
							trainedUnitType = game.getUnitData().getUnitType(queuedRawcode);
							if (this.outer.constructionProgress >= trainedUnitType.getBuildTime()) {
								this.outer.constructionProgress = 0;
								final CUnit trainedUnit = game.createUnit(queuedRawcode, this.outer.playerIndex, this.outer.getX(),
										this.outer.getY(), game.getGameplayConstants().getBuildingAngle());
								// dont add food cost to player 2x
								trainedUnit.setFoodUsed(trainedUnitType.getFoodUsed());
								player = game.getPlayer(this.outer.playerIndex);
								player.setUnitFoodMade(trainedUnit, trainedUnitType.getFoodMade());
								player.removeTechtreeInProgress(queuedRawcode);
								player.addTechtreeUnlocked(game, queuedRawcode);
								this.outer.fireTrainFinishEvents(game, trainedUnit);
								// nudge the trained unit out around us
								trainedUnit.nudgeAround(game, this.outer);
								game.unitTrainedEvent(this.outer, trainedUnit);
								if (this.outer.rallyPoint != null) {
									final int rallyOrderId = OrderIds.smart;
									this.outer.rallyPoint.visit(UseAbilityOnTargetByIdVisitor.INSTANCE.reset(game,
											trainedUnit, rallyOrderId));
								}
								for (int i = 0; i < (this.outer.buildQueue.length - 1); i++) {
									this.outer.setBuildQueueItem(game, i, this.outer.buildQueue[i + 1], this.outer.buildQueueTypes[i + 1]);
								}
								this.outer.setBuildQueueItem(game, this.outer.buildQueue.length - 1, null, null);
								this.outer.stateNotifier.queueChanged();
							}
						}
						else if (this.outer.buildQueueTypes[0] == QueueItemType.SACRIFICE) {
							trainedUnitType = game.getUnitData().getUnitType(queuedRawcode);
							if (this.outer.constructionProgress >= trainedUnitType.getBuildTime()) {
								this.outer.constructionProgress = 0;new CUnitUpdatePart3(this.outer, trainedUnitType, game, queuedRawcode).run();
							}
						}
						else if (this.outer.buildQueueTypes[0] == QueueItemType.HERO_REVIVE) {
							final CUnit revivingHero = game.getUnit(queuedRawcode.getValue());
							trainedUnitType = revivingHero.getUnitType();
							final CGameplayConstants gameplayConstants = game.getGameplayConstants();
							if (this.outer.constructionProgress >= gameplayConstants.getHeroReviveTime(
									trainedUnitType.getBuildTime(), revivingHero.getHeroData().getHeroLevel())) {
								this.outer.constructionProgress = 0;new CUnitUpdatePart2(this.outer, trainedUnitType, revivingHero, game, gameplayConstants).run();
							}
						}
						else if (this.outer.buildQueueTypes[0] == QueueItemType.RESEARCH) {
							final CUpgradeType trainedUnitType = game.getUpgradeData().getType(queuedRawcode);
							// TODO the "getBuildTime" math below probably would be better served to have
							// been cached, for performance, since we are in the update method. But maybe it
							// doens't matter.
							player = game.getPlayer(this.outer.playerIndex);
							final int techtreeUnlocked = player.getTechtreeUnlocked(queuedRawcode);
							if (this.outer.constructionProgress >= trainedUnitType.getBuildTime(techtreeUnlocked)) {
								this.outer.constructionProgress = 0;
								for (int i = 0; i < (this.outer.buildQueue.length - 1); i++) {
									this.outer.setBuildQueueItem(game, i, this.outer.buildQueue[i + 1], this.outer.buildQueueTypes[i + 1]);
								}
								this.outer.setBuildQueueItem(game, this.outer.buildQueue.length - 1, null, null);
								player.removeTechtreeInProgress(queuedRawcode);
								player.addTechResearched(game, queuedRawcode, 1);
								this.outer.fireResearchFinishEvents(game, queuedRawcode);
								game.researchFinishEvent(this.outer, queuedRawcode,
										player.getTechtreeUnlocked(queuedRawcode));
								this.outer.stateNotifier.queueChanged();
							}
						}
					}
					if ((this.outer.life < this.outer.maximumLife) || (this.outer.currentLifeRegenPerTick < 0)) {
						final CRegenType lifeRegenType = this.outer.getUnitType().getLifeRegenType();
						boolean active = false;
												{
							final Object _sw73 = lifeRegenType;
								if ((((Enum<?>) _sw73).name().equals("ALWAYS"))) {

																active = true;


								}
								else if ((((Enum<?>) _sw73).name().equals("DAY"))) {

																active = game.isDay();


								}
								else if ((((Enum<?>) _sw73).name().equals("NIGHT"))) {

																active = game.isNight();


								}
								else if ((((Enum<?>) _sw73).name().equals("BLIGHT"))) {

																active = PathingFlags.isPathingFlag(game.getPathingGrid().getPathing(this.outer.getX(), this.outer.getY()),
																		PathingFlags.BLIGHTED);


								}
								else {

																active = false;

								}
						}
						if (active) {
							float lifePlusRegen = this.outer.life + this.outer.currentLifeRegenPerTick;
							if (lifePlusRegen > this.outer.maximumLife) {
								lifePlusRegen = this.outer.maximumLife;
							}
							this.outer.life = lifePlusRegen;
							this.outer.stateNotifier.lifeChanged();
						}
						else {
							float lifePlusRegen = (this.outer.life + this.outer.currentLifeRegenPerTick)
									- this.outer.baseLifeRegenPerTick;
							if (lifePlusRegen > this.outer.maximumLife) {
								lifePlusRegen = this.outer.maximumLife;
							}
							this.outer.life = lifePlusRegen;
							this.outer.stateNotifier.lifeChanged();
						}
					}
					if ((this.outer.mana < this.outer.maximumMana) || (this.outer.currentManaRegenPerTick < 0)) {
						float manaPlusRegen = this.outer.mana + this.outer.currentManaRegenPerTick;
						if (manaPlusRegen > this.outer.maximumMana) {
							manaPlusRegen = this.outer.maximumMana;
						}
						this.outer.mana = Math.max(manaPlusRegen, 0);
						this.outer.stateNotifier.manaChanged();
					}
					if (this.outer.currentBehavior != null) {
						final CUnit target = this.outer.currentBehavior.visit(BehaviorTargetUnitVisitor.INSTANCE);
						if ((target != null) && !game.getPlayer(this.outer.playerIndex).hasAlliance(target.getPlayerIndex(),
								CAllianceType.SHARED_VISION)) {
							if (this.outer.attackFogMod.getPlayerIndex() != target.getPlayerIndex()) {
								game.getPlayer(this.outer.attackFogMod.getPlayerIndex()).removeFogModifer(game,
										this.outer.attackFogMod);
								this.outer.attackFogMod.setPlayerIndex(target.getPlayerIndex());
								game.getPlayer(target.getPlayerIndex()).addFogModifer(game, this.outer.attackFogMod, false);
							}
						}
						else {
							if (this.outer.attackFogMod.getPlayerIndex() != this.outer.playerIndex) {
								game.getPlayer(this.outer.attackFogMod.getPlayerIndex()).removeFogModifer(game,
										this.outer.attackFogMod);
								this.outer.attackFogMod.setPlayerIndex(this.outer.playerIndex);
							}
						}

						this.outer.beginBehavior(game, this.outer.currentBehavior.update(game));
					}
					else {
						// check to auto acquire targets
						this.outer.autoAcquireTargets(game, this.outer.moveDisabled);
					}
//					for (CAbility ability : new ArrayList<>(this.outer.abilities)) {
//						ability.onTick(game, this.outer);
//					}
					for (int i = this.outer.abilities.size() - 1; i >= 0; i--) {
						// okay if it removes self from this.outer during onTick() because of reverse
						// iteration order
						this.outer.abilities.get(i).onTick(game, this.outer);
					}
					globalScope = game.getGlobalScope();
	}
}
