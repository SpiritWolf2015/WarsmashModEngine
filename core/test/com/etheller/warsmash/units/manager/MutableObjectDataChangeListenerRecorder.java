package com.etheller.warsmash.units.manager;

import java.util.ArrayList;
import java.util.List;

import com.etheller.warsmash.util.War3ID;

/** 职责：以具名顶层类记录可变单位数据变更通知的事件顺序与载荷。 */
public class MutableObjectDataChangeListenerRecorder implements MutableObjectDataChangeListener {

	private final List<String> events = new ArrayList<>();

	@Override
	public void textChanged(final War3ID changedObject) {
		this.events.add("text:" + changedObject);
	}

	@Override
	public void iconsChanged(final War3ID changedObject) {
		this.events.add("icons:" + changedObject);
	}

	@Override
	public void categoriesChanged(final War3ID changedObject) {
		this.events.add("categories:" + changedObject);
	}

	@Override
	public void fieldsChanged(final War3ID changedObject) {
		this.events.add("fields:" + changedObject);
	}

	@Override
	public void modelChanged(final War3ID changedObject) {
		this.events.add("model:" + changedObject);
	}

	@Override
	public void objectCreated(final War3ID newObject) {
		this.events.add("created:" + newObject);
	}

	@Override
	public void objectsCreated(final War3ID[] newObject) {
		this.events.add("createdMany:" + newObject.length);
	}

	@Override
	public void objectRemoved(final War3ID removedObject) {
		this.events.add("removed:" + removedObject);
	}

	@Override
	public void objectsRemoved(final War3ID[] removedObject) {
		this.events.add("removedMany:" + removedObject.length);
	}

	public List<String> getEvents() {
		return this.events;
	}

	public int getEventCount() {
		return this.events.size();
	}

	public String getEvent(final int index) {
		return this.events.get(index);
	}

	public void clear() {
		this.events.clear();
	}
}
