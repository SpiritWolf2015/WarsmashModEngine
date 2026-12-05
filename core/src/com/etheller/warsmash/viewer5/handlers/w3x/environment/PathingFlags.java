package com.etheller.warsmash.viewer5.handlers.w3x.environment;
import static com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingGrid.*;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.badlogic.gdx.math.Rectangle;
import com.etheller.warsmash.parsers.w3x.wpm.War3MapWpm;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWorldCollision;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.pathing.CBuildingPathingType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.vision.CPlayerFogOfWar;

	public  final class PathingFlags {
		public static short UNWALKABLE = 0x2;
		public static short UNFLYABLE = 0x4;
		public static short UNBUILDABLE = 0x8;
		public static short BLOCKVISION = 0x10;
		public static short BLIGHTED = 0x20;
		public static short UNSWIMABLE = 0x40; // PROBABLY, didn't confirm this flag value is accurate
		public static short BOUDNARY = 0xF0;

		public static boolean isPathingFlag(final short pathingValue, final int flag) {
			return (pathingValue & flag) != 0;
		}

		public static boolean isPathingFlag(final short pathingValue, final CBuildingPathingType pathingType) {
						{
				final Object _sw54 = pathingType;
					if ((((Enum<?>) _sw54).name().equals("BLIGHTED"))) {

										return PathingFlags.isPathingFlag(pathingValue, PathingFlags.BLIGHTED);

					}
					else if ((((Enum<?>) _sw54).name().equals("UNAMPH"))) {

										return PathingFlags.isPathingFlag(pathingValue, PathingFlags.UNWALKABLE)
												&& PathingFlags.isPathingFlag(pathingValue, PathingFlags.UNSWIMABLE);

					}
					else if ((((Enum<?>) _sw54).name().equals("UNBUILDABLE"))) {

										return PathingFlags.isPathingFlag(pathingValue, PathingFlags.UNBUILDABLE);

					}
					else if ((((Enum<?>) _sw54).name().equals("UNFLOAT"))) {

										return PathingFlags.isPathingFlag(pathingValue, PathingFlags.UNSWIMABLE);

					}
					else if ((((Enum<?>) _sw54).name().equals("UNFLYABLE"))) {

										return PathingFlags.isPathingFlag(pathingValue, PathingFlags.UNFLYABLE);

					}
					else if ((((Enum<?>) _sw54).name().equals("UNWALKABLE"))) {

										return PathingFlags.isPathingFlag(pathingValue, PathingFlags.UNWALKABLE);

					}
					else if ((((Enum<?>) _sw54).name().equals("BLOCKVISION"))) {

										return PathingFlags.isPathingFlag(pathingValue, PathingFlags.BLOCKVISION);

					}
					else {

										return false;

					}
			}
		}

		PathingFlags() {
		}
	}
