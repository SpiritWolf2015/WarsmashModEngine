package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;

public interface CBuff extends CAliasedLevelingAbility {
	float getDurationRemaining(CSimulation game, CUnit unit);

	float getDurationMax();

	boolean isTimedLifeBar();

	/** 单位被暂停时的每步回调，默认不补偿计时；需要保持剩余时长的 buff 自行覆盖。 */
	default void onTickHeldByPause(CSimulation game, CUnit unit) {
	}

	/** 是否为增益 buff，供移植技能区分正反效果；默认按增益处理。 */
	default boolean isPositive() {
		return true;
	}

	/** 是否可被驱散，默认可驱散；引导标记类 buff 可覆盖为不可驱散。 */
	default boolean isDispellable() {
		return true;
	}
}
