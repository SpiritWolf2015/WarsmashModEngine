package com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai;

import java.util.List;
import java.util.Random;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityAttack;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.harvest.CAbilityHarvest;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.mine.CAbilityGoldMine;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.ability.CAbilityAbilityBuilderGenericActive;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CAbstractRangedBehavior;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehavior;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CRace;

/** 职责：组合档位、端口与决策分层的 AI 玩家控制器，不抽取播种随机流。 */
public final class CMeleeAIPlayer {

	private final int playerIndex;
	private final CMeleeAIDifficultyProfile profile;
	private final CMeleeAIRacePort port;
	private final CMeleeAIDecision decision;
	private final CMeleeAIWorkerManager workerManager;
	private final CMeleeAIBuildPlanner buildPlanner;
	private final CMeleeAIMidGamePlanner midGame;
	private CMeleeAIBuildOrder buildOrder;
	private int decisions;

	public CMeleeAIPlayer(final int playerIndex, final AIDifficulty difficulty) {
		this.playerIndex = playerIndex;
		this.profile = new CMeleeAIDifficultyProfile(difficulty);
		this.port = CMeleeAIRacePort.forRace(new CRace(1));
		this.decision = new CMeleeAIDecision(this.profile);
		this.workerManager = new CMeleeAIWorkerManager();
		this.buildPlanner = new CMeleeAIBuildPlanner(this.workerManager);
		this.midGame = new CMeleeAIMidGamePlanner(this.buildPlanner, this.workerManager);
		this.decisions = 0;
	}

	public boolean onTick(final int gameTurnTick, final Random seededRandom) {
		final boolean run = this.decision.shouldRunBuildPass(gameTurnTick)
				|| this.decision.shouldRunArmyPass(gameTurnTick)
				|| this.decision.shouldRunCastPass(gameTurnTick);
		if (run) {
			this.decisions++;
		}
		return run;
	}

	public int getPlayerIndex() {
		return this.playerIndex;
	}

	public CMeleeAIDifficultyProfile getProfile() {
		return this.profile;
	}

	public CMeleeAIRacePort getPort() {
		return this.port;
	}

	public CMeleeAIDecision getDecision() {
		return this.decision;
	}

	/** 由 CSimulation.update() 在 20 Hz 固定步长内驱动，命令一律经共用命令门。 */
	public boolean tick(final int gameTurnTick, final List<CUnit> units, final CMeleeAICommandPort port) {
		final boolean buildPass = this.decision.shouldRunBuildPass(gameTurnTick);
		final boolean armyPass = this.decision.shouldRunArmyPass(gameTurnTick);
		final boolean castPass = this.decision.shouldRunCastPass(gameTurnTick);
		final boolean run = buildPass || armyPass || castPass;
		if (run) {
			this.decisions++;
		}
		if (run) {
			final CSimulation simulation = port.getGame();
			final CMeleeAIBuildOrder order = resolveBuildOrder(simulation);
			this.workerManager.assignWorkers(simulation, units, this.playerIndex, order, port);
			this.buildPlanner.runDevelopment(simulation, units, this.playerIndex, order, port, gameTurnTick);
			this.midGame.runMidGame(simulation, units, this.playerIndex, order, port, gameTurnTick);
		}
		if (armyPass) {
			runArmyPass(units, port);
		}
		if (castPass) {
			runCastPass(units, port);
		}
		return run;
	}

	private CMeleeAIBuildOrder resolveBuildOrder(final CSimulation simulation) {
		if (this.buildOrder == null) {
			if (simulation == null) {
				return CMeleeAIBuildOrder.forRace(1);
			}
			this.buildOrder = CMeleeAIBuildOrder.forRace(simulation.getPlayer(this.playerIndex).getRace().getId());
		}
		return this.buildOrder;
	}

