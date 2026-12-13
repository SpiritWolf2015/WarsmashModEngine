package com.etheller.warsmash.parsers.w3x.w3e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** 职责：验证 W3E 环境文件在空流下的默认值与集合初值。 */
public class War3MapW3eTest {

	@Test
	public void nullStreamKeepsDefaults() throws Exception {
		final War3MapW3e environment = new War3MapW3e(null);
		assertEquals('A', environment.getTileset());
		assertEquals(0, environment.getVersion());
		assertEquals(0, environment.getHasCustomTileset());
		assertNotNull(environment.getGroundTiles());
		assertTrue(environment.getGroundTiles().isEmpty());
		assertNotNull(environment.getCliffTiles());
		assertTrue(environment.getCliffTiles().isEmpty());
		assertEquals(2, environment.getMapSize().length);
		assertEquals(2, environment.getCenterOffset().length);
	}

	@Test
	public void settersRoundTrip() throws Exception {
		final War3MapW3e environment = new War3MapW3e(null);
		environment.setVersion(11);
		environment.setTileset('L');
		environment.setHasCustomTileset(1);
		assertEquals(11, environment.getVersion());
		assertEquals('L', environment.getTileset());
		assertEquals(1, environment.getHasCustomTileset());
	}
}
