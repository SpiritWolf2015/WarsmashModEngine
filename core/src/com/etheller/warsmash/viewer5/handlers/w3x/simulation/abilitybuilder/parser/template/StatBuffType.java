package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.template;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.NonStackingStatBuffType;

public enum StatBuffType {

	ATK,
	ATKSPD,
	DEF,
	HPGEN,
	MAXHPGEN,
	MPGEN,
	MAXMPGEN,
	MVSPD,
	HPSTEAL,
	THORNS,
	MAXHP,
	MAXMP;
	private static final Logger LOGGER = LogManager.getLogger(StatBuffType.class);

	
	
	public NonStackingStatBuffType toNonStackingStatBuffType(boolean percentage) {
				{
			final Object _sw101 = this;
				if ((((Enum<?>) _sw101).name().equals("DEF"))) {

								if (percentage) {
									return NonStackingStatBuffType.DEFPCT;
								} else {
									return NonStackingStatBuffType.DEF;
								}

				}
				else if ((((Enum<?>) _sw101).name().equals("HPGEN"))) {

								if (percentage) {
									return NonStackingStatBuffType.HPGENPCT;
								} else {
									return NonStackingStatBuffType.HPGEN;
								}

				}
				else if ((((Enum<?>) _sw101).name().equals("MAXHPGEN"))) {

								if (percentage) {
									return NonStackingStatBuffType.MAXHPGENPCT;
								} else {
									return NonStackingStatBuffType.HPGEN;
								}

				}
				else if ((((Enum<?>) _sw101).name().equals("MAXMPGEN"))) {

								if (percentage) {
									return NonStackingStatBuffType.MAXMPGENPCT;
								} else {
									return NonStackingStatBuffType.MPGEN;
								}

				}
				else if ((((Enum<?>) _sw101).name().equals("MPGEN"))) {

								if (percentage) {
									return NonStackingStatBuffType.MPGENPCT;
								} else {
									return NonStackingStatBuffType.MPGEN;
								}

				}
				else if ((((Enum<?>) _sw101).name().equals("MAXHP"))) {

								if (percentage) {
									return NonStackingStatBuffType.MAXHPPCT;
								} else {
									return NonStackingStatBuffType.MAXHP;
								}

				}
				else if ((((Enum<?>) _sw101).name().equals("MAXMP"))) {

								if (percentage) {
									return NonStackingStatBuffType.MAXMPPCT;
								} else {
									return NonStackingStatBuffType.MAXMP;
								}

				}
				else if ((((Enum<?>) _sw101).name().equals("MVSPD"))) {

								if (percentage) {
									return NonStackingStatBuffType.MVSPDPCT;
								} else {
									return NonStackingStatBuffType.MVSPD;
								}

				}
				else if ((((Enum<?>) _sw101).name().equals("THORNS"))) {

								if (percentage) {
									return NonStackingStatBuffType.THORNSPCT;
								} else {
									return NonStackingStatBuffType.THORNS;
								}

				}
				else if ((((Enum<?>) _sw101).name().equals("ATKSPD"))) {

								return NonStackingStatBuffType.ATKSPD;

				}
				else if ((((Enum<?>) _sw101).name().equals("HPSTEAL"))) {

								return NonStackingStatBuffType.HPSTEAL;

				}
				else if ((((Enum<?>) _sw101).name().equals("ATK"))) {

								LOGGER.error("ERROR: Tried to convert Attack buff type with wrong function");
								return null;

				}
				else {

								LOGGER.error("ERROR: Tried to convert Attack buff type with wrong function");
								return null;

				}
		}
	}
	
	public NonStackingStatBuffType toAtkNonStackingStatBuffType(boolean percentage, boolean melee, boolean range) {
				{
			final Object _sw100 = this;
				if ((((Enum<?>) _sw100).name().equals("ATK"))) {

								if (percentage) {
									if (melee && range) {
										return NonStackingStatBuffType.ALLATKPCT;
									} else if (melee) {
										return NonStackingStatBuffType.MELEEATKPCT;
									} else if (range) {
										return NonStackingStatBuffType.RNGDATKPCT;
									}
								} else {
									if (melee && range) {
										return NonStackingStatBuffType.ALLATK;
									} else if (melee) {
										return NonStackingStatBuffType.MELEEATK;
									} else if (range) {
										return NonStackingStatBuffType.RNGDATK;
									}
								}
								LOGGER.error("ERROR: Tried to convert Attack buff with both melee and range set to false");
								return null;

				}
				else {

								LOGGER.error("ERROR: Tried to convert non-Attack buff type with wrong function");
								return null;

				}
		}
	}
}
