package com.etheller.warsmash.parsers.fdf.frames;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.etheller.warsmash.parsers.fdf.datamodel.AnchorDefinition;
import com.etheller.warsmash.parsers.fdf.datamodel.FramePoint;
import com.etheller.warsmash.parsers.fdf.datamodel.TextJustify;

public class StringFrameCreateInternalFramesPart4 {
	public GlyphLayout glyphLayout;
	public float currentXCoordForFrames;
	public StringBuilder currentWord;
	public float currentXCoordForWord;
	public StringBuilder currentLine;
	public float usedWidthMax;
	public float usedHeight;
	public float startingBoundsWidth;
	public final StringFrame outer;
	public StringFrameCreateInternalFramesPart4(final StringFrame outer, final GlyphLayout glyphLayout,
			final float currentXCoordForFrames, final StringBuilder currentWord, final float currentXCoordForWord,
			final StringBuilder currentLine, final float usedWidthMax, final float usedHeight,
			final float startingBoundsWidth) {
		this.outer = outer;
		this.glyphLayout = glyphLayout;
		this.currentXCoordForFrames = currentXCoordForFrames;
		this.currentWord = currentWord;
		this.currentXCoordForWord = currentXCoordForWord;
		this.currentLine = currentLine;
		this.usedWidthMax = usedWidthMax;
		this.usedHeight = usedHeight;
		this.startingBoundsWidth = startingBoundsWidth;

	}

