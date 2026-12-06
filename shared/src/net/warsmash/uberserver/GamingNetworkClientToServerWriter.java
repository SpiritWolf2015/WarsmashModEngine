package net.warsmash.uberserver;

import java.nio.ByteBuffer;

import com.etheller.warsmash.networking.codec.GameProtocolVersion;
import com.etheller.warsmash.networking.codec.LobbyValueCodec;
import com.etheller.warsmash.networking.proto.lobby.LobbyChatMessage;
import com.etheller.warsmash.networking.proto.lobby.LobbyClientGameLobbySetPlayerRace;
import com.etheller.warsmash.networking.proto.lobby.LobbyClientToServerEnvelope;
import com.etheller.warsmash.networking.proto.lobby.LobbyCreateAccount;
import com.etheller.warsmash.networking.proto.lobby.LobbyCreateGame;
import com.etheller.warsmash.networking.proto.lobby.LobbyEmoteMessage;
import com.etheller.warsmash.networking.proto.lobby.LobbyGameLobbySetPlayerRace;
import com.etheller.warsmash.networking.proto.lobby.LobbyGameLobbySetPlayerSlot;
import com.etheller.warsmash.networking.proto.lobby.LobbyGameLobbyStartGame;
import com.etheller.warsmash.networking.proto.lobby.LobbyHandshake;
import com.etheller.warsmash.networking.proto.lobby.LobbyJoinChannel;
import com.etheller.warsmash.networking.proto.lobby.LobbyJoinGame;
import com.etheller.warsmash.networking.proto.lobby.LobbyLogin;
import com.etheller.warsmash.networking.proto.lobby.LobbyQueryGameInfo;
import com.etheller.warsmash.networking.proto.lobby.LobbyUploadMapData;
import com.etheller.warsmash.networking.proto.lobby.LobbyUploadMapDataDone;
import com.etheller.warsmash.util.War3ID;
import com.google.protobuf.ByteString;

import io.netty.channel.Channel;

public class GamingNetworkClientToServerWriter implements GamingNetworkClientToServerListener {
	private final Channel channel;

	public GamingNetworkClientToServerWriter(final Channel channel) {
		this.channel = channel;
	}

	private void send(final LobbyClientToServerEnvelope.Builder builder) {
		this.channel.writeAndFlush(builder.setProtocolVersion(GameProtocolVersion.CURRENT).build());
	}

	@Override
	public void handshake(final String gameId, final int version) {
		send(LobbyClientToServerEnvelope.newBuilder().setHandshake(LobbyHandshake.newBuilder()
				.setGameId(War3ID.fromString(gameId).getValue()).setVersion(version)));
	}

	@Override
	public void login(String username, final char[] passwordHash) {
		if (username.length() > GamingNetwork.USERNAME_MAX_LENGTH) {
			username = username.substring(0, GamingNetwork.USERNAME_MAX_LENGTH);
		}
		send(LobbyClientToServerEnvelope.newBuilder().setLogin(LobbyLogin.newBuilder().setUsername(username)
				.setPasswordHash(LobbyValueCodec.hashToBytes(passwordHash))));
	}

	@Override
	public void joinChannel(final long sessionToken, String channelName) {
		if (channelName.length() > GamingNetwork.CHANNEL_NAME_MAX_LENGTH) {
			channelName = channelName.substring(0, GamingNetwork.CHANNEL_NAME_MAX_LENGTH);
		}
		send(LobbyClientToServerEnvelope.newBuilder().setJoinChannel(
				LobbyJoinChannel.newBuilder().setSessionToken(sessionToken).setChannelName(channelName)));
	}

	@Override
	public void emoteMessage(final long sessionToken, String text) {
		if (text.length() > GamingNetwork.MESSAGE_MAX_LENGTH) {
			text = text.substring(0, GamingNetwork.MESSAGE_MAX_LENGTH);
		}
		send(LobbyClientToServerEnvelope.newBuilder().setEmoteMessage(
				LobbyEmoteMessage.newBuilder().setSessionToken(sessionToken).setText(text)));
	}

	@Override
	public void chatMessage(final long sessionToken, String text) {
		if (text.length() > GamingNetwork.MESSAGE_MAX_LENGTH) {
			text = text.substring(0, GamingNetwork.MESSAGE_MAX_LENGTH);
		}
		send(LobbyClientToServerEnvelope.newBuilder().setChatMessage(
				LobbyChatMessage.newBuilder().setSessionToken(sessionToken).setText(text)));
	}

	@Override
	public void createAccount(String username, final char[] passwordHash) {
		if (username.length() > GamingNetwork.USERNAME_MAX_LENGTH) {
			username = username.substring(0, GamingNetwork.USERNAME_MAX_LENGTH);
		}
		send(LobbyClientToServerEnvelope.newBuilder().setCreateAccount(LobbyCreateAccount.newBuilder()
				.setUsername(username).setPasswordHash(LobbyValueCodec.hashToBytes(passwordHash))));
	}

