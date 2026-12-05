package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities;
import static com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.COrderButton.*;

import com.etheller.interpreter.ast.util.CExtensibleHandleAbstract;

	public  enum JassOrderButtonType {
		INSTANT_NO_TARGET,
		UNIT_TARGET,
		POINT_TARGET,
		UNIT_OR_POINT_TARGET,
		INSTANT_NO_TARGET_NO_INTERRUPT,
		PASSIVE,
		MENU;

		public static JassOrderButtonType[] VALUES = values();
	}
