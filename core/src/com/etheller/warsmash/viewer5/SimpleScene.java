package com.etheller.warsmash.viewer5;

import java.util.ArrayList;
import java.util.List;

public class SimpleScene extends Scene {
	private final List<ModelInstance> allInstances = new ArrayList<>();

	public SimpleScene(final ModelViewer viewer, final SceneLightManager lightManager) {
		super(viewer, lightManager);
		this.visibleCells = 1;
		this.visibleInstances = 0;
	}

	@Override
	public void instanceMoved(final ModelInstance instance, final float x, final float y) {
		if (instance.left == -1) {
			instance.left = 0;
			this.allInstances.add(instance);
		}
	}

	@Override
	protected void innerRemove(final ModelInstance instance) {
		this.allInstances.remove(instance);
		instance.left = -1;
	}

	@Override
	public void clear() {
		for (final ModelInstance instance : this.allInstances) {
			instance.scene = null;
		}
		this.allInstances.clear();
	}

	@Override
	protected void innerUpdate(final float dt, final int frame) {

		// 更新并收集全部可见实例。
		for (final ModelInstance instance : new ArrayList<>(this.allInstances)) {
			// 下面：目前的 SimpleScene 不检查实例可见性。
			// 它本就追求简单、模型数量少、渲染一切，
			// dont check visible. Then I had to add a call to isVisible() because it
			// 并赋予深度，这挺疯狂的。
			instance.isVisible(this.camera);
			if (instance.rendered && (instance.cullFrame < frame)) {
				instance.cullFrame = frame;

				if (instance.updateFrame < frame) {
					instance.update(dt, this);
					if (!instance.rendered) {
						// 它在更新期间变为隐藏
						continue;
					}
				}

				if (instance.isBatched()) {
					if (this.currentBatchedInstance < this.batchedInstances.size()) {
						this.batchedInstances.set(this.currentBatchedInstance++, instance);
					}
					else {
						this.batchedInstances.add(instance);
						this.currentBatchedInstance++;
					}
				}
				else {
					if (this.currentInstance < this.instances.size()) {
						this.instances.set(this.currentInstance++, instance);
					}
					else {
						this.instances.add(instance);
						this.currentInstance++;
					}
				}

			}
		}
	}

}
