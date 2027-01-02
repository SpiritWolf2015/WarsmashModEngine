package com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai;

import java.util.Random;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.ability.CAbilityAbilityBuilderGenericActive;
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
	public boolean tick(final CSimulation game, final CMeleeAICommandPort port, final Random seededRandom) {
		final int gameTurnTick = game.getGameTurnTick();
		final boolean buildPass = this.decision.shouldRunBuildPass(gameTurnTick);
		final boolean armyPass = this.decision.shouldRunArmyPass(gameTurnTick);
		final boolean castPass = this.decision.shouldRunCastPass(gameTurnTick);
		final boolean run = buildPass || armyPass || castPass;
		if (run) {
			this.decisions++;
		}
		if (armyPass) {
			runArmyPass(game, port);
		}
		if (castPass) {
			runCastPass(game, port);
		}
		return run;
	}

	private void runArmyPass(final CSimulation game, final CMeleeAICommandPort port) {
		for (final CUnit unit : game.getUnits()) {
			if ((unit.getPlayerIndex() != this.playerIndex) || unit.isDead() || unit.isBuilding()) {
				continue;
			}
			final CUnit enemy = nearestEnemy(game, unit);
			if (enemy != null) {
				port.issueTargetOrder(unit, 0, OrderIds.attack, enemy);
			} else {
				port.issuePointOrder(unit, 0, OrderIds.move, ownCenterX(game), ownCenterY(game));
			}
		}
	}

	private void runCastPass(final CSimulation game, final CMeleeAICommandPort port) {
		for (final CUnit unit : game.getUnits()) {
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
				final CUnit enemy = nearestEnemy(game, unit);
				if (enemy != null) {
					port.issueTargetOrder(unit, ability.getHandleId(), orderId, enemy);
				} else {
					port.issueImmediateOrder(unit, ability.getHandleId(), orderId);
				}
				break;
			}
		}
	}

	private CUnit nearestEnemy(final CSimulation game, final CUnit from) {
		CUnit nearest = null;
		double bestDistance = Double.MAX_VALUE;
		for (final CUnit candidate : game.getUnits()) {
			if ((candidate.getPlayerIndex() == this.playerIndex) || candidate.isDead()) {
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

	private float ownCenterX(final CSimulation game) {
		float total = 0;
		int count = 0;
		for (final CUnit unit : game.getUnits()) {
			if (unit.getPlayerIndex() == this.playerIndex) {
				total += unit.getX();
				count++;
			}
		}
		return count == 0 ? 0 : total / count;
	}

	private float ownCenterY(final CSimulation game) {
		float total = 0;
		int count = 0;
		for (final CUnit unit : game.getUnits()) {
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
