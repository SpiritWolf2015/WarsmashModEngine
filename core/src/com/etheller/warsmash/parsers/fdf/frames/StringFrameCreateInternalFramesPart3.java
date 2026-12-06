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

public class StringFrameCreateInternalFramesPart3 {
	public GlyphLayout glyphLayout;
	public float currentXCoordForFrames;
	public StringBuilder currentWord;
	public float usedHeight;
	public float currentXCoordForWord;
	public StringBuilder currentLine;
	public float usedWidthMax;
	public float startingBoundsWidth;
	public Color currentColor;
	public String wordString;
	public final StringFrame outer;
	public StringFrameCreateInternalFramesPart3(final StringFrame outer, final GlyphLayout glyphLayout, final float currentXCoordForFrames, final StringBuilder currentWord, final float usedHeight, final float currentXCoordForWord, final StringBuilder currentLine, final float usedWidthMax, final float startingBoundsWidth, final Color currentColor, final String wordString) {
		this.outer = outer;
		this.currentColor = currentColor;
		this.wordString = wordString;

		this.glyphLayout = glyphLayout;
		this.currentXCoordForFrames = currentXCoordForFrames;
		this.currentWord = currentWord;
		this.usedHeight = usedHeight;
		this.currentXCoordForWord = currentXCoordForWord;
		this.currentLine = currentLine;
		this.usedWidthMax = usedWidthMax;
		this.startingBoundsWidth = startingBoundsWidth;

	}

	public void run() {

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
																					singleStringFrame.addAnchor(
																							new AnchorDefinition(FramePoint.TOPLEFT, currentXCoordForFrames, -usedHeight));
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
																				usedHeight += this.outer.frameFont.getLineHeight();
																				currentXCoordForWord = 0;
																				currentXCoordForFrames = 0;
	}
}
