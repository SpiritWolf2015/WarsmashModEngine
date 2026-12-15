package com.etheller.warsmash.networking.uberserver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import com.etheller.warsmash.networking.uberserver.users.UserImpl;
import net.warsmash.uberserver.GamingNetwork;
import org.junit.jupiter.api.Test;

// 职责：用内存记录器断言握手、账号、登录、频道、聊天与游戏列表的会话语义。
public class ServerSessionLogicTest {
	private GamingNetworkServerBusinessLogicImpl newLogic(final RecordingUserManager manager,
			final RecordingServerTracker tracker) {
		final Set<AcceptedGameListKey> acceptedGames = new HashSet<>();
		acceptedGames.add(new AcceptedGameListKey(GamingNetwork.GAME_ID_BASE, GamingNetwork.GAME_VERSION_DATA));
		return new GamingNetworkServerBusinessLogicImpl(acceptedGames, manager, "welcome", tracker);
	}

	private long login(final GamingNetworkServerBusinessLogicImpl logic, final RecordingUserManager manager,
			final String username, final RecordingClientConnectionContext context) {
		logic.createAccount(username, "pw".toCharArray(), context);
		context.getEvents().clear();
		logic.login(username, "pw".toCharArray(), context);
		return context.getSessionToken();
	}

	@Test
	public void handshakeAcceptedAndDenied() {
		final RecordingUserManager manager = new RecordingUserManager();
		final RecordingServerTracker tracker = new RecordingServerTracker();
		final GamingNetworkServerBusinessLogicImpl logic = newLogic(manager, tracker);
		final RecordingClientConnectionContext accepted = new RecordingClientConnectionContext("addr-1");
		logic.handshake(GamingNetwork.GAME_ID_BASE, GamingNetwork.GAME_VERSION_DATA, accepted);
		assertEquals(Arrays.asList("handshakeAccepted()"), accepted.getEvents());
		assertEquals(Arrays.asList("handshakeAccepted(addr-1,AcceptedGameListKey{gameId='WAR3', version=102202})"),
				tracker.getEvents());
		final RecordingClientConnectionContext denied = new RecordingClientConnectionContext("addr-2");
		logic.handshake("W3XP", 1, denied);
		assertEquals(Arrays.asList("handshakeDenied(BAD_GAME_VERSION)"), denied.getEvents());
		final String acceptedEvent = "handshakeAccepted(addr-1,AcceptedGameListKey{gameId='WAR3', version=102202})";
		final String deniedEvent = "handshakeDenied(addr-2,BAD_GAME_VERSION)";
		assertEquals(Arrays.asList(acceptedEvent, deniedEvent), tracker.getEvents());
	}

	@Test
	public void createAccountLoginAndFailureReasons() {
		final RecordingUserManager manager = new RecordingUserManager();
		final RecordingServerTracker tracker = new RecordingServerTracker();
		final GamingNetworkServerBusinessLogicImpl logic = newLogic(manager, tracker);
		final RecordingClientConnectionContext context = new RecordingClientConnectionContext("addr-1");
		logic.createAccount("alice", "pw".toCharArray(), context);
		assertEquals(Arrays.asList("accountCreationOk()"), context.getEvents());
		assertEquals(Arrays.asList("accountCreatedOk(addr-1,alice)"), tracker.getEvents());
		assertEquals(1, manager.getCreateCallCount());
		final UserImpl user = manager.createUser("alice", "pw".toCharArray());
		assertEquals(null, user);
		logic.createAccount("alice", "pw".toCharArray(), context);
		final String creationFailed = "accountCreationFailed(USERNAME_ALREADY_EXISTS)";
		assertEquals(Arrays.asList("accountCreationOk()", creationFailed), context.getEvents());
		final String trackerCreationFailed = "accountCreationFailed(addr-1,alice)";
		assertEquals(Arrays.asList("accountCreatedOk(addr-1,alice)", trackerCreationFailed), tracker.getEvents());
		logic.login("unknown", "pw".toCharArray(), context);
		assertEquals("loginFailed(UNKNOWN_USER)", context.getEvents().get(2));
		assertEquals("loginFailed(addr-1,UNKNOWN_USER)", tracker.getEvents().get(2));
		logic.login("alice", "bad".toCharArray(), context);
		assertEquals("loginFailed(INVALID_CREDENTIALS)", context.getEvents().get(3));
		assertEquals("loginFailed(addr-1,INVALID_CREDENTIALS)", tracker.getEvents().get(3));
		logic.login("alice", "pw".toCharArray(), context);
		assertEquals("loginOk(" + context.getSessionToken() + ",welcome)", context.getEvents().get(4));
		assertEquals("welcome", context.getWelcomeMessage());
		assertNotEquals(0L, context.getSessionToken());
		assertEquals("loginOk(addr-1,alice)", tracker.getEvents().get(4));
	}

	@Test
	public void duplicateLoginKillsPreviousSession() {
		final RecordingUserManager manager = new RecordingUserManager();
		final RecordingServerTracker tracker = new RecordingServerTracker();
		final GamingNetworkServerBusinessLogicImpl logic = newLogic(manager, tracker);
		final RecordingClientConnectionContext first = new RecordingClientConnectionContext("addr-1");
		final RecordingClientConnectionContext second = new RecordingClientConnectionContext("addr-2");
		final long firstToken = login(logic, manager, "alice", first);
		final long secondToken = login(logic, manager, "alice", second);
		assertNotEquals(firstToken, secondToken);
		assertTrue(first.isDisconnected());
		assertTrue(first.getEvents().contains("disconnected()"));
		assertTrue(tracker.getEvents().contains("killedSession(addr-1,alice)"));
		assertTrue(tracker.getEvents().contains("loginOk(addr-2,alice)"));
		logic.joinChannel(firstToken, "General", first);
		assertEquals("badSession()", first.getEvents().get(first.getEvents().size() - 1));
		assertTrue(tracker.getEvents().contains("badSession(addr-1)"));
	}

