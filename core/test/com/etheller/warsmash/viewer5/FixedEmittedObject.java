package com.etheller.warsmash.viewer5;

/** 职责：为发射对象更新器装配提供可观察更新次数与健康值的具名发射对象。 */
public class FixedEmittedObject extends EmittedObject<ModelInstance, FixedEmitter> {

	public int updates;

	public FixedEmittedObject(final FixedEmitter emitter) {
		super(emitter);
		this.health = 1;
	}

	@Override
	public void update(final float dt) {
		this.updates++;
	}

	@Override
	protected void bind(final int flags) {
	}
}
