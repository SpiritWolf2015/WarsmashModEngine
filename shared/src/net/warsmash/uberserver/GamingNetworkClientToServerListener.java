package net.warsmash.uberserver;

import java.nio.ByteBuffer;

import net.warsmash.nio.util.DisconnectListener;

public interface GamingNetworkClientToServerListener extends DisconnectListener {
	void handshake(String gameId, int version);

	void createAccount(String username, char[] passwordHash);

	void login(String username, char[] passwordHash);

	void joinChannel(long sessionToken, String channelName);

	void chatMessage(long sessionToken, String text);

	void emoteMessage(long sessionToken, String text);

	void queryGamesList(long sessionToken);

	void queryGameInfo(long sessionToken, String gameName);

	void joinGame(long sessionToken, String gameName);

	void createGame(final long sessionToken, final String gameName, final String mapName, final int totalSlots,
			final LobbyGameSpeed gameSpeed, HostedGameVisibility visibility, long mapChecksum);

	void leaveGame(long sessionToken);

	void uploadMapData(long sessionToken, int sequenceNumber, ByteBuffer data);

	void mapDone(long sessionToken, int sequenceNumber);

	void requestMap(long sessionToken);

	void gameLobbySetPlayerSlot(long sessionToken, int slot, LobbyPlayerType lobbyPlayerType);

	void gameLobbySetPlayerRace(long sessionToken, int slot, int raceItemIndex);

	void gameLobbyStartGame(long sessionToken);


}
