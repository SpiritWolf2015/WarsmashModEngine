package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.integercallbacks;

import java.util.Map;
import com.badlogic.gdx.math.Rectangle;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.floatcallbacks.ABFloatCallback;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.unitcallbacks.ABUnitCallback;

public class ABCallbackCountUnitsInRangeOfUnitAnon201 implements CUnitEnumFunction {
	private final ABCallbackCountUnitsInRangeOfUnit outer;
	private int count;
	private final CUnit originUnitTarget;
	private final Float rangeVal;

	public ABCallbackCountUnitsInRangeOfUnitAnon201(final ABCallbackCountUnitsInRangeOfUnit outer, final int count, final CUnit originUnitTarget, final Float rangeVal) {
		this.outer = outer;
		this.count = count;
		this.originUnitTarget = originUnitTarget;
		this.rangeVal = rangeVal;
	}

	@Override
	public boolean call(final CUnit enumUnit) {
				if (this.originUnitTarget.canReach(enumUnit, rangeVal)) {
					count++;
				}
				return false;
				}
}
