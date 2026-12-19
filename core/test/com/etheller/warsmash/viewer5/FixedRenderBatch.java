package com.etheller.warsmash.viewer5;

/** 职责：为渲染批次索引分派装配提供具名的空渲染实现。 */
public class FixedRenderBatch extends RenderBatch {

	public FixedRenderBatch() {
		super(null, null, null);
	}

	@Override
	public void renderOpaque() {
	}

	@Override
	public void renderTranslucent() {
	}
}
