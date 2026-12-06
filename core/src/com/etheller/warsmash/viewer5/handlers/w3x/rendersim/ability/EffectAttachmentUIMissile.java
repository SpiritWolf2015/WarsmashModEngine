package com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability;

import java.util.List;

/** 保存渲染世界投射物数据。之后大概应改名，去掉名称里的 "UI"。
 */
public class EffectAttachmentUIMissile extends EffectAttachmentUI {

	private float arc;

	public EffectAttachmentUIMissile(String modelPath, List<String> attachmentPoint, float arc) {
		super(modelPath, attachmentPoint);
		this.arc = arc;
	}

	public float getArc() {
		return arc;
	}
}
