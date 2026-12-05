package com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat;

import java.util.EnumSet;
import java.util.List;

import com.etheller.interpreter.ast.util.CHandle;

public enum CTargetType implements CHandle {
	AIR,
	ALIVE,
	ALLIES,
	DEAD,
	DEBRIS,
	ENEMIES,
	GROUND,
	HERO,
	INVULNERABLE,
	ITEM,
	MECHANICAL,
	NEUTRAL,
	NONE,
	NONHERO,
	NONSAPPER,
	NOTSELF,
	ORGANIC,
	PLAYERUNITS,
	SAPPER,
	SELF,
	STRUCTURE,
	TERRAIN,
	TREE,
	VULNERABLE,
	WALL,
	WARD,
	ANCIENT,
	NONANCIENT,
	FRIEND,
	BRIDGE,
	DECORATION,
	// BELOW: internal values:
	NON_MAGIC_IMMUNE,
	NON_ETHEREAL

	;

	public final static CTargetType[] VALUES = values();

	public static CTargetType parseTargetType(final String targetTypeString) {
		if (targetTypeString == null) {
			return null;
		}
				{
			final Object _sw106 = targetTypeString.toLowerCase();
				if (("air".equals(_sw106))) {

								return AIR;

				}
				else if (("alive".equals(_sw106)) || ("aliv".equals(_sw106))) {

								return ALIVE;

				}
				else if (("allies".equals(_sw106)) || ("alli".equals(_sw106)) || ("ally".equals(_sw106))) {

								return ALLIES;

				}
				else if (("dead".equals(_sw106))) {

								return DEAD;

				}
				else if (("debris".equals(_sw106)) || ("debr".equals(_sw106))) {

								return DEBRIS;

				}
				else if (("enemies".equals(_sw106)) || ("enem".equals(_sw106)) || ("enemy".equals(_sw106))) {

								return ENEMIES;

				}
				else if (("ground".equals(_sw106)) || ("grou".equals(_sw106))) {

								return GROUND;

				}
				else if (("hero".equals(_sw106))) {

								return HERO;

				}
				else if (("invulnerable".equals(_sw106)) || ("invu".equals(_sw106))) {

								return INVULNERABLE;

				}
				else if (("item".equals(_sw106))) {

								return ITEM;

				}
				else if (("mechanical".equals(_sw106)) || ("mech".equals(_sw106))) {

								return MECHANICAL;

				}
				else if (("neutral".equals(_sw106)) || ("neut".equals(_sw106))) {

								return NEUTRAL;

				}
				else if (("none".equals(_sw106))) {

								return NONE;

				}
				else if (("nonhero".equals(_sw106)) || ("nonh".equals(_sw106))) {

								return NONHERO;

				}
				else if (("nonsapper".equals(_sw106))) {

								return NONSAPPER;

				}
				else if (("notself".equals(_sw106)) || ("nots".equals(_sw106))) {

								return NOTSELF;

				}
				else if (("organic".equals(_sw106)) || ("orga".equals(_sw106))) {

								return ORGANIC;

				}
				else if (("player".equals(_sw106)) || ("play".equals(_sw106))) {

								return PLAYERUNITS;

				}
				else if (("sapper".equals(_sw106))) {

								return SAPPER;

				}
				else if (("self".equals(_sw106))) {

								return SELF;

				}
				else if (("structure".equals(_sw106)) || ("stru".equals(_sw106))) {

								return STRUCTURE;

				}
				else if (("terrain".equals(_sw106)) || ("terr".equals(_sw106))) {

								return TERRAIN;

				}
				else if (("tree".equals(_sw106))) {

								return TREE;

				}
				else if (("vulnerable".equals(_sw106)) || ("vuln".equals(_sw106))) {

								return VULNERABLE;

				}
				else if (("wall".equals(_sw106))) {

								return WALL;

				}
				else if (("ward".equals(_sw106))) {

								return WARD;

				}
				else if (("ancient".equals(_sw106))) {

								return ANCIENT;

				}
				else if (("nonancient".equals(_sw106))) {

								return NONANCIENT;

				}
				else if (("friend".equals(_sw106)) || ("frie".equals(_sw106))) {

								return FRIEND;

				}
				else if (("bridge".equals(_sw106))) {

								return BRIDGE;

				}
				else if (("decoration".equals(_sw106)) || ("deco".equals(_sw106))) {

								return DECORATION;

				}
				else {

								return null;

				}
		}
	}

	public static EnumSet<CTargetType> parseTargetTypeSet(final String targetTypeString) {
		final EnumSet<CTargetType> types = EnumSet.noneOf(CTargetType.class);
		for (final String type : targetTypeString.split(",")) {
			final CTargetType parsedType = parseTargetType(type);
			if (parsedType != null) {
				types.add(parsedType);
			}
		}
		return types;
	}

	public static EnumSet<CTargetType> parseTargetTypeSet(final List<String> targetTypeStrings) {
		final EnumSet<CTargetType> types = EnumSet.noneOf(CTargetType.class);
		for (final String type : targetTypeStrings) {
			final CTargetType parsedType = parseTargetType(type);
			if (parsedType != null) {
				types.add(parsedType);
			}
		}
		return types;
	}

	@Override
	public int getHandleId() {
		return ordinal();
	}
}
