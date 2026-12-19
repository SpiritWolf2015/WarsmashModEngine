package com.etheller.warsmash.units;

import java.util.HashMap;
import java.util.Map;

import com.etheller.warsmash.util.StringBundle;

/** 职责：为本地化名称装配提供固定键到文本的具名字符串资源。 */
public class FixedLocalizedStringBundle implements StringBundle {

	private final Map<String, String> values = new HashMap<>();

	public FixedLocalizedStringBundle() {
		this.values.put("WESTRING_UNKNOWN", "Unknown");
		this.values.put("WESTRING_QUOTED", "\"Localized\"");
		this.values.put("WESTRING_SUFFIX", "the Brave");
		this.values.put("WESTRING_FIRST", "First");
	}

	@Override
	public String getString(final String string) {
		final String value = this.values.get(string.toUpperCase());
		return value == null ? string : value;
	}

	@Override
	public String getStringCaseSensitive(final String key) {
		return getString(key);
	}
}
