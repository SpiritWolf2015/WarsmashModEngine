package com.etheller.warsmash.viewer5.handlers.w3x.simulation.upgrade;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;

public interface CUpgradeEffect {
	void apply(CSimulation simulation, CUnit unit, int level);

	void unapply(CSimulation simulation, CUnit unit, int level);

	default void apply(CSimulation simulation, int playerIndex, int level) {
	}

	default void unapply(CSimulation simulation, int playerIndex, int level) {
	}


}
