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

public class StringFrame extends AbstractRenderableFrame {
	 final List<SingleStringFrame> internalFrames = new ArrayList<>();
	 Color color;
	private String text = "Default string";
	 String displayText = this.text;
	private final TextJustify justifyH;
	private TextJustify justifyV;
	 final BitmapFont frameFont;
	 Color fontShadowColor;
	 float fontShadowOffsetX;
	 float fontShadowOffsetY;
	 float alpha = 1.0f;
	 final SimpleFrame internalFramesContainer;
	 float predictedViewportHeight;
	 float predictedViewportWidth;

	static ShapeRenderer shapeRenderer = new ShapeRenderer();
	private final Color fontHighlightColor;
	private final Color fontDisabledColor;
	private final Color fontColor;
	private boolean passwordField;

	public StringFrame(final String name, final UIFrame parent, final Color color, final TextJustify justifyH,
			final TextJustify justifyV, final BitmapFont frameFont, final String text, final Color fontHighlightColor,
			final Color fontDisabledColor) {
		super(name, parent);
		this.fontColor = color;
		this.color = color;
		this.justifyH = justifyH;
		this.justifyV = justifyV;
		this.frameFont = frameFont;
		this.text = text;
		this.displayText = text;
		this.fontHighlightColor = fontHighlightColor;
		this.fontDisabledColor = fontDisabledColor;
		this.internalFramesContainer = new SimpleFrame(null, this);
	}

	public void setJustifyV(final TextJustify justifyV) {
		this.justifyV = justifyV;
	}

	public String getText() {
		return this.text;
	}

	public String getDisplayText() {
		return this.displayText;
	}

	public void setText(final String text, final GameUI gameUI, final Viewport viewport) {
		if (text == null) {
			throw new IllegalArgumentException();
		}
		this.text = text;
		if (this.passwordField) {
			final StringBuilder displayTextBuilder = new StringBuilder();
			for (int i = 0; i < text.length(); i++) {
				displayTextBuilder.append('*');
			}
			this.displayText = displayTextBuilder.toString();
		}
		else {
			this.displayText = text;
		}
		positionBounds(gameUI, viewport);
	}

	public void setColor(final Color color) {
		for (final SingleStringFrame internalFrame : this.internalFrames) {
			if (internalFrame.getColor() == this.color) {
				internalFrame.setColor(color);
			}
		}
		this.color = color;
	}

	public Color getColor() {
		return this.color;
	}

	public Color getFontOriginalColor() {
		return this.fontColor;
	}

	public Color getFontDisabledColor() {
		return this.fontDisabledColor;
	}

	public Color getFontHighlightColor() {
		return this.fontHighlightColor;
	}

	public void setFontShadowColor(final Color fontShadowColor) {
		this.fontShadowColor = fontShadowColor;
		for (final SingleStringFrame internalFrame : this.internalFrames) {
			internalFrame.setFontShadowColor(fontShadowColor);
		}
	}

	public void setFontShadowOffsetX(final float fontShadowOffsetX) {
		this.fontShadowOffsetX = fontShadowOffsetX;
		for (final SingleStringFrame internalFrame : this.internalFrames) {
			internalFrame.setFontShadowOffsetX(fontShadowOffsetX);
		}
	}

	public void setFontShadowOffsetY(final float fontShadowOffsetY) {
		this.fontShadowOffsetY = fontShadowOffsetY;
		for (final SingleStringFrame internalFrame : this.internalFrames) {
			internalFrame.setFontShadowOffsetY(fontShadowOffsetY);
		}
	}

	@Override
	protected void internalRender(final SpriteBatch batch, final BitmapFont baseFont, final GlyphLayout glyphLayout) {
		this.internalFramesContainer.render(batch, baseFont, glyphLayout);

		if (GameUI.DEBUG) {
			batch.end();
			shapeRenderer.setProjectionMatrix(batch.getProjectionMatrix());
			shapeRenderer.setColor(1f, 1f, 1f, 1f);
			shapeRenderer.begin(ShapeType.Line);
			shapeRenderer.rect(this.renderBounds.x, this.renderBounds.y, this.renderBounds.width,
					this.renderBounds.height);

			shapeRenderer.end();

			batch.begin();
		}
	}

	@Override
	public void positionBounds(final GameUI gameUI, final Viewport viewport) {
		createInternalFrames(gameUI.getGlyphLayout());
		if (getAssignedHeight() == 0) {
			this.renderBounds.height = getPredictedViewportHeight();
		}
		if (getAssignedWidth() == 0) {
			this.renderBounds.width = getPredictedViewportWidth();
		}
		super.positionBounds(gameUI, viewport);
	}

	@Override
	protected void innerPositionBounds(final GameUI gameUI, final Viewport viewport) {
		this.internalFramesContainer.positionBounds(gameUI, viewport);
	}

