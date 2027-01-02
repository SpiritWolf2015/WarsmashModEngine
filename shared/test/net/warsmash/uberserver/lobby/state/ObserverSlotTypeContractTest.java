package net.warsmash.uberserver.lobby.state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import net.warsmash.uberserver.LobbyPlayerType;
import net.warsmash.uberserver.lobby.LobbyRace;
import net.warsmash.uberserver.lobby.LobbySlotType;
import net.warsmash.uberserver.lobby.LobbyType;
import net.warsmash.uberserver.lobby.UserSlotSetting;

import org.junit.jupiter.api.Test;

/** 职责：验证裁判 / 观战槽位类型在协议枚举与大厅状态机中的可复算契约。 */
public class ObserverSlotTypeContractTest {

	@Test
	public void observerIsTheLastProtocolSlotType() {
		assertEquals(7, LobbyPlayerType.VALUES.length, "the protocol slot type count must be reproducible");
		assertEquals(6, LobbyPlayerType.OBSERVER.ordinal(), "observer must not renumber published slot types");
		assertSame(LobbyPlayerType.OBSERVER, LobbyPlayerType.VALUES[LobbyPlayerType.OBSERVER.ordinal()]);
		final int protoNumber = com.etheller.warsmash.networking.proto.lobby.LobbyPlayerType.OBSERVER.getNumber();
		assertEquals(6, protoNumber, "the proto enum number must match the Java ordinal");
	}

	@Test
	public void observerIsAUserSlotSetting() {
		assertEquals(6, UserSlotSetting.OBSERVER.ordinal(), "observer must not renumber published slot settings");
		assertEquals(6, UserSlotSetting.values().length, "the slot setting count must be reproducible");
	}

	@Test
	public void lobbyStateAcceptsAnObserverSlotSetting() {
		final LobbyPlayerSlot[] slots = new LobbyPlayerSlot[2];
		for (int i = 0; i < slots.length; i++) {
			slots[i] = new LobbyPlayerSlot(true, LobbySlotType.USER, LobbyRace.RANDOM, true, i, i, 0);
		}
		final LobbyStateImpl state = new LobbyStateImpl(LobbyType.CUSTOM_FORCES, false, slots, new String[1]);
		state.setUserSlotSetting(1, UserSlotSetting.OBSERVER);
		assertSame(UserSlotSetting.OBSERVER, UserSlotSetting.values()[UserSlotSetting.OBSERVER.ordinal()]);
	}
}
