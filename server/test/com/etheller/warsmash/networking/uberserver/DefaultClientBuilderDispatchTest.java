package com.etheller.warsmash.networking.uberserver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.ByteBuffer;
import java.util.HashSet;
import java.util.Set;

import com.etheller.warsmash.networking.codec.GameProtocolVersion;
import com.etheller.warsmash.networking.proto.lobby.LobbyServerToClientEnvelope;
import io.netty.channel.embedded.EmbeddedChannel;
import net.warsmash.uberserver.GamingNetwork;
import net.warsmash.uberserver.GamingNetworkClientToServerListener;
import net.warsmash.uberserver.HostedGameVisibility;
import net.warsmash.uberserver.LobbyGameSpeed;
import net.warsmash.uberserver.LobbyPlayerType;
import org.junit.jupiter.api.Test;

// 职责：断言客户端消息分派类把各事件转发给业务逻辑并写出对应 envelope。
public class DefaultClientBuilderDispatchTest {
	private LobbyServerToClientEnvelope next(final EmbeddedChannel channel) {
		final LobbyServerToClientEnvelope envelope = channel.readOutbound();
		assertNotNull(envelope);
		assertEquals(GameProtocolVersion.CURRENT, envelope.getProtocolVersion());
		return envelope;
	}

	@Test
	public void everyListenerMethodDispatchesToBusinessLogic() {
		final Set<AcceptedGameListKey> acceptedGames = new HashSet<>();
		acceptedGames.add(new AcceptedGameListKey(GamingNetwork.GAME_ID_BASE, GamingNetwork.GAME_VERSION_DATA));
		final RecordingUserManager manager = new RecordingUserManager();
		final RecordingServerTracker tracker = new RecordingServerTracker();
		final GamingNetworkServerBusinessLogicImpl logic = new GamingNetworkServerBusinessLogicImpl(
				acceptedGames, manager, "welcome", tracker);
		final EmbeddedChannel channel = new EmbeddedChannel();
		final GamingNetworkClientToServerListener listener =
				new DefaultGamingNetworkServerClientBuilder(logic).createClient(channel);
		listener.handshake(GamingNetwork.GAME_ID_BASE, GamingNetwork.GAME_VERSION_DATA);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.HANDSHAKE_ACCEPTED, next(channel).getPayloadCase());
		listener.handshake("W3XP", 1);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.HANDSHAKE_DENIED, next(channel).getPayloadCase());
		listener.createAccount("alice", "pw".toCharArray());
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.ACCOUNT_CREATION_OK, next(channel).getPayloadCase());
		listener.login("alice", "pw".toCharArray());
		final LobbyServerToClientEnvelope login = next(channel);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.LOGIN_OK, login.getPayloadCase());
		assertEquals("welcome", login.getLoginOk().getWelcomeMessage());
		final long token = login.getLoginOk().getSessionToken();
		listener.joinChannel(token, "General");
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.JOINED_CHANNEL, next(channel).getPayloadCase());
		listener.chatMessage(token, "hello");
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.CHANNEL_MESSAGE, next(channel).getPayloadCase());
		listener.emoteMessage(token, "waves");
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.CHANNEL_EMOTE, next(channel).getPayloadCase());
		listener.queryGamesList(token);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.BEGIN_GAMES_LIST, next(channel).getPayloadCase());
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.END_GAMES_LIST, next(channel).getPayloadCase());
		listener.queryGameInfo(token, "game");
		listener.joinGame(token, "missing");
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.JOIN_GAME_FAILED, next(channel).getPayloadCase());
		listener.createGame(token, "game", "map.w3x", 2, LobbyGameSpeed.NORMAL, HostedGameVisibility.PUBLIC, 0L);
		for (int index = 0; index < 6; index++) {
			next(channel);
		}
		listener.gameLobbySetPlayerSlot(token, 1, LobbyPlayerType.CLOSED);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.GAME_LOBBY_SET_PLAYER_TYPE,
				next(channel).getPayloadCase());
		listener.gameLobbySetPlayerRace(token, 0, 2);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.GAME_LOBBY_SET_PLAYER_RACE,
				next(channel).getPayloadCase());
		listener.requestMap(token);
		listener.leaveGame(token);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.JOINED_CHANNEL, next(channel).getPayloadCase());
		listener.gameLobbyStartGame(99L);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.BAD_SESSION, next(channel).getPayloadCase());
		listener.uploadMapData(99L, 0, ByteBuffer.wrap(new byte[] { 1 }));
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.BAD_SESSION, next(channel).getPayloadCase());
		listener.mapDone(99L, 1);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.BAD_SESSION, next(channel).getPayloadCase());
		assertTrue(tracker.getEvents().contains("loginOk(" + channel.remoteAddress() + ",alice)"));
		listener.disconnected();
		assertFalse(channel.isActive());
		assertTrue(tracker.getEvents().contains("disconnectedSession(" + channel.remoteAddress() + ",alice)"));
		channel.finishAndReleaseAll();
	}
}
