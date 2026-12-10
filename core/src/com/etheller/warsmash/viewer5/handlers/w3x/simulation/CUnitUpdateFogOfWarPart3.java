package com.etheller.warsmash.viewer5.handlers.w3x.simulation;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingGrid;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.vision.CPlayerFogOfWar;

public class CUnitUpdateFogOfWarPart3 {
	public int myYi;
	public byte detections;
	public PathingGrid pathingGrid;
	public boolean flying;
	public int a;
	public int myXi;
	public CSimulation game;
	public float myY;
	public CPlayerFogOfWar fogOfWar;
	public int myZ;
	public float myX;
	public final CUnit outer;
	public CUnitUpdateFogOfWarPart3(final CUnit outer, final int myYi, final byte detections,
		final PathingGrid pathingGrid, final boolean flying, final int a, final int myXi, final CSimulation game) {
		this.outer = outer;

		this.myYi = myYi;
		this.detections = detections;
		this.pathingGrid = pathingGrid;
		this.flying = flying;
		this.a = a;
		this.myXi = myXi;
		this.game = game;

	}

	public void run() {

						fogOfWar.checkCardinalVision(game, pathingGrid, detections, flying, myXi, myYi + a, myXi,
								(myYi + a) - 1, myX, myY + (a * CPlayerFogOfWar.GRID_STEP), myX,
								myY + ((a - 1) * CPlayerFogOfWar.GRID_STEP), myZ);
						fogOfWar.checkCardinalVision(game, pathingGrid, detections, flying, myXi - a, myYi,
								(myXi - a) + 1, myYi, myX - (a * CPlayerFogOfWar.GRID_STEP), myY,
								myX - ((a - 1) * CPlayerFogOfWar.GRID_STEP), myY, myZ);
						fogOfWar.checkCardinalVision(game, pathingGrid, detections, flying, myXi + a, myYi,
								(myXi + a) - 1, myYi, myX + (a * CPlayerFogOfWar.GRID_STEP), myY,
								myX + ((a - 1) * CPlayerFogOfWar.GRID_STEP), myY, myZ);
	}
}
