package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

public interface CWidgetFilterFunction {
	boolean call(CWidget unit);

	CWidgetFilterFunction ACCEPT_ALL = new CWidgetFilterFunctionAnon202();

	CWidgetFilterFunction ACCEPT_ALL_LIVING = new CWidgetFilterFunctionAnon201();
}
