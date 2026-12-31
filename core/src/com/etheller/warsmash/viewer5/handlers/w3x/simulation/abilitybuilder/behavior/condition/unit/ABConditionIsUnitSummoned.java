package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.condition.unit;

import java.util.Map;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitClassification;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.unitcallbacks.ABUnitCallback;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABCondition;

/** 职责：判定回调给出的单位是否带召唤物分类。 */
public class ABConditionIsUnitSummoned implements ABCondition {

	private ABUnitCallback unit;

	@Override
	public boolean evaluate(final CSimulation game, final CUnit caster, final Map<String, Object> localStore,
			final int castId) {
		final CUnit theUnit = this.unit.callback(game, caster, localStore, castId);
		return (theUnit != null) && theUnit.getClassifications().contains(CUnitClassification.SUMMONED);
	}
}
