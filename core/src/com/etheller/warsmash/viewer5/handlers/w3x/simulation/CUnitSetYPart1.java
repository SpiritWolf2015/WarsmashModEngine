package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.region.CRegionManager;

public class CUnitSetYPart1 {
	public float newY;
	public CWorldCollision collision;
	public float prevY;
	public CRegionManager regionManager;
	public final CUnit outer;
	public CUnitSetYPart1(final CUnit outer, final float newY, final CWorldCollision collision, final float prevY,
			final CRegionManager regionManager) {
		this.outer = outer;
		this.regionManager = regionManager;

		this.newY = newY;
		this.collision = collision;
		this.prevY = prevY;

	}

	public void run() {

		this.outer.setY(newY);
		collision.translate(this.outer, 0, newY - prevY);
		this.outer.checkRegionEvents(regionManager);
	}
}
