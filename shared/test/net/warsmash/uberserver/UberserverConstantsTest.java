package net.warsmash.uberserver;
// 职责：大厅协议常量与各原因枚举的取值、序数与 VALUES 表一致性测试。

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import net.warsmash.uberserver.lobby.LobbyConstants;
import net.warsmash.uberserver.lobby.LobbyRace;
import net.warsmash.uberserver.lobby.LobbySlotType;
import net.warsmash.uberserver.lobby.LobbyType;
import net.warsmash.uberserver.lobby.UserSlotSetting;
import org.junit.jupiter.api.Test;

public class UberserverConstantsTest {

	@Test
	public void networkLimitsAndGameIdsKeepStableValues() {
		assertEquals(6119, GamingNetwork.PORT);
		assertEquals(6115, GamingNetwork.UDP_SINGLE_GAME_PORT);
		assertEquals(64, GamingNetwork.USERNAME_MAX_LENGTH);
		assertEquals(128, GamingNetwork.CHANNEL_NAME_MAX_LENGTH);
		assertEquals(128, GamingNetwork.MAP_NAME_MAX_LENGTH);
		assertEquals(512, GamingNetwork.PASSWORD_DATA_MAX_LENGTH);
		assertEquals(256, GamingNetwork.MESSAGE_MAX_LENGTH);
		assertEquals("WAR3", GamingNetwork.GAME_ID_BASE);
		assertEquals("W3XP", GamingNetwork.GAME_ID_XPAC);
		assertEquals(102202, GamingNetwork.GAME_VERSION_DATA);
		assertEquals(24, LobbyConstants.MAX_PLAYERS);
	}

	@Test
	public void reasonEnumsExposeCachedValuesMatchingOrdinals() {
		assertEquals(3, HandshakeDeniedReason.VALUES.length);
		assertSame(HandshakeDeniedReason.SERVER_ERROR, HandshakeDeniedReason.VALUES[2]);
		assertEquals(1, AccountCreationFailureReason.VALUES.length);
		assertSame(AccountCreationFailureReason.USERNAME_ALREADY_EXISTS,
				AccountCreationFailureReason.VALUES[0]);
		assertEquals(2, LoginFailureReason.VALUES.length);
		assertSame(LoginFailureReason.UNKNOWN_USER, LoginFailureReason.VALUES[1]);
		assertEquals(4, JoinGameFailureReason.VALUES.length);
		assertSame(JoinGameFailureReason.SESSION_ERROR, JoinGameFailureReason.VALUES[3]);
		assertEquals(1, GameCreationFailureReason.VALUES.length);
		assertEquals(2, ServerErrorMessageType.VALUES.length);
		assertSame(ServerErrorMessageType.ERROR_HANDLING_REQUEST, ServerErrorMessageType.VALUES[1]);
		assertEquals(2, PasswordResetFailureReason.VALUES.length);
		assertEquals(2, ChannelServerMessageType.VALUES.length);
		assertSame(ChannelServerMessageType.LEAVE_GAME, ChannelServerMessageType.VALUES[1]);
		assertEquals(3, LobbyGameSpeed.VALUES.length);
		assertSame(LobbyGameSpeed.FAST, LobbyGameSpeed.VALUES[2]);
		assertEquals(2, HostedGameVisibility.VALUES.length);
		assertSame(HostedGameVisibility.PRIVATE, HostedGameVisibility.VALUES[1]);
		assertEquals(7, LobbyPlayerType.VALUES.length);
		assertSame(LobbyPlayerType.USER, LobbyPlayerType.VALUES[5]);
		assertSame(LobbyPlayerType.OBSERVER, LobbyPlayerType.VALUES[6]);
	}

	@Test
	public void javaEnumOrdinalsMatchProtobufEnumNumbers() {
		assertEquals(LobbyPlayerType.USER.ordinal(),
				com.etheller.warsmash.networking.proto.lobby.LobbyPlayerType.USER.getNumber());
		assertEquals(HandshakeDeniedReason.BAD_GAME_VERSION.ordinal(),
				com.etheller.warsmash.networking.proto.lobby.HandshakeDeniedReason.BAD_GAME_VERSION.getNumber());
		assertEquals(HostedGameVisibility.PRIVATE.ordinal(),
				com.etheller.warsmash.networking.proto.lobby.HostedGameVisibility.PRIVATE.getNumber());
		assertEquals(LobbyGameSpeed.NORMAL.ordinal(),
				com.etheller.warsmash.networking.proto.lobby.LobbyGameSpeed.NORMAL.getNumber());
	}

	@Test
	public void lobbyValueEnumsKeepStableOrdering() {
		assertEquals(2, LobbyType.values().length);
		assertSame(LobbyType.MELEE, LobbyType.values()[0]);
		assertEquals(5, LobbyRace.values().length);
		assertSame(LobbyRace.RANDOM, LobbyRace.values()[0]);
		assertEquals(3, LobbySlotType.values().length);
		assertSame(LobbySlotType.USER, LobbySlotType.values()[0]);
		assertSame(LobbySlotType.OBSERVER, LobbySlotType.values()[2]);
		assertEquals(6, UserSlotSetting.values().length);
		assertSame(UserSlotSetting.COMPUTER_INSANE, UserSlotSetting.values()[4]);
		assertSame(UserSlotSetting.OBSERVER, UserSlotSetting.values()[5]);
	}
}
