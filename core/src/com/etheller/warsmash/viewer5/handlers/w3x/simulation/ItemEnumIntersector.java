package com.etheller.warsmash.viewer5.handlers.w3x.simulation;
import static com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWorldCollision.*;

import java.util.HashSet;
import java.util.Set;
import com.badlogic.gdx.math.Rectangle;
import com.etheller.warsmash.util.Quadtree;
import com.etheller.warsmash.util.QuadtreeIntersector;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.MovementType;

	public  final class ItemEnumIntersector implements QuadtreeIntersector<CItem> {
		CItemEnumFunction consumerDelegate;

		public ItemEnumIntersector reset(final CItemEnumFunction consumerDelegate) {
			this.consumerDelegate = consumerDelegate;
			return this;
		}

		@Override
		public boolean onIntersect(final CItem intersectingObject) {
			if (intersectingObject.isHidden()) {
				return false;
			}
			return this.consumerDelegate.call(intersectingObject);
		}
	}
