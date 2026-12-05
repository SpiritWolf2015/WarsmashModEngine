package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.human.archmage;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import java.util.List;

public class CAbilityMassTeleportEnum implements CUnitEnumFunction {
	private final CAbilityMassTeleport outer;
	private final CSimulation simulation;
	private final CUnit caster;
	private final List<CUnit> teleportingUnits;

	public CAbilityMassTeleportEnum(final CAbilityMassTeleport outer, final CSimulation simulation, final CUnit caster, final List<CUnit> teleportingUnits) {
		this.outer = outer;
		this.simulation = simulation;
		this.caster = caster;
		this.teleportingUnits = teleportingUnits;
	}

	@Override
	public boolean call(final CUnit enumUnit) {
		if ((enumUnit != this.caster) && enumUnit.canBeTargetedBy(this.simulation, this.caster, this.outer.getTargetsAllowed())) {
			this.teleportingUnits.add(enumUnit);
		}
		return (this.teleportingUnits.size() + 1) >= this.outer.numberOfUnitsTeleported;
	}
}
