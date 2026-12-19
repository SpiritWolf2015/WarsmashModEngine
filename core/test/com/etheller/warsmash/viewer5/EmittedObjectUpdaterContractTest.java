package com.etheller.warsmash.viewer5;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** 职责：验证发射对象更新器的推进、健康值回收与发射器更新/清理分支。 */
public class EmittedObjectUpdaterContractTest {

	@Test
	public void updateAdvancesHealthyObjects() {
		final EmittedObjectUpdater updater = new EmittedObjectUpdater();
		final FixedEmitter emitter = new FixedEmitter();
		final FixedEmittedObject first = new FixedEmittedObject(emitter);
		final FixedEmittedObject second = new FixedEmittedObject(emitter);
		updater.add(first);
		updater.add(second);
		updater.update(1f);
		assertEquals(1, first.updates);
		assertEquals(1, second.updates);
		updater.update(2f);
		assertEquals(2, first.updates);
		assertEquals(2, second.updates);
	}

	@Test
	public void deadObjectsAreKilledAndSwappedOutOfTheUpdater() {
		final EmittedObjectUpdater updater = new EmittedObjectUpdater();
		final FixedEmitter emitter = new FixedEmitter();
		final FixedEmittedObject first = new FixedEmittedObject(emitter);
		final FixedEmittedObject second = new FixedEmittedObject(emitter);
		emitter.objects.add(first);
		emitter.objects.add(second);
		emitter.alive = 2;
		first.index = 0;
		second.index = 1;
		updater.add(first);
		updater.add(second);
		first.health = 0;
		updater.update(1f);
		assertEquals(-1, first.index);
		assertEquals(0, second.index);
		assertEquals(1, emitter.alive);
		assertEquals(1, second.updates);
	}

	@Test
	public void emitterUpdateAndClearFollowVisibilityAndEmission() {
		final FixedEmitter emitter = new FixedEmitter();
		emitter.update(2f, false);
		assertEquals(0f, emitter.currentEmission, 0.0001f);
		assertEquals(0, emitter.emissions);
		emitter.update(2f, true);
		assertEquals(2f, emitter.currentEmission, 0.0001f);
		assertEquals(2, emitter.emissions);
		final FixedEmittedObject object = new FixedEmittedObject(emitter);
		emitter.objects.add(object);
		emitter.alive = 1;
		emitter.clear();
		assertEquals(0f, emitter.currentEmission, 0.0001f);
		assertEquals(0f, object.health, 0.0001f);
	}
}