	@Override
	public void queryGamesList(final long sessionToken) {
		send(LobbyClientToServerEnvelope.newBuilder().setQueryGamesList(
				com.etheller.warsmash.networking.proto.lobby.LobbyQueryGamesList.newBuilder()
						.setSessionToken(sessionToken)));
	}

	@Override
	public void queryGameInfo(final long sessionToken, String gameName) {
		if (gameName.length() > GamingNetwork.CHANNEL_NAME_MAX_LENGTH) {
			gameName = gameName.substring(0, GamingNetwork.CHANNEL_NAME_MAX_LENGTH);
		}
		send(LobbyClientToServerEnvelope.newBuilder().setQueryGameInfo(LobbyQueryGameInfo.newBuilder()
				.setSessionToken(sessionToken).setGameName(gameName)));
	}

	@Override
	public void joinGame(final long sessionToken, String gameName) {
		if (gameName.length() > GamingNetwork.CHANNEL_NAME_MAX_LENGTH) {
			gameName = gameName.substring(0, GamingNetwork.CHANNEL_NAME_MAX_LENGTH);
		}
		send(LobbyClientToServerEnvelope.newBuilder()
				.setJoinGame(LobbyJoinGame.newBuilder().setSessionToken(sessionToken).setGameName(gameName)));
	}

	@Override
	public void createGame(final long sessionToken, String gameName, String mapName, final int totalSlots,
			final LobbyGameSpeed gameSpeed, final HostedGameVisibility visibility, final long mapChecksum) {
		if (gameName.length() > GamingNetwork.CHANNEL_NAME_MAX_LENGTH) {
			gameName = gameName.substring(0, GamingNetwork.CHANNEL_NAME_MAX_LENGTH);
		}
		if (mapName.length() > GamingNetwork.MAP_NAME_MAX_LENGTH) {
			mapName = mapName.substring(0, GamingNetwork.MAP_NAME_MAX_LENGTH);
		}
		send(LobbyClientToServerEnvelope.newBuilder().setCreateGame(LobbyCreateGame.newBuilder()
				.setSessionToken(sessionToken).setGameName(gameName).setMapName(mapName)
				.setTotalSlots(totalSlots)
				.setGameSpeed(com.etheller.warsmash.networking.proto.lobby.LobbyGameSpeed
						.forNumber(gameSpeed.ordinal()))
				.setVisibility(com.etheller.warsmash.networking.proto.lobby.HostedGameVisibility
						.forNumber(visibility.ordinal()))
				.setMapChecksum(mapChecksum)));
	}

	@Override
	public void leaveGame(final long sessionToken) {
		send(LobbyClientToServerEnvelope.newBuilder().setLeaveGame(
				com.etheller.warsmash.networking.proto.lobby.LobbyLeaveGame.newBuilder()
						.setSessionToken(sessionToken)));
	}

	@Override
	public void uploadMapData(final long sessionToken, final int sequenceNumber, final ByteBuffer data) {
		send(LobbyClientToServerEnvelope.newBuilder().setUploadMapData(LobbyUploadMapData.newBuilder()
				.setSessionToken(sessionToken).setSequenceNumber(sequenceNumber)
				.setData(ByteString.copyFrom(data))));
	}

	@Override
	public void mapDone(final long sessionToken, final int sequenceNumber) {
		send(LobbyClientToServerEnvelope.newBuilder().setUploadMapDataDone(
				LobbyUploadMapDataDone.newBuilder().setSessionToken(sessionToken)
						.setSequenceNumber(sequenceNumber)));
	}

	@Override
	public void requestMap(final long sessionToken) {
		send(LobbyClientToServerEnvelope.newBuilder().setRequestMap(
				com.etheller.warsmash.networking.proto.lobby.LobbyRequestMap.newBuilder()
						.setSessionToken(sessionToken)));
	}

	@Override
	public void gameLobbySetPlayerSlot(final long sessionToken, final int slot,
			final LobbyPlayerType lobbyPlayerType) {
		send(LobbyClientToServerEnvelope.newBuilder().setGameLobbySetPlayerSlot(
				LobbyGameLobbySetPlayerSlot.newBuilder().setSessionToken(sessionToken).setSlot(slot)
						.setPlayerType(com.etheller.warsmash.networking.proto.lobby.LobbyPlayerType
								.forNumber(lobbyPlayerType.ordinal()))));
	}

	@Override
	public void gameLobbySetPlayerRace(final long sessionToken, final int slot, final int raceItemIndex) {
		send(LobbyClientToServerEnvelope.newBuilder().setGameLobbySetPlayerRace(
				LobbyClientGameLobbySetPlayerRace.newBuilder().setSessionToken(sessionToken).setSlot(slot)
						.setRaceItemIndex(raceItemIndex)));
	}

	@Override
	public void gameLobbyStartGame(final long sessionToken) {
		send(LobbyClientToServerEnvelope.newBuilder().setGameLobbyStartGame(
				LobbyGameLobbyStartGame.newBuilder().setSessionToken(sessionToken)));
	}

	@Override
	public void disconnected() {
		this.channel.close();
	}
}
