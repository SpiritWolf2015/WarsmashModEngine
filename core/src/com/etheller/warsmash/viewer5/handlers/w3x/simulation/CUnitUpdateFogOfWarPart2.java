package com.etheller.warsmash.viewer5.handlers.w3x.simulation;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingGrid;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.vision.CPlayerFogOfWar;

public class CUnitUpdateFogOfWarPart2 {
	public CSimulation game;
	public byte detections;
	public PathingGrid pathingGrid;
	public int x;
	public boolean flying;
	public int myXi;
	public int y;
	public float myY;
	public CPlayerFogOfWar fogOfWar;
	public int myYi;
	public int xf;
	public int myZ;
	public float myX;
	public final CUnit outer;
	public CUnitUpdateFogOfWarPart2(final CUnit outer, final CSimulation game, final byte detections,
		final PathingGrid pathingGrid, final int x, final boolean flying, final int myXi, final int y) {
		this.outer = outer;

		this.game = game;
		this.detections = detections;
		this.pathingGrid = pathingGrid;
		this.x = x;
		this.flying = flying;
		this.myXi = myXi;
		this.y = y;

	}

	public void run() {

							final int yf = y * CPlayerFogOfWar.GRID_STEP;

							fogOfWar.checkDiagonalVision(game, pathingGrid, detections, flying, x, y, myXi - x,
									myYi - y, (myXi - x) + 1, (myYi - y) + 1, myX - xf, myY - yf,
									(myX - xf) + CPlayerFogOfWar.GRID_STEP, (myY - yf) + CPlayerFogOfWar.GRID_STEP,
									myZ);
							fogOfWar.checkDiagonalVision(game, pathingGrid, detections, flying, x, y, myXi - x,
									myYi + y, (myXi - x) + 1, (myYi + y) - 1, myX - xf, myY + yf,
									(myX - xf) + CPlayerFogOfWar.GRID_STEP, (myY + yf) - CPlayerFogOfWar.GRID_STEP,
									myZ);
							fogOfWar.checkDiagonalVision(game, pathingGrid, detections, flying, x, y, myXi + x,
									myYi - y, (myXi + x) - 1, (myYi - y) + 1, myX + xf, myY - yf,
									(myX + xf) - CPlayerFogOfWar.GRID_STEP, (myY - yf) + CPlayerFogOfWar.GRID_STEP,
									myZ);
							fogOfWar.checkDiagonalVision(game, pathingGrid, detections, flying, x, y, myXi + x,
									myYi + y, (myXi + x) - 1, (myYi + y) - 1, myX + xf, myY + yf,
									(myX + xf) - CPlayerFogOfWar.GRID_STEP, (myY + yf) - CPlayerFogOfWar.GRID_STEP,
									myZ);
	}
}
