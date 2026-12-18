package com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.Test;

/** 职责：用固定字符串与列表验证目标类型枚举的别名分派、集合解析与句柄序号。 */
public class CTargetTypeContractTest {

	private static final String[][] ALIASES = {
			{ "air", "AIR" },
			{ "alive", "aliv", "ALIVE" },
			{ "allies", "alli", "ally", "ALLIES" },
			{ "dead", "DEAD" },
			{ "debris", "debr", "DEBRIS" },
			{ "enemies", "enem", "enemy", "ENEMIES" },
			{ "ground", "grou", "GROUND" },
			{ "hero", "HERO" },
			{ "invulnerable", "invu", "INVULNERABLE" },
			{ "item", "ITEM" },
			{ "mechanical", "mech", "MECHANICAL" },
			{ "neutral", "neut", "NEUTRAL" },
			{ "none", "NONE" },
			{ "nonhero", "nonh", "NONHERO" },
			{ "nonsapper", "NONSAPPER" },
			{ "notself", "nots", "NOTSELF" },
			{ "organic", "orga", "ORGANIC" },
			{ "player", "play", "PLAYERUNITS" },
			{ "sapper", "SAPPER" },
			{ "self", "SELF" },
			{ "structure", "stru", "STRUCTURE" },
			{ "terrain", "terr", "TERRAIN" },
			{ "tree", "TREE" },
			{ "vulnerable", "vuln", "VULNERABLE" },
			{ "wall", "WALL" },
			{ "ward", "WARD" },
			{ "ancient", "ANCIENT" },
			{ "nonancient", "NONANCIENT" },
			{ "friend", "frie", "FRIEND" },
			{ "bridge", "BRIDGE" },
			{ "decoration", "deco", "DECORATION" }
	};

	@Test
	public void everyAliasResolvesToItsEnumValue() {
		for (int group = 0; group < ALIASES.length; group++) {
			final CTargetType expected = CTargetType.valueOf(ALIASES[group][ALIASES[group].length - 1]);
			for (int i = 0; i < ALIASES[group].length - 1; i++) {
				final String alias = ALIASES[group][i];
				assertSame(expected, CTargetType.parseTargetType(alias), "alias " + alias);
				assertSame(expected, CTargetType.parseTargetType(alias.toUpperCase()), "upper " + alias);
			}
		}
	}

	@Test
	public void nullAndUnknownStringsReturnNull() {
		assertNull(CTargetType.parseTargetType(null));
		assertNull(CTargetType.parseTargetType(""));
		assertNull(CTargetType.parseTargetType("notATarget"));
		assertNull(CTargetType.parseTargetType("GROUND "));
	}

	@Test
	public void stringSetParsingSkipsUnknownTokensAndDuplicates() {
		final EnumSet<CTargetType> types = CTargetType.parseTargetTypeSet("air,ground,unknown,AIR,hero");
		assertEquals(3, types.size());
		assertTrue(types.contains(CTargetType.AIR));
		assertTrue(types.contains(CTargetType.GROUND));
		assertTrue(types.contains(CTargetType.HERO));
		assertTrue(CTargetType.parseTargetTypeSet("none,notATarget").contains(CTargetType.NONE));
		assertTrue(CTargetType.parseTargetTypeSet("").isEmpty());
	}

	@Test
	public void listSetParsingKeepsOnlyKnownValues() {
		final List<String> input = new ArrayList<>();
		input.add("enemy");
		input.add("mech");
		input.add("unknown");
		input.add("enemies");
		final EnumSet<CTargetType> types = CTargetType.parseTargetTypeSet(input);
		assertEquals(2, types.size());
		assertTrue(types.contains(CTargetType.ENEMIES));
		assertTrue(types.contains(CTargetType.MECHANICAL));
		assertTrue(CTargetType.parseTargetTypeSet(new ArrayList<>()).isEmpty());
	}

	@Test
	public void valuesAndHandleIdsFollowDeclarationOrder() {
		assertEquals(CTargetType.values().length, CTargetType.VALUES.length);
		assertEquals(0, CTargetType.AIR.getHandleId());
		assertEquals(CTargetType.ANCIENT.ordinal(), CTargetType.ANCIENT.getHandleId());
		assertSame(CTargetType.WARD, CTargetType.valueOf("WARD"));
	}
}
