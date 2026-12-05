package com.etheller.warsmash.parsers.fdf.frames;

import java.util.ArrayList;
import java.util.List;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.etheller.warsmash.parsers.fdf.GameUI;
import com.etheller.warsmash.parsers.fdf.datamodel.FramePoint;
import com.etheller.warsmash.parsers.fdf.datamodel.MenuItem;
import com.etheller.warsmash.parsers.fdf.datamodel.TextJustify;

public class MenuFrameAnon901 implements Runnable {
	private final MenuFrame outer;
	private final int childIndex;

	public MenuFrameAnon901(final MenuFrame outer, final int childIndex) {
		this.outer = outer;
		this.childIndex = childIndex;
	}

				@Override
				public void run() {
					this.outer.doClick(Input.Buttons.LEFT, this.childIndex);
				}
			}
