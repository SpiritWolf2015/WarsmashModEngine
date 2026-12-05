package com.etheller.warsmash.parsers.fdf.frames;
import static com.etheller.warsmash.parsers.fdf.frames.EditBoxFrame.*;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.TimeUtils;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.etheller.warsmash.parsers.fdf.GameUI;
import com.etheller.warsmash.parsers.fdf.datamodel.FramePoint;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.FocusableFrame;

	public  interface CharacterFilter {
		boolean allow(char character);

		CharacterFilter DEFAULT = new EditBoxFrameAnon202();

		CharacterFilter ACCOUNT = new EditBoxFrameAnon201();
	}
