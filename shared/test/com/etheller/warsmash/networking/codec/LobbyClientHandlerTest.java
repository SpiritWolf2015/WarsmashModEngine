package com.etheller.warsmash.networking.codec;
// 职责：大厅客户端 handler 的 envelope 分发、协议版本与断连语义测试。

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.etheller.warsmash.networking.proto.lobby.GamesListItem;
import com.etheller.warsmash.networking.proto.lobby.LobbyAccountCreationFailed;
import com.etheller.warsmash.networking.proto.lobby.LobbyAccountCreationOk;
import com.etheller.warsmash.networking.proto.lobby.LobbyBadSession;
import com.etheller.warsmash.networking.proto.lobby.LobbyBeginGamesList;
import com.etheller.warsmash.networking.proto.lobby.LobbyBeginSendMap;
import com.etheller.warsmash.networking.proto.lobby.LobbyChannelEmote;
import com.etheller.warsmash.networking.proto.lobby.LobbyChannelMessage;
import com.etheller.warsmash.networking.proto.lobby.LobbyChannelServerMessage;
import com.etheller.warsmash.networking.proto.lobby.LobbyEndGamesList;
import com.etheller.warsmash.networking.proto.lobby.LobbyEndSendMap;
import com.etheller.warsmash.networking.proto.lobby.LobbyGameCreationFailed;
import com.etheller.warsmash.networking.proto.lobby.LobbyGameCreationOk;
import com.etheller.warsmash.networking.proto.lobby.LobbyGameLobbySetPlayer;
import com.etheller.warsmash.networking.proto.lobby.LobbyGameLobbySetPlayerRace;
import com.etheller.warsmash.networking.proto.lobby.LobbyGameLobbySetPlayerType;
import com.etheller.warsmash.networking.proto.lobby.LobbyGameLobbyStartGameNotice;
import com.etheller.warsmash.networking.proto.lobby.LobbyGamesListItem;
import com.etheller.warsmash.networking.proto.lobby.LobbyHandshakeAccepted;
import com.etheller.warsmash.networking.proto.lobby.LobbyHandshakeDenied;
import com.etheller.warsmash.networking.proto.lobby.LobbyJoinGameFailed;
import com.etheller.warsmash.networking.proto.lobby.LobbyJoinedChannel;
import com.etheller.warsmash.networking.proto.lobby.LobbyJoinedGame;
import com.etheller.warsmash.networking.proto.lobby.LobbyLoginFailed;
import com.etheller.warsmash.networking.proto.lobby.LobbyLoginOk;
import com.etheller.warsmash.networking.proto.lobby.LobbySendMapData;
import com.etheller.warsmash.networking.proto.lobby.LobbyServerErrorMessage;
import com.etheller.warsmash.networking.proto.lobby.LobbyServerToClientEnvelope;
import com.google.protobuf.ByteString;

import io.netty.channel.embedded.EmbeddedChannel;
import net.warsmash.uberserver.RecordingServerToClientListener;
import org.junit.jupiter.api.Test;

public class LobbyClientHandlerTest {

	private static void dispatch(final String name, final String detail, final EmbeddedChannel channel,
			final RecordingServerToClientListener listener, final LobbyServerToClientEnvelope.Builder builder) {
		channel.writeInbound(builder.setProtocolVersion(GameProtocolVersion.CURRENT).build());
		assertEquals(name, listener.getLastEventName());
		assertEquals(detail, listener.getLastDetail());
	}

