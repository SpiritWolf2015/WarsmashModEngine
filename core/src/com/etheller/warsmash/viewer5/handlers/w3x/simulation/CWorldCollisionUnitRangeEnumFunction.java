package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

public class CWorldCollisionUnitRangeEnumFunction implements CUnitEnumFunction {
	private final float x;
	private final float y;
	private final float radius;
	private final CUnitEnumFunction callback;

	public CWorldCollisionUnitRangeEnumFunction(final float x, final float y, final float radius,
			final CUnitEnumFunction callback) {
		this.x = x;
		this.y = y;
		this.radius = radius;
		this.callback = callback;
	}

	@Override
	public boolean call(final CUnit enumUnit) {
		if (enumUnit.canReach(this.x, this.y, this.radius)) {
			return this.callback.call(enumUnit);
		}
		return false;
	}
}
