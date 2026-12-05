package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.human.paladin;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import java.util.List;

public class CAbilityResurrectEnum implements CUnitEnumFunction {
	private final CAbilityResurrect outer;
	private final CSimulation simulation;
	private final CUnit caster;
	private final List<CUnit> unitsToResurrect;

	public CAbilityResurrectEnum(final CAbilityResurrect outer, final CSimulation simulation, final CUnit caster, final List<CUnit> unitsToResurrect) {
		this.outer = outer;
		this.simulation = simulation;
		this.caster = caster;
		this.unitsToResurrect = unitsToResurrect;
	}

	@Override
	public boolean call(final CUnit enumUnit) {
		if (this.unitsToResurrect.size() < this.outer.numberOfCorpsesRaised) {
			if (enumUnit.canBeTargetedBy(this.simulation, this.caster, this.outer.getTargetsAllowed())) {
				this.unitsToResurrect.add(enumUnit);
			}
			return false;
		}
		else {
			return true;
		}
	}
}
