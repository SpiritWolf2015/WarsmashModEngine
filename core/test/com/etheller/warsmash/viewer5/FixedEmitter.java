package com.etheller.warsmash.viewer5;

/** 职责：为发射对象更新器装配提供不依赖图形上下文的具名发射器。 */
public class FixedEmitter extends Emitter<ModelInstance, FixedEmittedObject> {

	public int emissions;

	public FixedEmitter() {
		super(null);
	}

	@Override
	protected void updateEmission(final float dt) {
		this.currentEmission += dt;
	}

	@Override
	protected void emit() {
		this.emissions++;
	}

	@Override
	protected FixedEmittedObject createObject() {
		return new FixedEmittedObject(this);
	}
}
