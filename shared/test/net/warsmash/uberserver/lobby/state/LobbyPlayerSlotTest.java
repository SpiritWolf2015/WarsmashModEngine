package net.warsmash.uberserver.lobby.state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.warsmash.uberserver.lobby.LobbyRace;
import net.warsmash.uberserver.lobby.LobbySlotType;

import org.junit.jupiter.api.Test;

/** 职责：验证大厅槽位与玩家值对象的构造初值、setter 往返与异常消息。 */
public class LobbyPlayerSlotTest {

	@Test
	public void defaultSlotKeepsEmptyValues() {
		final LobbyPlayerSlot slot = new LobbyPlayerSlot(false, null, null, false, 0, 0, 0);
		assertFalse(slot.isUsed());
		assertNull(slot.getSlotType());
		assertNull(slot.getRace());
		assertFalse(slot.isRaceSelectable());
		assertEquals(0, slot.getTeamIndex());
		assertEquals(0, slot.getColorIndex());
		assertEquals(0, slot.getHandicapIndex());
	}

	@Test
	public void settersRoundTrip() {
		final LobbyPlayerSlot slot = new LobbyPlayerSlot(true, LobbySlotType.USER, LobbyRace.HUMAN, true, 2, 3, 4);
		assertTrue(slot.isUsed());
		assertSame(LobbySlotType.USER, slot.getSlotType());
		assertSame(LobbyRace.HUMAN, slot.getRace());
		assertTrue(slot.isRaceSelectable());
		assertEquals(2, slot.getTeamIndex());
		assertEquals(3, slot.getColorIndex());
		assertEquals(4, slot.getHandicapIndex());

		slot.setUsed(false);
		slot.setSlotType(LobbySlotType.COMPUTER);
		slot.setRace(LobbyRace.RANDOM);
		slot.setRaceSelectable(false);
		slot.setTeamIndex(5);
		slot.setColorIndex(6);
		slot.setHandicapIndex(7);
		assertFalse(slot.isUsed());
		assertSame(LobbySlotType.COMPUTER, slot.getSlotType());
		assertSame(LobbyRace.RANDOM, slot.getRace());
		assertFalse(slot.isRaceSelectable());
		assertEquals(5, slot.getTeamIndex());
		assertEquals(6, slot.getColorIndex());
		assertEquals(7, slot.getHandicapIndex());
		assertEquals(2, LobbySlotType.values().length);
		assertEquals(5, LobbyRace.values().length);
	}

	@Test
	public void userPlayerKeepsNameAndMutableSlotIndex() {
		final LobbyUserPlayer player = new LobbyUserPlayer(1, "Grubby");
		assertEquals(1, player.getSlotIndex());
		assertEquals("Grubby", player.getName());
		player.setSlotIndex(3);
		assertEquals(3, player.getSlotIndex());
		assertEquals("Grubby", player.getName());
	}

	@Test
	public void actionExceptionKeepsMessage() {
		assertEquals("not allowed", new LobbyActionException("not allowed").getMessage());
	}
}
