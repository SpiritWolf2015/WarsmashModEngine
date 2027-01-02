package com.etheller.warsmash.networking.uberserver;

import static com.etheller.warsmash.networking.uberserver.GamingNetworkServerBusinessLogicImpl.LOGGER;
import static com.etheller.warsmash.networking.uberserver.GamingNetworkServerBusinessLogicImpl.getLocalHost;

import java.io.File;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.etheller.warsmash.networking.WarsmashServer;
import com.etheller.warsmash.networking.uberserver.users.User;
import net.warsmash.map.NetMapDownloader;
import net.warsmash.uberserver.ChannelServerMessageType;
import net.warsmash.uberserver.GamingNetworkClientConnectionContext;
import net.warsmash.uberserver.HostedGameVisibility;
import net.warsmash.uberserver.LobbyGameSpeed;
import net.warsmash.uberserver.LobbyPlayerType;
	public  final class HostedGame {
		final User hostUser;
		final String gameName;
		final String mapName;
		final int totalSlots;
		final LobbyGameSpeed gameSpeed;
		final HostedGameVisibility visibility;
		final long mapChecksum;
		final SessionImpl[] userSessionSlots;
		final HostedGamePlayerData[] userSessionSlotsGameData;
		final List<SessionImpl> userSessionsAwaitingMap = new ArrayList<>();
		final List<SessionImpl> observerSessions = new ArrayList<>();
		NetMapDownloader mapDownloader;
		File mapFile;
		boolean mapFullyLoaded = false;
		WarsmashServer warsmashGameServer;

		public HostedGame(User hostUser, final String gameName, String mapName, final int totalSlots,
				LobbyGameSpeed gameSpeed, HostedGameVisibility visibility, long mapChecksum) {
			this.hostUser = hostUser;
			this.gameName = gameName;
			this.mapName = mapName;
			this.totalSlots = totalSlots;
			this.gameSpeed = gameSpeed;
			this.visibility = visibility;
			this.mapChecksum = mapChecksum;
			this.userSessionSlots = new SessionImpl[totalSlots];
			this.userSessionSlotsGameData = new HostedGamePlayerData[totalSlots];
			for (int i = 0; i < totalSlots; i++) {
				this.userSessionSlotsGameData[i] = new HostedGamePlayerData();
			}
		}

		public boolean mapDone(long sessionToken, int sequenceNumber) {
			final long finishedChecksum = this.mapDownloader.finish(sequenceNumber);
			this.mapFullyLoaded = (finishedChecksum == this.mapChecksum) && this.mapDownloader.isSequenceNumberingOK();
			return this.mapFullyLoaded;
		}

		public void sendMap(GamingNetworkClientConnectionContext connectionContext) {
			int sequenceNumber = 0;
			connectionContext.beginSendMap();
			try (FileChannel readerChannel = FileChannel.open(this.mapFile.toPath(), StandardOpenOption.READ)) {
				final ByteBuffer readBuffer = ByteBuffer.allocate(1300).clear();
				while ((readerChannel.read(readBuffer)) != -1) {
					readBuffer.flip();
					connectionContext.sendMapData(sequenceNumber++, readBuffer);
					readBuffer.clear();
				}
			}
			catch (final IOException e) {
				throw new IllegalStateException(e);
			}
			connectionContext.endSendMap(sequenceNumber);
		}

		public boolean isMapFullyLoaded() {
			return this.mapFullyLoaded;
		}

		public void writeMap(long sessionToken, int sequenceNumber, ByteBuffer data) {
			if (this.mapDownloader == null) {
				final int id = this.hostUser.getId();
				final String nameToStoreMap = id + "_" + sessionToken + "_";
				try {
					this.mapFile = File.createTempFile(nameToStoreMap, ".dat");
				}
				catch (final IOException e) {
					throw new IllegalStateException(e);
				}
				this.mapDownloader = new NetMapDownloader(this.mapFile);
			}
			this.mapDownloader.receive(sequenceNumber, data);
		}

		public User getHostUser() {
			return this.hostUser;
		}

		public void removeUser(final SessionImpl session) {
			int returnIndex = -1;
			for (int i = 0; i < this.userSessionSlots.length; i++) {
				if (this.userSessionSlots[i] == session) {
					returnIndex = i;
				}
			}
			if (returnIndex != -1) {
				this.userSessionSlots[returnIndex] = null;
				this.userSessionSlotsGameData[returnIndex].type = LobbyPlayerType.OPEN;

				for (int i = 0; i < this.userSessionSlots.length; i++) {
					if (this.userSessionSlots[i] != null) {
						this.userSessionSlots[i].mostRecentConnectionContext.gameLobbySlotSetPlayerType(returnIndex,
								LobbyPlayerType.OPEN);
					}
				}
			}
			final boolean wasObserver = this.observerSessions.remove(session);
		broadcastObserverSeat(wasObserver);
		this.userSessionsAwaitingMap.remove(session);
		}

		public int addUser(final SessionImpl session) {
			int returnIndex = -1;
			for (int i = 0; i < this.userSessionSlots.length; i++) {
				if (this.userSessionSlots[i] == null) {
					returnIndex = i;
					break;
				}
			}
			if (returnIndex != -1) {
				this.userSessionSlots[returnIndex] = session;
				final HostedGamePlayerData hostedGamePlayerData = this.userSessionSlotsGameData[returnIndex];
				hostedGamePlayerData.type = LobbyPlayerType.USER;

				for (int i = 0; i < this.userSessionSlots.length; i++) {
					if ((this.userSessionSlots[i] != null) && (this.userSessionSlots[i] != session)) {
						// 添加用户 X 时不向他自己发送。目前这由
						// elsewhere...
						this.userSessionSlots[i].mostRecentConnectionContext.gameLobbySlotSetPlayerType(returnIndex,
								LobbyPlayerType.USER);
						this.userSessionSlots[i].mostRecentConnectionContext.gameLobbySlotSetPlayer(returnIndex,
								session.getUser().getUsername());
					}
				}
			}
			return returnIndex;
		}

		public void addPlayerAwaitingMap(SessionImpl session) {
			this.userSessionsAwaitingMap.add(session);
		}

		public void resendLobby(GamingNetworkClientConnectionContext connectionContext) {
			for (int i = 0; i < this.userSessionSlotsGameData.length; i++) {
				connectionContext.gameLobbySlotSetPlayerType(i, this.userSessionSlotsGameData[i].type);
				if (this.userSessionSlots[i] != null) {
					connectionContext.gameLobbySlotSetPlayer(i, this.userSessionSlots[i].getUser().getUsername());
				}
				if (this.userSessionSlotsGameData[i].raceItemIndex != -1) {
					connectionContext.gameLobbySlotSetPlayerRace(i, this.userSessionSlotsGameData[i].raceItemIndex);
				}
			}
			if (!this.observerSessions.isEmpty()) {
				connectionContext.gameLobbySetObserver(this.userSessionSlotsGameData.length,
						this.observerSessions.get(0).getUser().getUsername());
			}
		}

		public boolean isEmpty() {
			return getUsedSlots() == 0;
		}

		public String getGameName() {
			return this.gameName;
		}

		public int getUsedSlots() {
			int usedSlots = 0;
			for (int i = 0; i < this.userSessionSlots.length; i++) {
				if (this.userSessionSlots[i] != null) {
					usedSlots++;
				}
			}
			return usedSlots;
		}

		public int getTotalSlots() {
			return this.totalSlots;
		}

		public void sendMessage(final String sourceUserName, final String message) {
			for (int i = 0; i < this.userSessionSlots.length; i++) {
				final SessionImpl session = this.userSessionSlots[i];
				if (session != null) {
					try {
						session.mostRecentConnectionContext.channelMessage(sourceUserName, message);
					}
					catch (final Exception exc) {
						LOGGER.catching(exc);
					}
				}
			}
		}

		public void sendEmote(final String sourceUserName, final String message) {
			for (int i = 0; i < this.userSessionSlots.length; i++) {
				final SessionImpl session = this.userSessionSlots[i];
				if (session != null) {
					try {
						session.mostRecentConnectionContext.channelEmote(sourceUserName, message);
					}
					catch (final Exception exc) {
						LOGGER.catching(exc);
					}
				}
			}
		}

		public void sendServerMessage(final String sourceUserName, final ChannelServerMessageType message) {
			for (int i = 0; i < this.userSessionSlots.length; i++) {
				final SessionImpl session = this.userSessionSlots[i];
				if (session != null) {
					try {
						session.mostRecentConnectionContext.channelServerMessage(sourceUserName, message);
					}
					catch (final Exception exc) {
						LOGGER.catching(exc);
					}
				}
			}
		}

		public void setPlayerSlotType(int slot, LobbyPlayerType lobbyPlayerType) {
			if (lobbyPlayerType != LobbyPlayerType.USER) {
				if ((lobbyPlayerType == LobbyPlayerType.OBSERVER) && (this.userSessionSlots[slot] != null)
						&& !this.observerSessions.contains(this.userSessionSlots[slot])) {
					this.observerSessions.add(this.userSessionSlots[slot]);
				}
				this.userSessionSlotsGameData[slot].type = lobbyPlayerType;
				this.userSessionSlots[slot] = null;
				broadcastSlotType(slot, lobbyPlayerType);
			broadcastObserverSeat();
			}
		}

		private void broadcastObserverSeat() {
			broadcastObserverSeat(false);
		}

		private void broadcastObserverSeat(final boolean force) {
			if (this.observerSessions.isEmpty() && !force) {
				return;
			}
			final int observerSlot = this.userSessionSlotsGameData.length;
			final String observerName = this.observerSessions.isEmpty() ? ""
					: this.observerSessions.get(0).getUser().getUsername();
			for (final SessionImpl session : this.userSessionSlots) {
				if (session != null) {
					session.mostRecentConnectionContext.gameLobbySetObserver(observerSlot, observerName);
				}
			}
			for (final SessionImpl observer : this.observerSessions) {
				observer.mostRecentConnectionContext.gameLobbySetObserver(observerSlot, observerName);
			}
		}

		private void broadcastSlotType(int slot, LobbyPlayerType lobbyPlayerType) {
			for (int i = 0; i < this.userSessionSlots.length; i++) {
				if (this.userSessionSlots[i] != null) {
					this.userSessionSlots[i].mostRecentConnectionContext.gameLobbySlotSetPlayerType(slot,
							lobbyPlayerType);
				}
			}
			for (final SessionImpl observer : this.observerSessions) {
				observer.mostRecentConnectionContext.gameLobbySlotSetPlayerType(slot, lobbyPlayerType);
			}
		}

		public boolean canSetRace(SessionImpl session, int slot) {
			return ((session.getUser() == this.hostUser)
					&& (this.userSessionSlotsGameData[slot].type != LobbyPlayerType.USER))
					|| (session == this.userSessionSlots[slot]);
		}

		public void setPlayerRace(int slot, int raceItemIndex) {
			this.userSessionSlotsGameData[slot].raceItemIndex = raceItemIndex;
			for (int i = 0; i < this.userSessionSlots.length; i++) {
				if (this.userSessionSlots[i] != null) {
					this.userSessionSlots[i].mostRecentConnectionContext.gameLobbySlotSetPlayerRace(slot,
							raceItemIndex);
				}
			}
		}

		public void setPlayerSlot(SessionImpl session, int slot) {
			int returnIndex = -1;
			for (int i = 0; i < this.userSessionSlots.length; i++) {
				if (this.userSessionSlots[i] == session) {
					returnIndex = i;
				}
			}
			if ((returnIndex != -1) && (slot != returnIndex)) {
				if ((slot >= 0) && (slot < this.userSessionSlots.length)) {
					if ((this.userSessionSlots[slot] == null)
							&& (this.userSessionSlotsGameData[slot].type == LobbyPlayerType.OPEN)) {

						this.userSessionSlots[returnIndex] = null;
						this.userSessionSlotsGameData[returnIndex].type = LobbyPlayerType.OPEN;

						this.userSessionSlots[slot] = session;
						this.userSessionSlotsGameData[slot].type = LobbyPlayerType.USER;

						for (int i = 0; i < this.userSessionSlots.length; i++) {
							if (this.userSessionSlots[i] != null) {
								this.userSessionSlots[i].mostRecentConnectionContext
										.gameLobbySlotSetPlayerType(returnIndex, LobbyPlayerType.OPEN);
								this.userSessionSlots[i].mostRecentConnectionContext.gameLobbySlotSetPlayerType(slot,
										LobbyPlayerType.USER);
								this.userSessionSlots[i].mostRecentConnectionContext.gameLobbySlotSetPlayer(slot,
										session.getUser().getUsername());
							}
						}
					}
				}

			}
		}

		public void sendMapToAwaitingUsers() {
			for (final SessionImpl session : this.userSessionsAwaitingMap) {
				sendMap(session.mostRecentConnectionContext);
				resendLobby(session.mostRecentConnectionContext);
			}
			this.userSessionsAwaitingMap.clear();
		}

		public void onCloseGame() {
			if (this.mapFile != null) {
				this.mapFile.delete();
			}
		}

		public void onStartGame() {
			final Map<Long, Integer> sessionTokenToSlot = new HashMap<>();
			for (int i = 0; i < this.userSessionSlotsGameData.length; i++) {
				if (this.userSessionSlotsGameData[i].type == LobbyPlayerType.USER) {
					sessionTokenToSlot.put(this.userSessionSlots[i].getToken(), i);
				}
			}

			try {
				this.warsmashGameServer = new WarsmashServer(0, sessionTokenToSlot);
			}
			catch (final IOException e) {
				LOGGER.catching(e);
			}
			if (this.warsmashGameServer != null) {
				this.warsmashGameServer.startThread();
				if (sessionTokenToSlot.isEmpty()) {
					this.warsmashGameServer.startGame();
				}
				final InetSocketAddress localAddress = this.warsmashGameServer.getLocalAddress();
				if (localAddress != null) {
					InetAddress localHost;
					try {
						localHost = getLocalHost();
					}
					catch (final SocketException e) {
						LOGGER.catching(e);
						return;
					}
					if(localHost == null) {
						LOGGER.error("Unable to find local host address in GamingNetworkServerBusinessLogicImpl!!!");
						return;
					}
					final byte[] bytes = localHost.getAddress();
					final short port = (short) localAddress.getPort();
					final int observerBase = this.userSessionSlotsGameData.length;
					for (int i = 0; i < this.userSessionSlots.length; i++) {
						final SessionImpl session = this.userSessionSlots[i];
						if (session != null) {
							try {
								session.mostRecentConnectionContext.gameLobbyStartGame(bytes, port, i, false);
							}
							catch (final Exception exc) {
								LOGGER.catching(exc);
							}
						}
					}
					for (final SessionImpl observer : this.observerSessions) {
						try {
							observer.mostRecentConnectionContext.gameLobbyStartGame(bytes, port, observerBase, true);
						}
						catch (final Exception exc) {
							LOGGER.catching(exc);
						}
					}
				}
			}
		}
	}
