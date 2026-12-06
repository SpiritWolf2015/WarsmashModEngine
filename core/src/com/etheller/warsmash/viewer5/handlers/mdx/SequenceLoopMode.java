package com.etheller.warsmash.viewer5.handlers.mdx;

public enum SequenceLoopMode {
	NEVER_LOOP,
	MODEL_LOOP,
	ALWAYS_LOOP,
	NEVER_LOOP_AND_HIDE_WHEN_DONE, // 由生成的特效使用
	LOOP_TO_NEXT_ANIMATION; // 由阿尔萨斯对战伊利丹的技术演示使用
}
