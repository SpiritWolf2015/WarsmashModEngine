package net.warsmash.uberserver;
// 职责：客户端到服务器协议写入器的字段、消息类型与长度截断等价类测试。

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.nio.ByteBuffer;

import com.etheller.warsmash.networking.codec.GameProtocolVersion;
import com.etheller.warsmash.networking.codec.LobbyValueCodec;
import com.etheller.warsmash.networking.proto.lobby.LobbyClientToServerEnvelope;
import com.etheller.warsmash.util.War3ID;

import io.netty.channel.embedded.EmbeddedChannel;
import org.junit.jupiter.api.Test;

public class GamingNetworkClientToServerWriterTest {

	private static String repeated(final char c, final int count) {
		final StringBuilder builder = new StringBuilder(count);
		for (int i = 0; i < count; i++) {
			builder.append(c);
		}
		return builder.toString();
	}

	private static LobbyClientToServerEnvelope next(final EmbeddedChannel channel,
			final LobbyClientToServerEnvelope.PayloadCase expected) {
		final Object outbound = channel.readOutbound();
		assertNotNull(outbound);
		final LobbyClientToServerEnvelope envelope = (LobbyClientToServerEnvelope) outbound;
		assertEquals(GameProtocolVersion.CURRENT, envelope.getProtocolVersion());
		assertEquals(expected, envelope.getPayloadCase());
		return envelope;
	}

	@Test
	public void handshakeCarriesGameIdAndVersion() {
		final EmbeddedChannel channel = new EmbeddedChannel();
		final GamingNetworkClientToServerWriter writer = new GamingNetworkClientToServerWriter(channel);
		writer.handshake("W3XP", 102202);
		final LobbyClientToServerEnvelope envelope = next(channel,
				LobbyClientToServerEnvelope.PayloadCase.HANDSHAKE);
		assertEquals(War3ID.fromString("W3XP").getValue(), envelope.getHandshake().getGameId());
		assertEquals(102202, envelope.getHandshake().getVersion());
		channel.finishAndReleaseAll();
	}

	@Test
	public void loginAndCreateAccountTruncateUsernameAndEncodeHash() {
		final EmbeddedChannel channel = new EmbeddedChannel();
		final GamingNetworkClientToServerWriter writer = new GamingNetworkClientToServerWriter(channel);
		final char[] hash = new char[] { 0x0102, 0x0304, 0x0506 };
		final byte[] expectedHash = LobbyValueCodec.hashToBytes(hash).toByteArray();
		final String tooLong = repeated('u', GamingNetwork.USERNAME_MAX_LENGTH + 5);
		writer.login(tooLong, hash);
		final LobbyClientToServerEnvelope login = next(channel, LobbyClientToServerEnvelope.PayloadCase.LOGIN);
		assertEquals(GamingNetwork.USERNAME_MAX_LENGTH, login.getLogin().getUsername().length());
		assertEquals(repeated('u', GamingNetwork.USERNAME_MAX_LENGTH), login.getLogin().getUsername());
		assertArrayEquals(expectedHash, login.getLogin().getPasswordHash().toByteArray());

		writer.createAccount("short", hash);
		final LobbyClientToServerEnvelope account = next(channel,
				LobbyClientToServerEnvelope.PayloadCase.CREATE_ACCOUNT);
		assertEquals("short", account.getCreateAccount().getUsername());
		assertArrayEquals(expectedHash, account.getCreateAccount().getPasswordHash().toByteArray());
		channel.finishAndReleaseAll();
	}

	@Test
	public void channelAndMessageTextsAreTruncatedToTheirLimits() {
		final EmbeddedChannel channel = new EmbeddedChannel();
		final GamingNetworkClientToServerWriter writer = new GamingNetworkClientToServerWriter(channel);
		writer.joinChannel(11L, repeated('c', GamingNetwork.CHANNEL_NAME_MAX_LENGTH + 3));
		assertEquals(repeated('c', GamingNetwork.CHANNEL_NAME_MAX_LENGTH),
				next(channel, LobbyClientToServerEnvelope.PayloadCase.JOIN_CHANNEL).getJoinChannel()
						.getChannelName());
		writer.emoteMessage(12L, repeated('e', GamingNetwork.MESSAGE_MAX_LENGTH + 1));
		final LobbyClientToServerEnvelope emote = next(channel,
				LobbyClientToServerEnvelope.PayloadCase.EMOTE_MESSAGE);
		assertEquals(12L, emote.getEmoteMessage().getSessionToken());
		assertEquals(repeated('e', GamingNetwork.MESSAGE_MAX_LENGTH), emote.getEmoteMessage().getText());
		writer.chatMessage(13L, "short text");
		final LobbyClientToServerEnvelope chat = next(channel,
				LobbyClientToServerEnvelope.PayloadCase.CHAT_MESSAGE);
		assertEquals(13L, chat.getChatMessage().getSessionToken());
		assertEquals("short text", chat.getChatMessage().getText());
		channel.finishAndReleaseAll();
	}

