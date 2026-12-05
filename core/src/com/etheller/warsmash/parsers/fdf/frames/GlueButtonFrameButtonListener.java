package com.etheller.warsmash.parsers.fdf.frames;
import static com.etheller.warsmash.parsers.fdf.frames.GlueButtonFrame.*;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.etheller.warsmash.parsers.fdf.GameUI;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.ClickableFrame;

	public interface GlueButtonFrameButtonListener {
		void mouseDown(GameUI gameUI, Viewport uiViewport);

		void mouseUp(GameUI gameUI, Viewport uiViewport);

		void mouseDragged(GameUI rootFrame, Viewport uiViewport, float x, float y);

		GlueButtonFrameButtonListener DO_NOTHING = new GlueButtonFrameAnon701();

	}