	private void createInternalFrames(final GlyphLayout glyphLayout) {
		for (final SingleStringFrame internalFrame : this.internalFrames) {
			this.internalFramesContainer.remove(internalFrame);
		}
		this.internalFrames.clear();
		final StringBuilder currentLine = new StringBuilder();
		final StringBuilder currentWord = new StringBuilder();
		float currentXCoordForWord = 0;
		float currentXCoordForFrames = 0;
		final float usedWidth = 0;
		float usedHeight = 0;
		float usedWidthMax = 0;
		final float startingBoundsWidth = getAssignedWidth();
		final boolean firstInLine = false;new StringFrameCreateInternalFramesPart4(this, glyphLayout, currentXCoordForFrames, currentWord, currentXCoordForWord, currentLine, usedWidthMax, usedHeight, startingBoundsWidth).run();
				{
			final Object _sw178 = this.justifyH;
				if ((((Enum<?>) _sw178).name().equals("CENTER"))) {

											{
									final Object _sw12 = this.justifyV;
										if ((((Enum<?>) _sw12).name().equals("MIDDLE"))) {

															this.internalFramesContainer.addAnchor(new AnchorDefinition(FramePoint.CENTER, 0, 0));


										}
										else if ((((Enum<?>) _sw12).name().equals("BOTTOM"))) {

															this.internalFramesContainer.addAnchor(new AnchorDefinition(FramePoint.BOTTOM, 0, 0));


										}
										else if ((((Enum<?>) _sw12).name().equals("TOP"))) {

															this.internalFramesContainer.addAnchor(new AnchorDefinition(FramePoint.TOP, 0, 0));


										}
										else {

															this.internalFramesContainer.addAnchor(new AnchorDefinition(FramePoint.TOP, 0, 0));


										}
								}


				}
				else if ((((Enum<?>) _sw178).name().equals("RIGHT"))) {

											{
									final Object _sw11 = this.justifyV;
										if ((((Enum<?>) _sw11).name().equals("MIDDLE"))) {

															this.internalFramesContainer.addAnchor(new AnchorDefinition(FramePoint.RIGHT, 0, 0));


										}
										else if ((((Enum<?>) _sw11).name().equals("BOTTOM"))) {

															this.internalFramesContainer.addAnchor(new AnchorDefinition(FramePoint.BOTTOMRIGHT, 0, 0));


										}
										else if ((((Enum<?>) _sw11).name().equals("TOP"))) {

															this.internalFramesContainer.addAnchor(new AnchorDefinition(FramePoint.TOPRIGHT, 0, 0));


										}
										else {

															this.internalFramesContainer.addAnchor(new AnchorDefinition(FramePoint.TOPRIGHT, 0, 0));


										}
								}


				}
				else if ((((Enum<?>) _sw178).name().equals("LEFT"))) {

											{
									final Object _sw10 = this.justifyV;
										if ((((Enum<?>) _sw10).name().equals("MIDDLE"))) {

															this.internalFramesContainer.addAnchor(new AnchorDefinition(FramePoint.LEFT, 0, 0));


										}
										else if ((((Enum<?>) _sw10).name().equals("BOTTOM"))) {

															this.internalFramesContainer.addAnchor(new AnchorDefinition(FramePoint.BOTTOMLEFT, 0, 0));


										}
										else if ((((Enum<?>) _sw10).name().equals("TOP"))) {

															this.internalFramesContainer.addAnchor(new AnchorDefinition(FramePoint.TOPLEFT, 0, 0));


										}
										else {

															this.internalFramesContainer.addAnchor(new AnchorDefinition(FramePoint.TOPLEFT, 0, 0));


										}
								}


				}
				else {

											{
									final Object _sw10 = this.justifyV;
										if ((((Enum<?>) _sw10).name().equals("MIDDLE"))) {

															this.internalFramesContainer.addAnchor(new AnchorDefinition(FramePoint.LEFT, 0, 0));


										}
										else if ((((Enum<?>) _sw10).name().equals("BOTTOM"))) {

															this.internalFramesContainer.addAnchor(new AnchorDefinition(FramePoint.BOTTOMLEFT, 0, 0));


										}
										else if ((((Enum<?>) _sw10).name().equals("TOP"))) {

															this.internalFramesContainer.addAnchor(new AnchorDefinition(FramePoint.TOPLEFT, 0, 0));


										}
										else {

															this.internalFramesContainer.addAnchor(new AnchorDefinition(FramePoint.TOPLEFT, 0, 0));


										}
								}


				}
		}

		for (final SingleStringFrame internalFrame : this.internalFrames) {
			this.internalFramesContainer.add(internalFrame);
		}
	}

	public void setAlpha(final float alpha) {
		this.alpha = alpha;
		for (final SingleStringFrame internalFrame : this.internalFrames) {
			internalFrame.setAlpha(alpha);
		}

	}

	public float getPredictedViewportHeight() {
		return this.predictedViewportHeight;
	}

	public float getPredictedViewportWidth() {
		return this.predictedViewportWidth;
	}

	public BitmapFont getFrameFont() {
		return this.frameFont;
	}

	public void setPasswordField(final boolean passwordField) {
		this.passwordField = passwordField;
	}
}
