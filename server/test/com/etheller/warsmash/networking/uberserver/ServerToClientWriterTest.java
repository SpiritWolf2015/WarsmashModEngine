package com.etheller.warsmash.networking.uberserver;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.ByteBuffer;

import com.etheller.warsmash.networking.codec.GameProtocolVersion;
import com.etheller.warsmash.networking.proto.lobby.LobbyServerToClientEnvelope;
import io.netty.channel.embedded.EmbeddedChannel;
import net.warsmash.uberserver.AccountCreationFailureReason;
import net.warsmash.uberserver.ChannelServerMessageType;
import net.warsmash.uberserver.GameCreationFailureReason;
import net.warsmash.uberserver.GamingNetwork;
import net.warsmash.uberserver.HandshakeDeniedReason;
import net.warsmash.uberserver.JoinGameFailureReason;
import net.warsmash.uberserver.LobbyPlayerType;
import net.warsmash.uberserver.LoginFailureReason;
import net.warsmash.uberserver.ServerErrorMessageType;
import org.junit.jupiter.api.Test;

// 职责：用嵌入式通道断言协议写入器各事件的 envelope 字段、枚举映射与截断等价类。
public class ServerToClientWriterTest {
	private LobbyServerToClientEnvelope read(final EmbeddedChannel channel,
			final LobbyServerToClientEnvelope.PayloadCase expectedCase) {
		final LobbyServerToClientEnvelope envelope = channel.readOutbound();
		assertNotNull(envelope);
		assertEquals(GameProtocolVersion.CURRENT, envelope.getProtocolVersion());
		assertEquals(expectedCase, envelope.getPayloadCase());
		return envelope;
	}

	@Test
	public void handshakeAndAccountEnvelopes() {
		final EmbeddedChannel channel = new EmbeddedChannel();
		final GamingNetworkServerToClientWriter writer = new GamingNetworkServerToClientWriter(channel);
		assertNotNull(writer.getAddressString());
		writer.handshakeAccepted();
		assertTrue(read(channel, LobbyServerToClientEnvelope.PayloadCase.HANDSHAKE_ACCEPTED)
				.hasHandshakeAccepted());
		writer.handshakeDenied(HandshakeDeniedReason.BAD_GAME_VERSION);
		assertEquals(HandshakeDeniedReason.BAD_GAME_VERSION.ordinal(),
				read(channel, LobbyServerToClientEnvelope.PayloadCase.HANDSHAKE_DENIED)
						.getHandshakeDenied().getReasonValue());
		writer.accountCreationOk();
		assertTrue(read(channel, LobbyServerToClientEnvelope.PayloadCase.ACCOUNT_CREATION_OK)
				.hasAccountCreationOk());
		writer.accountCreationFailed(AccountCreationFailureReason.USERNAME_ALREADY_EXISTS);
		assertEquals(AccountCreationFailureReason.USERNAME_ALREADY_EXISTS.ordinal(),
				read(channel, LobbyServerToClientEnvelope.PayloadCase.ACCOUNT_CREATION_FAILED)
						.getAccountCreationFailed().getReasonValue());
		channel.finishAndReleaseAll();
	}

	@Test
	public void loginAndBadSessionEnvelopes() {
		final EmbeddedChannel channel = new EmbeddedChannel();
		final GamingNetworkServerToClientWriter writer = new GamingNetworkServerToClientWriter(channel);
		writer.loginOk(4242L, "welcome");
		final LobbyServerToClientEnvelope login = read(channel, LobbyServerToClientEnvelope.PayloadCase.LOGIN_OK);
		assertEquals(4242L, login.getLoginOk().getSessionToken());
		assertEquals("welcome", login.getLoginOk().getWelcomeMessage());
		writer.loginFailed(LoginFailureReason.INVALID_CREDENTIALS);
		assertEquals(LoginFailureReason.INVALID_CREDENTIALS.ordinal(),
				read(channel, LobbyServerToClientEnvelope.PayloadCase.LOGIN_FAILED)
						.getLoginFailed().getReasonValue());
		writer.badSession();
		assertTrue(read(channel, LobbyServerToClientEnvelope.PayloadCase.BAD_SESSION).hasBadSession());
		channel.finishAndReleaseAll();
	}

