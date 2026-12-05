package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.ability;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import java.util.Set;

public class CAbilityAbilityBuilderActivePairingEnum implements CUnitEnumFunction {
	private final CAbilityAbilityBuilderActivePairing outer;
	private final CSimulation game;
	private final CUnit caster;
	private final Set<CUnit> retSet;

	public CAbilityAbilityBuilderActivePairingEnum(final CAbilityAbilityBuilderActivePairing outer, final CSimulation game, final CUnit caster, final Set<CUnit> retSet) {
		this.outer = outer;
		this.game = game;
		this.caster = caster;
		this.retSet = retSet;
	}

	@Override
	public boolean call(final CUnit enumUnit) {
		if ((enumUnit != this.caster) && this.outer.canPairWith(this.game, this.caster, enumUnit)) {
			this.retSet.add(enumUnit);
		}
		return (this.outer.maxPartners(this.game, this.caster) != 0)
				&& (this.retSet.size() >= this.outer.maxPartners(this.game, this.caster));
	}
}
