package com.etheller.warsmash.parsers.fdf.frames;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import org.junit.jupiter.api.Test;

/** 职责：验证转义序列状态回写把拆分帧的坐标、高度、宽度与颜色传回主循环。 */
public class StringFrameStateRestoreTest {

	private StringFrameCreateInternalFramesPart4 createMainLoop() {
		return new StringFrameCreateInternalFramesPart4(null, new GlyphLayout(), 0f, new StringBuilder(), 0f,
				new StringBuilder(), 0f, 0f, 0f);
	}

	private void assertRestored(final StringFrameCreateInternalFramesPart4 mainLoop,
			final StringFrameCreateInternalFramesStateRestore restore) {
		assertEquals(12f, mainLoop.currentXCoordForWord);
		assertEquals(34f, mainLoop.currentXCoordForFrames);
		assertEquals(56f, mainLoop.usedWidthMax);
		assertEquals(78f, mainLoop.usedHeight);
		assertEquals(Color.RED, restore.currentColor);
	}

	private void setPartState(final float wordX, final float frameX, final float maxWidth, final float height,
			final Color color, final StringFrameCreateInternalFramesPart1 part) {
		part.currentXCoordForWord = wordX;
		part.currentXCoordForFrames = frameX;
		part.usedWidthMax = maxWidth;
		part.usedHeight = height;
		part.currentColor = color;
	}

	private void setPartState(final float wordX, final float frameX, final float maxWidth, final float height,
			final Color color, final StringFrameCreateInternalFramesPart2 part) {
		part.currentXCoordForWord = wordX;
		part.currentXCoordForFrames = frameX;
		part.usedWidthMax = maxWidth;
		part.usedHeight = height;
		part.currentColor = color;
	}

	private void setPartState(final float wordX, final float frameX, final float maxWidth, final float height,
			final Color color, final StringFrameCreateInternalFramesPart3 part) {
		part.currentXCoordForWord = wordX;
		part.currentXCoordForFrames = frameX;
		part.usedWidthMax = maxWidth;
		part.usedHeight = height;
		part.currentColor = color;
	}

	@Test
	public void restoresPart1State() {
		final StringFrameCreateInternalFramesPart4 mainLoop = createMainLoop();
		final StringFrameCreateInternalFramesPart1 part = new StringFrameCreateInternalFramesPart1(null, 0f, 0f,
				Color.WHITE, new StringBuilder(), new StringBuilder(), 0f, 0, "", 0f, 0f, new GlyphLayout());
		setPartState(12f, 34f, 56f, 78f, Color.RED, part);
		final StringFrameCreateInternalFramesStateRestore restore = new StringFrameCreateInternalFramesStateRestore(
				mainLoop);
		restore.restoreFromPart1(part);
		assertRestored(mainLoop, restore);
	}

	@Test
	public void restoresPart2State() {
		final StringFrameCreateInternalFramesPart4 mainLoop = createMainLoop();
		final StringFrameCreateInternalFramesPart2 part = new StringFrameCreateInternalFramesPart2(null,
				new GlyphLayout(), 0f, new StringBuilder(), 0f, 0f, new StringBuilder(), 0f, 0f, Color.WHITE);
		setPartState(12f, 34f, 56f, 78f, Color.RED, part);
		final StringFrameCreateInternalFramesStateRestore restore = new StringFrameCreateInternalFramesStateRestore(
				mainLoop);
		restore.restoreFromPart2(part);
		assertRestored(mainLoop, restore);
	}

	@Test
	public void restoresPart3State() {
		final StringFrameCreateInternalFramesPart4 mainLoop = createMainLoop();
		final StringFrameCreateInternalFramesPart3 part = new StringFrameCreateInternalFramesPart3(null,
				new GlyphLayout(), 0f, new StringBuilder(), 0f, 0f, new StringBuilder(), 0f, 0f, Color.WHITE, "");
		setPartState(12f, 34f, 56f, 78f, Color.RED, part);
		final StringFrameCreateInternalFramesStateRestore restore = new StringFrameCreateInternalFramesStateRestore(
				mainLoop);
		restore.restoreFromPart3(part);
		assertRestored(mainLoop, restore);
	}
}
