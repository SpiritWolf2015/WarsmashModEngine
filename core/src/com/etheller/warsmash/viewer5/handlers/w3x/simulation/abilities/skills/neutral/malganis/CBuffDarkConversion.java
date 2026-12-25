package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.malganis;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.util.CBuffTimed;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CEffectType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.StateModBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.StateModBuffType;

/** 职责：黑暗转化的定时 buff，定身目标并在时限到达后把单位改为新类型；省略原版的召唤事件与暂停计时补偿。 */
public class CBuffDarkConversion extends CBuffTimed {
	private final StateModBuff stunBuff = new StateModBuff(StateModBuffType.STUN, 1);
	private final float duration;
	private final War3ID convertedUnitId;
	private int convertTick;

	public CBuffDarkConversion(final int handleId, final War3ID alias, final float duration,
			final War3ID convertedUnitId) {
		super(handleId, alias, alias, duration);
		this.duration = duration;
		this.convertedUnitId = convertedUnitId;
	}

	@Override
	protected void onBuffAdd(final CSimulation game, final CUnit unit) {
		this.convertTick = game.getGameTurnTick() + (int) (this.duration / WarsmashConstants.SIMULATION_STEP_TIME);
		unit.addStateModBuff(this.stunBuff);
		unit.computeUnitState(game, StateModBuffType.STUN);
	}

	/** 时限到达且目标存活时把单位改为新类型；本项目无召唤事件与暂停补偿，属近似移植。 */
	@Override
	protected void onBuffRemove(final CSimulation game, final CUnit unit) {
		final CUnitType newType = game.getUnitData().getUnitType(this.convertedUnitId);
		if (!unit.isDead() && (game.getGameTurnTick() >= this.convertTick) && (newType != null)) {
			unit.setTypeId(game, this.convertedUnitId, true);
			game.createTemporarySpellEffectOnUnit(unit, getAlias(), CEffectType.EFFECT);
		}
		unit.removeStateModBuff(this.stunBuff);
		unit.computeUnitState(game, StateModBuffType.STUN);
	}

	@Override
	public boolean isTimedLifeBar() {
		return false;
	}
}
