package com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


public enum CRegenType {

	NONE, ALWAYS, BLIGHT, DAY, NIGHT;
	private static final Logger LOGGER = LogManager.getLogger(CRegenType.class);


	public static CRegenType parseRegenType(final String typeString) {
		try {
			return valueOf(typeString.toUpperCase());
		}
		catch (final Exception exc) {
			LOGGER.catching(exc);
			return NONE;
		}
	}
}
