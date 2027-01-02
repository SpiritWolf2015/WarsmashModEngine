package com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerUnitOrderExecutor;

/** 职责：把三档 AI 的每个决策收敛到与人类点击相同的玩家命令门。 */
public final class CMeleeAICommandPort {

	private final CSimulation game;
	private final int playerIndex;
	private final CPlayerUnitOrderExecutor executor;

	public CMeleeAICommandPort(final CSimulation game, final int playerIndex) {
		this.game = game;
		this.playerIndex = playerIndex;
		this.executor = new CPlayerUnitOrderExecutor(game, playerIndex);
	}

	public boolean issueImmediateOrder(final CUnit unit, final int abilityHandleId, final int orderId) {
		if (!isOwnUnit(unit)) {
			return false;
		}
		this.executor.issueImmediateOrder(unit.getHandleId(), abilityHandleId, orderId, false);
		return true;
	}

	public boolean issueTargetOrder(final CUnit unit, final int abilityHandleId, final int orderId,
			final CWidget target) {
		if (!isOwnUnit(unit)) {
			return false;
		}
		this.executor.issueTargetOrder(unit.getHandleId(), abilityHandleId, orderId, target.getHandleId(), false);
		return true;
	}

	public boolean issuePointOrder(final CUnit unit, final int abilityHandleId, final int orderId, final float x,
			final float y) {
		if (!isOwnUnit(unit)) {
			return false;
		}
		this.executor.issuePointOrder(unit.getHandleId(), abilityHandleId, orderId, x, y, false);
		return true;
	}

	private boolean isOwnUnit(final CUnit unit) {
		return (unit != null) && (unit.getPlayerIndex() == this.playerIndex) && !unit.isDead();
	}

	public CSimulation getGame() {
		return this.game;
	}

	public int getPlayerIndex() {
		return this.playerIndex;
	}
}
