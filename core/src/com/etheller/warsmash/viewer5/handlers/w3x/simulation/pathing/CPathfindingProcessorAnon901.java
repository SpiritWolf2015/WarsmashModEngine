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
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingGrid.MovementType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWorldCollision;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehaviorMove;

public class CPathfindingProcessorAnon901 implements Comparator<CPathfindingProcessor.Node> {
	private final CPathfindingProcessor outer;

	public CPathfindingProcessorAnon901(final CPathfindingProcessor outer) {
		this.outer = outer;
	}

					@Override
					public int compare(final CPathfindingProcessor.Node a, final CPathfindingProcessor.Node b) {
						return Double.compare(this.outer.f(a), this.outer.f(b));
					}
				}
