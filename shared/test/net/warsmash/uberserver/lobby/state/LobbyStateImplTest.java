package net.warsmash.uberserver.lobby.state;
// 职责：大厅状态的用户槽位、颜色/种族/队伍设置与快照语义测试。

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.warsmash.uberserver.lobby.LobbyRace;
import net.warsmash.uberserver.lobby.LobbySlotType;
import net.warsmash.uberserver.lobby.LobbyType;
import net.warsmash.uberserver.lobby.UserSlotSetting;
import org.junit.jupiter.api.Test;

public class LobbyStateImplTest {

	private static LobbyPlayerSlot[] slots(final LobbySlotType slotType, final boolean raceSelectable) {
		final LobbyPlayerSlot[] slots = new LobbyPlayerSlot[4];
		for (int i = 0; i < slots.length; i++) {
			slots[i] = new LobbyPlayerSlot(true, slotType, LobbyRace.RANDOM, raceSelectable, i, i, 0);
		}
		return slots;
	}

	@Test
	public void userPlayersCanBeAddedAndMovedBetweenSlots() {
		final LobbyPlayerSlot[] slots = slots(LobbySlotType.USER, true);
		final LobbyStateImpl state = new LobbyStateImpl(LobbyType.CUSTOM_FORCES, false, slots, new String[2]);
		state.addUserPlayer(1, "alice");
		String message = null;
		try {
			state.addUserPlayer(1, "bob");
		}
		catch (final LobbyActionException exc) {
			message = exc.getMessage();
		}
		assertNotNull(message);
		assertTrue(message.contains("would conflict with alice"));

		state.setUserSlotSetting(0, UserSlotSetting.COMPUTER_NORMAL);
		state.moveUserPlayer("alice", 1, 3);
		state.moveUserPlayer("nobody", 1, 3);
		assertEquals(1, slots[1].getTeamIndex());
		assertEquals(3, slots[3].getTeamIndex());
	}

	@Test
	public void meleeLobbyRejectsMovesAndAllowsTeamSetting() {
		final LobbyStateImpl state = new LobbyStateImpl(LobbyType.MELEE, false,
				slots(LobbySlotType.USER, true), new String[1]);
		String message = null;
		try {
			state.moveUserPlayer("alice", 0, 1);
		}
		catch (final LobbyActionException exc) {
			message = exc.getMessage();
		}
		assertNotNull(message);
		assertTrue(message.contains("Cannot move user player in MELEE"));
		state.setTeam(0, 3);
	}

	@Test
	public void customForcesLobbyRejectsTeamSetting() {
		final LobbyStateImpl state = new LobbyStateImpl(LobbyType.CUSTOM_FORCES, false,
				slots(LobbySlotType.USER, true), new String[2]);
		String message = null;
		try {
			state.setTeam(0, 3);
		}
		catch (final LobbyActionException exc) {
			message = exc.getMessage();
		}
		assertNotNull(message);
		assertTrue(message.contains("Cannot set team in CUSTOM_FORCES"));
	}

	@Test
	public void raceAndUserSlotSettingHonourSlotShape() {
		final LobbyPlayerSlot[] selectableSlots = slots(LobbySlotType.USER, true);
		final LobbyStateImpl selectable = new LobbyStateImpl(LobbyType.MELEE, false, selectableSlots,
				new String[1]);
		selectable.setRace(2, LobbyRace.UNDEAD);
		selectable.setUserSlotSetting(2, UserSlotSetting.OPEN);
		assertSame(LobbyRace.UNDEAD, selectableSlots[2].getRace());

		final LobbyStateImpl fixed = new LobbyStateImpl(LobbyType.MELEE, false,
				slots(LobbySlotType.COMPUTER, false), new String[1]);
		String raceMessage = null;
		try {
			fixed.setRace(0, LobbyRace.ORC);
		}
		catch (final LobbyActionException exc) {
			raceMessage = exc.getMessage();
		}
		assertNotNull(raceMessage);
		assertTrue(raceMessage.contains("Cannot set race for player 0"));
		String settingMessage = null;
		try {
			fixed.setUserSlotSetting(0, UserSlotSetting.CLOSED);
		}
		catch (final LobbyActionException exc) {
			settingMessage = exc.getMessage();
		}
		assertNotNull(settingMessage);
		assertTrue(settingMessage.contains("Cannot change slot setting for player 0"));
	}

	@Test
	public void fixedSettingsRejectColorChangesButHandicapStillApplies() {
		final LobbyPlayerSlot[] slots = slots(LobbySlotType.USER, true);
		final LobbyStateImpl fixed = new LobbyStateImpl(LobbyType.MELEE, true, slots, new String[1]);
		String message = null;
		try {
			fixed.setColor(0, 7);
		}
		catch (final LobbyActionException exc) {
			message = exc.getMessage();
		}
		assertNotNull(message);
		assertTrue(message.contains("fixed player settings lobby"));
		fixed.setHandicap(0, 9);
		assertEquals(9, slots[0].getHandicapIndex());

		final LobbyPlayerSlot[] freeSlots = slots(LobbySlotType.USER, true);
		final LobbyStateImpl free = new LobbyStateImpl(LobbyType.MELEE, false, freeSlots, new String[1]);
		free.setColor(1, 6);
		assertEquals(6, freeSlots[1].getColorIndex());
	}

	@Test
	public void snapshotIteratesSlotsWithoutEmittingCallbacks() {
		final RecordingLobbyListener listener = new RecordingLobbyListener();
		final LobbyStateImpl state = new LobbyStateImpl(LobbyType.MELEE, false,
				slots(LobbySlotType.USER, true), new String[1]);
		state.getSnapshot(listener);
		assertEquals(0, listener.getEventCount());
	}

	@Test
	public void builderCreatesStateAndCollectsForceNames() {
		final LobbyStateImplBuilder builder = new LobbyStateImplBuilder();
		builder.beginLobby(LobbyType.MELEE, false, 2);
		builder.addForce("force one");
		builder.addForce("force two");
		assertTrue(builder.endLobby() instanceof LobbyStateImpl);
	}
}
