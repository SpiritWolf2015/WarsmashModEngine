package com.etheller.warsmash.parsers.fdf.frames;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.etheller.warsmash.parsers.fdf.GameUI;
import com.etheller.warsmash.parsers.fdf.frames.MenuFrame.MenuClickListener;

public class PopupMenuFrameRunnable1 implements Runnable {
	private final PopupMenuFrame outer;

	public PopupMenuFrameRunnable1(final PopupMenuFrame outer) {
		this.outer = outer;
	}

	@Override
	public void run() {
				if (this.outer.popupMenuFrame != null) {
					this.outer.popupMenuFrame.setVisible(!this.outer.popupMenuFrame.isVisible());
				}
			}
}
