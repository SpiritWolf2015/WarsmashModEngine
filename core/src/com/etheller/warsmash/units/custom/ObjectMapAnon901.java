package com.etheller.warsmash.units.custom;

import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import com.etheller.warsmash.util.War3ID;

public class ObjectMapAnon901 implements BiConsumer<War3ID, ObjectDataChangeEntry> {
	private final ObjectMap outer;
	private final ObjectMap clone;

	public ObjectMapAnon901(final ObjectMap outer, final ObjectMap clone) {
		this.outer = outer;
		this.clone = clone;
	}

			@Override
			public void accept(final War3ID key, final ObjectDataChangeEntry value) {
				this.clone.put(key, value);
			}
		}
