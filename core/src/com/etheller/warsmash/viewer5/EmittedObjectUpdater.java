package com.etheller.warsmash.viewer5;

import java.util.ArrayList;
import java.util.List;

public class EmittedObjectUpdater {
	final List<EmittedObject> objects;
	private int alive;

	public EmittedObjectUpdater() {
		this.objects = new ArrayList<>();
		this.alive = 0;
	}

	public void add(final EmittedObject object) {
		this.objects.add(object);
		this.alive++;
	}

	public void update(final float dt) {
		for (int i = 0; i < this.alive; i++) {
			final EmittedObject object = this.objects.get(i);

			object.update(dt);

			if (object.health <= 0) {
				this.alive -= 1;

				object.emitter.kill(object);

				// 在本对象与最后一个存活对象之间交换位置。
				// 递减迭代器，使被交换的对象在本帧得到更新。
				if (i != this.alive) {
					this.objects.set(i, this.objects.remove(this.alive));
					i -= 1;
				}
				else {
					this.objects.remove(this.alive);
				}
			}
		}
	}
}
