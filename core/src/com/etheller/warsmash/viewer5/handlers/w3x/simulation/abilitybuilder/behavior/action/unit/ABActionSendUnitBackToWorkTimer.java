package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.unit;

import java.util.Map;
import com.etheller.warsmash.parsers.jass.JassTextGenerator;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.unitcallbacks.ABUnitCallback;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABSingleAction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.timer.ABTimer;

public class ABActionSendUnitBackToWorkTimer extends ABTimer {
	private final ABActionSendUnitBackToWork outer;
	private final CUnit caster;
	private final Map<String, Object> localStore;
	private final int castId;
	private final CSimulation game;
	private final CUnit targetUnit;

	public ABActionSendUnitBackToWorkTimer(final ABActionSendUnitBackToWork outer, final CUnit caster, final Map<String, Object> localStore, final int castId, final CSimulation game, final CUnit targetUnit) {
		super(caster, localStore, null, castId);
		this.outer = outer;
		this.caster = caster;
		this.localStore = localStore;
		this.castId = castId;
		this.game = game;
		this.targetUnit = targetUnit;
	}

			@Override
			public void onFire(CSimulation simulation) {
				this.targetUnit.backToWork(this.game, null);
			}
		}
