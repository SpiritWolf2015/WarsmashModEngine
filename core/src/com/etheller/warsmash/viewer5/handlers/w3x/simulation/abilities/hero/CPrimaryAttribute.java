package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.hero;

public enum CPrimaryAttribute {
	STRENGTH,
	INTELLIGENCE,
	AGILITY;

	public static CPrimaryAttribute parsePrimaryAttribute(final String targetTypeString) {
		if (targetTypeString == null) {
			return STRENGTH;
		}
				{
			final Object _sw90 = targetTypeString.toUpperCase();
				if (("STR".equals(_sw90))) {

								return STRENGTH;

				}
				else if (("INT".equals(_sw90))) {

								return INTELLIGENCE;

				}
				else if (("AGI".equals(_sw90))) {

								return AGILITY;

				}
				else {

								return STRENGTH;

				}
		}
	}
}