	void runArmyPass(final List<CUnit> units, final CMeleeAICommandPort port) {
		for (final CUnit unit : units) {
			if ((unit.getPlayerIndex() != this.playerIndex) || unit.isDead() || unit.isBuilding()
					|| (findHarvestAbility(unit) != null)) {
				continue;
			}
			final int attackHandleId = findAttackAbilityHandle(unit);
			if (attackHandleId == 0) {
				continue;
			}
			final CUnit enemy = nearestEnemy(units, unit);
			if ((enemy != null) && !isAlreadyAttacking(unit, enemy)) {
				port.issueTargetOrder(unit, attackHandleId, OrderIds.attack, enemy);
			}
		}
	}

	private int findAttackAbilityHandle(final CUnit unit) {
		for (final CAbility ability : unit.getAbilities()) {
			if (ability instanceof CAbilityAttack) {
				return ability.getHandleId();
			}
		}
		return 0;
	}

	private boolean isAlreadyAttacking(final CUnit unit, final CUnit target) {
		final CBehavior behavior = unit.getCurrentBehavior();
		if (behavior instanceof CAbstractRangedBehavior) {
			return ((CAbstractRangedBehavior) behavior).getTarget() == target;
		}
		return false;
	}

	void runHarvestPass(final List<CUnit> units, final CMeleeAICommandPort port) {
		final CMeleeAIBuildOrder order = resolveBuildOrder(port.getGame());
		this.workerManager.assignWorkers(port.getGame(), units, this.playerIndex, order, port);
	}

	CAbilityHarvest findHarvestAbility(final CUnit unit) {
		return this.workerManager.findHarvestAbility(unit);
	}

	CUnit nearestGoldMine(final List<CUnit> units) {
		return this.workerManager.nearestGoldMine(units, ownCenterX(units), ownCenterY(units));
	}

	void runCastPass(final List<CUnit> units, final CMeleeAICommandPort port) {
		for (final CUnit unit : units) {
			if ((unit.getPlayerIndex() != this.playerIndex) || unit.isDead()
					|| (findHarvestAbility(unit) != null)) {
				continue;
			}
			for (final CAbility ability : unit.getAbilities()) {
				if (!(ability instanceof CAbilityAbilityBuilderGenericActive)) {
					continue;
				}
				final int orderId = ((CAbilityAbilityBuilderGenericActive) ability).getBaseOrderId();
				if (orderId == 0) {
					continue;
				}
				final CUnit enemy = nearestEnemy(units, unit);
				if (enemy != null) {
					port.issueTargetOrder(unit, ability.getHandleId(), orderId, enemy);
				} else {
					port.issueImmediateOrder(unit, ability.getHandleId(), orderId);
				}
				break;
			}
		}
	}

	CUnit nearestEnemy(final List<CUnit> units, final CUnit from) {
		CUnit nearest = null;
		double bestDistance = Double.MAX_VALUE;
		for (final CUnit candidate : units) {
			if ((candidate.getPlayerIndex() == this.playerIndex) || candidate.isDead()
					|| (findHarvestAbility(candidate) != null)) {
				continue;
			}
			boolean minable = false;
			for (final CAbility ability : candidate.getAbilities()) {
				if (ability instanceof CAbilityGoldMine) {
					minable = true;
					break;
				}
			}
			if (minable) {
				continue;
			}
			final double distance = from.distanceSquaredNoCollision(candidate.getX(), candidate.getY());
			if (distance < bestDistance) {
				bestDistance = distance;
				nearest = candidate;
			}
		}
		return nearest;
	}

	float ownCenterX(final List<CUnit> units) {
		float total = 0;
		int count = 0;
		for (final CUnit unit : units) {
			if (unit.getPlayerIndex() == this.playerIndex) {
				total += unit.getX();
				count++;
			}
		}
		return count == 0 ? 0 : total / count;
	}

	float ownCenterY(final List<CUnit> units) {
		float total = 0;
		int count = 0;
		for (final CUnit unit : units) {
			if (unit.getPlayerIndex() == this.playerIndex) {
				total += unit.getY();
				count++;
			}
		}
		return count == 0 ? 0 : total / count;
	}

	public int getDecisions() {
		return this.decisions;
	}
}
