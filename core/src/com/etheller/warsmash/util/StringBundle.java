package com.etheller.warsmash.util;

public interface StringBundle {
	String getString(String string);

	String getStringCaseSensitive(final String key);

	StringBundle EMPTY = new StringBundleAnon701();
}
