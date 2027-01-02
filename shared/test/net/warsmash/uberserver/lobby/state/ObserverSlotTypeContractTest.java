package net.warsmash.uberserver.lobby.state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
		assertEquals(5, UserSlotSetting.OBSERVER.ordinal(), "observer must not renumber published slot settings");
		assertEquals(6, UserSlotSetting.values().length, "the slot setting count must be reproducible");
	}

	@Test
	public void observerIsTheLastLobbySlotType() {
		assertEquals(3, LobbySlotType.values().length, "the lobby slot type count must be reproducible");
		assertSame(LobbySlotType.OBSERVER, LobbySlotType.values()[2], "observer must not renumber slot types");
	}

	@Test
	public void startGameNoticeHasAnExplicitObserverFlag() {
		final com.google.protobuf.Descriptors.FieldDescriptor field = com.etheller.warsmash.networking.proto.lobby
				.LobbyGameLobbyStartGameNotice.getDescriptor().findFieldByName("observer");
		assertNotNull(field, "the start game notice must carry an observer flag");
		assertEquals(4, field.getNumber(), "the observer flag must not renumber published fields");
		assertEquals(com.google.protobuf.Descriptors.FieldDescriptor.Type.BOOL, field.getType());
	}

	@Test
	public void observerSlotAcceptsObserverAndOpenSettings() {
		final LobbyPlayerSlot[] slots = new LobbyPlayerSlot[1];
		slots[0] = new LobbyPlayerSlot(true, LobbySlotType.OBSERVER, LobbyRace.RANDOM, false, 0, 0, 0);
		final LobbyStateImpl state = new LobbyStateImpl(LobbyType.CUSTOM_FORCES, false, slots, new String[1]);
		state.setUserSlotSetting(0, UserSlotSetting.OBSERVER);
		state.setUserSlotSetting(0, UserSlotSetting.OPEN);
		boolean rejected = false;
		try {
			state.setUserSlotSetting(0, UserSlotSetting.COMPUTER_INSANE);
		}
		catch (final LobbyActionException exc) {
			rejected = true;
		}
		assertTrue(rejected, "an observer slot must reject computer settings");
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
