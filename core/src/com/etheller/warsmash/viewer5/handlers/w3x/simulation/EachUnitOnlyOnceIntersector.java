package com.etheller.warsmash.viewer5.handlers.w3x.simulation;
import static com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWorldCollision.*;

import java.util.HashSet;
import java.util.Set;
import com.badlogic.gdx.math.Rectangle;
import com.etheller.warsmash.util.Quadtree;
import com.etheller.warsmash.util.QuadtreeIntersector;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.MovementType;

	public  final class EachUnitOnlyOnceIntersector implements QuadtreeIntersector<CUnit> {
		CUnitEnumFunction consumerDelegate;
		final Set<CUnit> intersectedUnits = new HashSet<>();
		boolean done;

		public EachUnitOnlyOnceIntersector reset(final CUnitEnumFunction consumerDelegate) {
			this.consumerDelegate = consumerDelegate;
			this.intersectedUnits.clear();
			this.done = false;
			return this;
		}

		@Override
		public boolean onIntersect(final CUnit intersectingObject) {
			if (intersectingObject.isHidden()) {
				return false;
			}
			if (this.done) {
				// 这个检查是因为我们可能对同一相交器执行多次 intersect
				// 调用，参见 "enumUnitsInRect"：它先对该相交器用于
				// 地面单位层，再用于飞行单位层，中途不回收
				return true;
			}
			if (this.intersectedUnits.add(intersectingObject)) {
				this.done = this.consumerDelegate.call(intersectingObject);
				return this.done;
			}
			return false;
		}
	}
