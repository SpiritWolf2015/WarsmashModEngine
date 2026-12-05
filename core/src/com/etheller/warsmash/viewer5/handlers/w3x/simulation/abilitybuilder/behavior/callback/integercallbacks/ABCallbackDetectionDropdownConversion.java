package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.integercallbacks;

import java.util.Map;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;

public class ABCallbackDetectionDropdownConversion extends ABIntegerCallback {

	private ABIntegerCallback value;
	
	@Override
	public Integer callback(CSimulation game, CUnit caster, Map<String, Object> localStore, final int castId) {
		int val = value.callback(game, caster, localStore, castId);
				{
			final Object _sw99 = val;
				if ((((Number) _sw99).intValue() == 1)) {

								return 1;

				}
				else if ((((Number) _sw99).intValue() == 2)) {

								return 2;

				}
				else if ((((Number) _sw99).intValue() == 3)) {

								return 127;

				}
				else {

				}
		}
		return 0;
	}

}