	@Test
	public void channelEnvelopes() {
		final EmbeddedChannel channel = new EmbeddedChannel();
		final GamingNetworkServerToClientWriter writer = new GamingNetworkServerToClientWriter(channel);
		writer.joinedChannel("General");
		assertEquals("General", read(channel, LobbyServerToClientEnvelope.PayloadCase.JOINED_CHANNEL)
				.getJoinedChannel().getChannelName());
		writer.channelMessage("alice", "hello");
		final LobbyServerToClientEnvelope message = read(channel,
				LobbyServerToClientEnvelope.PayloadCase.CHANNEL_MESSAGE);
		assertEquals("alice", message.getChannelMessage().getUserName());
		assertEquals("hello", message.getChannelMessage().getMessage());
		writer.channelEmote("bob", "waves");
		final LobbyServerToClientEnvelope emote = read(channel,
				LobbyServerToClientEnvelope.PayloadCase.CHANNEL_EMOTE);
		assertEquals("bob", emote.getChannelEmote().getUserName());
		assertEquals("waves", emote.getChannelEmote().getMessage());
		writer.channelServerMessage("alice", ChannelServerMessageType.JOIN_GAME);
		final LobbyServerToClientEnvelope serverMessage = read(channel,
				LobbyServerToClientEnvelope.PayloadCase.CHANNEL_SERVER_MESSAGE);
		assertEquals("alice", serverMessage.getChannelServerMessage().getUserName());
		assertEquals(ChannelServerMessageType.JOIN_GAME.ordinal(),
				serverMessage.getChannelServerMessage().getMessageTypeValue());
		channel.finishAndReleaseAll();
	}

	@Test
	public void gamesListEnvelopes() {
		final EmbeddedChannel channel = new EmbeddedChannel();
		final GamingNetworkServerToClientWriter writer = new GamingNetworkServerToClientWriter(channel);
		writer.beginGamesList();
		assertTrue(read(channel, LobbyServerToClientEnvelope.PayloadCase.BEGIN_GAMES_LIST).hasBeginGamesList());
		writer.gamesListItem("my game", 2, 4);
		final LobbyServerToClientEnvelope item = read(channel,
				LobbyServerToClientEnvelope.PayloadCase.GAMES_LIST_ITEM);
		assertEquals("my game", item.getGamesListItem().getItem().getGameName());
		assertEquals(2, item.getGamesListItem().getItem().getOpenSlots());
		assertEquals(4, item.getGamesListItem().getItem().getTotalSlots());
		writer.endGamesList();
		assertTrue(read(channel, LobbyServerToClientEnvelope.PayloadCase.END_GAMES_LIST).hasEndGamesList());
		channel.finishAndReleaseAll();
	}

	@Test
	public void gameEnvelopes() {
		final EmbeddedChannel channel = new EmbeddedChannel();
		final GamingNetworkServerToClientWriter writer = new GamingNetworkServerToClientWriter(channel);
		writer.joinedGame("my game", "LostTemple.w3x", 987L);
		final LobbyServerToClientEnvelope joined = read(channel,
				LobbyServerToClientEnvelope.PayloadCase.JOINED_GAME);
		assertEquals("my game", joined.getJoinedGame().getGameName());
		assertEquals("LostTemple.w3x", joined.getJoinedGame().getMapName());
		assertEquals(987L, joined.getJoinedGame().getMapChecksum());
		writer.joinGameFailed(JoinGameFailureReason.NO_SUCH_GAME);
		assertEquals(JoinGameFailureReason.NO_SUCH_GAME.ordinal(),
				read(channel, LobbyServerToClientEnvelope.PayloadCase.JOIN_GAME_FAILED)
						.getJoinGameFailed().getReasonValue());
		writer.gameCreationOk();
		assertTrue(read(channel, LobbyServerToClientEnvelope.PayloadCase.GAME_CREATION_OK).hasGameCreationOk());
		writer.gameCreationFailed(GameCreationFailureReason.GAME_NAME_ALREADY_USED);
		assertEquals(GameCreationFailureReason.GAME_NAME_ALREADY_USED.ordinal(),
				read(channel, LobbyServerToClientEnvelope.PayloadCase.GAME_CREATION_FAILED)
						.getGameCreationFailed().getReasonValue());
		channel.finishAndReleaseAll();
	}

