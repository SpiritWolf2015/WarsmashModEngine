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
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABAction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABLocalStoreKeys;

public class ABActionIterateUnitsInRectAnon203 implements CUnitEnumFunction {
	private final ABActionIterateUnitsInRect outer;
	private final int castId;
	private final CUnit caster;
	private final CSimulation game;
	private final Map<String, Object> localStore;

	public ABActionIterateUnitsInRectAnon203(final ABActionIterateUnitsInRect outer, final int castId, final CUnit caster, final CSimulation game, final Map<String, Object> localStore) {
		this.outer = outer;
		this.castId = castId;
		this.caster = caster;
		this.game = game;
		this.localStore = localStore;
	}

	@Override
	public boolean call(final CUnit enumUnit) {
				this.localStore.put(ABLocalStoreKeys.ENUMUNIT + castId, enumUnit);
				for (final ABAction iterationAction : this.outer.iterationActions) {
					iterationAction.runAction(game, caster, localStore, castId);
				}
				return false;
				}
}
