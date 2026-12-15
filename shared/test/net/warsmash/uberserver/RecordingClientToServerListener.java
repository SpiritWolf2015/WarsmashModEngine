package net.warsmash.uberserver;
// 职责：记录客户端到服务器分发事件名、次数与参数的具名测试监听器。
import java.nio.ByteBuffer;
import java.util.Arrays;

public class RecordingClientToServerListener implements GamingNetworkClientToServerListener {
	private int eventCount;
	private String lastEventName;
	private String lastDetail;

	private void record(final String eventName, final String detail) {
		this.eventCount++;
		this.lastEventName = eventName;
		this.lastDetail = detail;
	}

	private static String hashText(final char[] hash) {
		final StringBuilder builder = new StringBuilder("[");
		for (int i = 0; i < hash.length; i++) {
			if (i > 0) {
				builder.append(", ");
			}
			builder.append((int) hash[i]);
		}
		return builder.append(']').toString();
	}

	public int getEventCount() {
		return this.eventCount;
	}

	public String getLastEventName() {
		return this.lastEventName;
	}

	public String getLastDetail() {
		return this.lastDetail;
	}

	@Override
	public void disconnected() {
		record("disconnected", "");
	}

	@Override
	public void handshake(final String gameId, final int version) {
		record("handshake", gameId + ":" + version);
	}

	@Override
	public void createAccount(final String username, final char[] passwordHash) {
		record("createAccount", username + ":" + hashText(passwordHash));
	}

	@Override
	public void login(final String username, final char[] passwordHash) {
		record("login", username + ":" + hashText(passwordHash));
	}

	@Override
	public void joinChannel(final long sessionToken, final String channelName) {
		record("joinChannel", sessionToken + ":" + channelName);
	}

	@Override
	public void chatMessage(final long sessionToken, final String text) {
		record("chatMessage", sessionToken + ":" + text);
	}

	@Override
	public void emoteMessage(final long sessionToken, final String text) {
		record("emoteMessage", sessionToken + ":" + text);
	}

	@Override
	public void queryGamesList(final long sessionToken) {
		record("queryGamesList", Long.toString(sessionToken));
	}

	@Override
	public void queryGameInfo(final long sessionToken, final String gameName) {
		record("queryGameInfo", sessionToken + ":" + gameName);
	}

	@Override
	public void joinGame(final long sessionToken, final String gameName) {
		record("joinGame", sessionToken + ":" + gameName);
	}

	@Override
	public void createGame(final long sessionToken, final String gameName, final String mapName,
			final int totalSlots, final LobbyGameSpeed gameSpeed, final HostedGameVisibility visibility,
			final long mapChecksum) {
		record("createGame", sessionToken + ":" + gameName + ":" + mapName + ":" + totalSlots + ":"
				+ gameSpeed.name() + ":" + visibility.name() + ":" + mapChecksum);
	}

	@Override
	public void leaveGame(final long sessionToken) {
		record("leaveGame", Long.toString(sessionToken));
	}

	@Override
	public void uploadMapData(final long sessionToken, final int sequenceNumber, final ByteBuffer data) {
		final byte[] bytes = new byte[data.remaining()];
		data.duplicate().get(bytes);
		record("uploadMapData", sessionToken + ":" + sequenceNumber + ":" + Arrays.toString(bytes));
	}

	@Override
	public void mapDone(final long sessionToken, final int sequenceNumber) {
		record("mapDone", sessionToken + ":" + sequenceNumber);
	}

	@Override
	public void requestMap(final long sessionToken) {
		record("requestMap", Long.toString(sessionToken));
	}

	@Override
	public void gameLobbySetPlayerSlot(final long sessionToken, final int slot,
			final LobbyPlayerType lobbyPlayerType) {
		record("gameLobbySetPlayerSlot", sessionToken + ":" + slot + ":" + lobbyPlayerType.name());
	}

	@Override
	public void gameLobbySetPlayerRace(final long sessionToken, final int slot, final int raceItemIndex) {
		record("gameLobbySetPlayerRace", sessionToken + ":" + slot + ":" + raceItemIndex);
	}

	@Override
	public void gameLobbyStartGame(final long sessionToken) {
		record("gameLobbyStartGame", Long.toString(sessionToken));
	}
}
