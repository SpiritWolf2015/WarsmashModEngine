package net.warsmash.uberserver.lobby;

public interface LobbySetupListener {
	void beginLobby(LobbyType lobbyType, boolean fixedPlayerSettings, int forcesCount);

	void addForce(String name);

	// 注意：下面，若希望 lobbyRace 被特殊处理，可传 null
	// selectable
	void addSlot(int playerIndex, LobbySlotType slotType, LobbyRace lobbyRace, int forceIndex);

	LobbyListener endLobby();

}
