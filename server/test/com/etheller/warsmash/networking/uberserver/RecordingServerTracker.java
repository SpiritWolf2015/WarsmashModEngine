package com.etheller.warsmash.networking.uberserver;

import java.util.ArrayList;
import java.util.List;

import com.etheller.warsmash.networking.uberserver.users.User;

import net.warsmash.uberserver.GameCreationFailureReason;
import net.warsmash.uberserver.HandshakeDeniedReason;
import net.warsmash.uberserver.HostedGameVisibility;
import net.warsmash.uberserver.JoinGameFailureReason;
import net.warsmash.uberserver.LobbyGameSpeed;
import net.warsmash.uberserver.LobbyPlayerType;
import net.warsmash.uberserver.LoginFailureReason;

// 职责：内存 tracker，按调用顺序记录事件名与参数，供大厅业务逻辑断言。
public class RecordingServerTracker implements GamingNetworkServerTracker {
	private final List<String> events = new ArrayList<>();

	public List<String> getEvents() {
		return this.events;
	}

	private void addEvent(final String event) {
		this.events.add(event);
	}

	private String name(final User user) {
		return user.getUsername();
	}

	@Override
	public void disconnectedSession(final String addressString, final User user) {
		addEvent("disconnectedSession(" + addressString + "," + name(user) + ")");
	}

	@Override
	public void handshakeAccepted(final String addressString, final AcceptedGameListKey acceptedGameListKey) {
		addEvent("handshakeAccepted(" + addressString + "," + acceptedGameListKey + ")");
	}

	@Override
	public void handshakeDenied(final String addressString, final HandshakeDeniedReason handshakeDeniedReason) {
		addEvent("handshakeDenied(" + addressString + "," + handshakeDeniedReason + ")");
	}

	@Override
	public void accountCreationFailed(final String addressString, final String username) {
		addEvent("accountCreationFailed(" + addressString + "," + username + ")");
	}

	@Override
	public void accountCreatedOk(final String addressString, final String username) {
		addEvent("accountCreatedOk(" + addressString + "," + username + ")");
	}

	@Override
	public void loginOk(final String addressString, final String username) {
		addEvent("loginOk(" + addressString + "," + username + ")");
	}

	@Override
	public void loginFailed(final String addressString, final LoginFailureReason loginFailureReason) {
		addEvent("loginFailed(" + addressString + "," + loginFailureReason + ")");
	}

	@Override
	public void killedSession(final String addressString, final User user) {
		addEvent("killedSession(" + addressString + "," + name(user) + ")");
	}

	@Override
	public void joinedChannel(final String addressString, final User user, final String channelName) {
		addEvent("joinedChannel(" + addressString + "," + name(user) + "," + channelName + ")");
	}

	@Override
	public void badSession(final String addressString) {
		addEvent("badSession(" + addressString + ")");
	}

	@Override
	public void joinGameFailed(final String addressString, final User user, final String gameName,
			final JoinGameFailureReason joinGameFailureReason) {
		addEvent("joinGameFailed(" + addressString + "," + name(user) + "," + gameName + ","
				+ joinGameFailureReason + ")");
	}

	@Override
	public void joinedGame(final String addressString, final User user, final String gameName) {
		addEvent("joinedGame(" + addressString + "," + name(user) + "," + gameName + ")");
	}

	@Override
	public void leftGame(final String addressString, final User user) {
		addEvent("leftGame(" + addressString + "," + name(user) + ")");
	}

	@Override
	public void updateMapFailedNoGame(final String addressString, final User user) {
		addEvent("updateMapFailedNoGame(" + addressString + "," + name(user) + ")");
	}

	@Override
	public void writeMap(final String addressString, final User user) {
		addEvent("writeMap(" + addressString + "," + name(user) + ")");
	}

	@Override
	public void mapDoneFailedNoGame(final String addressString, final User user) {
		addEvent("mapDoneFailedNoGame(" + addressString + "," + name(user) + ")");
	}

	@Override
	public void uploadMapFailed(final String addressString, final User user) {
		addEvent("uploadMapFailed(" + addressString + "," + name(user) + ")");
	}

	@Override
	public void uploadMapSucceeded(final String addressString, final User user) {
		addEvent("uploadMapSucceeded(" + addressString + "," + name(user) + ")");
	}

	@Override
	public void requestMapFailedNoGame(final String addressString, final User user) {
		addEvent("requestMapFailedNoGame(" + addressString + "," + name(user) + ")");
	}

