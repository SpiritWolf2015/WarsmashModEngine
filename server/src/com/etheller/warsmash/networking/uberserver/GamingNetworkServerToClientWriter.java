package com.etheller.warsmash.networking.uberserver;

import java.nio.ByteBuffer;

import com.etheller.warsmash.networking.codec.GameProtocolVersion;
import com.etheller.warsmash.networking.proto.lobby.AccountCreationFailureReason;
import com.etheller.warsmash.networking.proto.lobby.ChannelServerMessageType;
import com.etheller.warsmash.networking.proto.lobby.GameCreationFailureReason;
import com.etheller.warsmash.networking.proto.lobby.GamesListItem;
import com.etheller.warsmash.networking.proto.lobby.HandshakeDeniedReason;
import com.etheller.warsmash.networking.proto.lobby.JoinGameFailureReason;
import com.etheller.warsmash.networking.proto.lobby.LobbyGameLobbySetObserver;
import com.etheller.warsmash.networking.proto.lobby.LobbyGameLobbySetPlayer;
import com.etheller.warsmash.networking.proto.lobby.LobbyGameLobbySetPlayerRace;
import com.etheller.warsmash.networking.proto.lobby.LobbyGameLobbySetPlayerType;
import com.etheller.warsmash.networking.proto.lobby.LobbyGameLobbyStartGameNotice;
import com.etheller.warsmash.networking.proto.lobby.LobbyGamesListItem;
import com.etheller.warsmash.networking.proto.lobby.LobbyJoinedChannel;
import com.etheller.warsmash.networking.proto.lobby.LobbyJoinedGame;
import com.etheller.warsmash.networking.proto.lobby.LobbyLoginOk;
import com.etheller.warsmash.networking.proto.lobby.LobbyPlayerType;
import com.etheller.warsmash.networking.proto.lobby.LobbySendMapData;
import com.etheller.warsmash.networking.proto.lobby.LobbyServerToClientEnvelope;
import com.etheller.warsmash.networking.proto.lobby.LoginFailureReason;
import com.etheller.warsmash.networking.proto.lobby.ServerErrorMessageType;
import com.google.protobuf.ByteString;

import io.netty.channel.Channel;
import net.warsmash.uberserver.GamingNetwork;
import net.warsmash.uberserver.GamingNetworkClientConnectionContext;

public class GamingNetworkServerToClientWriter implements GamingNetworkClientConnectionContext {
	private final Channel channel;
	private final String addressString;

	public GamingNetworkServerToClientWriter(final Channel channel) {
		this.channel = channel;
		this.addressString = String.valueOf(channel.remoteAddress());
	}

	private void send(final LobbyServerToClientEnvelope.Builder builder) {
		this.channel.writeAndFlush(builder.setProtocolVersion(GameProtocolVersion.CURRENT).build());
	}

	@Override
	public void handshakeAccepted() {
		send(LobbyServerToClientEnvelope.newBuilder().setHandshakeAccepted(
				com.etheller.warsmash.networking.proto.lobby.LobbyHandshakeAccepted.getDefaultInstance()));
	}

	@Override
	public void handshakeDenied(final net.warsmash.uberserver.HandshakeDeniedReason reason) {
		send(LobbyServerToClientEnvelope.newBuilder().setHandshakeDenied(
				com.etheller.warsmash.networking.proto.lobby.LobbyHandshakeDenied.newBuilder()
						.setReason(HandshakeDeniedReason.forNumber(reason.ordinal()))));
	}

	@Override
	public void accountCreationOk() {
		send(LobbyServerToClientEnvelope.newBuilder().setAccountCreationOk(
				com.etheller.warsmash.networking.proto.lobby.LobbyAccountCreationOk.getDefaultInstance()));
	}

	@Override
	public void accountCreationFailed(final net.warsmash.uberserver.AccountCreationFailureReason reason) {
		send(LobbyServerToClientEnvelope.newBuilder().setAccountCreationFailed(
				com.etheller.warsmash.networking.proto.lobby.LobbyAccountCreationFailed.newBuilder()
						.setReason(AccountCreationFailureReason.forNumber(reason.ordinal()))));
	}

	@Override
	public void loginOk(final long sessionToken, String welcomeMessage) {
		if (welcomeMessage.length() > GamingNetwork.MESSAGE_MAX_LENGTH) {
			welcomeMessage = welcomeMessage.substring(0, GamingNetwork.MESSAGE_MAX_LENGTH);
		}
		send(LobbyServerToClientEnvelope.newBuilder().setLoginOk(LobbyLoginOk.newBuilder()
				.setSessionToken(sessionToken).setWelcomeMessage(welcomeMessage)));
	}

