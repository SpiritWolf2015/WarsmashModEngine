package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.condition;

import java.util.Map;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.integercallbacks.ABIntegerCallback;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABCondition;

/** 职责：按叠加类型字段的位标记判定某个 stackFlags 位是否置位。 */
public class ABConditionIsStackingFlagSet implements ABCondition {

	private ABIntegerCallback flags;
	private String flag;

	@Override
	public boolean evaluate(final CSimulation game, final CUnit caster, final Map<String, Object> localStore,
			final int castId) {
		final int stackingFlags = this.flags.callback(game, caster, localStore, castId);
		return (stackingFlags & bitFor(this.flag)) != 0;
	}

	private static int bitFor(final String flag) {
		if ("DAMAGE".equals(flag)) {
			return 1;
		}
		if ("MOVEMENT".equals(flag)) {
			return 2;
		}
		if ("ATTACKRATE".equals(flag)) {
			return 4;
		}
		if ("KILLUNIT".equals(flag)) {
			return 8;
		}
		throw new IllegalArgumentException("unknown stacking flag: " + flag);
	}
}
