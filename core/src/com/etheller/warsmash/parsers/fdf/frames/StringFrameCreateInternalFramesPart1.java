package com.etheller.warsmash.parsers.fdf.frames;
import java.util.ArrayList;
import java.util.List;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.etheller.warsmash.parsers.fdf.GameUI;
import com.etheller.warsmash.parsers.fdf.datamodel.AnchorDefinition;
import com.etheller.warsmash.parsers.fdf.datamodel.FramePoint;
import com.etheller.warsmash.parsers.fdf.datamodel.TextJustify;

public class StringFrameCreateInternalFramesPart1 {
	public float currentXCoordForWord;
	public float currentXCoordForFrames;
	public Color currentColor;
	public StringBuilder currentWord;
	public StringBuilder currentLine;
	public float usedHeight;
	public int colorInt;
	public String wordString;
	public float startingBoundsWidth;
	public float usedWidthMax;
	public GlyphLayout glyphLayout;
	public final StringFrame outer;
	public StringFrameCreateInternalFramesPart1(final StringFrame outer, final float currentXCoordForWord, final float currentXCoordForFrames, final Color currentColor, final StringBuilder currentWord, final StringBuilder currentLine, final float usedHeight, final int colorInt, final String wordString, final float startingBoundsWidth, final float usedWidthMax, final GlyphLayout glyphLayout) {
		this.outer = outer;
		this.currentXCoordForWord = currentXCoordForWord;
		this.currentXCoordForFrames = currentXCoordForFrames;
		this.currentColor = currentColor;
		this.currentWord = currentWord;
		this.currentLine = currentLine;
		this.usedHeight = usedHeight;
		this.colorInt = colorInt;
		this.wordString = wordString;
		this.startingBoundsWidth = startingBoundsWidth;
		this.usedWidthMax = usedWidthMax;
		this.glyphLayout = glyphLayout;

	}

	public void run() {

																						currentWord.setLength(0);
																						glyphLayout.setText(this.outer.frameFont, wordString);
																						final float wordWidth = glyphLayout.width;
																						if ((startingBoundsWidth > 0)
																								&& ((currentXCoordForWord + wordWidth) >= startingBoundsWidth)) {
																							final String currentLineString = currentLine.toString();
																							currentLine.setLength(0);
																							glyphLayout.setText(this.outer.frameFont, currentLineString);
																							usedWidthMax = Math.max(currentXCoordForFrames + glyphLayout.width, usedWidthMax);
																							final SingleStringFrame singleStringFrame = new SingleStringFrame(currentLineString,
																									this.outer.internalFramesContainer, currentColor, TextJustify.LEFT,
																									TextJustify.TOP, this.outer.frameFont);
																							singleStringFrame.setHeight(this.outer.frameFont.getLineHeight());
																							singleStringFrame.setWidth(glyphLayout.width);
																							singleStringFrame.setAlpha(this.outer.alpha);
																							singleStringFrame.setFontShadowColor(this.outer.fontShadowColor);
																							singleStringFrame.setFontShadowOffsetX(this.outer.fontShadowOffsetX);
																							singleStringFrame.setFontShadowOffsetY(this.outer.fontShadowOffsetY);
																							singleStringFrame.addAnchor(new AnchorDefinition(FramePoint.TOPLEFT,
																									currentXCoordForFrames, usedHeight));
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
																								this.outer.internalFramesContainer, currentColor, TextJustify.LEFT, TextJustify.TOP,
																								this.outer.frameFont);
																						singleStringFrame.setHeight(this.outer.frameFont.getLineHeight());
																						singleStringFrame.setWidth(glyphLayout.width);
																						singleStringFrame.setAlpha(this.outer.alpha);
																						singleStringFrame.setFontShadowColor(this.outer.fontShadowColor);
																						singleStringFrame.setFontShadowOffsetX(this.outer.fontShadowOffsetX);
																						singleStringFrame.setFontShadowOffsetY(this.outer.fontShadowOffsetY);
																						singleStringFrame.addAnchor(
																								new AnchorDefinition(FramePoint.TOPLEFT, currentXCoordForFrames, -usedHeight));
																						this.outer.internalFrames.add(singleStringFrame);
																						currentXCoordForFrames = currentXCoordForWord;

																						currentColor = new Color((colorInt << 8) | (colorInt >>> 24)
																								| 0xFF /* always show, hacky setting alpha=1 */);
	}
}
