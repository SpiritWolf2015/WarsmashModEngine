package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.nightelf.keeper;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructableEnumFunction;
import java.util.List;

public class CAbilityForceOfNatureEnum implements CDestructableEnumFunction {
	private final CAbilityForceOfNature outer;
	private final CSimulation simulation;
	private final CUnit caster;
	private final List<CDestructable> trees;

	public CAbilityForceOfNatureEnum(final CAbilityForceOfNature outer, final CSimulation simulation, final CUnit caster, final List<CDestructable> trees) {
		this.outer = outer;
		this.simulation = simulation;
		this.caster = caster;
		this.trees = trees;
	}

	@Override
	public boolean call(final CDestructable enumDest) {
		if (enumDest.canBeTargetedBy(this.simulation, this.caster, this.outer.getTargetsAllowed())) {
			this.trees.add(enumDest);
		}
		return false;
	}
}
