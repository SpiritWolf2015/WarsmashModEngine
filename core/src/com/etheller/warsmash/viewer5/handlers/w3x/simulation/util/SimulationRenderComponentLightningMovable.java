package com.etheller.warsmash.viewer5.handlers.w3x.simulation.util;

public interface SimulationRenderComponentLightningMovable extends SimulationRenderComponentLightning {
	SimulationRenderComponentLightningMovable DO_NOTHING = new SimulationRenderComponentLightningMovableAnon701();
	void move(float x1, float y1, float x2, float y2);

	void move(float x1, float y1, float z1, float x2, float y2, float z2);
}