	@Override
	public void loginFailed(final net.warsmash.uberserver.LoginFailureReason loginFailureReason) {
		send(LobbyServerToClientEnvelope.newBuilder().setLoginFailed(
				com.etheller.warsmash.networking.proto.lobby.LobbyLoginFailed.newBuilder()
						.setReason(LoginFailureReason.forNumber(loginFailureReason.ordinal()))));
	}

	@Override
	public void joinedChannel(String channelName) {
		if (channelName.length() > GamingNetwork.CHANNEL_NAME_MAX_LENGTH) {
			channelName = channelName.substring(0, GamingNetwork.CHANNEL_NAME_MAX_LENGTH);
		}
		send(LobbyServerToClientEnvelope.newBuilder()
				.setJoinedChannel(LobbyJoinedChannel.newBuilder().setChannelName(channelName)));
	}

	@Override
	public void badSession() {
		send(LobbyServerToClientEnvelope.newBuilder()
				.setBadSession(com.etheller.warsmash.networking.proto.lobby.LobbyBadSession.getDefaultInstance()));
	}

	@Override
	public void channelMessage(String userName, String message) {
		if (userName.length() > GamingNetwork.USERNAME_MAX_LENGTH) {
			userName = userName.substring(0, GamingNetwork.USERNAME_MAX_LENGTH);
		}
		if (message.length() > GamingNetwork.MESSAGE_MAX_LENGTH) {
			message = message.substring(0, GamingNetwork.MESSAGE_MAX_LENGTH);
		}
		send(LobbyServerToClientEnvelope.newBuilder().setChannelMessage(
				com.etheller.warsmash.networking.proto.lobby.LobbyChannelMessage.newBuilder()
						.setUserName(userName).setMessage(message)));
	}

	@Override
	public void channelEmote(String userName, String message) {
		if (userName.length() > GamingNetwork.USERNAME_MAX_LENGTH) {
			userName = userName.substring(0, GamingNetwork.USERNAME_MAX_LENGTH);
		}
		if (message.length() > GamingNetwork.MESSAGE_MAX_LENGTH) {
			message = message.substring(0, GamingNetwork.MESSAGE_MAX_LENGTH);
		}
		send(LobbyServerToClientEnvelope.newBuilder().setChannelEmote(
				com.etheller.warsmash.networking.proto.lobby.LobbyChannelEmote.newBuilder()
						.setUserName(userName).setMessage(message)));
	}

	@Override
	public void beginGamesList() {
		send(LobbyServerToClientEnvelope.newBuilder().setBeginGamesList(
				com.etheller.warsmash.networking.proto.lobby.LobbyBeginGamesList.getDefaultInstance()));
	}

	@Override
	public void gamesListItem(String gameName, final int openSlots, final int totalSlots) {
		if (gameName.length() > GamingNetwork.CHANNEL_NAME_MAX_LENGTH) {
			gameName = gameName.substring(0, GamingNetwork.CHANNEL_NAME_MAX_LENGTH);
		}
		send(LobbyServerToClientEnvelope.newBuilder()
				.setGamesListItem(LobbyGamesListItem.newBuilder().setItem(GamesListItem.newBuilder()
						.setGameName(gameName).setOpenSlots(openSlots).setTotalSlots(totalSlots))));
	}

	@Override
	public void endGamesList() {
		send(LobbyServerToClientEnvelope.newBuilder().setEndGamesList(
				com.etheller.warsmash.networking.proto.lobby.LobbyEndGamesList.getDefaultInstance()));
	}

	@Override
	public void joinedGame(String gameName, String mapName, final long mapChecksum) {
		if (gameName.length() > GamingNetwork.CHANNEL_NAME_MAX_LENGTH) {
			gameName = gameName.substring(0, GamingNetwork.CHANNEL_NAME_MAX_LENGTH);
		}
		if (mapName.length() > GamingNetwork.MAP_NAME_MAX_LENGTH) {
			mapName = mapName.substring(0, GamingNetwork.MAP_NAME_MAX_LENGTH);
		}
		send(LobbyServerToClientEnvelope.newBuilder().setJoinedGame(LobbyJoinedGame.newBuilder()
				.setGameName(gameName).setMapName(mapName).setMapChecksum(mapChecksum)));
	}

	@Override
	public void joinGameFailed(final net.warsmash.uberserver.JoinGameFailureReason joinGameFailureReason) {
		send(LobbyServerToClientEnvelope.newBuilder().setJoinGameFailed(
				com.etheller.warsmash.networking.proto.lobby.LobbyJoinGameFailed.newBuilder()
						.setReason(JoinGameFailureReason.forNumber(joinGameFailureReason.ordinal()))));
	}

	@Override
	public void disconnected() {
		this.channel.close();
	}

