package com.etheller.warsmash.viewer5.handlers.w3x.simulation.pathing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.EnumSet;

import org.junit.jupiter.api.Test;

/** 职责：验证建筑寻路类型的字符串解析与列表集合分派。 */
public class CBuildingPathingTypeContractTest {

	@Test
	public void parsePathingTypeHandlesPlaceholdersAndCase() {
		assertNull(CBuildingPathingType.parsePathingType("_"));
		assertNull(CBuildingPathingType.parsePathingType(""));
		assertSame(CBuildingPathingType.UNWALKABLE, CBuildingPathingType.parsePathingType("unwalkable"));
		assertSame(CBuildingPathingType.BLIGHTED, CBuildingPathingType.parsePathingType("BLIGHTED"));
		assertSame(CBuildingPathingType.BLOCKVISION, CBuildingPathingType.parsePathingType("BlockVision"));
		assertEquals(7, CBuildingPathingType.values().length);
	}

	@Test
	public void unknownPathingTypeNameIsRejected() {
		try {
			CBuildingPathingType.parsePathingType("notAType");
			fail("Expected an unknown pathing type name to be rejected");
		}
		catch (final IllegalArgumentException exception) {
			assertTrue(exception.getMessage().contains("NOTATYPE"));
		}
	}

	@Test
	public void listSetSkipsPlaceholdersAndKeepsDistinctValues() {
		final EnumSet<CBuildingPathingType> types = CBuildingPathingType
				.parsePathingTypeListSet("unwalkable,_,,BLOCKVISION,unwalkable");
		assertEquals(2, types.size());
		assertTrue(types.contains(CBuildingPathingType.UNWALKABLE));
		assertTrue(types.contains(CBuildingPathingType.BLOCKVISION));
		assertTrue(CBuildingPathingType.parsePathingTypeListSet("_").isEmpty());
	}
}
