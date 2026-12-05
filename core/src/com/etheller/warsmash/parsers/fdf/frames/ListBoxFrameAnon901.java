package com.etheller.warsmash.parsers.fdf.frames;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.etheller.warsmash.util.AbstractListItemDisplay;
import com.etheller.warsmash.util.AbstractListItemProperty;
import com.etheller.warsmash.util.ListItemEnum;
import com.etheller.warsmash.datasources.DataSource;
import com.etheller.warsmash.parsers.fdf.GameUI;
import com.etheller.warsmash.parsers.fdf.datamodel.FramePoint;

public class ListBoxFrameAnon901 implements Comparator<AbstractListItemProperty> {
	private final ListBoxFrame outer;

	public ListBoxFrameAnon901(final ListBoxFrame outer) {
		this.outer = outer;
	}

			@Override
			public int compare(AbstractListItemProperty arg0, AbstractListItemProperty arg1) {
				return arg0.compare(arg1);
			}
		}
