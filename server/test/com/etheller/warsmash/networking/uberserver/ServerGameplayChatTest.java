package com.etheller.warsmash.networking.uberserver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.InetAddress;
import java.net.SocketException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import com.etheller.warsmash.networking.codec.GameProtocolVersion;
import com.etheller.warsmash.networking.proto.lobby.LobbyServerToClientEnvelope;
import io.netty.channel.embedded.EmbeddedChannel;
import net.warsmash.uberserver.GamingNetwork;
import net.warsmash.uberserver.HostedGameVisibility;
import net.warsmash.uberserver.LobbyGameSpeed;
import net.warsmash.uberserver.LobbyPlayerType;
import org.junit.jupiter.api.Test;

// 职责：断言游戏内聊天、游戏列表、主机离开关闭游戏与 writer 守卫分支。
public class ServerGameplayChatTest {
	private GamingNetworkServerBusinessLogicImpl newLogic(final RecordingUserManager manager,
			final RecordingServerTracker tracker) {
		final Set<AcceptedGameListKey> acceptedGames = new HashSet<>();
		acceptedGames.add(new AcceptedGameListKey(GamingNetwork.GAME_ID_BASE, GamingNetwork.GAME_VERSION_DATA));
		return new GamingNetworkServerBusinessLogicImpl(acceptedGames, manager, "welcome", tracker);
	}

	private long login(final GamingNetworkServerBusinessLogicImpl logic, final RecordingServerTracker tracker,
			final String username, final RecordingClientConnectionContext context) {
		logic.createAccount(username, "pw".toCharArray(), context);
		context.getEvents().clear();
		logic.login(username, "pw".toCharArray(), context);
		tracker.getEvents().clear();
		return context.getSessionToken();
	}

	private LobbyServerToClientEnvelope next(final EmbeddedChannel channel) {
		final LobbyServerToClientEnvelope envelope = channel.readOutbound();
		assertNotNull(envelope);
		assertEquals(GameProtocolVersion.CURRENT, envelope.getProtocolVersion());
		return envelope;
	}

	private void skipLobbyEnvelopes(final EmbeddedChannel channel, final int count) {
		for (int index = 0; index < count; index++) {
			next(channel);
		}
	}

	@Test
	public void gameLobbyChatEmoteAndGamesList() {
		final RecordingUserManager manager = new RecordingUserManager();
		final RecordingServerTracker tracker = new RecordingServerTracker();
		final GamingNetworkServerBusinessLogicImpl logic = newLogic(manager, tracker);
		final RecordingClientConnectionContext aliceContext = new RecordingClientConnectionContext("addr-1");
		final RecordingClientConnectionContext bobContext = new RecordingClientConnectionContext("addr-2");
		final long aliceToken = login(logic, tracker, "alice", aliceContext);
		final EmbeddedChannel channel = new EmbeddedChannel();
		final GamingNetworkServerToClientWriter writer = new GamingNetworkServerToClientWriter(channel);
		logic.createGame(aliceToken, "game", "map.w3x", 2, LobbyGameSpeed.NORMAL,
				HostedGameVisibility.PUBLIC, 77L, writer);
		skipLobbyEnvelopes(channel, 6);
		final long bobToken = login(logic, tracker, "bob", bobContext);
		logic.joinGame(bobToken, "game", bobContext);
		bobContext.getEvents().clear();
		aliceContext.getEvents().clear();
		tracker.getEvents().clear();
		logic.chatMessage(aliceToken, "hello", aliceContext);
		assertEquals(Arrays.asList("channelMessage(alice,hello)"), aliceContext.getEvents());
		assertEquals(Arrays.asList("channelMessage(alice,hello)"), bobContext.getEvents());
		assertEquals("gameLobbyChatMessage(addr-1,alice,game,hello)", tracker.getEvents().get(0));
		aliceContext.getEvents().clear();
		bobContext.getEvents().clear();
		logic.emoteMessage(aliceToken, "waves", aliceContext);
		assertEquals(Arrays.asList("channelEmote(alice,waves)"), aliceContext.getEvents());
		assertEquals(Arrays.asList("channelEmote(alice,waves)"), bobContext.getEvents());
		assertTrue(tracker.getEvents().contains("gameLobbyEmoteMessage(addr-1,alice,game,waves)"));
		aliceContext.getEvents().clear();
		logic.queryGamesList(aliceToken, aliceContext);
		assertEquals(Arrays.asList("beginGamesList()", "gamesListItem(game,2,2)", "endGamesList()"),
				aliceContext.getEvents());
		assertTrue(tracker.getEvents().contains("queriedGamesList(addr-1,alice)"));
		channel.finishAndReleaseAll();
	}

