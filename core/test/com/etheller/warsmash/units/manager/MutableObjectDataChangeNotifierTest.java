package com.etheller.warsmash.units.manager;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.etheller.warsmash.util.War3ID;

import org.junit.jupiter.api.Test;

/** 职责：验证变更通知器向已订阅监听者分派全部九类事件，退订后不再收到回调。 */
public class MutableObjectDataChangeNotifierTest {

	@Test
	public void everyEventKindIsDispatchedToSubscribedListeners() {
		final MutableObjectDataChangeNotifier notifier = new MutableObjectDataChangeNotifier();
		final MutableObjectDataChangeListenerRecorder first = new MutableObjectDataChangeListenerRecorder();
		final MutableObjectDataChangeListenerRecorder second = new MutableObjectDataChangeListenerRecorder();
		final War3ID id = War3ID.fromString("hfoo");
		final War3ID[] ids = { id, War3ID.fromString("hbar") };
		notifier.subscribe(first);
		notifier.subscribe(second);

		notifier.textChanged(id);
		notifier.categoriesChanged(id);
		notifier.iconsChanged(id);
		notifier.fieldsChanged(id);
		notifier.modelChanged(id);
		notifier.objectCreated(id);
		notifier.objectsCreated(ids);
		notifier.objectRemoved(id);
		notifier.objectsRemoved(ids);

		assertEquals(9, first.getEventCount());
		assertEquals(9, second.getEventCount());
		assertEquals("text:hfoo", first.getEvent(0));
		assertEquals("categories:hfoo", first.getEvent(1));
		assertEquals("icons:hfoo", first.getEvent(2));
		assertEquals("fields:hfoo", first.getEvent(3));
		assertEquals("model:hfoo", first.getEvent(4));
		assertEquals("created:hfoo", first.getEvent(5));
		assertEquals("createdMany:2", first.getEvent(6));
		assertEquals("removed:hfoo", first.getEvent(7));
		assertEquals("removedMany:2", first.getEvent(8));
		assertEquals(first.getEvents(), second.getEvents());
	}

	@Test
	public void unsubscribeStopsCallbacksAndEmptyNotifierIsSilent() {
		final MutableObjectDataChangeNotifier notifier = new MutableObjectDataChangeNotifier();
		final MutableObjectDataChangeListenerRecorder recorder = new MutableObjectDataChangeListenerRecorder();
		final War3ID id = War3ID.fromString("u000");
		notifier.objectCreated(id);
		assertEquals(0, recorder.getEventCount());

		notifier.subscribe(recorder);
		notifier.objectCreated(id);
		assertEquals(1, recorder.getEventCount());
		notifier.unsubscribe(recorder);
		notifier.objectRemoved(id);
		assertEquals(1, recorder.getEventCount());
		assertEquals("created:u000", recorder.getEvent(0));

		notifier.subscribe(recorder);
		recorder.clear();
		notifier.objectsCreated(new War3ID[0]);
		assertEquals("createdMany:0", recorder.getEvent(0));
	}
}
