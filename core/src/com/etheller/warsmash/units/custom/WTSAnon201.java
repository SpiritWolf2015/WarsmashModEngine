package com.etheller.warsmash.units.custom;


public class WTSAnon201 implements WTS {

	public WTSAnon201() {
	}

	@Override
	public String get(final int key) {
			return "TRIGSTR_" + key;
			}
}
