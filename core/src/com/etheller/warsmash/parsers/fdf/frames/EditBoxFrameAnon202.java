package com.etheller.warsmash.parsers.fdf.frames;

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

public class EditBoxFrameAnon202 implements EditBoxFrame.CharacterFilter {

	public EditBoxFrameAnon202() {
	}

	@Override
	public boolean allow(final char character) {
				return Character.isAlphabetic(character) || Character.isDigit(character) || (character == ' ');
				}
}
