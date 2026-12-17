package com.etheller.warsmash.units.custom;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

import com.etheller.warsmash.util.War3ID;

/** 职责：记录 ObjectMap.forEach 的键、值与回调次数，用于断言回调顺序与载荷。 */
public class ObjectMapRecorder implements BiConsumer<War3ID, ObjectDataChangeEntry> {
	private final List<War3ID> keys = new ArrayList<>();
	private final List<ObjectDataChangeEntry> values = new ArrayList<>();

	@Override
	public void accept(final War3ID key, final ObjectDataChangeEntry value) {
		this.keys.add(key);
		this.values.add(value);
	}

	public int getCount() {
		return this.keys.size();
	}

	public War3ID getKey(final int index) {
		return this.keys.get(index);
	}

	public ObjectDataChangeEntry getValue(final int index) {
		return this.values.get(index);
	}
}
