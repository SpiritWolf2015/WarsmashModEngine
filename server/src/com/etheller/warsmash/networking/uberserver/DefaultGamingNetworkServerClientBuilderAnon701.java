package com.etheller.warsmash.networking.uberserver;

import java.nio.ByteBuffer;
import net.warsmash.nio.channels.WritableOutput;
import net.warsmash.nio.channels.WritableSocketOutput;
import net.warsmash.uberserver.GamingNetworkClientToServerListener;
import net.warsmash.uberserver.HostedGameVisibility;
import net.warsmash.uberserver.LobbyGameSpeed;
import net.warsmash.uberserver.LobbyPlayerType;

public class DefaultGamingNetworkServerClientBuilderAnon701 implements GamingNetworkClientToServerListener {
	private final DefaultGamingNetworkServerClientBuilder outer;
	private final GamingNetworkServerToClientWriter writer;

	public DefaultGamingNetworkServerClientBuilderAnon701(final DefaultGamingNetworkServerClientBuilder outer, final GamingNetworkServerToClientWriter writer) {
		this.outer = outer;
		this.writer = writer;
	}

			@Override
			public void disconnected() {
				this.outer.businessLogicImpl.disconnected(this.writer);
			}

			@Override
			public void handshake(final String gameId, final int version) {
				this.outer.businessLogicImpl.handshake(gameId, version, this.writer);
			}

			@Override
			public void login(final String username, final char[] passwordHash) {
				this.outer.businessLogicImpl.login(username, passwordHash, this.writer);
			}

			@Override
			public void joinChannel(final long sessionToken, final String channelName) {
				this.outer.businessLogicImpl.joinChannel(sessionToken, channelName,
						this.writer);
			}

			@Override
			public void joinGame(final long sessionToken, final String gameName) {
				this.outer.businessLogicImpl.joinGame(sessionToken, gameName, this.writer);
			}

			@Override
			public void emoteMessage(final long sessionToken, final String text) {
				this.outer.businessLogicImpl.emoteMessage(sessionToken, text, this.writer);
			}

			@Override
			public void createAccount(final String username, final char[] passwordHash) {
				this.outer.businessLogicImpl.createAccount(username, passwordHash,
						this.writer);
			}

			@Override
			public void chatMessage(final long sessionToken, final String text) {
				this.outer.businessLogicImpl.chatMessage(sessionToken, text, this.writer);
			}

			@Override
			public void queryGamesList(final long sessionToken) {
				this.outer.businessLogicImpl.queryGamesList(sessionToken, this.writer);
			}

			@Override
			public void queryGameInfo(final long sessionToken, final String gameName) {
				this.outer.businessLogicImpl.queryGameInfo(sessionToken, this.writer);
			}

			@Override
			public void createGame(final long sessionToken, final String gameName, final String mapName,
					final int totalSlots, final LobbyGameSpeed gameSpeed, final HostedGameVisibility visibility,
					long mapChecksum) {
				this.outer.businessLogicImpl.createGame(sessionToken, gameName,
						mapName, totalSlots, gameSpeed, visibility, mapChecksum, this.writer);
			}

			@Override
			public void leaveGame(long sessionToken) {
				this.outer.businessLogicImpl.leaveGame(sessionToken, this.writer);
			}

			@Override
			public void uploadMapData(long sessionToken, int sequenceNumber, ByteBuffer data) {
				this.outer.businessLogicImpl.uploadMapData(sessionToken,
						sequenceNumber, data, this.writer);
			}

			@Override
			public void mapDone(long sessionToken, int sequenceNumber) {
				this.outer.businessLogicImpl.mapDone(sessionToken, sequenceNumber,
						this.writer);
			}

			@Override
			public void requestMap(long sessionToken) {
				this.outer.businessLogicImpl.requestMap(sessionToken, this.writer);
			}

			@Override
			public void gameLobbySetPlayerSlot(long sessionToken, int slot, LobbyPlayerType lobbyPlayerType) {
				this.outer.businessLogicImpl.gameLobbySetPlayerSlot(sessionToken,
						slot, lobbyPlayerType, this.writer);
			}

			@Override
			public void gameLobbySetPlayerRace(long sessionToken, int slot, int raceItemIndex) {
				this.outer.businessLogicImpl.gameLobbySetPlayerRace(sessionToken,
						slot, raceItemIndex, this.writer);
			}

			@Override
			public void gameLobbyStartGame(long sessionToken) {
				this.outer.businessLogicImpl.gameLobbyStartGame(sessionToken, this.writer);
			}
		}
