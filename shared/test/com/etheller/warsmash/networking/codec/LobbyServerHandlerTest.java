package com.etheller.warsmash.networking.codec;
// 职责：大厅服务器 handler 的 envelope 分发、协议版本与断连语义测试。

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.etheller.warsmash.networking.proto.lobby.LobbyChatMessage;
import com.etheller.warsmash.networking.proto.lobby.LobbyClientGameLobbySetPlayerRace;
import com.etheller.warsmash.networking.proto.lobby.LobbyClientToServerEnvelope;
import com.etheller.warsmash.networking.proto.lobby.LobbyCreateAccount;
import com.etheller.warsmash.networking.proto.lobby.LobbyCreateGame;
import com.etheller.warsmash.networking.proto.lobby.LobbyEmoteMessage;
import com.etheller.warsmash.networking.proto.lobby.LobbyGameLobbySetPlayerSlot;
import com.etheller.warsmash.networking.proto.lobby.LobbyGameLobbyStartGame;
import com.etheller.warsmash.networking.proto.lobby.LobbyHandshake;
import com.etheller.warsmash.networking.proto.lobby.LobbyJoinChannel;
import com.etheller.warsmash.networking.proto.lobby.LobbyJoinGame;
import com.etheller.warsmash.networking.proto.lobby.LobbyLeaveGame;
import com.etheller.warsmash.networking.proto.lobby.LobbyLogin;
import com.etheller.warsmash.networking.proto.lobby.LobbyQueryGameInfo;
import com.etheller.warsmash.networking.proto.lobby.LobbyQueryGamesList;
import com.etheller.warsmash.networking.proto.lobby.LobbyRequestMap;
import com.etheller.warsmash.networking.proto.lobby.LobbyUploadMapData;
import com.etheller.warsmash.networking.proto.lobby.LobbyUploadMapDataDone;
import com.etheller.warsmash.util.War3ID;
import com.google.protobuf.ByteString;

import io.netty.channel.embedded.EmbeddedChannel;
import net.warsmash.uberserver.RecordingClientToServerListener;
import org.junit.jupiter.api.Test;

public class LobbyServerHandlerTest {

	private static LobbyClientToServerEnvelope envelope(final LobbyClientToServerEnvelope.Builder builder) {
		return builder.setProtocolVersion(GameProtocolVersion.CURRENT).build();
	}

	private static void dispatch(final String name, final String detail, final EmbeddedChannel channel,
			final RecordingClientToServerListener listener, final LobbyClientToServerEnvelope message) {
		channel.writeInbound(message);
		assertEquals(name, listener.getLastEventName());
		assertEquals(detail, listener.getLastDetail());
	}