	@Test
	public void everyServerPayloadIsDispatchedWithItsFields() {
		final RecordingServerToClientListener listener = new RecordingServerToClientListener();
		final EmbeddedChannel channel = new EmbeddedChannel(new LobbyClientHandler(listener));
		dispatch("handshakeAccepted", "", channel, listener, LobbyServerToClientEnvelope.newBuilder()
				.setHandshakeAccepted(LobbyHandshakeAccepted.newBuilder()));
		dispatch("handshakeDenied", "BAD_GAME_VERSION", channel, listener, LobbyServerToClientEnvelope.newBuilder()
				.setHandshakeDenied(LobbyHandshakeDenied.newBuilder().setReasonValue(1)));
		dispatch("accountCreationOk", "", channel, listener, LobbyServerToClientEnvelope.newBuilder()
				.setAccountCreationOk(LobbyAccountCreationOk.newBuilder()));
		dispatch("accountCreationFailed", "USERNAME_ALREADY_EXISTS",
				channel, listener, LobbyServerToClientEnvelope.newBuilder()
				.setAccountCreationFailed(LobbyAccountCreationFailed.newBuilder().setReasonValue(0)));
		dispatch("loginOk", "11:welcome", channel, listener, LobbyServerToClientEnvelope.newBuilder()
				.setLoginOk(LobbyLoginOk.newBuilder().setSessionToken(11L).setWelcomeMessage("welcome")));
		dispatch("loginFailed", "UNKNOWN_USER", channel, listener, LobbyServerToClientEnvelope.newBuilder()
				.setLoginFailed(LobbyLoginFailed.newBuilder().setReasonValue(1)));
		dispatch("joinedChannel", "general", channel, listener, LobbyServerToClientEnvelope.newBuilder()
				.setJoinedChannel(LobbyJoinedChannel.newBuilder().setChannelName("general")));
		dispatch("badSession", "", channel, listener, LobbyServerToClientEnvelope.newBuilder()
				.setBadSession(LobbyBadSession.newBuilder()));
		dispatch("channelMessage", "alice:hello", channel, listener, LobbyServerToClientEnvelope.newBuilder()
				.setChannelMessage(LobbyChannelMessage.newBuilder().setUserName("alice").setMessage("hello")));
		dispatch("channelEmote", "bob:waves", channel, listener, LobbyServerToClientEnvelope.newBuilder()
				.setChannelEmote(LobbyChannelEmote.newBuilder().setUserName("bob").setMessage("waves")));
		dispatch("beginGamesList", "", channel, listener, LobbyServerToClientEnvelope.newBuilder()
				.setBeginGamesList(LobbyBeginGamesList.newBuilder()));
		dispatch("gamesListItem", "my game:2:4", channel, listener, LobbyServerToClientEnvelope.newBuilder()
				.setGamesListItem(LobbyGamesListItem.newBuilder()
						.setItem(GamesListItem.newBuilder().setGameName("my game").setOpenSlots(2)
								.setTotalSlots(4))));
		dispatch("endGamesList", "", channel, listener, LobbyServerToClientEnvelope.newBuilder()
				.setEndGamesList(LobbyEndGamesList.newBuilder()));
		dispatch("joinedGame", "my game:map.w3x:99", channel, listener, LobbyServerToClientEnvelope.newBuilder()
				.setJoinedGame(LobbyJoinedGame.newBuilder().setGameName("my game").setMapName("map.w3x")
						.setMapChecksum(99L)));
		dispatch("joinGameFailed", "GAME_FULL", channel, listener, LobbyServerToClientEnvelope.newBuilder()
				.setJoinGameFailed(LobbyJoinGameFailed.newBuilder().setReasonValue(1)));
		dispatch("gameCreationOk", "", channel, listener, LobbyServerToClientEnvelope.newBuilder()
				.setGameCreationOk(LobbyGameCreationOk.newBuilder()));
		dispatch("gameCreationFailed", "GAME_NAME_ALREADY_USED", channel, listener, LobbyServerToClientEnvelope.newBuilder()
				.setGameCreationFailed(LobbyGameCreationFailed.newBuilder().setReasonValue(0)));
		dispatch("channelServerMessage", "carol:LEAVE_GAME", channel, listener, LobbyServerToClientEnvelope.newBuilder()
				.setChannelServerMessage(LobbyChannelServerMessage.newBuilder().setUserName("carol")
						.setMessageTypeValue(1)));
		dispatch("beginSendMap", "", channel, listener, LobbyServerToClientEnvelope.newBuilder()
				.setBeginSendMap(LobbyBeginSendMap.newBuilder()));
		dispatch("sendMapData", "7:[1, 2, 3]", channel, listener, LobbyServerToClientEnvelope.newBuilder()
				.setSendMapData(LobbySendMapData.newBuilder().setSequenceNumber(7)
						.setData(ByteString.copyFrom(new byte[] { 1, 2, 3 }))));
		dispatch("endSendMap", "8", channel, listener, LobbyServerToClientEnvelope.newBuilder()
				.setEndSendMap(LobbyEndSendMap.newBuilder().setSequenceNumber(8)));
		dispatch("serverErrorMessage", "ERROR_HANDLING_REQUEST", channel, listener, LobbyServerToClientEnvelope.newBuilder()
				.setServerErrorMessage(LobbyServerErrorMessage.newBuilder().setMessageTypeValue(1)));
		dispatch("gameLobbySlotSetPlayer", "3:dave", channel, listener, LobbyServerToClientEnvelope.newBuilder()
				.setGameLobbySetPlayer(LobbyGameLobbySetPlayer.newBuilder().setSlot(3).setUserName("dave")));
		dispatch("gameLobbySlotSetPlayerType", "3:COMPUTER_NORMAL",
				channel, listener, LobbyServerToClientEnvelope.newBuilder()
				.setGameLobbySetPlayerType(LobbyGameLobbySetPlayerType.newBuilder().setSlot(3)
						.setPlayerTypeValue(3)));
		dispatch("gameLobbySlotSetPlayerRace", "3:4", channel, listener, LobbyServerToClientEnvelope.newBuilder()
				.setGameLobbySetPlayerRace(LobbyGameLobbySetPlayerRace.newBuilder().setSlot(3)
						.setRaceItemIndex(4)));
		dispatch("gameLobbyStartGame", "[127, 0, 0, 1]:6115:2", channel, listener, LobbyServerToClientEnvelope.newBuilder()
				.setGameLobbyStartGame(LobbyGameLobbyStartGameNotice.newBuilder()
						.setHostIpAddress(ByteString.copyFrom(new byte[] { 127, 0, 0, 1 }))
						.setHostUdpPort(6115).setYourServerPlayerSlot(2)));
		assertEquals(26, listener.getEventCount());
		channel.finishAndReleaseAll();
	}

	@Test
	public void versionMismatchAndEmptyPayloadAreIgnored() {
		final RecordingServerToClientListener listener = new RecordingServerToClientListener();
		final EmbeddedChannel channel = new EmbeddedChannel(new LobbyClientHandler(listener));
		channel.writeInbound(LobbyServerToClientEnvelope.newBuilder().setProtocolVersion(999)
				.setJoinedChannel(LobbyJoinedChannel.newBuilder().setChannelName("general")).build());
		channel.writeInbound(LobbyServerToClientEnvelope.newBuilder()
				.setProtocolVersion(GameProtocolVersion.CURRENT).build());
		assertEquals(0, listener.getEventCount());
		channel.close();
		assertEquals(1, listener.getEventCount());
		assertEquals("disconnected", listener.getLastEventName());
		channel.finishAndReleaseAll();
	}
}