	@Test
	public void mapEnvelopes() {
		final EmbeddedChannel channel = new EmbeddedChannel();
		final GamingNetworkServerToClientWriter writer = new GamingNetworkServerToClientWriter(channel);
		writer.beginSendMap();
		assertTrue(read(channel, LobbyServerToClientEnvelope.PayloadCase.BEGIN_SEND_MAP).hasBeginSendMap());
		writer.sendMapData(7, ByteBuffer.wrap(new byte[] { 1, 2, 3, 4 }));
		final LobbyServerToClientEnvelope data = read(channel,
				LobbyServerToClientEnvelope.PayloadCase.SEND_MAP_DATA);
		assertEquals(7, data.getSendMapData().getSequenceNumber());
		assertArrayEquals(new byte[] { 1, 2, 3, 4 }, data.getSendMapData().getData().toByteArray());
		writer.endSendMap(8);
		assertEquals(8, read(channel, LobbyServerToClientEnvelope.PayloadCase.END_SEND_MAP)
				.getEndSendMap().getSequenceNumber());
		channel.finishAndReleaseAll();
	}

	@Test
	public void lobbyEnvelopes() {
		final EmbeddedChannel channel = new EmbeddedChannel();
		final GamingNetworkServerToClientWriter writer = new GamingNetworkServerToClientWriter(channel);
		writer.serverErrorMessage(ServerErrorMessageType.ERROR_HANDLING_REQUEST);
		assertEquals(ServerErrorMessageType.ERROR_HANDLING_REQUEST.ordinal(),
				read(channel, LobbyServerToClientEnvelope.PayloadCase.SERVER_ERROR_MESSAGE)
						.getServerErrorMessage().getMessageTypeValue());
		writer.gameLobbySlotSetPlayer(3, "alice");
		final LobbyServerToClientEnvelope slot = read(channel,
				LobbyServerToClientEnvelope.PayloadCase.GAME_LOBBY_SET_PLAYER);
		assertEquals(3, slot.getGameLobbySetPlayer().getSlot());
		assertEquals("alice", slot.getGameLobbySetPlayer().getUserName());
		writer.gameLobbySlotSetPlayerType(1, LobbyPlayerType.COMPUTER_NEWBIE);
		final LobbyServerToClientEnvelope type = read(channel,
				LobbyServerToClientEnvelope.PayloadCase.GAME_LOBBY_SET_PLAYER_TYPE);
		assertEquals(1, type.getGameLobbySetPlayerType().getSlot());
		assertEquals(LobbyPlayerType.COMPUTER_NEWBIE.ordinal(),
				type.getGameLobbySetPlayerType().getPlayerTypeValue());
		writer.gameLobbySlotSetPlayerRace(2, 5);
		final LobbyServerToClientEnvelope race = read(channel,
				LobbyServerToClientEnvelope.PayloadCase.GAME_LOBBY_SET_PLAYER_RACE);
		assertEquals(2, race.getGameLobbySetPlayerRace().getSlot());
		assertEquals(5, race.getGameLobbySetPlayerRace().getRaceItemIndex());
		writer.gameLobbyStartGame(new byte[] { 127, 0, 0, 1 }, (short) 6115, 6, false);
		final LobbyServerToClientEnvelope start = read(channel,
				LobbyServerToClientEnvelope.PayloadCase.GAME_LOBBY_START_GAME);
		assertArrayEquals(new byte[] { 127, 0, 0, 1 }, start.getGameLobbyStartGame().getHostIpAddress()
				.toByteArray());
		assertEquals(6115, start.getGameLobbyStartGame().getHostUdpPort());
		assertEquals(6, start.getGameLobbyStartGame().getYourServerPlayerSlot());
		assertFalse(start.getGameLobbyStartGame().getObserver());
		channel.finishAndReleaseAll();
	}

