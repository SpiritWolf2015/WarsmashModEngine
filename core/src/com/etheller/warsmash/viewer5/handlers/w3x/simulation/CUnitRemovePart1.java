package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;

public class CUnitRemovePart1 {
	public CAbility ability;
	public CSimulation simulation;
	public final CUnit outer;
	public CUnitRemovePart1(final CUnit outer, final CAbility ability, final CSimulation simulation) {
		this.outer = outer;
		this.simulation = simulation;

		this.ability = ability;

	}

	public void run() {

		simulation.onAbilityRemovedFromUnit(this.outer, ability);
		ability.onRemove(simulation, this.outer);
		this.outer.stateNotifier.abilitiesChanged();
	}
}
