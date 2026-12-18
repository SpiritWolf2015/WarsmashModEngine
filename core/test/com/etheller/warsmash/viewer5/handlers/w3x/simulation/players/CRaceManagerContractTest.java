package com.etheller.warsmash.viewer5.handlers.w3x.simulation.players;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

/** 职责：用内存条目验证玩家颜色、种族管理器分派与玩家枚举的固定结果。 */
public class CRaceManagerContractTest {

	private static CRaceManager manager() {
		final CRaceManager manager = new CRaceManager();
		manager.addRace("human", 1, 1);
		manager.addRace("orc", 2, 2);
		manager.addRace("nightelf", 4, 4);
		manager.build();
		return manager;
	}

	@Test
	public void playerColorLookupRespectsBounds() {
		assertEquals(CPlayerColor.values().length, CPlayerColor.VALUES.length);
		assertSame(CPlayerColor.RED, CPlayerColor.getColorByIndex(0));
		assertSame(CPlayerColor.BLUE, CPlayerColor.getColorByIndex(1));
		assertSame(CPlayerColor.PEANUT, CPlayerColor.getColorByIndex(CPlayerColor.VALUES.length - 1));
		assertNull(CPlayerColor.getColorByIndex(-1));
		assertNull(CPlayerColor.getColorByIndex(CPlayerColor.VALUES.length));
		assertEquals(0, CPlayerColor.RED.getHandleId());
		assertEquals(CPlayerColor.MAROON.ordinal(), CPlayerColor.MAROON.getHandleId());
	}

	@Test
	public void buildPopulatesRacesAndPreferences() {
		final CRaceManager manager = manager();
		assertEquals(3, manager.getEntryCount());
		assertNull(manager.getRacePreferenceById(0));
		assertEquals(1, manager.getRace(1).getId());
		assertEquals(2, manager.getRace(2).getId());
		assertNull(manager.getRace(3));
		assertNull(manager.getRace(0));
		assertNull(manager.getRace(5));
		assertNull(manager.getRace(-1));
		assertNotNull(manager.getRandomRacePreference());
		assertNotNull(manager.getRacePreference(1));
		assertNotNull(manager.getRacePreference(2));
		assertNotNull(manager.getRacePreference(8));
		assertNull(manager.getRacePreference(3));
		assertNull(manager.getRacePreferenceById(-1));
		assertNull(manager.getRacePreferenceById(99));
	}

	@Test
	public void entryLookupsFallBackToFirstEntry() {
		final CRaceManager manager = manager();
		final CRace human = new CRace(1);
		final CRace unknown = new CRace(99);
		assertEquals("human", manager.get(human).getKey());
		assertEquals(1, manager.tryGet(unknown).getRaceId());
		assertEquals(2, manager.get(new CRacePreference(2)).getRaceId());
		assertEquals(2, manager.tryGet(new CRacePreference(2)).getRaceId());
		assertEquals(1, manager.tryGet(new CRacePreference(7)).getRaceId());
		assertEquals("orc", manager.get(1).getKey());
		assertEquals(4, manager.get(new CRace(4)).getRacePrefId());
		assertEquals(8, manager.getRacePreferenceForRace(new CRace(4)).getBitMaskValue());
	}

	@Test
	public void raceAndPreferenceHandlesFollowIds() {
		final CRace race = new CRace(3);
		assertEquals(3, race.getId());
		assertEquals(3, race.getHandleId());
		assertEquals(2, race.ordinal());
		final CRacePreference preference = new CRacePreference(3);
		assertEquals(2, preference.ordinal());
		assertEquals(4, preference.getBitMaskValue());
		assertEquals(4, preference.getHandleId());
		final CRacePreferences preferences = new CRacePreferences();
		preferences.add(preference);
		assertEquals(true, preferences.contains(preference));
		preferences.clear();
		assertEquals(false, preferences.contains(preference));
	}

	@Test
	public void playerEnumsExposeValuesAndHandleIds() {
		assertEquals(CStartLocPrio.values().length, CStartLocPrio.VALUES.length);
		assertEquals(CPlayerGameResult.values().length, CPlayerGameResult.VALUES.length);
		assertEquals(CPlayerScore.values().length, CPlayerScore.VALUES.length);
		assertEquals(CPlayerState.values().length, CPlayerState.VALUES.length);
		assertEquals(CMapFlag.values().length, CMapFlag.VALUES.length);
		assertEquals(CMapControl.values().length, CMapControl.VALUES.length);
		assertEquals(CMapPlacement.values().length, CMapPlacement.VALUES.length);
		assertEquals(CAllianceType.values().length, CAllianceType.VALUES.length);
		assertEquals(CStartLocPrio.HIGH.ordinal(), CStartLocPrio.HIGH.getHandleId());
		assertEquals(CPlayerGameResult.VICTORY.ordinal(), CPlayerGameResult.VICTORY.getHandleId());
		assertEquals(CMapFlag.MAP_FOG_HIDE_TERRAIN.getId(), CMapFlag.MAP_FOG_HIDE_TERRAIN.getHandleId());
	}
}
