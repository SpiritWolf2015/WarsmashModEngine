package com.etheller.warsmash.parsers.w3x.w3i;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** 职责：验证 W3I 地图信息在空流下的集合与数组初值。 */
public class War3MapW3iTest {

	@Test
	public void nullStreamKeepsEmptyCollections() throws Exception {
		final War3MapW3i info = new War3MapW3i(null);
		assertNotNull(info.getPlayers());
		assertTrue(info.getPlayers().isEmpty());
		assertNotNull(info.getForces());
		assertTrue(info.getForces().isEmpty());
		assertNotNull(info.getUpgradeAvailabilityChanges());
		assertNotNull(info.getTechAvailabilityChanges());
		assertNotNull(info.getRandomUnitTables());
		assertNotNull(info.getRandomItemTables());
		assertEquals(4, info.getFogColor().length);
		assertEquals(2, info.getFogHeight().length);
	}
}