	@Test
	public void truncatesBoundedFields() {
		final EmbeddedChannel channel = new EmbeddedChannel();
		final GamingNetworkServerToClientWriter writer = new GamingNetworkServerToClientWriter(channel);
		final String longText = "x".repeat(GamingNetwork.MESSAGE_MAX_LENGTH + 40);
		writer.loginOk(9L, longText);
		assertEquals("x".repeat(GamingNetwork.MESSAGE_MAX_LENGTH),
				read(channel, LobbyServerToClientEnvelope.PayloadCase.LOGIN_OK).getLoginOk().getWelcomeMessage());
		final String longName = "n".repeat(GamingNetwork.CHANNEL_NAME_MAX_LENGTH + 40);
		writer.joinedChannel(longName);
		assertEquals("n".repeat(GamingNetwork.CHANNEL_NAME_MAX_LENGTH),
				read(channel, LobbyServerToClientEnvelope.PayloadCase.JOINED_CHANNEL)
						.getJoinedChannel().getChannelName());
		writer.gamesListItem(longName, 1, 3);
		assertEquals("n".repeat(GamingNetwork.CHANNEL_NAME_MAX_LENGTH),
				read(channel, LobbyServerToClientEnvelope.PayloadCase.GAMES_LIST_ITEM)
						.getGamesListItem().getItem().getGameName());
		final String longMap = "m".repeat(GamingNetwork.MAP_NAME_MAX_LENGTH + 40);
		writer.joinedGame(longName, longMap, 42L);
		final LobbyServerToClientEnvelope joined = read(channel,
				LobbyServerToClientEnvelope.PayloadCase.JOINED_GAME);
		assertEquals("n".repeat(GamingNetwork.CHANNEL_NAME_MAX_LENGTH), joined.getJoinedGame().getGameName());
		assertEquals("m".repeat(GamingNetwork.MAP_NAME_MAX_LENGTH), joined.getJoinedGame().getMapName());
		assertEquals(42L, joined.getJoinedGame().getMapChecksum());
		final String longUser = "u".repeat(GamingNetwork.USERNAME_MAX_LENGTH + 40);
		writer.channelMessage(longUser, longText);
		final LobbyServerToClientEnvelope message = read(channel,
				LobbyServerToClientEnvelope.PayloadCase.CHANNEL_MESSAGE);
		assertEquals("u".repeat(GamingNetwork.USERNAME_MAX_LENGTH), message.getChannelMessage().getUserName());
		assertEquals("x".repeat(GamingNetwork.MESSAGE_MAX_LENGTH), message.getChannelMessage().getMessage());
		writer.channelEmote(longUser, longText);
		final LobbyServerToClientEnvelope emote = read(channel,
				LobbyServerToClientEnvelope.PayloadCase.CHANNEL_EMOTE);
		assertEquals("u".repeat(GamingNetwork.USERNAME_MAX_LENGTH), emote.getChannelEmote().getUserName());
		assertEquals("x".repeat(GamingNetwork.MESSAGE_MAX_LENGTH), emote.getChannelEmote().getMessage());
		writer.channelServerMessage(longUser, ChannelServerMessageType.LEAVE_GAME);
		final LobbyServerToClientEnvelope serverMessage = read(channel,
				LobbyServerToClientEnvelope.PayloadCase.CHANNEL_SERVER_MESSAGE);
		assertEquals("u".repeat(GamingNetwork.USERNAME_MAX_LENGTH),
				serverMessage.getChannelServerMessage().getUserName());
		assertEquals(ChannelServerMessageType.LEAVE_GAME.ordinal(),
				serverMessage.getChannelServerMessage().getMessageTypeValue());
		writer.gameLobbySlotSetPlayer(0, longUser);
		assertEquals("u".repeat(GamingNetwork.USERNAME_MAX_LENGTH),
				read(channel, LobbyServerToClientEnvelope.PayloadCase.GAME_LOBBY_SET_PLAYER)
						.getGameLobbySetPlayer().getUserName());
		channel.finishAndReleaseAll();
	}

	@Test
	public void disconnectedClosesChannel() {
		final EmbeddedChannel channel = new EmbeddedChannel();
		final GamingNetworkServerToClientWriter writer = new GamingNetworkServerToClientWriter(channel);
		assertTrue(channel.isActive());
		writer.disconnected();
		assertFalse(channel.isActive());
		channel.finishAndReleaseAll();
	}
}