	@Override
	public void sentMap(final String addressString, final User user) {
		addEvent("sentMap(" + addressString + "," + name(user) + ")");
	}

	@Override
	public void subscribedForMap(final String addressString, final User user) {
		addEvent("subscribedForMap(" + addressString + "," + name(user) + ")");
	}

	@Override
	public void gameCreationFailed(final String addressString, final User user,
			final GameCreationFailureReason gameCreationFailureReason) {
		addEvent("gameCreationFailed(" + addressString + "," + name(user) + "," + gameCreationFailureReason + ")");
	}

	@Override
	public void createdGame(final String addressString, final User user, final String gameName, final String mapName,
			final int totalSlots, final LobbyGameSpeed gameSpeed, final HostedGameVisibility visibility,
			final long mapChecksum) {
		addEvent("createdGame(" + addressString + "," + name(user) + "," + gameName + "," + mapName + ","
				+ totalSlots + "," + gameSpeed + "," + visibility + "," + mapChecksum + ")");
	}

	@Override
	public void gameLobbySetPlayerSlotType(final String addressString, final User user, final int slot,
			final LobbyPlayerType lobbyPlayerType) {
		addEvent("gameLobbySetPlayerSlotType(" + addressString + "," + name(user) + "," + slot + ","
				+ lobbyPlayerType + ")");
	}

	@Override
	public void gameLobbySetPlayerSlotTypeFailed(final String addressString, final User user, final int slot,
			final LobbyPlayerType lobbyPlayerType, final LobbyActionFailureReason setPlayerSlotFailureReason) {
		addEvent("gameLobbySetPlayerSlotTypeFailed(" + addressString + "," + name(user) + "," + slot + ","
				+ lobbyPlayerType + "," + setPlayerSlotFailureReason + ")");
	}

	@Override
	public void gameLobbySetPlayerRace(final String addressString, final User user, final int slot,
			final int raceItemIndex) {
		addEvent("gameLobbySetPlayerRace(" + addressString + "," + name(user) + "," + slot + ","
				+ raceItemIndex + ")");
	}

	@Override
	public void gameLobbySetPlayerRaceFailed(final String addressString, final User user, final int slot,
			final int raceItemIndex, final LobbyActionFailureReason setPlayerSlotFailureReason) {
		addEvent("gameLobbySetPlayerRaceFailed(" + addressString + "," + name(user) + "," + slot + ","
				+ raceItemIndex + "," + setPlayerSlotFailureReason + ")");
	}

	@Override
	public void gameLobbyStartGame(final String addressString, final User user, final String channelKey) {
		addEvent("gameLobbyStartGame(" + addressString + "," + name(user) + "," + channelKey + ")");
	}

	@Override
	public void gameLobbyStartGameFailed(final String addressString, final User user, final String channelKey,
			final LobbyActionFailureReason lobbyActionFailureReason) {
		addEvent("gameLobbyStartGameFailed(" + addressString + "," + name(user) + "," + channelKey + ","
				+ lobbyActionFailureReason + ")");
	}

	@Override
	public void channelChatMessage(final String addressString, final User user, final String channelKey,
			final String text) {
		addEvent("channelChatMessage(" + addressString + "," + name(user) + "," + channelKey + "," + text + ")");
	}

	@Override
	public void gameLobbyChatMessage(final String addressString, final User user, final String channelKey,
			final String text) {
		addEvent("gameLobbyChatMessage(" + addressString + "," + name(user) + "," + channelKey + "," + text + ")");
	}

	@Override
	public void chatMessageFailed(final String addressString, final User user, final String text) {
		addEvent("chatMessageFailed(" + addressString + "," + name(user) + "," + text + ")");
	}

	@Override
	public void channelEmoteMessage(final String addressString, final User user, final String channelKey,
			final String text) {
		addEvent("channelEmoteMessage(" + addressString + "," + name(user) + "," + channelKey + "," + text + ")");
	}

	@Override
	public void gameLobbyEmoteMessage(final String addressString, final User user, final String channelKey,
			final String text) {
		addEvent("gameLobbyEmoteMessage(" + addressString + "," + name(user) + "," + channelKey + "," + text + ")");
	}

	@Override
	public void emoteMessageFailed(final String addressString, final User user, final String text) {
		addEvent("emoteMessageFailed(" + addressString + "," + name(user) + "," + text + ")");
	}

	@Override
	public void queriedGamesList(final String addressString, final User user) {
		addEvent("queriedGamesList(" + addressString + "," + name(user) + ")");
	}
}
