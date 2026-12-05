package com.hiveworkshop.blizzard.casc.storage;

import java.util.Comparator;

import com.hiveworkshop.blizzard.casc.Key;

public class IndexFileEntryKeyComparator implements Comparator<Object> {
	@Override
	public int compare(final Object left, final Object right) {
		if ((left instanceof IndexEntry) && (right instanceof Key)) {
			final IndexEntry entry = (IndexEntry) left;
			final Key ekey = (Key) right;
			return entry.getKey().compareTo(ekey);
		}
		throw new IllegalArgumentException("binary search comparing in inverted order");
	}
}
