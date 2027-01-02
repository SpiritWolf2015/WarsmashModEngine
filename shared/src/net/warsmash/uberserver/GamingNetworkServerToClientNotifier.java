package net.warsmash.uberserver;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

	public  final class GamingNetworkServerToClientNotifier implements GamingNetworkServerToClientListener {
		final List<GamingNetworkServerToClientListener> listeners = new ArrayList<>();

		public void addSubscriber(final GamingNetworkServerToClientListener listener) {
			this.listeners.add(listener);
		}

		@Override
		public void disconnected() {
			for (final GamingNetworkServerToClientListener listener : this.listeners) {
				listener.disconnected();
			}
		}

		@Override
		public void handshakeAccepted() {
			for (final GamingNetworkServerToClientListener listener : this.listeners) {
				listener.handshakeAccepted();
			}
		}

		@Override
		public void handshakeDenied(final HandshakeDeniedReason reason) {
			for (final GamingNetworkServerToClientListener listener : this.listeners) {
				listener.handshakeDenied(reason);
			}
		}

		@Override
		public void accountCreationOk() {
			for (final GamingNetworkServerToClientListener listener : this.listeners) {
				listener.accountCreationOk();
			}
		}

		@Override
		public void accountCreationFailed(final AccountCreationFailureReason reason) {
			for (final GamingNetworkServerToClientListener listener : this.listeners) {
				listener.accountCreationFailed(reason);
			}
		}

		@Override
		public void loginOk(final long sessionToken, final String welcomeMessage) {
			for (final GamingNetworkServerToClientListener listener : this.listeners) {
				listener.loginOk(sessionToken, welcomeMessage);
			}
		}

		@Override
		public void loginFailed(final LoginFailureReason loginFailureReason) {
			for (final GamingNetworkServerToClientListener listener : this.listeners) {
				listener.loginFailed(loginFailureReason);
			}
		}

		@Override
		public void joinedChannel(final String channelName) {
			for (final GamingNetworkServerToClientListener listener : this.listeners) {
				listener.joinedChannel(channelName);
			}
		}

		@Override
		public void badSession() {
			for (final GamingNetworkServerToClientListener listener : this.listeners) {
				listener.badSession();
			}
		}

		@Override
		public void channelMessage(final String userName, final String message) {
			for (final GamingNetworkServerToClientListener listener : this.listeners) {
				listener.channelMessage(userName, message);
			}
		}

		@Override
		public void channelEmote(final String userName, final String message) {
			for (final GamingNetworkServerToClientListener listener : this.listeners) {
				listener.channelEmote(userName, message);
			}
		}

		@Override
		public void beginGamesList() {
			for (final GamingNetworkServerToClientListener listener : this.listeners) {
				listener.beginGamesList();
			}
		}

		@Override
		public void gamesListItem(final String gameName, final int openSlots, final int totalSlots) {
			for (final GamingNetworkServerToClientListener listener : this.listeners) {
				listener.gamesListItem(gameName, openSlots, totalSlots);
			}
		}

		@Override
		public void endGamesList() {
			for (final GamingNetworkServerToClientListener listener : this.listeners) {
				listener.endGamesList();
			}
		}

		@Override
		public void joinedGame(final String gameName, String mapName, long mapChecksum) {
			for (final GamingNetworkServerToClientListener listener : this.listeners) {
				listener.joinedGame(gameName, mapName, mapChecksum);
			}
		}

		@Override
		public void joinGameFailed(final JoinGameFailureReason joinGameFailureReason) {
			for (final GamingNetworkServerToClientListener listener : this.listeners) {
				listener.joinGameFailed(joinGameFailureReason);
			}
		}

		@Override
		public void gameCreationOk() {
			for (final GamingNetworkServerToClientListener listener : this.listeners) {
				listener.gameCreationOk();
			}
		}

		@Override
		public void gameCreationFailed(GameCreationFailureReason reason) {
			for (final GamingNetworkServerToClientListener listener : this.listeners) {
				listener.gameCreationFailed(reason);
			}
		}

		@Override
		public void channelServerMessage(String userName, ChannelServerMessageType messageType) {
			for (final GamingNetworkServerToClientListener listener : this.listeners) {
				listener.channelServerMessage(userName, messageType);
			}
		}

		@Override
		public void beginSendMap() {
			for (final GamingNetworkServerToClientListener listener : this.listeners) {
				listener.beginSendMap();
			}
		}

		@Override
		public void sendMapData(int sequenceNumber, ByteBuffer data) {
			for (final GamingNetworkServerToClientListener listener : this.listeners) {
				listener.sendMapData(sequenceNumber, data);
			}
		}

		@Override
		public void endSendMap(int sequenceNumber) {
			for (final GamingNetworkServerToClientListener listener : this.listeners) {
				listener.endSendMap(sequenceNumber);
			}
		}

		@Override
		public void serverErrorMessage(ServerErrorMessageType messageType) {
			for (final GamingNetworkServerToClientListener listener : this.listeners) {
				listener.serverErrorMessage(messageType);
			}
		}

		@Override
		public void gameLobbySlotSetPlayer(int slot, String userName) {
			for (final GamingNetworkServerToClientListener listener : this.listeners) {
				listener.gameLobbySlotSetPlayer(slot, userName);
			}
		}

		@Override
		public void gameLobbySlotSetPlayerType(int slot, LobbyPlayerType playerType) {
			for (final GamingNetworkServerToClientListener listener : this.listeners) {
				listener.gameLobbySlotSetPlayerType(slot, playerType);
			}
		}

		@Override
		public void gameLobbySlotSetPlayerRace(int slot, int raceItemIndex) {
			for (final GamingNetworkServerToClientListener listener : this.listeners) {
				listener.gameLobbySlotSetPlayerRace(slot, raceItemIndex);
			}
		}

		@Override
		public void gameLobbySetObserver(int slot, String userName) {
			for (final GamingNetworkServerToClientListener listener : this.listeners) {
				listener.gameLobbySetObserver(slot, userName);
			}
		}

		@Override
		public void gameLobbyStartGame(byte[] hostIpAddressBytes, short hostUdpPort,
				int yourServerPlayerSlot, boolean observer) {
			for (final GamingNetworkServerToClientListener listener : this.listeners) {
				listener.gameLobbyStartGame(hostIpAddressBytes, hostUdpPort, yourServerPlayerSlot, observer);
			}
		}
	}
