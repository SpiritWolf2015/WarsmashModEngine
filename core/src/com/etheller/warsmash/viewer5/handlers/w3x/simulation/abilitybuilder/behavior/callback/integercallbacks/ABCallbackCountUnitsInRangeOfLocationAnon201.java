package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.integercallbacks;

import java.util.Map;
import com.badlogic.gdx.math.Rectangle;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityPointTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.floatcallbacks.ABFloatCallback;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.locationcallbacks.ABLocationCallback;

public class ABCallbackCountUnitsInRangeOfLocationAnon201 implements CUnitEnumFunction {
	private final ABCallbackCountUnitsInRangeOfLocation outer;
	private int count;
	private final AbilityPointTarget origin;
	private final Float rangeVal;

	public ABCallbackCountUnitsInRangeOfLocationAnon201(final ABCallbackCountUnitsInRangeOfLocation outer, final int count, final AbilityPointTarget origin, final Float rangeVal) {
		this.outer = outer;
		this.count = count;
		this.origin = origin;
		this.rangeVal = rangeVal;
	}

	@Override
	public boolean call(final CUnit enumUnit) {
				if (enumUnit.canReach(origin, rangeVal)) {
					count++;
				}
				return false;
				}
}
