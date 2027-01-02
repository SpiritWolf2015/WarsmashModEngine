package net.warsmash.uberserver;
// 职责：服务器到客户端通知器的订阅者 fan-out 次数与参数一致性测试。

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.ByteBuffer;

import org.junit.jupiter.api.Test;

public class GamingNetworkServerToClientNotifierTest {

	@Test
	public void everyEventReachesEverySubscriberWithTheSameValues() {
		final GamingNetworkServerToClientNotifier notifier = new GamingNetworkServerToClientNotifier();
		final RecordingServerToClientListener first = new RecordingServerToClientListener();
		final RecordingServerToClientListener second = new RecordingServerToClientListener();
		notifier.addSubscriber(first);
		notifier.addSubscriber(new NoOpServerToClientListener());
		notifier.addSubscriber(second);

		notifier.disconnected();
		assertEquals("disconnected", first.getLastEventName());
		notifier.handshakeAccepted();
		assertEquals("handshakeAccepted", second.getLastEventName());
		notifier.handshakeDenied(HandshakeDeniedReason.BAD_GAME_VERSION);
		assertEquals("BAD_GAME_VERSION", first.getLastDetail());
		assertEquals("BAD_GAME_VERSION", second.getLastDetail());
		notifier.accountCreationOk();
		notifier.accountCreationFailed(AccountCreationFailureReason.USERNAME_ALREADY_EXISTS);
		assertEquals("USERNAME_ALREADY_EXISTS", first.getLastDetail());
		notifier.loginOk(1337001L, "welcome");
		assertEquals("1337001:welcome", first.getLastDetail());
		assertEquals("1337001:welcome", second.getLastDetail());
		notifier.loginFailed(LoginFailureReason.UNKNOWN_USER);
		assertEquals("UNKNOWN_USER", second.getLastDetail());
		notifier.joinedChannel("general");
		assertEquals("general", first.getLastDetail());
		notifier.badSession();
		notifier.channelMessage("alice", "hello");
		assertEquals("alice:hello", second.getLastDetail());
		notifier.channelEmote("bob", "waves");
		assertEquals("bob:waves", first.getLastDetail());
		notifier.beginGamesList();
		notifier.gamesListItem("my game", 2, 4);
		assertEquals("my game:2:4", first.getLastDetail());
		assertEquals("my game:2:4", second.getLastDetail());
		notifier.endGamesList();
		notifier.joinedGame("my game", "map.w3x", 987654321L);
		assertEquals("my game:map.w3x:987654321", first.getLastDetail());
		notifier.joinGameFailed(JoinGameFailureReason.GAME_FULL);
		assertEquals("GAME_FULL", second.getLastDetail());
		notifier.gameCreationOk();
		notifier.gameCreationFailed(GameCreationFailureReason.GAME_NAME_ALREADY_USED);
		assertEquals("GAME_NAME_ALREADY_USED", first.getLastDetail());
		notifier.channelServerMessage("carol", ChannelServerMessageType.LEAVE_GAME);
		assertEquals("carol:LEAVE_GAME", second.getLastDetail());
		notifier.beginSendMap();
		notifier.sendMapData(7, ByteBuffer.wrap(new byte[] { 1, 2, 3 }));
		assertEquals("7:[1, 2, 3]", first.getLastDetail());
		assertEquals("7:[1, 2, 3]", second.getLastDetail());
		notifier.endSendMap(8);
		assertEquals("8", first.getLastDetail());
		notifier.serverErrorMessage(ServerErrorMessageType.UPLOAD_MAP_FAILED);
		assertEquals("UPLOAD_MAP_FAILED", second.getLastDetail());
		notifier.gameLobbySlotSetPlayer(3, "dave");
		assertEquals("3:dave", first.getLastDetail());
		notifier.gameLobbySlotSetPlayerType(3, LobbyPlayerType.COMPUTER_NORMAL);
		assertEquals("3:COMPUTER_NORMAL", second.getLastDetail());
		notifier.gameLobbySlotSetPlayerRace(3, 4);
		assertEquals("3:4", first.getLastDetail());
		notifier.gameLobbyStartGame(new byte[] { 127, 0, 0, 1 }, (short) 6115, 2, false);
		assertEquals("[127, 0, 0, 1]:6115:2", first.getLastDetail());
		assertEquals("[127, 0, 0, 1]:6115:2", second.getLastDetail());

		assertEquals(27, first.getEventCount());
		assertEquals(27, second.getEventCount());
		assertEquals("gameLobbyStartGame", first.getLastEventName());
		assertEquals("gameLobbyStartGame", second.getLastEventName());
	}

	@Test
	public void notifierWithoutSubscribersAcceptsEvents() {
		final GamingNetworkServerToClientNotifier notifier = new GamingNetworkServerToClientNotifier();
		notifier.handshakeAccepted();
		notifier.disconnected();
		assertEquals(0, notifier.listeners.size());
	}
}