	@Test
	public void joinChannelChatEmoteAndSwitch() {
		final RecordingUserManager manager = new RecordingUserManager();
		final RecordingServerTracker tracker = new RecordingServerTracker();
		final GamingNetworkServerBusinessLogicImpl logic = newLogic(manager, tracker);
		final RecordingClientConnectionContext context = new RecordingClientConnectionContext("addr-1");
		final long token = login(logic, manager, "alice", context);
		context.getEvents().clear();
		tracker.getEvents().clear();
		logic.joinChannel(token, "General", context);
		assertEquals(Arrays.asList("joinedChannel(General)"), context.getEvents());
		assertEquals(Arrays.asList("joinedChannel(addr-1,alice,General)"), tracker.getEvents());
		context.getEvents().clear();
		tracker.getEvents().clear();
		logic.chatMessage(token, "hello", context);
		assertEquals(Arrays.asList("channelMessage(alice,hello)"), context.getEvents());
		assertEquals(Arrays.asList("channelChatMessage(addr-1,alice,general,hello)"), tracker.getEvents());
		context.getEvents().clear();
		tracker.getEvents().clear();
		logic.emoteMessage(token, "waves", context);
		assertEquals(Arrays.asList("channelEmote(alice,waves)"), context.getEvents());
		assertEquals(Arrays.asList("channelEmoteMessage(addr-1,alice,general,waves)"), tracker.getEvents());
		context.getEvents().clear();
		logic.joinChannel(token, "Trade", context);
		assertEquals(Arrays.asList("joinedChannel(Trade)"), context.getEvents());
		context.getEvents().clear();
		tracker.getEvents().clear();
		logic.chatMessage(token, "second", context);
		assertEquals(Arrays.asList("channelMessage(alice,second)"), context.getEvents());
		assertEquals(Arrays.asList("channelChatMessage(addr-1,alice,trade,second)"), tracker.getEvents());
	}

	@Test
	public void chatAndEmoteFailWithoutChannelOrGame() {
		final RecordingUserManager manager = new RecordingUserManager();
		final RecordingServerTracker tracker = new RecordingServerTracker();
		final GamingNetworkServerBusinessLogicImpl logic = newLogic(manager, tracker);
		final RecordingClientConnectionContext context = new RecordingClientConnectionContext("addr-1");
		final long token = login(logic, manager, "alice", context);
		context.getEvents().clear();
		tracker.getEvents().clear();
		logic.chatMessage(token, "hello", context);
		assertEquals(Arrays.asList("serverErrorMessage(ERROR_HANDLING_REQUEST)"), context.getEvents());
		assertEquals(Arrays.asList("chatMessageFailed(addr-1,alice,hello)"), tracker.getEvents());
		context.getEvents().clear();
		tracker.getEvents().clear();
		logic.emoteMessage(token, "waves", context);
		assertEquals(Arrays.asList("serverErrorMessage(ERROR_HANDLING_REQUEST)"), context.getEvents());
		assertEquals(Arrays.asList("emoteMessageFailed(addr-1,alice,waves)"), tracker.getEvents());
	}

	@Test
	public void queryGamesListAndBadSession() {
		final RecordingUserManager manager = new RecordingUserManager();
		final RecordingServerTracker tracker = new RecordingServerTracker();
		final GamingNetworkServerBusinessLogicImpl logic = newLogic(manager, tracker);
		final RecordingClientConnectionContext context = new RecordingClientConnectionContext("addr-1");
		final long token = login(logic, manager, "alice", context);
		context.getEvents().clear();
		tracker.getEvents().clear();
		logic.queryGamesList(token, context);
		assertEquals(Arrays.asList("beginGamesList()", "endGamesList()"), context.getEvents());
		assertEquals(Arrays.asList("queriedGamesList(addr-1,alice)"), tracker.getEvents());
		context.getEvents().clear();
		tracker.getEvents().clear();
		logic.queryGamesList(token + 1, context);
		assertEquals(Arrays.asList("badSession()"), context.getEvents());
		assertEquals(Arrays.asList("badSession(addr-1)"), tracker.getEvents());
	}

	@Test
	public void badSessionOnGuardedInterfaceOperations() {
		final RecordingUserManager manager = new RecordingUserManager();
		final RecordingServerTracker tracker = new RecordingServerTracker();
		final GamingNetworkServerBusinessLogicImpl logic = newLogic(manager, tracker);
		final RecordingClientConnectionContext context = new RecordingClientConnectionContext("addr-1");
		logic.joinChannel(99L, "General", context);
		logic.joinGame(99L, "game", context);
		logic.chatMessage(99L, "hello", context);
		logic.emoteMessage(99L, "waves", context);
		logic.queryGamesList(99L, context);
		assertEquals(Arrays.asList("badSession()", "badSession()", "badSession()", "badSession()", "badSession()"),
				context.getEvents());
		final String badSessionEvent = "badSession(addr-1)";
		assertEquals(Arrays.asList(badSessionEvent, badSessionEvent, badSessionEvent, badSessionEvent,
				badSessionEvent), tracker.getEvents());
	}
}
