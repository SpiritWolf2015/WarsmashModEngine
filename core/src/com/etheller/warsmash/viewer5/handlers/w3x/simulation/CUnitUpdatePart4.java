package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingFlags;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.BehaviorTargetUnitVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CRegenType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CAllianceType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayer;
import org.apache.logging.log4j.Logger;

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
						// 队列前进一步
						if (this.outer.queuedUnitFoodPaid) {
							this.outer.constructionProgress += WarsmashConstants.SIMULATION_STEP_TIME;
						} else {
							if (this.outer.buildQueueTypes[0] == QueueItemType.UNIT) {
								player = game.getPlayer(this.outer.playerIndex);
								trainedUnitType = game.getUnitData().getUnitType(queuedRawcode);
								if (trainedUnitType.getFoodUsed() != 0) {
									final int newFoodUsed = player.getFoodUsed() + trainedUnitType.getFoodUsed();
									if (newFoodUsed <= player.getFoodCap()) {
										player.setFoodUsed(newFoodUsed);
										this.outer.queuedUnitFoodPaid = true;
									}
								} else {
									this.outer.queuedUnitFoodPaid = true;
								}
							} else if (this.outer.buildQueueTypes[0] == QueueItemType.SACRIFICE) {
								this.outer.queuedUnitFoodPaid = true;
							} else if (this.outer.buildQueueTypes[0] == QueueItemType.HERO_REVIVE) {
								player = game.getPlayer(this.outer.playerIndex);
								trainedUnitType = game.getUnit(queuedRawcode.getValue()).getUnitType();
								final int newFoodUsed = player.getFoodUsed() + trainedUnitType.getFoodUsed();
								if (newFoodUsed <= player.getFoodCap()) {
									player.setFoodUsed(newFoodUsed);
									this.outer.queuedUnitFoodPaid = true;
								}
							} else {
								this.outer.queuedUnitFoodPaid = true;
								LOGGER.error("Unpaid food for non unit queue item ???? Attempting to correct this.outer by setting paid=true");
							}
						}
						if (this.outer.buildQueueTypes[0] == QueueItemType.UNIT) {
							trainedUnitType = game.getUnitData().getUnitType(queuedRawcode);
							if (this.outer.constructionProgress >= trainedUnitType.getBuildTime()) {
								this.outer.constructionProgress = 0;
								final CUnit trainedUnit = game.createUnit(queuedRawcode, this.outer.playerIndex, this.outer.getX(),
										this.outer.getY(), game.getGameplayConstants().getBuildingAngle());
								// 不要给玩家重复计入两次人口占用
								trainedUnit.setFoodUsed(trainedUnitType.getFoodUsed());
								player = game.getPlayer(this.outer.playerIndex);
								player.setUnitFoodMade(trainedUnit, trainedUnitType.getFoodMade());
								player.removeTechtreeInProgress(queuedRawcode);
								player.addTechtreeUnlocked(game, queuedRawcode);
								this.outer.fireTrainFinishEvents(game, trainedUnit);
								// 把训练出的单位从自身周围推开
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
						} else if (this.outer.buildQueueTypes[0] == QueueItemType.SACRIFICE) {
							trainedUnitType = game.getUnitData().getUnitType(queuedRawcode);
							if (this.outer.constructionProgress >= trainedUnitType.getBuildTime()) {
								this.outer.constructionProgress = 0;
								new CUnitUpdatePart3(this.outer, trainedUnitType, game, queuedRawcode).run();
							}
						} else if (this.outer.buildQueueTypes[0] == QueueItemType.HERO_REVIVE) {
							final CUnit revivingHero = game.getUnit(queuedRawcode.getValue());
							trainedUnitType = revivingHero.getUnitType();
							final CGameplayConstants gameplayConstants = game.getGameplayConstants();
							if (this.outer.constructionProgress >= gameplayConstants.getHeroReviveTime(
									trainedUnitType.getBuildTime(), revivingHero.getHeroData().getHeroLevel())) {
								this.outer.constructionProgress = 0;
								new CUnitUpdatePart2(this.outer, trainedUnitType, revivingHero, game, gameplayConstants).run();
							}
						} else if (this.outer.buildQueueTypes[0] == QueueItemType.RESEARCH) {
							final CUpgradeType upgradeType = game.getUpgradeData().getType(queuedRawcode);
							// 待办：下面的 "getBuildTime" 计算大概更适合
							// 缓存起来以提升性能，因为我们处在 update 方法里。
							// 不过也许并无影响。
							player = game.getPlayer(this.outer.playerIndex);
							final int techtreeUnlocked = player.getTechtreeUnlocked(queuedRawcode);
							if (this.outer.constructionProgress >= upgradeType.getBuildTime(techtreeUnlocked)) {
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
						boolean active = false; {

							final Object _sw73 = lifeRegenType;
								if ((((Enum<?>) _sw73).name().equals("ALWAYS"))) {

																active = true;


								} else if ((((Enum<?>) _sw73).name().equals("DAY"))) {

																active = game.isDay();


								} else if ((((Enum<?>) _sw73).name().equals("NIGHT"))) {

																active = game.isNight();


								} else if ((((Enum<?>) _sw73).name().equals("BLIGHT"))) {

								active = PathingFlags.isPathingFlag(game.getPathingGrid().getPathing(this.outer.getX(), this.outer.getY()),
																		PathingFlags.BLIGHTED);


								} else {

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
						} else {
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
						} else {
							if (this.outer.attackFogMod.getPlayerIndex() != this.outer.playerIndex) {
								game.getPlayer(this.outer.attackFogMod.getPlayerIndex()).removeFogModifer(game,
										this.outer.attackFogMod);
								this.outer.attackFogMod.setPlayerIndex(this.outer.playerIndex);
							}
						}

						this.outer.beginBehavior(game, this.outer.currentBehavior.update(game));
					} else {
						// 检查是否自动获取目标
						this.outer.autoAcquireTargets(game, this.outer.moveDisabled);
					}
//					for (CAbility ability : new ArrayList<>(this.outer.abilities)) {
//						ability.onTick(game, this.outer);
//					}
					for (int i = this.outer.abilities.size() - 1; i >= 0; i--) {
						// okay if it removes self from this.outer during onTick() because of reverse
						// 迭代顺序
						this.outer.abilities.get(i).onTick(game, this.outer);
					}
					globalScope = game.getGlobalScope();
	}
}