	public void run() {

		Color currentColor = this.outer.color;
		final StringFrameCreateInternalFramesStateRestore stateRestore = new StringFrameCreateInternalFramesStateRestore(this);
		final String displayTextToUse = this.outer.displayText;
		for (int i = 0; i < displayTextToUse.length(); i++) {
			final char c = displayTextToUse.charAt(i); {
				final Object _sw179 = c;
					if ((((Character) _sw179) == '|')) {
							{
										// 特殊控制字符
										if ((i + 1) < displayTextToUse.length()) {
											final char escapedCharacter = displayTextToUse.charAt(i + 1); {
												final Object _sw13 = escapedCharacter;
													if ((((Character) _sw13) == 'c') || (((Character) _sw13) == 'C')) {

																				if ((i + 9) < displayTextToUse.length()) {
																					int colorInt = 0;
																					try {
																						final String upperCase = displayTextToUse.substring(i + 2, i + 10).toUpperCase();
																						colorInt = (int) Long.parseLong(upperCase, 16);
																					}
																					catch (final NumberFormatException exc) {
																						currentWord.append(c);

																					}
																					i += 9; {
															final String wordString = currentWord.toString();
															final StringFrameCreateInternalFramesPart1 part1 =
																	new StringFrameCreateInternalFramesPart1(this.outer, currentXCoordForWord,
																			currentXCoordForFrames, currentColor, currentWord, currentLine, usedHeight,
																			colorInt, wordString, startingBoundsWidth, usedWidthMax, glyphLayout);
															part1.run();
																													stateRestore.restoreFromPart1(part1);
																													currentColor = stateRestore.currentColor;
														}
																				}


													} else if ((((Character) _sw13) == 'r') || (((Character) _sw13) == 'R')) {

																				i++;
															final StringFrameCreateInternalFramesPart2 part2 =
																	new StringFrameCreateInternalFramesPart2(this.outer, glyphLayout, currentXCoordForFrames,
																			currentWord, usedHeight, currentXCoordForWord, currentLine, usedWidthMax,
																			startingBoundsWidth, currentColor);
															part2.run();
																													stateRestore.restoreFromPart2(part2);
																													currentColor = stateRestore.currentColor;


													} else if ((((Character) _sw13) == 'n') || (((Character) _sw13) == 'N')) {
															{

																				final String wordString = currentWord.toString();
															final StringFrameCreateInternalFramesPart3 part3 =
																	new StringFrameCreateInternalFramesPart3(this.outer, glyphLayout, currentXCoordForFrames,
																			currentWord, usedHeight, currentXCoordForWord, currentLine, usedWidthMax,
																			startingBoundsWidth, currentColor, wordString);
															part3.run();
																													stateRestore.restoreFromPart3(part3);
																													currentColor = stateRestore.currentColor;

																			}
																				i++;


													} else {

																				currentWord.append(c);


													}
											}
										}
									}


					} else if ((((Character) _sw179) == ' ')) {
							{
										currentWord.append(' ');
										final String wordString = currentWord.toString();
										currentWord.setLength(0);
										glyphLayout.setText(this.outer.frameFont, wordString);
										final float wordWidth = glyphLayout.width;
										if ((startingBoundsWidth > 0) && ((currentXCoordForWord + wordWidth) >= startingBoundsWidth)) {
											final String currentLineString = currentLine.toString();
											currentLine.setLength(0);
											glyphLayout.setText(this.outer.frameFont, currentLineString);
											usedWidthMax = Math.max(currentXCoordForFrames + glyphLayout.width, usedWidthMax);
											final SingleStringFrame singleStringFrame = new SingleStringFrame(currentLineString,
													this.outer.internalFramesContainer, currentColor, TextJustify.LEFT, TextJustify.TOP,
													this.outer.frameFont);
											singleStringFrame.setHeight(this.outer.frameFont.getLineHeight());
											singleStringFrame.setWidth(glyphLayout.width);
											singleStringFrame.setAlpha(this.outer.alpha);
											singleStringFrame.setFontShadowColor(this.outer.fontShadowColor);
											singleStringFrame.setFontShadowOffsetX(this.outer.fontShadowOffsetX);
											singleStringFrame.setFontShadowOffsetY(this.outer.fontShadowOffsetY);
											singleStringFrame
													.addAnchor(new AnchorDefinition(FramePoint.TOPLEFT, currentXCoordForFrames, -usedHeight));
											this.outer.internalFrames.add(singleStringFrame);
											usedHeight += this.outer.frameFont.getLineHeight();
											currentXCoordForWord = 0;
											currentXCoordForFrames = 0;
										}
										currentXCoordForWord += wordWidth;
										currentLine.append(wordString);

									}

					} else if ((((Character) _sw179) == '\n') || (((Character) _sw179) == '\r')) {
							{
										final String wordString = currentWord.toString();
										currentWord.setLength(0);
										glyphLayout.setText(this.outer.frameFont, wordString);
										final float wordWidth = glyphLayout.width;
										if ((startingBoundsWidth > 0) && ((currentXCoordForWord + wordWidth) >= startingBoundsWidth)) {
											final String currentLineString = currentLine.toString();
											currentLine.setLength(0);
											glyphLayout.setText(this.outer.frameFont, currentLineString);
											usedWidthMax = Math.max(currentXCoordForFrames + glyphLayout.width, usedWidthMax);
											final SingleStringFrame singleStringFrame = new SingleStringFrame(currentLineString,
													this.outer.internalFramesContainer, currentColor, TextJustify.LEFT, TextJustify.TOP,
													this.outer.frameFont);
											singleStringFrame.setHeight(this.outer.frameFont.getLineHeight());
											singleStringFrame.setWidth(glyphLayout.width);
											singleStringFrame.setAlpha(this.outer.alpha);
											singleStringFrame.setFontShadowColor(this.outer.fontShadowColor);
											singleStringFrame.setFontShadowOffsetX(this.outer.fontShadowOffsetX);
											singleStringFrame.setFontShadowOffsetY(this.outer.fontShadowOffsetY);
											singleStringFrame
													.addAnchor(new AnchorDefinition(FramePoint.TOPLEFT, currentXCoordForFrames, -usedHeight));
											this.outer.internalFrames.add(singleStringFrame);
											usedHeight += this.outer.frameFont.getLineHeight();
											currentXCoordForWord = 0;
											currentXCoordForFrames = 0;
										}
										currentXCoordForWord += wordWidth;
										currentLine.append(wordString);

										final String currentLineString = currentLine.toString();
										currentLine.setLength(0);
										glyphLayout.setText(this.outer.frameFont, currentLineString);
										usedWidthMax = Math.max(currentXCoordForFrames + glyphLayout.width, usedWidthMax);
										final SingleStringFrame singleStringFrame = new SingleStringFrame(currentLineString,
												this.outer.internalFramesContainer, currentColor, TextJustify.LEFT, TextJustify.TOP, this.outer.frameFont);
										singleStringFrame.setHeight(this.outer.frameFont.getLineHeight());
										singleStringFrame.setWidth(glyphLayout.width);
										singleStringFrame.setAlpha(this.outer.alpha);
										singleStringFrame.setFontShadowColor(this.outer.fontShadowColor);
										singleStringFrame.setFontShadowOffsetX(this.outer.fontShadowOffsetX);
										singleStringFrame.setFontShadowOffsetY(this.outer.fontShadowOffsetY);
										singleStringFrame
												.addAnchor(new AnchorDefinition(FramePoint.TOPLEFT, currentXCoordForFrames, -usedHeight));
										this.outer.internalFrames.add(singleStringFrame);
										usedHeight += this.outer.frameFont.getLineHeight();
										currentXCoordForWord = 0;
										currentXCoordForFrames = 0;

									}


					} else {

										currentWord.append(c);


					}
			}
		} {

			final String wordString = currentWord.toString();
			currentWord.setLength(0);
			glyphLayout.setText(this.outer.frameFont, wordString);
			final float wordWidth = glyphLayout.width;
			if ((startingBoundsWidth > 0) && ((currentXCoordForWord + wordWidth) >= startingBoundsWidth)) {
				final String currentLineString = currentLine.toString();
				currentLine.setLength(0);
				glyphLayout.setText(this.outer.frameFont, currentLineString);
				usedWidthMax = Math.max(currentXCoordForFrames + glyphLayout.width, usedWidthMax);
				final SingleStringFrame singleStringFrame = new SingleStringFrame(currentLineString,
						this.outer.internalFramesContainer, currentColor, TextJustify.LEFT, TextJustify.TOP, this.outer.frameFont);
				singleStringFrame.setHeight(this.outer.frameFont.getLineHeight());
				singleStringFrame.setWidth(glyphLayout.width);
				singleStringFrame.setAlpha(this.outer.alpha);
				singleStringFrame.setFontShadowColor(this.outer.fontShadowColor);
				singleStringFrame.setFontShadowOffsetX(this.outer.fontShadowOffsetX);
				singleStringFrame.setFontShadowOffsetY(this.outer.fontShadowOffsetY);
				singleStringFrame
						.addAnchor(new AnchorDefinition(FramePoint.TOPLEFT, currentXCoordForFrames, -usedHeight));
				this.outer.internalFrames.add(singleStringFrame);
				usedHeight += this.outer.frameFont.getLineHeight();
				currentXCoordForWord = 0;
				currentXCoordForFrames = 0;
			}
			currentXCoordForWord += wordWidth;
			currentLine.append(wordString);

			final String currentLineString = currentLine.toString();
			currentLine.setLength(0);
			glyphLayout.setText(this.outer.frameFont, currentLineString);
			usedWidthMax = Math.max(currentXCoordForFrames + glyphLayout.width, usedWidthMax);
			final SingleStringFrame singleStringFrame = new SingleStringFrame(currentLineString,
					this.outer.internalFramesContainer, currentColor, TextJustify.LEFT, TextJustify.TOP, this.outer.frameFont);
			singleStringFrame.setHeight(this.outer.frameFont.getLineHeight());
			singleStringFrame.setWidth(glyphLayout.width);
			singleStringFrame.setAlpha(this.outer.alpha);
			singleStringFrame.setFontShadowColor(this.outer.fontShadowColor);
			singleStringFrame.setFontShadowOffsetX(this.outer.fontShadowOffsetX);
			singleStringFrame.setFontShadowOffsetY(this.outer.fontShadowOffsetY);
			singleStringFrame.addAnchor(new AnchorDefinition(FramePoint.TOPLEFT, currentXCoordForFrames, -usedHeight));
			this.outer.internalFrames.add(singleStringFrame);
			currentXCoordForFrames = currentXCoordForWord;
			usedHeight += this.outer.frameFont.getCapHeight();
		}

		this.outer.internalFramesContainer.setWidth(usedWidthMax);
		this.outer.internalFramesContainer.setHeight(usedHeight);
		this.outer.predictedViewportHeight = (usedHeight - this.outer.frameFont.getCapHeight())
				+ this.outer.frameFont.getLineHeight();
		this.outer.predictedViewportWidth = usedWidthMax;

		this.outer.internalFramesContainer.clearFramePointAssignments();
	}
}
