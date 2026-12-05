package com.etheller.warsmash.parsers.fdf.frames;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.etheller.warsmash.parsers.fdf.GameUI;
import com.etheller.warsmash.parsers.fdf.datamodel.FramePoint;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.ClickableFrame;

public class ScrollBarFrameAnon702 implements GlueButtonFrame.ButtonListener {
	private final ScrollBarFrame outer;

	public ScrollBarFrameAnon702(final ScrollBarFrame outer) {
		this.outer = outer;
	}

			@Override
			public void mouseDown(final GameUI gameUI, final Viewport uiViewport) {

			}

			@Override
			public void mouseUp(final GameUI gameUI, final Viewport uiViewport) {
				this.outer.setValue(gameUI, uiViewport, this.outer.scrollValuePercent - this.outer.stepSize);
			}

			@Override
			public void mouseDragged(final GameUI rootFrame, final Viewport uiViewport, final float x, final float y) {

			}
		}
