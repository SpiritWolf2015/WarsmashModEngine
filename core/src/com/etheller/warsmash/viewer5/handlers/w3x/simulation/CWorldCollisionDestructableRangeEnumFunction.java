package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

public class CWorldCollisionDestructableRangeEnumFunction implements CDestructableEnumFunction {
	private final float x;
	private final float y;
	private final float radius;
	private final CDestructableEnumFunction callback;

	public CWorldCollisionDestructableRangeEnumFunction(final float x, final float y, final float radius,
			final CDestructableEnumFunction callback) {
		this.x = x;
		this.y = y;
		this.radius = radius;
		this.callback = callback;
	}

	@Override
	public boolean call(final CDestructable enumUnit) {
		if (enumUnit.distance(this.x, this.y) <= this.radius) {
			return this.callback.call(enumUnit);
		}
		return false;
	}
}
