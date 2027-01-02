package com.etheller.warsmash.viewer5.handlers.w3x.ui;

import java.nio.ByteBuffer;

import com.badlogic.gdx.Gdx;
import com.etheller.warsmash.datasources.DataSource;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.CurrentNetGameMapLookup;
import net.warsmash.map.NetMapDownloader;
import net.warsmash.uberserver.AccountCreationFailureReason;
import net.warsmash.uberserver.ChannelServerMessageType;
import net.warsmash.uberserver.GameCreationFailureReason;
import net.warsmash.uberserver.GamingNetworkConnection;
import net.warsmash.uberserver.GamingNetworkServerToClientListener;
import net.warsmash.uberserver.HandshakeDeniedReason;
import net.warsmash.uberserver.JoinGameFailureReason;
import net.warsmash.uberserver.LobbyPlayerType;
import net.warsmash.uberserver.LoginFailureReason;
import net.warsmash.uberserver.ServerErrorMessageType;

public class MenuUIAnon1103 implements GamingNetworkServerToClientListener {
	private final MenuUI outer;
	private final DataSource dataSource;
	private final GamingNetworkConnection gamingNetworkConnection;
	private final String mapDownloadDir;

	public MenuUIAnon1103(final MenuUI outer, final DataSource dataSource,
			final GamingNetworkConnection gamingNetworkConnection, final String mapDownloadDir) {
		this.outer = outer;
		this.dataSource = dataSource;
		this.gamingNetworkConnection = gamingNetworkConnection;
		this.mapDownloadDir = mapDownloadDir;
	}

			boolean creatingGame = false;
			CurrentNetGameMapLookup currentNetGameMapLookup;
			private long lastJoinGameChecksum;

			@Override
			public void disconnected() {
				Gdx.app.postRunnable(new MenuUIAnon932(this.outer));
			}

			@Override
			public void loginOk(final long sessionToken, final String welcomeMessage) {
				Gdx.app.postRunnable(new MenuUIAnon931(this.outer, sessionToken, welcomeMessage));
			}

			@Override
			public void loginFailed(final LoginFailureReason loginFailureReason) {
				Gdx.app.postRunnable(new MenuUIAnon930(this.outer, loginFailureReason));
			}

			@Override
			public void joinedChannel(final String channelName) {
				Gdx.app.postRunnable(new MenuUIAnon929(this.outer, channelName));
			}

			@Override
			public void handshakeDenied(final HandshakeDeniedReason reason) {
				Gdx.app.postRunnable(new MenuUIAnon928(this.outer, reason));
			}

			@Override
			public void handshakeAccepted() {
				Gdx.app.postRunnable(new MenuUIAnon927(this.outer));
			}

			@Override
			public void channelMessage(final String userName, final String message) {
				Gdx.app.postRunnable(new MenuUIAnon926(this.outer, message, userName));
			}

			@Override
			public void channelEmote(final String userName, final String message) {
				Gdx.app.postRunnable(new MenuUIAnon925(this.outer, message, userName));
			}

			@Override
			public void channelServerMessage(final String userName, final ChannelServerMessageType messageType) {
				Gdx.app.postRunnable(new MenuUIAnon924(this.outer, messageType, userName));
			}

			@Override
			public void badSession() {
				Gdx.app.postRunnable(new MenuUIAnon923(this.outer));
			}

			@Override
			public void accountCreationOk() {
				Gdx.app.postRunnable(new MenuUIAnon922(this.outer));
			}

			@Override
			public void accountCreationFailed(final AccountCreationFailureReason reason) {
				Gdx.app.postRunnable(new MenuUIAnon921(this.outer, reason));
			}

			@Override
			public void joinedGame(final String gameName, final String mapName, final long mapChecksum) {
				this.lastJoinGameChecksum = mapChecksum;
				Gdx.app.postRunnable(new MenuUIAnon920(this.outer, this, mapChecksum, currentNetGameMapLookup,
						this.dataSource, gameName, this.gamingNetworkConnection, this.mapDownloadDir, mapName));
			}

			@Override
			public void joinGameFailed(final JoinGameFailureReason reason) {
				Gdx.app.postRunnable(new MenuUIAnon919(this.outer, reason));
			}

			@Override
			public void serverErrorMessage(final ServerErrorMessageType messageType) {
				Gdx.app.postRunnable(new MenuUIAnon918(this.outer, messageType));
			}

			@Override
			public void gameCreationFailed(final GameCreationFailureReason reason) {
				Gdx.app.postRunnable(new MenuUIAnon917(this.outer, reason));
			}

			@Override
			public void gameCreationOk() {
				MenuUI.LOGGER.info("NOTE: Server says we created a game OK");
				// 注意：紧接着服务器应告知我们已加入游戏
				Gdx.app.postRunnable(new MenuUIAnon916(this.outer, this));
			}

			@Override
			public void beginGamesList() {
				Gdx.app.postRunnable(new MenuUIAnon915(this.outer));
			}

			@Override
			public void gamesListItem(final String gameName, final int openSlots, final int totalSlots) {
				Gdx.app.postRunnable(new MenuUIAnon914(this.outer, gameName, openSlots, totalSlots));
			}

			@Override
			public void endGamesList() {
				Gdx.app.postRunnable(new MenuUIAnon913(this.outer));
			}

			NetMapDownloader netMapDownloader;

			@Override
			public void beginSendMap() {
				Gdx.app.postRunnable(new MenuUIAnon912(this.outer, this, currentNetGameMapLookup));
			}

			@Override
			public void sendMapData(final int sequenceNumber, final ByteBuffer data) {
				final ByteBuffer gdxThreadBuffer = ByteBuffer.allocate(data.remaining());
				gdxThreadBuffer.clear();
				gdxThreadBuffer.put(data);
				gdxThreadBuffer.flip();
				Gdx.app.postRunnable(new MenuUIAnon911(this.outer, gdxThreadBuffer, netMapDownloader, sequenceNumber));
			}

			@Override
			public void endSendMap(final int sequenceNumber) {
				Gdx.app.postRunnable(new MenuUIAnon910(this.outer, currentNetGameMapLookup,
						this.gamingNetworkConnection, lastJoinGameChecksum, netMapDownloader, sequenceNumber));
			}

			@Override
			public void gameLobbySlotSetPlayerType(final int slot, final LobbyPlayerType playerType) {
				Gdx.app.postRunnable(new MenuUIAnon909(this.outer, playerType, slot));
			}

			@Override
			public void gameLobbySlotSetPlayer(final int slot, final String userName) {
				Gdx.app.postRunnable(new MenuUIAnon908(this.outer, slot, userName));
			}

			@Override
			public void gameLobbySetObserver(final int slot, final String userName) {
				Gdx.app.postRunnable(new MenuUIObserverSeatRunnable(this.outer, slot, userName));
			}

			@Override
			public void gameLobbySlotSetPlayerRace(final int slot, final int raceItemIndex) {
				Gdx.app.postRunnable(new MenuUIAnon907(this.outer, raceItemIndex, slot));
			}

			@Override
			public void gameLobbyStartGame(final byte[] hostIpAddressBytes, final short hostUdpPort,
					final int yourServerPlayerSlot, final boolean observer) {
				if (observer) {
					Gdx.app.postRunnable(new MenuUIAnon906(this.outer, currentNetGameMapLookup, null,
							hostUdpPort, 0, true));
				} else {
					Gdx.app.postRunnable(new MenuUIAnon906(this.outer, currentNetGameMapLookup, hostIpAddressBytes,
							hostUdpPort, yourServerPlayerSlot, false));
				}
			}
		}
