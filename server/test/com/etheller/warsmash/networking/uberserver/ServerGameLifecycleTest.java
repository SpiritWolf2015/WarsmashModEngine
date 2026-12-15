package com.etheller.warsmash.networking.uberserver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

// 职责：用嵌入式通道与内存记录器断言建房、加入、离开、槽位与开局失败分支。
public class ServerGameLifecycleTest {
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
	public void createGameEmitsEnvelopesAndTrackerEvent() {
		final RecordingUserManager manager = new RecordingUserManager();
		final RecordingServerTracker tracker = new RecordingServerTracker();
		final GamingNetworkServerBusinessLogicImpl logic = newLogic(manager, tracker);
		final RecordingClientConnectionContext context = new RecordingClientConnectionContext("addr-1");
		final long token = login(logic, tracker, "alice", context);
		final EmbeddedChannel channel = new EmbeddedChannel();
		final GamingNetworkServerToClientWriter writer = new GamingNetworkServerToClientWriter(channel);
		logic.createGame(token, "game", "map.w3x", 2, LobbyGameSpeed.NORMAL, HostedGameVisibility.PUBLIC,
				77L, writer);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.GAME_CREATION_OK, next(channel).getPayloadCase());
		final LobbyServerToClientEnvelope joined = next(channel);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.JOINED_GAME, joined.getPayloadCase());
		assertEquals("game", joined.getJoinedGame().getGameName());
		assertEquals("map.w3x", joined.getJoinedGame().getMapName());
		assertEquals(77L, joined.getJoinedGame().getMapChecksum());
		final LobbyServerToClientEnvelope serverMessage = next(channel);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.CHANNEL_SERVER_MESSAGE,
				serverMessage.getPayloadCase());
		assertEquals("alice", serverMessage.getChannelServerMessage().getUserName());
		assertEquals(0, serverMessage.getChannelServerMessage().getMessageTypeValue());
		final LobbyServerToClientEnvelope slotTypeZero = next(channel);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.GAME_LOBBY_SET_PLAYER_TYPE,
				slotTypeZero.getPayloadCase());
		assertEquals(0, slotTypeZero.getGameLobbySetPlayerType().getSlot());
		assertEquals(LobbyPlayerType.USER.ordinal(), slotTypeZero.getGameLobbySetPlayerType().getPlayerTypeValue());
		final LobbyServerToClientEnvelope slotPlayer = next(channel);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.GAME_LOBBY_SET_PLAYER,
				slotPlayer.getPayloadCase());
		assertEquals(0, slotPlayer.getGameLobbySetPlayer().getSlot());
		assertEquals("alice", slotPlayer.getGameLobbySetPlayer().getUserName());
		final LobbyServerToClientEnvelope slotTypeOne = next(channel);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.GAME_LOBBY_SET_PLAYER_TYPE,
				slotTypeOne.getPayloadCase());
		assertEquals(1, slotTypeOne.getGameLobbySetPlayerType().getSlot());
		assertEquals(LobbyPlayerType.OPEN.ordinal(), slotTypeOne.getGameLobbySetPlayerType().getPlayerTypeValue());
		assertNull(channel.readOutbound());
		assertEquals(Arrays.asList("createdGame(" + writer.getAddressString()
				+ ",alice,game,map.w3x,2,NORMAL,PUBLIC,77)"), tracker.getEvents());
		channel.finishAndReleaseAll();
	}

	@Test
	public void createGameRejectsDuplicateName() {
		final RecordingUserManager manager = new RecordingUserManager();
		final RecordingServerTracker tracker = new RecordingServerTracker();
		final GamingNetworkServerBusinessLogicImpl logic = newLogic(manager, tracker);
		final RecordingClientConnectionContext context = new RecordingClientConnectionContext("addr-1");
		final long token = login(logic, tracker, "alice", context);
		final EmbeddedChannel channel = new EmbeddedChannel();
		final GamingNetworkServerToClientWriter writer = new GamingNetworkServerToClientWriter(channel);
		logic.createGame(token, "GAME", "map.w3x", 2, LobbyGameSpeed.NORMAL, HostedGameVisibility.PUBLIC,
				77L, writer);
		skipLobbyEnvelopes(channel, 6);
		logic.createGame(token, "game", "other.w3x", 4, LobbyGameSpeed.FAST, HostedGameVisibility.PRIVATE,
				88L, writer);
		final LobbyServerToClientEnvelope failed = next(channel);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.GAME_CREATION_FAILED, failed.getPayloadCase());
		assertEquals(0, failed.getGameCreationFailed().getReasonValue());
		final String address = writer.getAddressString();
		final String created = "createdGame(" + address + ",alice,GAME,map.w3x,2,NORMAL,PUBLIC,77)";
		final String duplicate = "gameCreationFailed(" + address + ",alice,GAME_NAME_ALREADY_USED)";
		assertEquals(Arrays.asList(created, duplicate), tracker.getEvents());
		channel.finishAndReleaseAll();
	}

	@Test
	public void joinGameFailureReasons() {
		final RecordingUserManager manager = new RecordingUserManager();
		final RecordingServerTracker tracker = new RecordingServerTracker();
		final GamingNetworkServerBusinessLogicImpl logic = newLogic(manager, tracker);
		final RecordingClientConnectionContext alice = new RecordingClientConnectionContext("addr-1");
		final long aliceToken = login(logic, tracker, "alice", alice);
		alice.getEvents().clear();
		logic.joinGame(aliceToken, "missing", alice);
		assertEquals(Arrays.asList("joinGameFailed(NO_SUCH_GAME)"), alice.getEvents());
		assertEquals("joinGameFailed(addr-1,alice,missing,NO_SUCH_GAME)", tracker.getEvents().get(0));
		final EmbeddedChannel channel = new EmbeddedChannel();
		final GamingNetworkServerToClientWriter writer = new GamingNetworkServerToClientWriter(channel);
		logic.createGame(aliceToken, "game", "map.w3x", 2, LobbyGameSpeed.NORMAL,
				HostedGameVisibility.PUBLIC, 77L, writer);
		skipLobbyEnvelopes(channel, 6);
		alice.getEvents().clear();
		logic.joinGame(aliceToken, "another", alice);
		assertEquals(Arrays.asList("joinGameFailed(SESSION_ERROR)"), alice.getEvents());
		final RecordingClientConnectionContext bob = new RecordingClientConnectionContext("addr-2");
		final long bobToken = login(logic, tracker, "bob", bob);
		bob.getEvents().clear();
		logic.joinGame(bobToken, "GAME", bob);
		final String joinedEvent = "joinedGame(GAME,map.w3x,77)";
		final String serverMessageEvent = "channelServerMessage(bob,JOIN_GAME)";
		final String slotTypeZero = "gameLobbySlotSetPlayerType(0,USER)";
		final String slotPlayerZero = "gameLobbySlotSetPlayer(0,alice)";
		final String slotTypeOne = "gameLobbySlotSetPlayerType(1,USER)";
		final String slotPlayerOne = "gameLobbySlotSetPlayer(1,bob)";
		assertEquals(Arrays.asList(joinedEvent, serverMessageEvent, slotTypeZero, slotPlayerZero,
				slotTypeOne, slotPlayerOne), bob.getEvents());
		assertTrue(tracker.getEvents().contains("joinedGame(addr-2,bob,GAME)"));
		bob.getEvents().clear();
		logic.joinGame(bobToken, "game", bob);
		assertEquals(Arrays.asList("joinGameFailed(SESSION_ERROR)"), bob.getEvents());
		final RecordingClientConnectionContext carol = new RecordingClientConnectionContext("addr-3");
		final long carolToken = login(logic, tracker, "carol", carol);
		carol.getEvents().clear();
		logic.joinGame(carolToken, "game", carol);
		assertEquals(Arrays.asList("joinGameFailed(GAME_FULL)"), carol.getEvents());
		assertTrue(tracker.getEvents().contains("joinGameFailed(addr-3,carol,game,GAME_FULL)"));
		channel.finishAndReleaseAll();
	}

	@Test
	public void leaveGameSendsSessionToDefaultChannel() {
		final RecordingUserManager manager = new RecordingUserManager();
		final RecordingServerTracker tracker = new RecordingServerTracker();
		final GamingNetworkServerBusinessLogicImpl logic = newLogic(manager, tracker);
		final RecordingClientConnectionContext context = new RecordingClientConnectionContext("addr-1");
		final long token = login(logic, tracker, "alice", context);
		final EmbeddedChannel channel = new EmbeddedChannel();
		final GamingNetworkServerToClientWriter writer = new GamingNetworkServerToClientWriter(channel);
		logic.createGame(token, "game", "map.w3x", 2, LobbyGameSpeed.NORMAL,
				HostedGameVisibility.PUBLIC, 77L, writer);
		skipLobbyEnvelopes(channel, 6);
		logic.leaveGame(token, writer);
		final LobbyServerToClientEnvelope joined = next(channel);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.JOINED_CHANNEL, joined.getPayloadCase());
		assertEquals("Default Channel", joined.getJoinedChannel().getChannelName());
		assertTrue(tracker.getEvents().contains("leftGame(" + writer.getAddressString() + ",alice)"));
		assertTrue(tracker.getEvents().contains("joinedChannel(" + writer.getAddressString()
				+ ",alice,Default Channel)"));
		logic.leaveGame(token + 1, writer);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.BAD_SESSION, next(channel).getPayloadCase());
		channel.finishAndReleaseAll();
	}

	@Test
	public void slotRaceAndStartFailuresWithoutGame() {
		final RecordingUserManager manager = new RecordingUserManager();
		final RecordingServerTracker tracker = new RecordingServerTracker();
		final GamingNetworkServerBusinessLogicImpl logic = newLogic(manager, tracker);
		final RecordingClientConnectionContext context = new RecordingClientConnectionContext("addr-1");
		final long token = login(logic, tracker, "alice", context);
		final EmbeddedChannel channel = new EmbeddedChannel();
		final GamingNetworkServerToClientWriter writer = new GamingNetworkServerToClientWriter(channel);
		logic.gameLobbySetPlayerSlot(token, 0, LobbyPlayerType.CLOSED, writer);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.SERVER_ERROR_MESSAGE, next(channel).getPayloadCase());
		assertEquals("gameLobbySetPlayerSlotTypeFailed(" + writer.getAddressString()
				+ ",alice,0,CLOSED,NO_SESSION_GAME)", tracker.getEvents().get(0));
		logic.gameLobbySetPlayerRace(token, 0, 3, writer);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.SERVER_ERROR_MESSAGE, next(channel).getPayloadCase());
		assertEquals("gameLobbySetPlayerRaceFailed(" + writer.getAddressString()
				+ ",alice,0,3,NO_SESSION_GAME)", tracker.getEvents().get(1));
		logic.gameLobbyStartGame(token, writer);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.SERVER_ERROR_MESSAGE, next(channel).getPayloadCase());
		assertEquals("gameLobbyStartGameFailed(" + writer.getAddressString()
				+ ",alice,null,NO_SESSION_GAME)", tracker.getEvents().get(2));
		logic.queryGameInfo(token + 1, writer);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.BAD_SESSION, next(channel).getPayloadCase());
		logic.queryGameInfo(token, writer);
		assertNull(channel.readOutbound());
		channel.finishAndReleaseAll();
	}

	@Test
	public void hostCanSetSlotTypeAndRace() {
		final RecordingUserManager manager = new RecordingUserManager();
		final RecordingServerTracker tracker = new RecordingServerTracker();
		final GamingNetworkServerBusinessLogicImpl logic = newLogic(manager, tracker);
		final RecordingClientConnectionContext context = new RecordingClientConnectionContext("addr-1");
		final long token = login(logic, tracker, "alice", context);
		final EmbeddedChannel channel = new EmbeddedChannel();
		final GamingNetworkServerToClientWriter writer = new GamingNetworkServerToClientWriter(channel);
		logic.createGame(token, "game", "map.w3x", 2, LobbyGameSpeed.NORMAL,
				HostedGameVisibility.PUBLIC, 77L, writer);
		skipLobbyEnvelopes(channel, 6);
		logic.gameLobbySetPlayerSlot(token, 1, LobbyPlayerType.COMPUTER_NEWBIE, writer);
		final LobbyServerToClientEnvelope type = next(channel);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.GAME_LOBBY_SET_PLAYER_TYPE,
				type.getPayloadCase());
		assertEquals(1, type.getGameLobbySetPlayerType().getSlot());
		assertEquals(LobbyPlayerType.COMPUTER_NEWBIE.ordinal(),
				type.getGameLobbySetPlayerType().getPlayerTypeValue());
		assertEquals("gameLobbySetPlayerSlotType(" + writer.getAddressString()
				+ ",alice,1,COMPUTER_NEWBIE)", tracker.getEvents().get(1));
		logic.gameLobbySetPlayerRace(token, 0, 2, writer);
		final LobbyServerToClientEnvelope race = next(channel);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.GAME_LOBBY_SET_PLAYER_RACE,
				race.getPayloadCase());
		assertEquals(0, race.getGameLobbySetPlayerRace().getSlot());
		assertEquals(2, race.getGameLobbySetPlayerRace().getRaceItemIndex());
		assertEquals("gameLobbySetPlayerRace(" + writer.getAddressString()
				+ ",alice,0,2)", tracker.getEvents().get(2));
		assertNull(channel.readOutbound());
		channel.finishAndReleaseAll();
	}

	@Test
	public void nonHostCannotSetSlotTypeOrStartGame() {
		final RecordingUserManager manager = new RecordingUserManager();
		final RecordingServerTracker tracker = new RecordingServerTracker();
		final GamingNetworkServerBusinessLogicImpl logic = newLogic(manager, tracker);
		final RecordingClientConnectionContext alice = new RecordingClientConnectionContext("addr-1");
		final long aliceToken = login(logic, tracker, "alice", alice);
		final EmbeddedChannel hostChannel = new EmbeddedChannel();
		final GamingNetworkServerToClientWriter hostWriter = new GamingNetworkServerToClientWriter(hostChannel);
		logic.createGame(aliceToken, "game", "map.w3x", 2, LobbyGameSpeed.NORMAL,
				HostedGameVisibility.PUBLIC, 77L, hostWriter);
		skipLobbyEnvelopes(hostChannel, 6);
		final RecordingClientConnectionContext bob = new RecordingClientConnectionContext("addr-2");
		final long bobToken = login(logic, tracker, "bob", bob);
		logic.joinGame(bobToken, "game", bob);
		final EmbeddedChannel bobChannel = new EmbeddedChannel();
		final GamingNetworkServerToClientWriter bobWriter = new GamingNetworkServerToClientWriter(bobChannel);
		logic.gameLobbySetPlayerSlot(bobToken, 1, LobbyPlayerType.CLOSED, bobWriter);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.SERVER_ERROR_MESSAGE,
				next(bobChannel).getPayloadCase());
		assertTrue(tracker.getEvents().contains("gameLobbySetPlayerSlotTypeFailed("
				+ bobWriter.getAddressString() + ",bob,1,CLOSED,NOT_HOST)"));
		logic.gameLobbySetPlayerRace(bobToken, 0, 4, bobWriter);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.SERVER_ERROR_MESSAGE,
				next(bobChannel).getPayloadCase());
		assertTrue(tracker.getEvents().contains("gameLobbySetPlayerRaceFailed("
				+ bobWriter.getAddressString() + ",bob,0,4,NOT_HOST_OR_SLOT)"));
		logic.gameLobbyStartGame(bobToken, bobWriter);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.SERVER_ERROR_MESSAGE,
				next(bobChannel).getPayloadCase());
		assertTrue(tracker.getEvents().contains("gameLobbyStartGameFailed("
				+ bobWriter.getAddressString() + ",bob,game,NOT_HOST)"));
		hostChannel.finishAndReleaseAll();
		bobChannel.finishAndReleaseAll();
	}
}
