package com.etheller.warsmash.viewer5.handlers.w3x.simulation.pathing;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.awt.geom.Point2D;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.PriorityQueue;
import com.badlogic.gdx.math.Rectangle;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingGrid;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.MovementType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWorldCollision;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehaviorMove;

public class CPathfindingProcessorUpdatePart1 {
	public Logger LOGGER;
	public PathfindingJob job;
	public int startGridY;
	public int startGridX;
	public final CPathfindingProcessor outer;
	public CPathfindingProcessorUpdatePart1(final CPathfindingProcessor outer, final Logger LOGGER, final PathfindingJob job) {
		this.outer = outer;
		this.LOGGER = LOGGER;
		this.job = job;

	}

	public void run() {

				if (this.outer.isCollisionSizeBetterSuitedForCorners(job.collisionSize)) {
					job.searchGraph = this.outer.cornerNodes;
					job.gridMapping = GridMapping.CORNERS;
					LOGGER.info("using corners");
				}
				else {
					job.searchGraph = this.outer.nodes;
					job.gridMapping = GridMapping.CELLS;
					LOGGER.info("using cells");
				}
				final int goalCellY = job.gridMapping.getY(this.outer.pathingGrid, job.goalY);
				final int goalCellX = job.gridMapping.getX(this.outer.pathingGrid, job.goalX);
				final Node mostLikelyGoal = job.searchGraph[goalCellY][goalCellX];
				mostLikelyGoal.touch(this.outer.pathfindJobId);
				final double bestGoalDistance = mostLikelyGoal.point.distance(job.goalX, job.goalY);
				Arrays.fill(this.outer.goalSet, null);
				this.outer.goals = 0;
				for (int i = goalCellX - 1; i <= (goalCellX + 1); i++) {
					for (int j = goalCellY - 1; j <= (goalCellY + 1); j++) {
						if ((j >= 0) && (j <= job.searchGraph.length)) {
							if ((i >= 0) && (i < job.searchGraph[j].length)) {
								final Node possibleGoal = job.searchGraph[j][i];
								possibleGoal.touch(this.outer.pathfindJobId);
								if (possibleGoal.point.distance(job.goalX, job.goalY) <= bestGoalDistance) {
									this.outer.goalSet[this.outer.goals++] = possibleGoal;
								}
							}
						}
					}
				}
				startGridY = job.gridMapping.getY(this.outer.pathingGrid, job.startY);
				startGridX = job.gridMapping.getX(this.outer.pathingGrid, job.startX);
				job.openSet = new PriorityQueue<>(new CPathfindingProcessorAnon901(this.outer));

				job.start = job.searchGraph[startGridY][startGridX];
				job.start.touch(this.outer.pathfindJobId);
	}
}
