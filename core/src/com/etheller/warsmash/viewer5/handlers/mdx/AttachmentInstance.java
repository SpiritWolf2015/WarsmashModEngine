package com.etheller.warsmash.viewer5.handlers.mdx;

import com.etheller.warsmash.viewer5.UpdatableObject;

public class AttachmentInstance implements UpdatableObject {
	private static final float[] visbilityHeap = new float[1];

	private final MdxComplexInstance instance;
	private final Attachment attachment;
	public MdxComplexInstance internalInstance;
	private boolean initialized;

	public AttachmentInstance(final MdxComplexInstance instance, final Attachment attachment) {
		this.instance = instance;
		this.attachment = attachment;
	}

	@Override
	public void update(final float dt, final boolean objectVisible) {
		final MdxComplexInstance internalInstance = this.internalInstance;
		if (internalInstance.model.ok) {
			if (!objectVisible) {
				internalInstance.hide();
			}
			else {
				this.attachment.getVisibility(visbilityHeap, this.instance.sequence, this.instance.frame,
						this.instance.counter);

				if (visbilityHeap[0] > 0.1) {
					// 父实例可能实际上并不在场景中。
					// 加载本地模型时会发生这种情况：加载是即时的，而加入
					// 场景总是在之后进行。
					// 因此在这里动态处理。
					this.instance.scene.addInstance(internalInstance);

					if (internalInstance.hidden()) {
						internalInstance.show();

						// 每当 attachment 再次变为可见，就重启它的第一个序列。
						internalInstance.setSequence(0);
					}
				}
				else {
					internalInstance.hide();
				}
			}
		}
	}

	public void initialize() {
		final MdxModel internalModel = attachment.internalModel;
		final MdxComplexInstance internalInstance = (MdxComplexInstance) internalModel.addInstance();

		internalInstance.setSequenceLoopMode(SequenceLoopMode.ALWAYS_LOOP);
		internalInstance.dontInheritScaling = false;
		internalInstance.hide();
		internalInstance.setParent(instance.nodes[attachment.objectId]);
		internalInstance.setAnimationSpeed(instance.getAnimationSpeed());
		this.internalInstance = internalInstance;
		this.initialized = true;
	}
}
