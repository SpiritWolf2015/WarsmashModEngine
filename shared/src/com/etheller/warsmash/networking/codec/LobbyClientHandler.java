package com.etheller.warsmash.networking.codec;
// 职责：把大厅服务器 envelope 分发到客户端 listener。

import java.nio.ByteBuffer;

import com.etheller.warsmash.networking.proto.lobby.ChannelServerMessageType;
import com.etheller.warsmash.networking.proto.lobby.GamesListItem;
import com.etheller.warsmash.networking.proto.lobby.HandshakeDeniedReason;
import com.etheller.warsmash.networking.proto.lobby.LobbyChannelEmote;
import com.etheller.warsmash.networking.proto.lobby.LobbyChannelMessage;
import com.etheller.warsmash.networking.proto.lobby.LobbyChannelServerMessage;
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
import com.etheller.warsmash.networking.proto.lobby.ServerErrorMessageType;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import net.warsmash.uberserver.GamingNetworkServerToClientListener;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LobbyClientHandler extends SimpleChannelInboundHandler<LobbyServerToClientEnvelope> {
	private static final Logger LOGGER = LogManager.getLogger(LobbyClientHandler.class);

	private final GamingNetworkServerToClientListener listener;

	public LobbyClientHandler(final GamingNetworkServerToClientListener listener) {
		this.listener = listener;
	}

	@Override
	public void channelInactive(final ChannelHandlerContext ctx) throws Exception {
		this.listener.disconnected();
		super.channelInactive(ctx);
	}

	@Override
	protected void channelRead0(final ChannelHandlerContext ctx, final LobbyServerToClientEnvelope envelope)
			throws Exception {
		if (envelope.getProtocolVersion() != GameProtocolVersion.CURRENT) {
			LOGGER.error("lobby protocol version mismatch: " + envelope.getProtocolVersion());
			return;
		}
		if (envelope.hasHandshakeAccepted()) {
			this.listener.handshakeAccepted();
		} else if (envelope.hasHandshakeDenied()) {
			this.listener.handshakeDenied(net.warsmash.uberserver.HandshakeDeniedReason.VALUES[envelope
					.getHandshakeDenied().getReason().getNumber()]);
		} else if (envelope.hasAccountCreationOk()) {
			this.listener.accountCreationOk();
		} else if (envelope.hasAccountCreationFailed()) {
			this.listener.accountCreationFailed(
					net.warsmash.uberserver.AccountCreationFailureReason.VALUES[envelope.getAccountCreationFailed()
							.getReason().getNumber()]);
		} else if (envelope.hasLoginOk()) {
			final LobbyLoginOk message = envelope.getLoginOk();
			this.listener.loginOk(message.getSessionToken(), message.getWelcomeMessage());
		} else if (envelope.hasLoginFailed()) {
			this.listener.loginFailed(net.warsmash.uberserver.LoginFailureReason.VALUES[envelope.getLoginFailed()
					.getReason().getNumber()]);
		} else if (envelope.hasJoinedChannel()) {
			final LobbyJoinedChannel message = envelope.getJoinedChannel();
			this.listener.joinedChannel(message.getChannelName());
		} else if (envelope.hasBadSession()) {
			this.listener.badSession();
		} else if (envelope.hasChannelMessage()) {
			final LobbyChannelMessage message = envelope.getChannelMessage();
			this.listener.channelMessage(message.getUserName(), message.getMessage());
		} else if (envelope.hasChannelEmote()) {
			final LobbyChannelEmote message = envelope.getChannelEmote();
			this.listener.channelEmote(message.getUserName(), message.getMessage());
		} else if (envelope.hasBeginGamesList()) {
			this.listener.beginGamesList();
		} else if (envelope.hasGamesListItem()) {
			final LobbyGamesListItem message = envelope.getGamesListItem();
			final GamesListItem item = message.getItem();
			this.listener.gamesListItem(item.getGameName(), item.getOpenSlots(), item.getTotalSlots());
		} else if (envelope.hasEndGamesList()) {
			this.listener.endGamesList();
		} else if (envelope.hasJoinedGame()) {
			final LobbyJoinedGame message = envelope.getJoinedGame();
			this.listener.joinedGame(message.getGameName(), message.getMapName(), message.getMapChecksum());
		} else if (envelope.hasJoinGameFailed()) {
			this.listener.joinGameFailed(net.warsmash.uberserver.JoinGameFailureReason.VALUES[envelope
					.getJoinGameFailed().getReason().getNumber()]);
		} else if (envelope.hasGameCreationOk()) {
			this.listener.gameCreationOk();
		} else if (envelope.hasGameCreationFailed()) {
			this.listener.gameCreationFailed(
					net.warsmash.uberserver.GameCreationFailureReason.VALUES[envelope.getGameCreationFailed()
							.getReason().getNumber()]);
		} else if (envelope.hasChannelServerMessage()) {
			final LobbyChannelServerMessage message = envelope.getChannelServerMessage();
			this.listener.channelServerMessage(message.getUserName(),
					net.warsmash.uberserver.ChannelServerMessageType.VALUES[message.getMessageType().getNumber()]);
		} else if (envelope.hasBeginSendMap()) {
			this.listener.beginSendMap();
		} else if (envelope.hasSendMapData()) {
			final LobbySendMapData message = envelope.getSendMapData();
			this.listener.sendMapData(message.getSequenceNumber(),
					ByteBuffer.wrap(message.getData().toByteArray()));
		} else if (envelope.hasEndSendMap()) {
			this.listener.endSendMap(envelope.getEndSendMap().getSequenceNumber());
		} else if (envelope.hasServerErrorMessage()) {
			this.listener.serverErrorMessage(net.warsmash.uberserver.ServerErrorMessageType.VALUES[envelope
					.getServerErrorMessage().getMessageType().getNumber()]);
		} else if (envelope.hasGameLobbySetPlayer()) {
			final LobbyGameLobbySetPlayer message = envelope.getGameLobbySetPlayer();
			this.listener.gameLobbySlotSetPlayer(message.getSlot(), message.getUserName());
		} else if (envelope.hasGameLobbySetPlayerType()) {
			final LobbyGameLobbySetPlayerType message = envelope.getGameLobbySetPlayerType();
			this.listener.gameLobbySlotSetPlayerType(message.getSlot(),
					net.warsmash.uberserver.LobbyPlayerType.VALUES[message.getPlayerType().getNumber()]);
		} else if (envelope.hasGameLobbySetPlayerRace()) {
			final LobbyGameLobbySetPlayerRace message = envelope.getGameLobbySetPlayerRace();
			this.listener.gameLobbySlotSetPlayerRace(message.getSlot(), message.getRaceItemIndex());
		} else if (envelope.hasGameLobbyStartGame()) {
			final LobbyGameLobbyStartGameNotice message = envelope.getGameLobbyStartGame();
			this.listener.gameLobbyStartGame(message.getHostIpAddress().toByteArray(),
					(short) message.getHostUdpPort(), message.getYourServerPlayerSlot(),
							message.getObserver());
		} else if (envelope.hasGameLobbySetObserver()) {
			final LobbyGameLobbySetObserver message = envelope.getGameLobbySetObserver();
			this.listener.gameLobbySetObserver(message.getSlot(), message.getUserName());
		} else {
			LOGGER.error("unknown lobby server envelope payload");
		}
	}
}