	@Test
	public void hostLeavingClosesGameAndReturnsOthersToChannel() {
		final RecordingUserManager manager = new RecordingUserManager();
		final RecordingServerTracker tracker = new RecordingServerTracker();
		final GamingNetworkServerBusinessLogicImpl logic = newLogic(manager, tracker);
		final RecordingClientConnectionContext aliceContext = new RecordingClientConnectionContext("addr-1");
		final RecordingClientConnectionContext bobContext = new RecordingClientConnectionContext("addr-2");
		final long aliceToken = login(logic, tracker, "alice", aliceContext);
		final EmbeddedChannel channel = new EmbeddedChannel();
		final GamingNetworkServerToClientWriter writer = new GamingNetworkServerToClientWriter(channel);
		logic.createGame(aliceToken, "game", "map.w3x", 2, LobbyGameSpeed.NORMAL,
				HostedGameVisibility.PUBLIC, 77L, writer);
		skipLobbyEnvelopes(channel, 6);
		final long bobToken = login(logic, tracker, "bob", bobContext);
		logic.joinChannel(bobToken, "General", bobContext);
		logic.joinGame(bobToken, "game", bobContext);
		skipLobbyEnvelopes(channel, 3);
		assertNull(channel.readOutbound());
		bobContext.getEvents().clear();
		tracker.getEvents().clear();
		logic.leaveGame(aliceToken, writer);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.JOINED_CHANNEL, next(channel).getPayloadCase());
		assertEquals("gameLobbySlotSetPlayerType(0,OPEN)", bobContext.getEvents().get(0));
		assertEquals("joinedChannel(General)", bobContext.getEvents().get(1));
		assertTrue(tracker.getEvents().contains("leftGame(" + writer.getAddressString() + ",alice)"));
		assertTrue(tracker.getEvents().contains("joinedChannel(addr-2,bob,General)"));
		channel.finishAndReleaseAll();
	}

	@Test
	public void badSessionOnWriterGuardedOperations() {
		final RecordingUserManager manager = new RecordingUserManager();
		final RecordingServerTracker tracker = new RecordingServerTracker();
		final GamingNetworkServerBusinessLogicImpl logic = newLogic(manager, tracker);
		final EmbeddedChannel channel = new EmbeddedChannel();
		final GamingNetworkServerToClientWriter writer = new GamingNetworkServerToClientWriter(channel);
		logic.createGame(99L, "game", "map.w3x", 2, LobbyGameSpeed.NORMAL,
				HostedGameVisibility.PUBLIC, 77L, writer);
		logic.gameLobbySetPlayerSlot(99L, 0, LobbyPlayerType.CLOSED, writer);
		logic.gameLobbySetPlayerRace(99L, 0, 2, writer);
		logic.gameLobbyStartGame(99L, writer);
		logic.leaveGame(99L, writer);
		logic.queryGameInfo(99L, writer);
		for (int index = 0; index < 6; index++) {
			assertEquals(LobbyServerToClientEnvelope.PayloadCase.BAD_SESSION, next(channel).getPayloadCase());
		}
		assertEquals(6, tracker.getEvents().size());
		assertEquals("badSession(" + writer.getAddressString() + ")", tracker.getEvents().get(0));
		channel.finishAndReleaseAll();
	}

	@Test
	public void getLocalHostDoesNotRequirePort() throws SocketException {
		final InetAddress localHost = GamingNetworkServerBusinessLogicImpl.getLocalHost();
		if (localHost != null) {
			assertTrue(localHost.getAddress().length == 4 || localHost.getAddress().length == 16);
		}
	}
}
