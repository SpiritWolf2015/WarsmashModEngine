package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

import java.util.HashSet;
import java.util.Set;

import com.etheller.warsmash.util.QuadtreeIntersector;

public class CWorldCollisionUniqueUnitIntersector implements QuadtreeIntersector<CUnit> {
	private final Set<CUnit> intersectedUnits = new HashSet<>();
	private final CUnitEnumFunction callback;

	public CWorldCollisionUniqueUnitIntersector(final CUnitEnumFunction callback) {
		this.callback = callback;
	}

	@Override
	public boolean onIntersect(final CUnit unit) {
		if (unit.isHidden() || !this.intersectedUnits.add(unit)) {
			return false;
		}
		return this.callback.call(unit);
	}
}
