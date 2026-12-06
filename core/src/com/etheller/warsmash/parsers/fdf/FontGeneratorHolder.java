package com.etheller.warsmash.parsers.fdf;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.utils.IntMap;

public class FontGeneratorHolder {
	private final FreeTypeFontGenerator generator;
	private final IntMap<BitmapFont> sizeToFont;

	public FontGeneratorHolder(final FreeTypeFontGenerator generator) {
		this.generator = generator;
		this.sizeToFont = new IntMap<>();
	}

	public BitmapFont generateFont(final FreeTypeFontParameter parameter) {
		BitmapFont font = this.sizeToFont.get(parameter.size);
		if (font == null) {
			parameter.incremental = true; // 启用增量式以支持非 ASCII 字符，例如 freetype 字体含中文字符时。
			font = this.generator.generateFont(parameter);
			this.sizeToFont.put(parameter.size, font);
		}
		return font;
	}

	public void dispose() {
		this.generator.dispose();
		// 待办：也许需要释放字体
	}
}
