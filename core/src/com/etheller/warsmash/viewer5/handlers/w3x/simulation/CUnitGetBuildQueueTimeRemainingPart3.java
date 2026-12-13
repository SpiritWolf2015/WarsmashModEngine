package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

import com.etheller.warsmash.util.War3ID;

public class CUnitGetBuildQueueTimeRemainingPart3 {public CUpgradeType trainedUnitType;
	public War3ID rawcode;
	public CSimulation simulation;
	public final CUnit outer;
	public CUnitGetBuildQueueTimeRemainingPart3(final CUnit outer, final War3ID rawcode, final CSimulation simulation) {
		this.outer = outer;
		this.rawcode = rawcode;
		this.simulation = simulation;

	}

	public void run() {
final CUnitGetBuildQueueTimeRemainingPart1 _s45p2 =
				new CUnitGetBuildQueueTimeRemainingPart1(this.outer, rawcode, simulation);
_s45p2.run();
trainedUnitType = _s45p2.trainedUnitType;
	}
}
