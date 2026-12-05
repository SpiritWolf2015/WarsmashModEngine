package com.etheller.warsmash.viewer5;
import static com.etheller.warsmash.viewer5.WorldScene.*;
import java.util.ArrayList;

	public final class WorldSceneInstanceProcessor implements ModelInstanceCallback {
public final WorldScene outer;
	public WorldSceneInstanceProcessor(final WorldScene outer) {
this.outer = outer;
}

		private float dt;
		private int frame;

		public WorldSceneInstanceProcessor reset(final float dt, final int frame) {
			this.dt = dt;
			this.frame = frame;
			return this;
		}

		@Override
		public void call(final ModelInstance instance) {
//			final ModelInstance instance = cell.instances.get(i);
			if (instance.rendered && (instance.cullFrame < frame) && instance.isVisible(this.outer.camera)) {
				instance.cullFrame = frame;

				if (instance.updateFrame < frame) {
					instance.update(dt, this.outer);
					if (!instance.rendered) {
						// it became hidden while it updated
						return;
					}
				}

				if (instance.isBatched()) {
					if (this.outer.currentBatchedInstance < this.outer.batchedInstances.size()) {
						this.outer.batchedInstances.set(this.outer.currentBatchedInstance++, instance);
					}
					else {
						this.outer.batchedInstances.add(instance);
						this.outer.currentBatchedInstance++;
					}
				}
				else {
					if (this.outer.currentInstance < this.outer.instances.size()) {
						this.outer.instances.set(this.outer.currentInstance++, instance);
					}
					else {
						this.outer.instances.add(instance);
						this.outer.currentInstance++;
					}
				}

				this.outer.visibleInstances += 1;
				for (int i = 0, l = instance.childrenInstances.size(); i < l; i++) {
					call(instance.childrenInstances.get(i));
				}
			}
		}
	}
