package com.etheller.warsmash.util;

import java.util.HashSet;
import java.util.Set;

public abstract class SubscriberSetNotifier<LISTENER_TYPE> {
	protected final Set<LISTENER_TYPE> set; // 不利于迭代，但那里
											// 本不该有订阅者
											// 2x

	public SubscriberSetNotifier() {
		this.set = new HashSet<>();
	}

	public final void subscribe(final LISTENER_TYPE listener) {
		this.set.add(listener);
	}

	public final void unsubscribe(final LISTENER_TYPE listener) {
		this.set.remove(listener);
	}

}
