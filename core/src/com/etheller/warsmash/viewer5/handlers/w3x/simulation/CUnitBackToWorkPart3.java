package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.harvest.CAbilityHarvest;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;

public class CUnitBackToWorkPart3 {
	public CSimulation game;
	public CAbilityHarvest abilityHarvest;
	public final CUnit outer;
	public CUnitBackToWorkPart3(final CUnit outer, final CSimulation game,
			final CAbilityHarvest abilityHarvest) {
		this.outer = outer;
		this.abilityHarvest = abilityHarvest;

		this.game = game;

	}

	public void run() {

															this.outer.order(game, OrderIds.returnresources,
																	abilityHarvest.getBehaviorReturnResources().findNearestDropoffPoint(game));
	}
}
