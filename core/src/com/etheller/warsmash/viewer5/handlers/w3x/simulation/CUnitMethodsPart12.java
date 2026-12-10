package com.etheller.warsmash.viewer5.handlers.w3x.simulation;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingGrid;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.vision.CPlayerFogOfWar;

public class CUnitMethodsPart12 {
	public final CUnit outer;
	public CUnitMethodsPart12(final CUnit outer) {
		this.outer = outer;
	}

	public void run(final CSimulation game) {
byte detections = 0;
		if (!this.outer.isDead() && !this.outer.hidden) {
			final float sightRadius = game.isDay() ? this.outer.unitType.getSightRadiusDay()
					: this.outer.unitType.getSightRadiusNight();
			if (sightRadius > 0) {
				final float radSq = (sightRadius * sightRadius)
						/ (CPlayerFogOfWar.GRID_STEP * CPlayerFogOfWar.GRID_STEP);
							final CUnitUpdateFogOfWarPart5 _s45h = new CUnitUpdateFogOfWarPart5(this.outer, sightRadius, game);
_s45h.run();
CUnitUpdateFogOfWarPart1 _s45p = _s45h._s45p;
	int maxXi = _s45p.maxXi;
		int maxYi = _s45p.maxYi;
			CPlayerFogOfWar fogOfWar = _s45p.fogOfWar;
				boolean flying = _s45p.flying;
					int myZ = _s45p.myZ;
						int myYi = _s45p.myYi;
							float myY = _s45p.myY;int myXi = _s45p.myXi;PathingGrid pathingGrid = _s45p.pathingGrid;float myX = _s45p.myX;
				for (int a = 1; a <= Math.max(maxYi - myYi, maxXi - myXi); a++) {
					detections = 0;
					for (final int detectionLevel : this.outer.detectorLevels) {
						if ((detectionLevel >> 8) > a) {
							detections |= (byte) detectionLevel;
						}
					}

					if ((a * a) <= radSq) {
						fogOfWar.checkCardinalVision(game, pathingGrid, detections, flying, myXi, myYi - a, myXi,
								(myYi - a) + 1, myX, myY - (a * CPlayerFogOfWar.GRID_STEP), myX,
								myY - ((a - 1) * CPlayerFogOfWar.GRID_STEP), myZ);
									final CUnitUpdateFogOfWarPart3 part = new CUnitUpdateFogOfWarPart3(this.outer,
										myYi, detections, pathingGrid, flying, a, myXi, game);
					part.myY = myY; part.myX = myX; part.myZ = myZ; part.fogOfWar = fogOfWar;
					part.run();
					}
				}

				for (int y = 1; y <= (maxYi - myYi); y++) {
					for (int x = 1; x <= (maxXi - myXi); x++) {
						final float distance = (x * x) + (y * y);
						detections = 0;
						for (final int detectionLevel : this.outer.detectorLevels) {
							if (((detectionLevel >> 8) * (detectionLevel >> 8)) > distance) {
								detections |= (byte) detectionLevel;
							}
						}
						if (distance <= radSq) {
							final int xf = x * CPlayerFogOfWar.GRID_STEP;
								final CUnitUpdateFogOfWarPart2 part2 = new CUnitUpdateFogOfWarPart2(this.outer,
									game, detections, pathingGrid, x, flying, myXi, y);
							part2.myY = myY; part2.fogOfWar = fogOfWar; part2.myYi = myYi;
							part2.xf = xf; part2.myZ = myZ; part2.myX = myX;
							part2.run();
						}
					}
				}
			}
		}

	}
}