	@Test
	public void everyClientPayloadIsDispatchedWithItsFields() {
		final RecordingClientToServerListener listener = new RecordingClientToServerListener();
		final EmbeddedChannel channel = new EmbeddedChannel(new LobbyServerHandler(listener));
		dispatch("handshake", "W3XP:102202", channel, listener, envelope(LobbyClientToServerEnvelope.newBuilder()
				.setHandshake(LobbyHandshake.newBuilder().setGameId(War3ID.fromString("W3XP").getValue())
						.setVersion(102202))));
		dispatch("createAccount", "alice:[1, 2]", channel, listener, envelope(LobbyClientToServerEnvelope.newBuilder()
				.setCreateAccount(LobbyCreateAccount.newBuilder().setUsername("alice")
						.setPasswordHash(LobbyValueCodec.hashToBytes(new char[] { 1, 2 })))));
		dispatch("login", "bob:[3, 4]", channel, listener, envelope(LobbyClientToServerEnvelope.newBuilder()
				.setLogin(LobbyLogin.newBuilder().setUsername("bob")
						.setPasswordHash(LobbyValueCodec.hashToBytes(new char[] { 3, 4 })))));
		dispatch("joinChannel", "11:general", channel, listener, envelope(LobbyClientToServerEnvelope.newBuilder()
				.setJoinChannel(LobbyJoinChannel.newBuilder().setSessionToken(11L).setChannelName("general"))));
		dispatch("chatMessage", "12:hello", channel, listener, envelope(LobbyClientToServerEnvelope.newBuilder()
				.setChatMessage(LobbyChatMessage.newBuilder().setSessionToken(12L).setText("hello"))));
		dispatch("emoteMessage", "13:waves", channel, listener, envelope(LobbyClientToServerEnvelope.newBuilder()
				.setEmoteMessage(LobbyEmoteMessage.newBuilder().setSessionToken(13L).setText("waves"))));
		dispatch("queryGamesList", "14", channel, listener, envelope(LobbyClientToServerEnvelope.newBuilder()
				.setQueryGamesList(LobbyQueryGamesList.newBuilder().setSessionToken(14L))));
		dispatch("queryGameInfo", "15:my game", channel, listener, envelope(LobbyClientToServerEnvelope.newBuilder()
				.setQueryGameInfo(LobbyQueryGameInfo.newBuilder().setSessionToken(15L).setGameName("my game"))));
		dispatch("joinGame", "16:my game", channel, listener, envelope(LobbyClientToServerEnvelope.newBuilder()
				.setJoinGame(LobbyJoinGame.newBuilder().setSessionToken(16L).setGameName("my game"))));
		dispatch("createGame", "17:my game:map.w3x:4:FAST:PRIVATE:99",
				channel, listener, envelope(LobbyClientToServerEnvelope.newBuilder()
				.setCreateGame(LobbyCreateGame.newBuilder().setSessionToken(17L).setGameName("my game")
						.setMapName("map.w3x").setTotalSlots(4)
						.setGameSpeed(com.etheller.warsmash.networking.proto.lobby.LobbyGameSpeed.FAST)
						.setVisibility(com.etheller.warsmash.networking.proto.lobby.HostedGameVisibility.PRIVATE)
						.setMapChecksum(99L))));
		dispatch("leaveGame", "18", channel, listener, envelope(LobbyClientToServerEnvelope.newBuilder()
				.setLeaveGame(LobbyLeaveGame.newBuilder().setSessionToken(18L))));
		dispatch("uploadMapData", "19:7:[9, 8, 7]", channel, listener, envelope(LobbyClientToServerEnvelope.newBuilder()
				.setUploadMapData(LobbyUploadMapData.newBuilder().setSessionToken(19L).setSequenceNumber(7)
						.setData(ByteString.copyFrom(new byte[] { 9, 8, 7 })))));
		dispatch("mapDone", "20:8", channel, listener, envelope(LobbyClientToServerEnvelope.newBuilder()
				.setUploadMapDataDone(LobbyUploadMapDataDone.newBuilder().setSessionToken(20L)
						.setSequenceNumber(8))));
		dispatch("requestMap", "21", channel, listener, envelope(LobbyClientToServerEnvelope.newBuilder()
				.setRequestMap(LobbyRequestMap.newBuilder().setSessionToken(21L))));
		dispatch("gameLobbySetPlayerSlot", "22:3:COMPUTER_NORMAL",
				channel, listener, envelope(LobbyClientToServerEnvelope.newBuilder()
				.setGameLobbySetPlayerSlot(LobbyGameLobbySetPlayerSlot.newBuilder().setSessionToken(22L)
						.setSlot(3).setPlayerType(
								com.etheller.warsmash.networking.proto.lobby.LobbyPlayerType.COMPUTER_NORMAL))));
		dispatch("gameLobbySetPlayerRace", "23:4:5", channel, listener, envelope(LobbyClientToServerEnvelope.newBuilder()
				.setGameLobbySetPlayerRace(LobbyClientGameLobbySetPlayerRace.newBuilder().setSessionToken(23L)
						.setSlot(4).setRaceItemIndex(5))));
		dispatch("gameLobbyStartGame", "24", channel, listener, envelope(LobbyClientToServerEnvelope.newBuilder()
				.setGameLobbyStartGame(LobbyGameLobbyStartGame.newBuilder().setSessionToken(24L))));
		assertEquals(17, listener.getEventCount());
		channel.finishAndReleaseAll();
	}

	@Test
	public void versionMismatchAndEmptyPayloadAreIgnored() {
		final RecordingClientToServerListener listener = new RecordingClientToServerListener();
		final EmbeddedChannel channel = new EmbeddedChannel(new LobbyServerHandler(listener));
		channel.writeInbound(LobbyClientToServerEnvelope.newBuilder().setProtocolVersion(999)
				.setLogin(LobbyLogin.newBuilder().setUsername("bob")).build());
		channel.writeInbound(envelope(LobbyClientToServerEnvelope.newBuilder()));
		assertEquals(0, listener.getEventCount());
		channel.close();
		assertEquals(1, listener.getEventCount());
		assertEquals("disconnected", listener.getLastEventName());
		channel.finishAndReleaseAll();
	}
}
