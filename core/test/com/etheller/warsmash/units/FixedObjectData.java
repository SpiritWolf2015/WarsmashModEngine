package com.etheller.warsmash.units;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.etheller.warsmash.util.StringBundle;

/** 职责：为哈希游戏对象本体装配提供可存放任意 GameObject 的内存对象数据。 */
public class FixedObjectData implements ObjectData {

	private final Map<String, GameObject> objects = new HashMap<>();
	private final StringBundle bundle;

	public FixedObjectData(final StringBundle bundle) {
		this.bundle = bundle;
	}

	public void put(final String id, final GameObject object) {
		this.objects.put(id, object);
	}

	@Override
	public GameObject get(final String id) {
		return this.objects.get(id);
	}

	@Override
	public void cloneUnit(final String parentId, final String cloneId) {
	}

	@Override
	public void inheritFrom(final String childKey, final String parentKey) {
	}

	@Override
	public void setValue(final String slk, final String id, final String field, final String value) {
	}

	@Override
	public Set<String> keySet() {
		return new HashSet<>(this.objects.keySet());
	}

	@Override
	public String getLocalizedString(final String key) {
		return this.bundle.getString(key);
	}
}
