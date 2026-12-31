package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser;

import java.util.Map;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABAction;

/** 职责：记录一次性动作槽执行次数与 localStore 的具名桩，避免匿名类。 */
public class RecordingABAction implements ABAction {

	private int runCount;
	private Map<String, Object> lastLocalStore;

	@Override
	public void runAction(final CSimulation game, final CUnit caster, final Map<String, Object> localStore,
			final int castId) {
		this.runCount++;
		this.lastLocalStore = localStore;
	}

	public int getRunCount() {
		return this.runCount;
	}

	public Map<String, Object> getLastLocalStore() {
		return this.lastLocalStore;
	}
}
