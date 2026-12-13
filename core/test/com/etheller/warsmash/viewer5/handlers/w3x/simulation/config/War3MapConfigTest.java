package com.etheller.warsmash.viewer5.handlers.w3x.simulation.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

/** 职责：验证地图配置的起始位置、玩家数量与玩家槽位初值。 */
public class War3MapConfigTest {

	@Test
	public void startLocationsKeepCoordinates() {
		final War3MapConfig config = new War3MapConfig(16);
		config.defineStartLocation(0, 1024.0f, -2048.0f);
		assertEquals(1024.0f, config.getStartLoc(0).getX(), 0.0001f);
		assertEquals(-2048.0f, config.getStartLoc(0).getY(), 0.0001f);
		assertNotNull(config.getStartLoc(15));
	}

	@Test
	public void playerAndTeamCountsRoundTrip() {
		final War3MapConfig config = new War3MapConfig(16);
		config.setPlayerCount(4);
		config.setTeamCount(2);
		assertEquals(4, config.getPlayerCount());
		assertEquals(2, config.getTeamCount());
		assertNotNull(config.getPlayer(0));
	}
}
