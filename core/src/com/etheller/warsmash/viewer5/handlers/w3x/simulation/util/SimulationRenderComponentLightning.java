package com.etheller.warsmash.viewer5.handlers.w3x.simulation.util;

public interface SimulationRenderComponentLightning extends SimulationRenderComponent {
	SimulationRenderComponentLightning DO_NOTHING = new SimulationRenderComponentLightningAnon701();
	void setColor(float r, float g, float b, float a);

	boolean isRemoved();
}
