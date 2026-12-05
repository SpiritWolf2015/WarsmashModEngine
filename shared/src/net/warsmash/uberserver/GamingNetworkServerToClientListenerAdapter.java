package net.warsmash.uberserver;
import static net.warsmash.uberserver.GamingNetworkServerToClientListener.*;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import net.warsmash.nio.util.DisconnectListener;

	public  abstract class GamingNetworkServerToClientListenerAdapter
			implements GamingNetworkServerToClientListener {

		@Override
		public void disconnected() {
		}

		@Override
		public void handshakeAccepted() {
		}

		@Override
		public void handshakeDenied(HandshakeDeniedReason reason) {
		}

		@Override
		public void accountCreationOk() {
		}

		@Override
		public void accountCreationFailed(AccountCreationFailureReason reason) {
		}

		@Override
		public void loginOk(long sessionToken, String welcomeMessage) {
		}

		@Override
		public void loginFailed(LoginFailureReason loginFailureReason) {
		}

		@Override
		public void joinedChannel(String channelName) {
		}

		@Override
		public void badSession() {
		}

		@Override
		public void channelMessage(String userName, String message) {
		}

		@Override
		public void channelEmote(String userName, String message) {
		}

		@Override
		public void beginGamesList() {
		}

		@Override
		public void gamesListItem(String gameName, int openSlots, int totalSlots) {
		}

		@Override
		public void endGamesList() {
		}

		@Override
		public void joinedGame(String gameName, String mapName, long mapChecksum) {
		}

		@Override
		public void joinGameFailed(JoinGameFailureReason joinGameFailureReason) {
		}

		@Override
		public void gameCreationOk() {
		}

		@Override
		public void gameCreationFailed(GameCreationFailureReason reason) {
		}

		@Override
		public void channelServerMessage(String userName, ChannelServerMessageType messageType) {
		}

		@Override
		public void beginSendMap() {
		}

		@Override
		public void sendMapData(int sequenceNumber, ByteBuffer data) {
		}

		@Override
		public void endSendMap(int sequenceNumber) {
		}

		@Override
		public void serverErrorMessage(ServerErrorMessageType messageType) {
		}

		@Override
		public void gameLobbySlotSetPlayer(int slot, String userName) {
		}

		@Override
		public void gameLobbySlotSetPlayerType(int slot, LobbyPlayerType playerType) {
		}

		@Override
		public void gameLobbySlotSetPlayerRace(int slot, int raceItemIndex) {
		}

		@Override
		public void gameLobbyStartGame(byte[] hostIpAddressBytes, short hostUdpPort, int yourServerPlayerSlot) {
		}
	}