	@Test
	public void gameQueriesJoinsAndCreationKeepFieldsAndTruncateNames() {
		final EmbeddedChannel channel = new EmbeddedChannel();
		final GamingNetworkClientToServerWriter writer = new GamingNetworkClientToServerWriter(channel);
		writer.queryGamesList(21L);
		assertEquals(21L, next(channel, LobbyClientToServerEnvelope.PayloadCase.QUERY_GAMES_LIST)
				.getQueryGamesList().getSessionToken());
		writer.queryGameInfo(22L, repeated('g', GamingNetwork.CHANNEL_NAME_MAX_LENGTH + 2));
		final LobbyClientToServerEnvelope info = next(channel,
				LobbyClientToServerEnvelope.PayloadCase.QUERY_GAME_INFO);
		assertEquals(22L, info.getQueryGameInfo().getSessionToken());
		assertEquals(repeated('g', GamingNetwork.CHANNEL_NAME_MAX_LENGTH),
				info.getQueryGameInfo().getGameName());
		writer.joinGame(23L, "my game");
		assertEquals("my game", next(channel, LobbyClientToServerEnvelope.PayloadCase.JOIN_GAME).getJoinGame()
				.getGameName());
		writer.createGame(24L, repeated('g', GamingNetwork.CHANNEL_NAME_MAX_LENGTH + 4),
				repeated('m', GamingNetwork.MAP_NAME_MAX_LENGTH + 4), 12, LobbyGameSpeed.FAST,
				HostedGameVisibility.PRIVATE, 987654321L);
		final LobbyClientToServerEnvelope created = next(channel,
				LobbyClientToServerEnvelope.PayloadCase.CREATE_GAME);
		assertEquals(24L, created.getCreateGame().getSessionToken());
		assertEquals(repeated('g', GamingNetwork.CHANNEL_NAME_MAX_LENGTH), created.getCreateGame().getGameName());
		assertEquals(repeated('m', GamingNetwork.MAP_NAME_MAX_LENGTH), created.getCreateGame().getMapName());
		assertEquals(12, created.getCreateGame().getTotalSlots());
		assertEquals(LobbyGameSpeed.FAST.ordinal(), created.getCreateGame().getGameSpeed().getNumber());
		assertEquals(HostedGameVisibility.PRIVATE.ordinal(),
				created.getCreateGame().getVisibility().getNumber());
		assertEquals(987654321L, created.getCreateGame().getMapChecksum());
		writer.leaveGame(25L);
		assertEquals(25L, next(channel, LobbyClientToServerEnvelope.PayloadCase.LEAVE_GAME).getLeaveGame()
				.getSessionToken());
		channel.finishAndReleaseAll();
	}

	@Test
	public void mapTransferAndLobbyCommandsCarryTheirPayloads() {
		final EmbeddedChannel channel = new EmbeddedChannel();
		final GamingNetworkClientToServerWriter writer = new GamingNetworkClientToServerWriter(channel);
		writer.uploadMapData(31L, 7, ByteBuffer.wrap(new byte[] { 9, 8, 7 }));
		final LobbyClientToServerEnvelope data = next(channel,
				LobbyClientToServerEnvelope.PayloadCase.UPLOAD_MAP_DATA);
		assertEquals(31L, data.getUploadMapData().getSessionToken());
		assertEquals(7, data.getUploadMapData().getSequenceNumber());
		assertArrayEquals(new byte[] { 9, 8, 7 }, data.getUploadMapData().getData().toByteArray());
		writer.mapDone(32L, 8);
		final LobbyClientToServerEnvelope done = next(channel,
				LobbyClientToServerEnvelope.PayloadCase.UPLOAD_MAP_DATA_DONE);
		assertEquals(32L, done.getUploadMapDataDone().getSessionToken());
		assertEquals(8, done.getUploadMapDataDone().getSequenceNumber());
		writer.requestMap(33L);
		assertEquals(33L, next(channel, LobbyClientToServerEnvelope.PayloadCase.REQUEST_MAP).getRequestMap()
				.getSessionToken());
		writer.gameLobbySetPlayerSlot(34L, 3, LobbyPlayerType.COMPUTER_INSANE);
		final LobbyClientToServerEnvelope slot = next(channel,
				LobbyClientToServerEnvelope.PayloadCase.GAME_LOBBY_SET_PLAYER_SLOT);
		assertEquals(34L, slot.getGameLobbySetPlayerSlot().getSessionToken());
		assertEquals(3, slot.getGameLobbySetPlayerSlot().getSlot());
		assertEquals(LobbyPlayerType.COMPUTER_INSANE.ordinal(),
				slot.getGameLobbySetPlayerSlot().getPlayerType().getNumber());
		writer.gameLobbySetPlayerRace(35L, 4, 5);
		final LobbyClientToServerEnvelope race = next(channel,
				LobbyClientToServerEnvelope.PayloadCase.GAME_LOBBY_SET_PLAYER_RACE);
		assertEquals(35L, race.getGameLobbySetPlayerRace().getSessionToken());
		assertEquals(4, race.getGameLobbySetPlayerRace().getSlot());
		assertEquals(5, race.getGameLobbySetPlayerRace().getRaceItemIndex());
		writer.gameLobbyStartGame(36L);
		assertEquals(36L, next(channel, LobbyClientToServerEnvelope.PayloadCase.GAME_LOBBY_START_GAME)
				.getGameLobbyStartGame().getSessionToken());
		channel.finishAndReleaseAll();
	}

	@Test
	public void disconnectClosesTheChannel() {
		final EmbeddedChannel channel = new EmbeddedChannel();
		new GamingNetworkClientToServerWriter(channel).disconnected();
		assertFalse(channel.isActive());
		channel.finishAndReleaseAll();
	}
}
