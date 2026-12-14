package com.etheller.warsmash.parsers.fdf;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.etheller.warsmash.parsers.fdf.datamodel.FontDefinition;
import com.etheller.warsmash.parsers.fdf.datamodel.FrameDefinition;
import com.etheller.warsmash.parsers.fdf.frames.ScrollBarFrame;
import com.etheller.warsmash.parsers.fdf.frames.TextAreaFrame;
import com.etheller.warsmash.parsers.fdf.frames.UIFrame;

public class GameUIInflatePart5 {
	public FrameDefinition parentDefinitionIfAvailable;
	public Viewport viewport2;
	public TextAreaFrame controlFrame;
	public FrameDefinition frameDefinition;
	public BitmapFont frameFont;
	public boolean inDecorateFileNames;
	public UIFrame inflatedFrame;
	public final GameUI outer;
	public GameUIInflatePart5(final GameUI outer,
			final FrameDefinition parentDefinitionIfAvailable,
			final Viewport viewport2,
			final TextAreaFrame controlFrame,
			final FrameDefinition frameDefinition,
			final BitmapFont frameFont) {
		this.outer = outer;

		this.parentDefinitionIfAvailable = parentDefinitionIfAvailable;
		this.viewport2 = viewport2;
		this.controlFrame = controlFrame;
		this.frameDefinition = frameDefinition;
		this.frameFont = frameFont;

	}

	public void run() {

									// 待办：本不该把自身重复放入 this.outer 映射两次，但目前确实如此
									// 因为通用分支之前已发生嵌套的 inflate 调用
									// mapping
									this.outer.nameToFrame.put(frameDefinition.getName(), controlFrame);
									final String controlBackdropKey = frameDefinition.getString("ControlBackdrop");
									final String listBoxScrollBarKey = frameDefinition.getString("TextAreaScrollBar");
									final Float textAreaLineHeight = frameDefinition.getFloat("TextAreaLineHeight");
									if (textAreaLineHeight != null) {
										controlFrame.setLineHeight(this.outer.convertY(viewport2, textAreaLineHeight));
									}
									final Float textAreaLineGap = frameDefinition.getFloat("TextAreaLineGap");
									if (textAreaLineGap != null) {
										controlFrame.setLineGap(this.outer.convertY(viewport2, textAreaLineGap));
									}
									final Float textAreaInset = frameDefinition.getFloat("TextAreaInset");
									if (textAreaInset != null) {
										controlFrame.setInset(this.outer.convertY(viewport2, textAreaInset));
									}
									final Float textAreaMaxLines = frameDefinition.getFloat("TextAreaMaxLines");
									if (textAreaMaxLines != null) {
										controlFrame.setMaxLines(textAreaMaxLines.intValue());
									}

									FontDefinition font = frameDefinition.getFont("FrameFont");
									if ((font == null) && (parentDefinitionIfAvailable != null)) {
										font = parentDefinitionIfAvailable.getFont("FrameFont");
									}
									this.outer.fontParam.size = (int) this.outer.convertY(viewport2,
											(font == null ? (textAreaLineHeight == null ? 0.06f : textAreaLineHeight)
													: font.getFontSize()));
									if (this.outer.fontParam.size == 0) {
										this.outer.fontParam.size = 24;
									}
									frameFont = this.outer.dynamicFontGeneratorHolder
											.getFontGenerator(font == null ? "MasterFont" : font.getFontName())
											.generateFont(this.outer.fontParam);
									controlFrame.setFrameFont(frameFont);
									for (final FrameDefinition childDefinition : frameDefinition.getInnerFrames()) {
										if (childDefinition.getName().equals(controlBackdropKey)) {
											final UIFrame inflatedChild = this.outer.inflate(childDefinition, controlFrame, frameDefinition,
													inDecorateFileNames || childDefinition.has("DecorateFileNames"));
											inflatedChild.setSetAllPoints(true);
											controlFrame.setControlBackdrop(inflatedChild);
										} else if (childDefinition.getName().equals(listBoxScrollBarKey)) {
											final UIFrame inflatedChild = this.outer.inflate(childDefinition, controlFrame, frameDefinition,
													inDecorateFileNames || childDefinition.has("DecorateFileNames"));
											controlFrame.setScrollBarFrame((ScrollBarFrame) inflatedChild);
										}
									}
									if (controlFrame.getScrollBarFrame() == null) {
										// 待办：this.outer 大概不该这样工作
										for (final FrameDefinition childDefinition : frameDefinition.getInnerFrames()) {
											if (childDefinition.getFrameType().equals("SCROLLBAR")) {
												final UIFrame inflatedChild = this.outer.inflate(childDefinition, controlFrame, frameDefinition,
														inDecorateFileNames || childDefinition.has("DecorateFileNames"));
												controlFrame.setScrollBarFrame((ScrollBarFrame) inflatedChild);
											}
										}
									}
									inflatedFrame = controlFrame;
	}
}
