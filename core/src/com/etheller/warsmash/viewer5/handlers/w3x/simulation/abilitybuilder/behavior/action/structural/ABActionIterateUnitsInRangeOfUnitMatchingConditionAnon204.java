package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.structural;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.badlogic.gdx.math.Rectangle;
import com.etheller.warsmash.parsers.jass.JassTextGenerator;
import com.etheller.warsmash.parsers.jass.JassTextGeneratorCallStmt;
import com.etheller.warsmash.parsers.jass.JassTextGeneratorStmt;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.floatcallbacks.ABFloatCallback;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.unitcallbacks.ABUnitCallback;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABAction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABCondition;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABLocalStoreKeys;

public class ABActionIterateUnitsInRangeOfUnitMatchingConditionAnon204 implements CUnitEnumFunction {
	private final ABActionIterateUnitsInRangeOfUnitMatchingCondition outer;
	private final int castId;
	private final CUnit caster;
	private final CSimulation game;
	private final Map<String, Object> localStore;
	private final CUnit originUnitTarget;
	private final Float rangeVal;

	public ABActionIterateUnitsInRangeOfUnitMatchingConditionAnon204(final ABActionIterateUnitsInRangeOfUnitMatchingCondition outer, final int castId, final CUnit caster, final CSimulation game, final Map<String, Object> localStore, final CUnit originUnitTarget, final Float rangeVal) {
		this.outer = outer;
		this.castId = castId;
		this.caster = caster;
		this.game = game;
		this.localStore = localStore;
		this.originUnitTarget = originUnitTarget;
		this.rangeVal = rangeVal;
	}

	@Override
	public boolean call(final CUnit enumUnit) {
				if (this.originUnitTarget.canReach(enumUnit, this.rangeVal)) {
					this.localStore.put(ABLocalStoreKeys.MATCHINGUNIT + this.castId, enumUnit);
					if ((this.outer.condition == null)
							|| this.outer.condition.evaluate(this.game, this.caster,
									this.localStore, this.castId)) {
						this.localStore.put(ABLocalStoreKeys.ENUMUNIT + castId, enumUnit);
						for (final ABAction iterationAction : this.outer.iterationActions) {
							iterationAction.runAction(this.game, this.caster, localStore, castId);
						}
					}
				}
				return false;
				}
}
