package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.orc.shadowhunter;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.util.CBuffTimed;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.timers.CTimer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.StateModBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.StateModBuffType;

/** 职责：巫毒狂舞的标记 buff，保护态给单位无敌状态，施法者态仅标记引导；单位离开范围后延时移除。 */
public class CBuffBigBadVoodoo extends CBuffTimed {
	private static final int LINGER_TICKS = CTimer.wholeSteps(0.8f);
	private final StateModBuff invulnerableBuff;
	private int lingerEndTick;

	public CBuffBigBadVoodoo(final int handleId, final War3ID alias, final boolean protecting) {
		super(handleId, alias, alias, 0);
		this.invulnerableBuff = protecting ? new StateModBuff(StateModBuffType.INVULNERABLE, 1) : null;
	}

	/** 保护态才真正挂无敌状态，施法者态只作为引导标记。 */
	@Override
	protected void onBuffAdd(final CSimulation game, final CUnit unit) {
		if (this.invulnerableBuff != null) {
			unit.addStateModBuff(this.invulnerableBuff);
			unit.computeUnitState(game, StateModBuffType.INVULNERABLE);
		}
	}

	@Override
	protected void onBuffRemove(final CSimulation game, final CUnit unit) {
		if (this.invulnerableBuff != null) {
			unit.removeStateModBuff(this.invulnerableBuff);
			unit.computeUnitState(game, StateModBuffType.INVULNERABLE);
		}
	}

	public void startLinger(final CSimulation game) {
		if (this.lingerEndTick == 0) {
			this.lingerEndTick = game.getGameTurnTick() + LINGER_TICKS;
		}
	}

	public void stopLinger() {
		this.lingerEndTick = 0;
	}

	/** 覆盖定时过期逻辑，改为按离开范围后的延时 tick 移除，保持引导技能的时序口径。 */
	@Override
	public void onTick(final CSimulation game, final CUnit unit) {
		if ((this.lingerEndTick != 0) && (game.getGameTurnTick() >= this.lingerEndTick)) {
			unit.remove(game, this);
		}
	}

	@Override
	public boolean isTimedLifeBar() {
		return false;
	}
}
