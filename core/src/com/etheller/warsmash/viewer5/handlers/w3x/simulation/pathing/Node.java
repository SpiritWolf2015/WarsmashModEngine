package com.etheller.warsmash.viewer5.handlers.w3x.simulation.pathing;
import static com.etheller.warsmash.viewer5.handlers.w3x.simulation.pathing.CPathfindingProcessor.*;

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

	public  final class Node {
		public Direction cameFromDirection;
		final Point2D.Float point;
		double f;
		double g;
		Node cameFrom;
		int pathfindJobId;

		Node(final Point2D.Float point) {
			this.point = point;
		}

		void touch(final int pathfindJobId) {
			if (pathfindJobId != this.pathfindJobId) {
				this.g = Float.POSITIVE_INFINITY;
				this.f = Float.POSITIVE_INFINITY;
				this.cameFrom = null;
				this.cameFromDirection = null;
				this.pathfindJobId = pathfindJobId;
			}
		}
	}