	@Override
	public void gameCreationFailed(final net.warsmash.uberserver.GameCreationFailureReason reason) {
		send(LobbyServerToClientEnvelope.newBuilder().setGameCreationFailed(
				com.etheller.warsmash.networking.proto.lobby.LobbyGameCreationFailed.newBuilder()
						.setReason(GameCreationFailureReason.forNumber(reason.ordinal()))));
	}

	@Override
	public void gameCreationOk() {
		send(LobbyServerToClientEnvelope.newBuilder().setGameCreationOk(
				com.etheller.warsmash.networking.proto.lobby.LobbyGameCreationOk.getDefaultInstance()));
	}

	@Override
	public void channelServerMessage(String userName, final net.warsmash.uberserver.ChannelServerMessageType messageType) {
		if (userName.length() > GamingNetwork.USERNAME_MAX_LENGTH) {
			userName = userName.substring(0, GamingNetwork.USERNAME_MAX_LENGTH);
		}
		send(LobbyServerToClientEnvelope.newBuilder().setChannelServerMessage(
				com.etheller.warsmash.networking.proto.lobby.LobbyChannelServerMessage.newBuilder()
						.setUserName(userName).setMessageType(
								ChannelServerMessageType.forNumber(messageType.ordinal()))));
	}

	@Override
	public void beginSendMap() {
		send(LobbyServerToClientEnvelope.newBuilder().setBeginSendMap(
				com.etheller.warsmash.networking.proto.lobby.LobbyBeginSendMap.getDefaultInstance()));
	}

	@Override
	public void sendMapData(final int sequenceNumber, final ByteBuffer data) {
		send(LobbyServerToClientEnvelope.newBuilder().setSendMapData(LobbySendMapData.newBuilder()
				.setSequenceNumber(sequenceNumber).setData(ByteString.copyFrom(data))));
	}

	@Override
	public void endSendMap(final int sequenceNumber) {
		send(LobbyServerToClientEnvelope.newBuilder().setEndSendMap(
				com.etheller.warsmash.networking.proto.lobby.LobbyEndSendMap.newBuilder()
						.setSequenceNumber(sequenceNumber)));
	}

	@Override
	public void serverErrorMessage(final net.warsmash.uberserver.ServerErrorMessageType messageType) {
		send(LobbyServerToClientEnvelope.newBuilder().setServerErrorMessage(
				com.etheller.warsmash.networking.proto.lobby.LobbyServerErrorMessage.newBuilder()
						.setMessageType(ServerErrorMessageType.forNumber(messageType.ordinal()))));
	}

	@Override
	public void gameLobbySlotSetPlayer(final int slot, String userName) {
		if (userName.length() > GamingNetwork.USERNAME_MAX_LENGTH) {
			userName = userName.substring(0, GamingNetwork.USERNAME_MAX_LENGTH);
		}
		send(LobbyServerToClientEnvelope.newBuilder().setGameLobbySetPlayer(
				LobbyGameLobbySetPlayer.newBuilder().setSlot(slot).setUserName(userName)));
	}

	@Override
	public void gameLobbySlotSetPlayerType(final int slot, final net.warsmash.uberserver.LobbyPlayerType playerType) {
		send(LobbyServerToClientEnvelope.newBuilder().setGameLobbySetPlayerType(
				LobbyGameLobbySetPlayerType.newBuilder().setSlot(slot)
						.setPlayerType(LobbyPlayerType.forNumber(playerType.ordinal()))));
	}

	@Override
	public void gameLobbySlotSetPlayerRace(final int slot, final int raceItemIndex) {
		send(LobbyServerToClientEnvelope.newBuilder().setGameLobbySetPlayerRace(
				LobbyGameLobbySetPlayerRace.newBuilder().setSlot(slot).setRaceItemIndex(raceItemIndex)));
	}

	@Override
	public void gameLobbyStartGame(final byte[] hostIpAddressBytes, final short hostUdpPort,
			final int yourServerPlayerSlot, final boolean observer) {
		send(LobbyServerToClientEnvelope.newBuilder().setGameLobbyStartGame(
				LobbyGameLobbyStartGameNotice.newBuilder().setHostIpAddress(ByteString.copyFrom(hostIpAddressBytes))
						.setHostUdpPort(hostUdpPort).setYourServerPlayerSlot(yourServerPlayerSlot)
						.setObserver(observer)));
	}

	@Override
	public void gameLobbySetObserver(final int slot, String userName) {
		if (userName.length() > GamingNetwork.USERNAME_MAX_LENGTH) {
			userName = userName.substring(0, GamingNetwork.USERNAME_MAX_LENGTH);
		}
		send(LobbyServerToClientEnvelope.newBuilder().setGameLobbySetObserver(
				LobbyGameLobbySetObserver.newBuilder().setSlot(slot).setUserName(userName)));
	}

	@Override
	public String getAddressString() {
		return this.addressString;
	}
}
