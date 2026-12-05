package com.etheller.warsmash.viewer5.handlers.w3x.ui.dialog;

import com.badlogic.gdx.utils.viewport.Viewport;
import com.etheller.warsmash.parsers.fdf.GameUI;
import com.etheller.warsmash.parsers.fdf.datamodel.AnchorDefinition;
import com.etheller.warsmash.parsers.fdf.datamodel.FramePoint;
import com.etheller.warsmash.parsers.fdf.frames.BackdropFrame;
import com.etheller.warsmash.parsers.fdf.frames.ClickConsumingTextureFrame;
import com.etheller.warsmash.parsers.fdf.frames.GlueTextButtonFrame;
import com.etheller.warsmash.parsers.fdf.frames.SimpleFrame;
import com.etheller.warsmash.parsers.fdf.frames.StringFrame;
import com.etheller.warsmash.parsers.fdf.frames.TextureFrame;
import com.etheller.warsmash.parsers.fdf.frames.UIFrame;

public class DialogWar3Runnable101 implements Runnable {
	private final DialogWar3 outer;
	private final Runnable runnable;

	public DialogWar3Runnable101(final DialogWar3 outer, final Runnable runnable) {
		this.outer = outer;
		this.runnable = runnable;
	}

	@Override
	public void run() {
				if (this.runnable != null) {
					this.runnable.run();
				}
				this.outer.dialogWar3.setVisible(false);
				}
}
