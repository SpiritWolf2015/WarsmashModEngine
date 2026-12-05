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
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityPointTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.floatcallbacks.ABFloatCallback;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.locationcallbacks.ABLocationCallback;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABAction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABCondition;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABLocalStoreKeys;

public class ABActionIterateUnitsInRangeOfLocationMatchingConditionAnon204 implements CUnitEnumFunction {
	private final ABActionIterateUnitsInRangeOfLocationMatchingCondition outer;
	private final int castId;
	private final CUnit caster;
	private final CSimulation game;
	private final Map<String, Object> localStore;
	private final Float rangeVal;
	private final AbilityPointTarget target;

	public ABActionIterateUnitsInRangeOfLocationMatchingConditionAnon204(final ABActionIterateUnitsInRangeOfLocationMatchingCondition outer, final int castId, final CUnit caster, final CSimulation game, final Map<String, Object> localStore, final Float rangeVal, final AbilityPointTarget target) {
		this.outer = outer;
		this.castId = castId;
		this.caster = caster;
		this.game = game;
		this.localStore = localStore;
		this.rangeVal = rangeVal;
		this.target = target;
	}

	@Override
	public boolean call(final CUnit enumUnit) {
				if (enumUnit.canReach(this.target, this.rangeVal)) {
					this.localStore.put(ABLocalStoreKeys.MATCHINGUNIT + this.castId, enumUnit);
					if ((this.outer.condition == null)
							|| this.outer.condition.evaluate(this.game,
									this.caster, this.localStore, this.castId)) {
						this.localStore.put(ABLocalStoreKeys.ENUMUNIT + castId, enumUnit);
						for (final ABAction iterationAction : this.outer.iterationActions) {
							iterationAction.runAction(this.game, this.caster, localStore, castId);
						}
					}
				}
				return false;
				}
}
