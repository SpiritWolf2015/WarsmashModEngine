package com.etheller.warsmash.viewer5.handlers.w3x.simulation.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai.AIDifficulty;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CAllianceType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CMapControl;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerState;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CRacePreference;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CPlayerSlotState;

import org.junit.jupiter.api.Test;

/** 职责：用具体配置玩家实例验证基础玩家字段、联盟、税率与复制构造的可观察结果。 */
public class CBasePlayerContractTest {

	@Test
	public void defaultsIncludeSelfAllianceAndEmptySlot() {
		final CBasePlayer player = new War3MapConfigPlayer(0);
		assertEquals(0, player.getId());
		assertEquals("null", player.getName());
		assertEquals(0, player.getColor());
		assertEquals(0, player.getTeam());
		assertEquals(0, player.getStartLocationIndex());
		assertFalse(player.isOnScoreScreen());
		assertFalse(player.isRaceSelectable());
		assertSame(CMapControl.NONE, player.getController());
		assertSame(CPlayerSlotState.EMPTY, player.getSlotState());
		assertNull(player.getAIDifficulty());
		assertTrue(player.hasAlliance(0, CAllianceType.PASSIVE));
		assertFalse(player.hasAlliance(1, CAllianceType.PASSIVE));
		assertEquals(0, player.getTaxRate(1, CPlayerState.RESOURCE_GOLD));
	}

	@Test
	public void settersRoundTripEveryField() {
		final CBasePlayer player = new War3MapConfigPlayer(3);
		player.setName("Grubby");
		player.setOnScoreScreen(true);
		player.setRaceSelectable(true);
		player.setTeam(2);
		player.setStartLocationIndex(7);
		player.setColor(11);
		player.setController(CMapControl.COMPUTER);
		player.setSlotState(CPlayerSlotState.PLAYING);
		player.setAIDifficulty(AIDifficulty.INSANE);
		player.forceStartLocation(9);
		assertEquals("Grubby", player.getName());
		assertTrue(player.isOnScoreScreen());
		assertTrue(player.isRaceSelectable());
		assertEquals(2, player.getTeam());
		assertEquals(7, player.getStartLocationIndex());
		assertEquals(11, player.getColor());
		assertSame(CMapControl.COMPUTER, player.getController());
		assertSame(CPlayerSlotState.PLAYING, player.getSlotState());
		assertSame(AIDifficulty.INSANE, player.getAIDifficulty());
	}

	@Test
	public void racePreferenceSetClearsPreviousBits() {
		final CBasePlayer player = new War3MapConfigPlayer(1);
		final CRacePreference human = new CRacePreference(1);
		final CRacePreference orc = new CRacePreference(2);
		assertFalse(player.isRacePrefSet(human));
		player.setRacePref(human);
		assertTrue(player.isRacePrefSet(human));
		assertFalse(player.isRacePrefSet(orc));
		player.setRacePref(orc);
		assertFalse(player.isRacePrefSet(human));
		assertTrue(player.isRacePrefSet(orc));
	}

	@Test
	public void allianceAndTaxRateBranchesAreObservable() {
		final CBasePlayer player = new War3MapConfigPlayer(2);
		player.setAlliance(3, CAllianceType.SHARED_VISION, true);
		assertTrue(player.hasAlliance(3, CAllianceType.SHARED_VISION));
		player.setAlliance(3, CAllianceType.SHARED_VISION, false);
		assertFalse(player.hasAlliance(3, CAllianceType.SHARED_VISION));
		player.setTaxRate(3, CPlayerState.RESOURCE_LUMBER, 75);
		assertEquals(75, player.getTaxRate(3, CPlayerState.RESOURCE_LUMBER));
		assertEquals(0, player.getTaxRate(3, CPlayerState.RESOURCE_GOLD));
	}

	@Test
	public void copyConstructorKeepsVisibleState() {
		final CBasePlayer original = new War3MapConfigPlayer(4);
		original.setName("Copied");
		original.setTeam(5);
		original.setColor(6);
		original.setController(CMapControl.NEUTRAL);
		original.setSlotState(CPlayerSlotState.LEFT);
		final CBasePlayer copy = new War3MapConfigPlayer(original);
		assertEquals(4, copy.getId());
		assertEquals("Copied", copy.getName());
		assertEquals(5, copy.getTeam());
		assertEquals(6, copy.getColor());
		assertSame(CMapControl.NEUTRAL, copy.getController());
		assertSame(CPlayerSlotState.LEFT, copy.getSlotState());
	}
}
