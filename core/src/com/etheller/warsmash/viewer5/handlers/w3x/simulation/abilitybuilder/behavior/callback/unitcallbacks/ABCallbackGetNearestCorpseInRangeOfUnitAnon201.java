package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.unitcallbacks;

import java.util.List;
import java.util.Map;
import com.badlogic.gdx.math.Rectangle;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.floatcallbacks.ABFloatCallback;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABCondition;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABLocalStoreKeys;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.iterstructs.UnitAndRange;

public class ABCallbackGetNearestCorpseInRangeOfUnitAnon201 implements CUnitEnumFunction {
	private final List<ABCondition> conditions;
	private final ABCallbackGetNearestCorpseInRangeOfUnit outer;
	private final int castId;
	private final CUnit caster;
	private final CSimulation game;
	private final Map<String, Object> localStore;
	private final CUnit originUnitTarget;
	private final Float rangeVal;
	private final UnitAndRange ur;

	public ABCallbackGetNearestCorpseInRangeOfUnitAnon201(final ABCallbackGetNearestCorpseInRangeOfUnit outer, final int castId, final CUnit caster, final CSimulation game, final Map<String, Object> localStore, final CUnit originUnitTarget, final Float rangeVal, final UnitAndRange ur, final List<ABCondition> conditions) {
		this.conditions = conditions;
		this.outer = outer;
		this.castId = castId;
		this.caster = caster;
		this.game = game;
		this.localStore = localStore;
		this.originUnitTarget = originUnitTarget;
		this.rangeVal = rangeVal;
		this.ur = ur;
	}

	@Override
	public boolean call(final CUnit enumUnit) {
				if (originUnitTarget.canReach(enumUnit, rangeVal)) {
					double dist = originUnitTarget.distance(enumUnit);
					if (this.ur.getUnit() == null || this.ur.getRange() > dist) {
						if (conditions != null) {
							boolean result = true;
							this.localStore.put(ABLocalStoreKeys.MATCHINGUNIT+castId, enumUnit);
							for (ABCondition condition : conditions) {
								result = result && condition.evaluate(this.game, this.caster, this.localStore, this.castId);
							}
							this.localStore.remove(ABLocalStoreKeys.MATCHINGUNIT+this.castId);
							if (result) {
								this.ur.setRange(dist);
								this.ur.setUnit(enumUnit);
							}
						} else {
							this.ur.setRange(dist);
							ur.setUnit(enumUnit);
						}
					}
				}
				return false;
				}
}
