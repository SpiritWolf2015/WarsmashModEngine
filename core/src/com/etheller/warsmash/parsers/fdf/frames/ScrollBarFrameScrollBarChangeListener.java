package com.etheller.warsmash.parsers.fdf.frames;
import static com.etheller.warsmash.parsers.fdf.frames.ScrollBarFrame.*;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.etheller.warsmash.parsers.fdf.GameUI;
import com.etheller.warsmash.parsers.fdf.datamodel.FramePoint;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.ClickableFrame;

	public interface ScrollBarFrameScrollBarChangeListener {
		void onChange(GameUI gameUI, Viewport uiViewport, int newValue);

		ScrollBarFrameScrollBarChangeListener DO_NOTHING = new ScrollBarFrameAnon201();
	}
