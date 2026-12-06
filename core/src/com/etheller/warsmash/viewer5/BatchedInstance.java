package com.etheller.warsmash.viewer5;

/** 批处理模型实例。 */
public abstract class BatchedInstance extends ModelInstance {

	public BatchedInstance(final Model model) {
		super(model);
	}

	@Override
	public boolean isBatched() {
		return true;
	}
}
