package com.etheller.warsmash.networking.uberserver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import com.etheller.warsmash.networking.uberserver.users.UserImpl;
import net.warsmash.uberserver.GameCreationFailureReason;
import net.warsmash.uberserver.HandshakeDeniedReason;
import net.warsmash.uberserver.HostedGameVisibility;
import net.warsmash.uberserver.JoinGameFailureReason;
import net.warsmash.uberserver.LobbyGameSpeed;
import net.warsmash.uberserver.LobbyPlayerType;
import net.warsmash.uberserver.LoginFailureReason;
import org.junit.jupiter.api.Test;

// 职责：断言日志 tracker 每个事件的日志行格式、地址、用户名与参数。
public class LoggingGamingNetworkServerTrackerTest {
	@Test
	public void everyEventWritesOneLogLine() {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final LoggingGamingNetworkServerTracker tracker = new LoggingGamingNetworkServerTracker(
				new PrintStream(bytes));
		final RecordingUserManager manager = new RecordingUserManager();
		final UserImpl alice = manager.createUser("alice", "pw".toCharArray());
		final AcceptedGameListKey key = new AcceptedGameListKey("WAR3", 102202);
		tracker.disconnectedSession("addr", alice);
		tracker.handshakeAccepted("addr", key);
		tracker.handshakeDenied("addr", HandshakeDeniedReason.BAD_GAME_VERSION);
		tracker.accountCreationFailed("addr", "bob");
		tracker.accountCreatedOk("addr", "bob");
		tracker.loginOk("addr", "alice");
		tracker.loginFailed("addr", LoginFailureReason.INVALID_CREDENTIALS);
		tracker.killedSession("addr", alice);
		tracker.joinedChannel("addr", alice, "General");
		tracker.badSession("addr");
		tracker.joinGameFailed("addr", alice, "game", JoinGameFailureReason.GAME_FULL);
		tracker.joinedGame("addr", alice, "game");
		tracker.leftGame("addr", alice);
		tracker.updateMapFailedNoGame("addr", alice);
		tracker.writeMap("addr", alice);
		tracker.mapDoneFailedNoGame("addr", alice);
		tracker.uploadMapFailed("addr", alice);
		tracker.uploadMapSucceeded("addr", alice);
		tracker.requestMapFailedNoGame("addr", alice);
		tracker.sentMap("addr", alice);
		tracker.subscribedForMap("addr", alice);
		tracker.gameCreationFailed("addr", alice, GameCreationFailureReason.GAME_NAME_ALREADY_USED);
		tracker.createdGame("addr", alice, "game", "map.w3x", 4, LobbyGameSpeed.NORMAL,
				HostedGameVisibility.PUBLIC, 77L);
		tracker.gameLobbySetPlayerSlotType("addr", alice, 1, LobbyPlayerType.COMPUTER_NEWBIE);
		tracker.gameLobbySetPlayerSlotTypeFailed("addr", alice, 1, LobbyPlayerType.COMPUTER_NEWBIE,
				LobbyActionFailureReason.NOT_HOST);
		tracker.gameLobbySetPlayerRace("addr", alice, 2, 3);
		tracker.gameLobbySetPlayerRaceFailed("addr", alice, 2, 3, LobbyActionFailureReason.NOT_HOST_OR_SLOT);
		tracker.gameLobbyStartGame("addr", alice, "game");
		tracker.gameLobbyStartGameFailed("addr", alice, "game", LobbyActionFailureReason.NO_GAME);
		tracker.channelChatMessage("addr", alice, "general", "hello");
		tracker.gameLobbyChatMessage("addr", alice, "game", "glhf");
		tracker.chatMessageFailed("addr", alice, "oops");
		tracker.channelEmoteMessage("addr", alice, "general", "waves");
		tracker.gameLobbyEmoteMessage("addr", alice, "game", "smiles");
		tracker.emoteMessageFailed("addr", alice, "oops");
		tracker.queriedGamesList("addr", alice);
		final String[] lines = bytes.toString().split("\n");
		assertEquals(36, lines.length);
		assertTrue(lines[0].contains("addr alice - disconnectedSession()"));
		assertTrue(lines[1].contains("addr - handshakeAccepted(AcceptedGameListKey{gameId='WAR3', version=102202})"));
		assertTrue(lines[2].contains("addr - handshakeDenied(BAD_GAME_VERSION)"));
		assertTrue(lines[3].contains("addr - accountCreationFailed(bob)"));
		assertTrue(lines[4].contains("addr bob - accountCreatedOk()"));
		assertTrue(lines[5].contains("addr alice - loginOk()"));
		assertTrue(lines[6].contains("addr - loginFailed(INVALID_CREDENTIALS)"));
		assertTrue(lines[8].contains("addr alice - joinedChannel(General)"));
		assertTrue(lines[9].contains("addr - badSession()"));
		assertTrue(lines[10].contains("addr alice - joinGameFailed(game, GAME_FULL)"));
		assertTrue(lines[20].contains("addr alice - subscribedForMap()"));
		assertTrue(lines[22].contains("addr alice - createdGame(game, map.w3x, 4, NORMAL, PUBLIC, 77)"));
		assertTrue(lines[23].contains("addr alice - gameLobbySetPlayerSlotType(1, COMPUTER_NEWBIE)"));
		assertTrue(lines[24].contains("addr alice - gameLobbySetPlayerSlotTypeFailed(1, COMPUTER_NEWBIE, NOT_HOST)"));
		assertTrue(lines[25].contains("addr alice - gameLobbySetPlayerRace(2, 3)"));
		assertTrue(lines[29].contains("addr alice - channelChatMessage(general, \"hello\")"));
		assertTrue(lines[30].contains("addr alice - gameLobbyChatMessage(game, \"glhf\")"));
		assertTrue(lines[32].contains("addr alice - channelEmoteMessage(general, \"waves\")"));
		assertTrue(lines[35].contains("addr alice - queriedGamesList()"));
		for (int index = 0; index < lines.length; index++) {
			assertTrue(lines[index].contains("addr"), "log line " + index + " must contain the address");
			assertTrue(lines[index].contains(" - "), "log line " + index + " must contain the separator");
		}
	}
}
