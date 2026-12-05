package com.etheller.warsmash.viewer5.handlers.w3x.simulation;


public class CWidgetFilterFunctionAnon201 implements CWidgetFilterFunction {

	public CWidgetFilterFunctionAnon201() {
	}

	@Override
	public boolean call(final CWidget unit) {
			return !unit.isDead();
			}
}
