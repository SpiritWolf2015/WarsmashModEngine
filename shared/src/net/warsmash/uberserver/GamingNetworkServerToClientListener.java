package net.warsmash.uberserver;

import java.nio.ByteBuffer;

import net.warsmash.nio.util.DisconnectListener;

public interface GamingNetworkServerToClientListener extends DisconnectListener {
	void handshakeAccepted();

	void handshakeDenied(HandshakeDeniedReason reason);

	void accountCreationOk();

	void accountCreationFailed(AccountCreationFailureReason reason);

	void loginOk(long sessionToken, String welcomeMessage);

	void loginFailed(LoginFailureReason loginFailureReason);

	void joinedChannel(String channelName);

	void badSession();

	void channelMessage(String userName, String message);

	void channelEmote(String userName, String message);

	void beginGamesList();

	void gamesListItem(String gameName, int openSlots, int totalSlots);

	void endGamesList();

	void joinedGame(String gameName, String mapName, long mapChecksum);

	void joinGameFailed(JoinGameFailureReason joinGameFailureReason);

	void gameCreationOk();

	void gameCreationFailed(GameCreationFailureReason reason);

	void channelServerMessage(String userName, ChannelServerMessageType messageType);

	void beginSendMap();

	void sendMapData(int sequenceNumber, ByteBuffer data);

	void endSendMap(int sequenceNumber);

	void serverErrorMessage(ServerErrorMessageType messageType);

	void gameLobbySlotSetPlayer(int slot, String userName);

	void gameLobbySlotSetPlayerType(int slot, LobbyPlayerType playerType);

	void gameLobbySlotSetPlayerRace(int slot, int raceItemIndex);

	void gameLobbyStartGame(byte[] hostIpAddressBytes, short hostUdpPort, int yourServerPlayerSlot,
			boolean observer);

	void gameLobbySetObserver(int slot, String userName);

}
