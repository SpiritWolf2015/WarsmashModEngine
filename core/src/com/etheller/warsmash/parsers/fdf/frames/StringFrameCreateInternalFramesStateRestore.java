package com.etheller.warsmash.parsers.fdf.frames;

import com.badlogic.gdx.graphics.Color;

/** 职责：把拆分后的内部帧构建状态回写到主循环，避免转义序列之后状态丢失。 */
public class StringFrameCreateInternalFramesStateRestore {
	public Color currentColor;
	private final StringFrameCreateInternalFramesPart4 outer;

	public StringFrameCreateInternalFramesStateRestore(final StringFrameCreateInternalFramesPart4 outer) {
		this.outer = outer;
	}

	public void restoreFromPart1(final StringFrameCreateInternalFramesPart1 part) {
		restore(part.currentXCoordForWord, part.currentXCoordForFrames, part.usedWidthMax, part.usedHeight,
				part.currentColor);
	}

	public void restoreFromPart2(final StringFrameCreateInternalFramesPart2 part) {
		restore(part.currentXCoordForWord, part.currentXCoordForFrames, part.usedWidthMax, part.usedHeight,
				part.currentColor);
	}

	public void restoreFromPart3(final StringFrameCreateInternalFramesPart3 part) {
		restore(part.currentXCoordForWord, part.currentXCoordForFrames, part.usedWidthMax, part.usedHeight,
				part.currentColor);
	}

	private void restore(final float currentXCoordForWord, final float currentXCoordForFrames,
			final float usedWidthMax, final float usedHeight, final Color currentColor) {
		this.outer.currentXCoordForWord = currentXCoordForWord;
		this.outer.currentXCoordForFrames = currentXCoordForFrames;
		this.outer.usedWidthMax = usedWidthMax;
		this.outer.usedHeight = usedHeight;
		this.currentColor = currentColor;
	}
}
