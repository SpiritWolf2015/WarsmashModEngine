package com.etheller.warsmash.viewer5.handlers.w3x.simulation;
import static com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWorldCollision.*;

import java.util.HashSet;
import java.util.Set;
import com.badlogic.gdx.math.Rectangle;
import com.etheller.warsmash.util.Quadtree;
import com.etheller.warsmash.util.QuadtreeIntersector;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.MovementType;

	public  final class ItemEnumIntersectorBoolean implements QuadtreeIntersector<CItem> {

		@Override
		public boolean onIntersect(final CItem intersectingObject) {
			if (intersectingObject.isHidden()) {
				return false;
			}
			return true;
		}
	}
