package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingGrid;

public class CUnitSetPointAndCheckUnstuckPart2 {
	public float outputY;
	public float outputX;
	public int checkX;
	public int checkY;
	public float collisionSize;
	public PathingGrid pathingGrid;
	public CSimulation game;
	public float newY;
	public float newX;
	public final CUnit outer;
	public CUnitSetPointAndCheckUnstuckPart2(final CUnit outer,
			final CSimulation game,
			final float newY,
			final float newX) {
		this.outer = outer;
		this.game = game;
		this.newY = newY;
		this.newX = newX;

	}

	public void run() {
final CUnitSetPointAndCheckUnstuckPart1 _s45h = new CUnitSetPointAndCheckUnstuckPart1(this.outer, newX, game, newY);
_s45h.run();
outputY = _s45h.outputY;
outputX = _s45h.outputX;
checkX = _s45h.checkX;
checkY = _s45h.checkY;
collisionSize = _s45h.collisionSize;
pathingGrid = _s45h.pathingGrid;
	}
}
