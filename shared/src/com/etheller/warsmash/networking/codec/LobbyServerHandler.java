package com.etheller.warsmash.networking.codec;
// 职责：把大厅客户端 envelope 分发到服务器 listener。

import java.nio.ByteBuffer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.etheller.warsmash.networking.proto.lobby.LobbyChatMessage;
import com.etheller.warsmash.networking.proto.lobby.LobbyClientToServerEnvelope;
import com.etheller.warsmash.networking.proto.lobby.LobbyCreateAccount;
import com.etheller.warsmash.networking.proto.lobby.LobbyCreateGame;
import com.etheller.warsmash.networking.proto.lobby.LobbyEmoteMessage;
import com.etheller.warsmash.networking.proto.lobby.LobbyGameLobbySetPlayerSlot;
import com.etheller.warsmash.networking.proto.lobby.LobbyGameLobbyStartGame;
import com.etheller.warsmash.networking.proto.lobby.LobbyHandshake;
import com.etheller.warsmash.networking.proto.lobby.LobbyJoinChannel;
import com.etheller.warsmash.networking.proto.lobby.LobbyJoinGame;
import com.etheller.warsmash.networking.proto.lobby.LobbyLogin;
import com.etheller.warsmash.networking.proto.lobby.LobbyQueryGameInfo;
import com.etheller.warsmash.networking.proto.lobby.LobbyUploadMapData;
import com.etheller.warsmash.util.War3ID;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import net.warsmash.uberserver.GamingNetworkClientToServerListener;

public class LobbyServerHandler extends SimpleChannelInboundHandler<LobbyClientToServerEnvelope> {
	private static final Logger LOGGER = LogManager.getLogger(LobbyServerHandler.class);

	private final GamingNetworkClientToServerListener listener;

	public LobbyServerHandler(final GamingNetworkClientToServerListener listener) {
		this.listener = listener;
	}

	@Override
	public void channelInactive(final ChannelHandlerContext ctx) throws Exception {
		this.listener.disconnected();
		super.channelInactive(ctx);
	}

	@Override
	protected void channelRead0(final ChannelHandlerContext ctx, final LobbyClientToServerEnvelope envelope)
			throws Exception {
		if (envelope.getProtocolVersion() != GameProtocolVersion.CURRENT) {
			LOGGER.error("lobby protocol version mismatch: " + envelope.getProtocolVersion());
			return;
		}
		if (envelope.hasHandshake()) {
			final LobbyHandshake message = envelope.getHandshake();
			this.listener.handshake(new War3ID(message.getGameId()).asStringValue(), message.getVersion());
		}
		else if (envelope.hasCreateAccount()) {
			final LobbyCreateAccount message = envelope.getCreateAccount();
			this.listener.createAccount(message.getUsername(),
					LobbyValueCodec.hashFromBytes(message.getPasswordHash()));
		}
		else if (envelope.hasLogin()) {
			final LobbyLogin message = envelope.getLogin();
			this.listener.login(message.getUsername(), LobbyValueCodec.hashFromBytes(message.getPasswordHash()));
		}
		else if (envelope.hasJoinChannel()) {
			final LobbyJoinChannel message = envelope.getJoinChannel();
			this.listener.joinChannel(message.getSessionToken(), message.getChannelName());
		}
		else if (envelope.hasChatMessage()) {
			final LobbyChatMessage message = envelope.getChatMessage();
			this.listener.chatMessage(message.getSessionToken(), message.getText());
		}
		else if (envelope.hasEmoteMessage()) {
			final LobbyEmoteMessage message = envelope.getEmoteMessage();
			this.listener.emoteMessage(message.getSessionToken(), message.getText());
		}
		else if (envelope.hasQueryGamesList()) {
			this.listener.queryGamesList(envelope.getQueryGamesList().getSessionToken());
		}
		else if (envelope.hasQueryGameInfo()) {
			final LobbyQueryGameInfo message = envelope.getQueryGameInfo();
			this.listener.queryGameInfo(message.getSessionToken(), message.getGameName());
		}
		else if (envelope.hasJoinGame()) {
			final LobbyJoinGame message = envelope.getJoinGame();
			this.listener.joinGame(message.getSessionToken(), message.getGameName());
		}
		else if (envelope.hasCreateGame()) {
			final LobbyCreateGame message = envelope.getCreateGame();
			this.listener.createGame(message.getSessionToken(), message.getGameName(), message.getMapName(),
					message.getTotalSlots(),
					net.warsmash.uberserver.LobbyGameSpeed.VALUES[message.getGameSpeed().getNumber()],
					net.warsmash.uberserver.HostedGameVisibility.VALUES[message.getVisibility().getNumber()],
					message.getMapChecksum());
		}
		else if (envelope.hasLeaveGame()) {
			this.listener.leaveGame(envelope.getLeaveGame().getSessionToken());
		}
		else if (envelope.hasUploadMapData()) {
			final LobbyUploadMapData message = envelope.getUploadMapData();
			this.listener.uploadMapData(message.getSessionToken(), message.getSequenceNumber(),
					ByteBuffer.wrap(message.getData().toByteArray()));
		}
		else if (envelope.hasUploadMapDataDone()) {
			this.listener.mapDone(envelope.getUploadMapDataDone().getSessionToken(),
					envelope.getUploadMapDataDone().getSequenceNumber());
		}
		else if (envelope.hasRequestMap()) {
			this.listener.requestMap(envelope.getRequestMap().getSessionToken());
		}
		else if (envelope.hasGameLobbySetPlayerSlot()) {
			final LobbyGameLobbySetPlayerSlot message = envelope.getGameLobbySetPlayerSlot();
			this.listener.gameLobbySetPlayerSlot(message.getSessionToken(), message.getSlot(),
					net.warsmash.uberserver.LobbyPlayerType.VALUES[message.getPlayerType().getNumber()]);
		}
		else if (envelope.hasGameLobbySetPlayerRace()) {
			this.listener.gameLobbySetPlayerRace(envelope.getGameLobbySetPlayerRace().getSessionToken(),
					envelope.getGameLobbySetPlayerRace().getSlot(),
					envelope.getGameLobbySetPlayerRace().getRaceItemIndex());
		}
		else if (envelope.hasGameLobbyStartGame()) {
			final LobbyGameLobbyStartGame message = envelope.getGameLobbyStartGame();
			this.listener.gameLobbyStartGame(message.getSessionToken());
		}
		else {
			LOGGER.error("unknown lobby client envelope payload");
		}
	}
}
