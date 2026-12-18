package com.etheller.warsmash.viewer5.handlers.w3x.simulation.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CMapControl;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CMapFlag;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CMapPlacement;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerColor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CGameSpeed;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CGameType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CMapDensity;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CMapDifficulty;

import org.junit.jupiter.api.Test;

/** 职责：验证地图配置的文本字段、游戏类型与地图标志、枚举设置与起始位置访问器。 */
public class War3MapConfigRemainingContractTest {

	@Test
	public void textAndCountFieldsRoundTrip() {
		final War3MapConfig config = new War3MapConfig(16);
		assertNull(config.getMapName());
		assertNull(config.getMapDescription());
		config.setMapName("Test Map");
		config.setMapDescription("A description");
		assertEquals("Test Map", config.getMapName());
		assertEquals("A description", config.getMapDescription());
		config.setTeamCount(3);
		config.setPlayerCount(6);
		assertEquals(3, config.getTeamCount());
		assertEquals(6, config.getPlayerCount());
	}

	@Test
	public void gameTypesAndMapFlagsDefaultToFalse() {
		final War3MapConfig config = new War3MapConfig(16);
		assertFalse(config.isGameTypeSupported(CGameType.MELEE));
		assertFalse(config.isMapFlagSet(CMapFlag.MAP_FOG_HIDE_TERRAIN));
		config.setGameTypeSupported(CGameType.MELEE, true);
		config.setGameTypeSupported(CGameType.FFA, false);
		config.setMapFlag(CMapFlag.MAP_FOG_HIDE_TERRAIN, true);
		config.setMapFlag(CMapFlag.MAP_OBSERVERS, false);
		assertTrue(config.isGameTypeSupported(CGameType.MELEE));
		assertFalse(config.isGameTypeSupported(CGameType.FFA));
		assertFalse(config.isGameTypeSupported(CGameType.BLIZ));
		assertTrue(config.isMapFlagSet(CMapFlag.MAP_FOG_HIDE_TERRAIN));
		assertFalse(config.isMapFlagSet(CMapFlag.MAP_OBSERVERS));
		assertFalse(config.isMapFlagSet(CMapFlag.MAP_USE_HANDICAPS));
		assertNull(config.getGameTypeSelected());
	}

	@Test
	public void enumSettingsAndStartLocationsRoundTrip() {
		final War3MapConfig config = new War3MapConfig(16);
		assertNull(config.getPlacement());
		assertNull(config.getGameSpeed());
		assertNull(config.getGameDifficulty());
		assertNull(config.getResourceDensity());
		assertNull(config.getCreatureDensity());
		config.setPlacement(CMapPlacement.FIXED);
		config.setGameSpeed(CGameSpeed.FASTEST);
		config.setGameDifficulty(CMapDifficulty.INSANE);
		config.setResourceDensity(CMapDensity.HEAVY);
		config.setCreatureDensity(CMapDensity.LIGHT);
		assertSame(CMapPlacement.FIXED, config.getPlacement());
		assertSame(CGameSpeed.FASTEST, config.getGameSpeed());
		assertSame(CMapDifficulty.INSANE, config.getGameDifficulty());
		assertSame(CMapDensity.HEAVY, config.getResourceDensity());
		assertSame(CMapDensity.LIGHT, config.getCreatureDensity());
		config.defineStartLocation(2, 100f, -200f);
		assertEquals(100f, config.getStartLocationX(2), 0.0001f);
		assertEquals(-200f, config.getStartLocationY(2), 0.0001f);
		assertSame(CMapControl.NEUTRAL, config.getPlayer(15).getController());
	}

	@Test
	public void setColorUsesEnumOrdinal() {
		final War3MapConfig config = new War3MapConfig(16);
		final CBasePlayer player = config.getPlayer(0);
		config.setColor(player, CPlayerColor.MAROON);
		assertEquals(CPlayerColor.MAROON.ordinal(), player.getColor());
	}
}
