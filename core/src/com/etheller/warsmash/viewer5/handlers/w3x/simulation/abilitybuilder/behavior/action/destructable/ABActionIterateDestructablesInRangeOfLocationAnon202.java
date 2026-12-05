package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.destructable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.badlogic.gdx.math.Rectangle;
import com.etheller.warsmash.parsers.jass.JassTextGenerator;
import com.etheller.warsmash.parsers.jass.JassTextGeneratorCallStmt;
import com.etheller.warsmash.parsers.jass.JassTextGeneratorStmt;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructableEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityPointTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.floatcallbacks.ABFloatCallback;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.locationcallbacks.ABLocationCallback;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABAction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABLocalStoreKeys;

public class ABActionIterateDestructablesInRangeOfLocationAnon202 implements CDestructableEnumFunction {
	private final ABActionIterateDestructablesInRangeOfLocation outer;
	private final int castId;
	private final CUnit caster;
	private final CSimulation game;
	private final Map<String, Object> localStore;
	private final Float rangeVal;
	private final AbilityPointTarget target;

	public ABActionIterateDestructablesInRangeOfLocationAnon202(final ABActionIterateDestructablesInRangeOfLocation outer, final int castId, final CUnit caster, final CSimulation game, final Map<String, Object> localStore, final Float rangeVal, final AbilityPointTarget target) {
		this.outer = outer;
		this.castId = castId;
		this.caster = caster;
		this.game = game;
		this.localStore = localStore;
		this.rangeVal = rangeVal;
		this.target = target;
	}

	@Override
	public boolean call(final CDestructable enumDest) {
				if (enumDest.distance(this.target.getX(), this.target.getY()) < this.rangeVal) {
					this.localStore.put(ABLocalStoreKeys.ENUMDESTRUCTABLE + castId, enumDest);
					for (final ABAction iterationAction : this.outer.iterationActions) {
						iterationAction.runAction(this.game, caster, localStore, castId);
					}
				}
				return false;
				}
}
