package com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai;

import java.util.List;
import java.util.Random;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.harvest.CAbilityHarvest;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.mine.CAbilityGoldMine;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.ability.CAbilityAbilityBuilderGenericActive;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.harvest.CBehaviorHarvest;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.harvest.CBehaviorReturnResources;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CRace;

/** 职责：组合档位、端口与决策分层的 AI 玩家控制器，不抽取播种随机流。 */
public final class CMeleeAIPlayer {

	private final int playerIndex;
	private final CMeleeAIDifficultyProfile profile;
	private final CMeleeAIRacePort port;
	private final CMeleeAIDecision decision;
	private int decisions;

	public CMeleeAIPlayer(final int playerIndex, final AIDifficulty difficulty) {
		this.playerIndex = playerIndex;
		this.profile = new CMeleeAIDifficultyProfile(difficulty);
		this.port = CMeleeAIRacePort.forRace(new CRace(1));
		this.decision = new CMeleeAIDecision(this.profile);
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
			runHarvestPass(units, port);
		}
		if (armyPass) {
			runArmyPass(units, port);
		}
		if (castPass) {
			runCastPass(units, port);
		}
		return run;
	}

	void runArmyPass(final List<CUnit> units, final CMeleeAICommandPort port) {
		for (final CUnit unit : units) {
			if ((unit.getPlayerIndex() != this.playerIndex) || unit.isDead() || unit.isBuilding()
					|| (findHarvestAbility(unit) != null)) {
				continue;
			}
			final CUnit enemy = nearestEnemy(units, unit);
			if (enemy != null) {
				port.issueTargetOrder(unit, 0, OrderIds.attack, enemy);
			}
		}
	}

	void runHarvestPass(final List<CUnit> units, final CMeleeAICommandPort port) {
		final CUnit mine = nearestGoldMine(units);
		if (mine == null) {
			return;
		}
		for (final CUnit unit : units) {
			if ((unit.getPlayerIndex() != this.playerIndex) || unit.isDead() || unit.isBuilding()) {
				continue;
			}
			final CAbilityHarvest harvest = findHarvestAbility(unit);
			if (harvest == null) {
				continue;
			}
			if (harvest.getCarriedResourceAmount() > 0) {
				if (!(unit.getCurrentBehavior() instanceof CBehaviorReturnResources)) {
					port.issueImmediateOrder(unit, harvest.getHandleId(), harvest.getBaseOrderId());
				}
			} else if (!(unit.getCurrentBehavior() instanceof CBehaviorHarvest)) {
				port.issueTargetOrder(unit, harvest.getHandleId(), harvest.getBaseOrderId(), mine);
			}
		}
	}

	CAbilityHarvest findHarvestAbility(final CUnit unit) {
		for (final CAbility ability : unit.getAbilities()) {
			if (ability instanceof CAbilityHarvest) {
				return (CAbilityHarvest) ability;
			}
		}
		return null;
	}

	CUnit nearestGoldMine(final List<CUnit> units) {
		final float cx = ownCenterX(units);
		final float cy = ownCenterY(units);
		CUnit nearest = null;
		double bestDistance = Double.MAX_VALUE;
		for (final CUnit candidate : units) {
			if (candidate.isDead()) {
				continue;
			}
			for (final CAbility ability : candidate.getAbilities()) {
				if ((ability instanceof CAbilityGoldMine) && (((CAbilityGoldMine) ability).getGold() > 0)) {
					final double dx = candidate.getX() - cx;
					final double dy = candidate.getY() - cy;
					final double distance = (dx * dx) + (dy * dy);
					if (distance < bestDistance) {
						bestDistance = distance;
						nearest = candidate;
					}
					break;
				}
			}
		}
		return nearest;
	}

	void runCastPass(final List<CUnit> units, final CMeleeAICommandPort port) {
		for (final CUnit unit : units) {
			if ((unit.getPlayerIndex() != this.playerIndex) || unit.isDead()) {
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
