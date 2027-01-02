package net.warsmash.uberserver;
// 职责：记录服务器到客户端通知事件名、次数与参数的具名测试监听器。

import java.nio.ByteBuffer;
import java.util.Arrays;

public class RecordingServerToClientListener extends GamingNetworkServerToClientListenerAdapter {
	private int eventCount;
	private String lastEventName;
	private String lastDetail;

	private void record(final String eventName, final String detail) {
		this.eventCount++;
		this.lastEventName = eventName;
		this.lastDetail = detail;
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
	public void handshakeAccepted() {
		record("handshakeAccepted", "");
	}

	@Override
	public void handshakeDenied(final HandshakeDeniedReason reason) {
		record("handshakeDenied", reason.name());
	}

	@Override
	public void accountCreationOk() {
		record("accountCreationOk", "");
	}

	@Override
	public void accountCreationFailed(final AccountCreationFailureReason reason) {
		record("accountCreationFailed", reason.name());
	}

	@Override
	public void loginOk(final long sessionToken, final String welcomeMessage) {
		record("loginOk", sessionToken + ":" + welcomeMessage);
	}

	@Override
	public void loginFailed(final LoginFailureReason loginFailureReason) {
		record("loginFailed", loginFailureReason.name());
	}

	@Override
	public void joinedChannel(final String channelName) {
		record("joinedChannel", channelName);
	}

	@Override
	public void badSession() {
		record("badSession", "");
	}

	@Override
	public void channelMessage(final String userName, final String message) {
		record("channelMessage", userName + ":" + message);
	}

	@Override
	public void channelEmote(final String userName, final String message) {
		record("channelEmote", userName + ":" + message);
	}

	@Override
	public void beginGamesList() {
		record("beginGamesList", "");
	}

	@Override
	public void gamesListItem(final String gameName, final int openSlots, final int totalSlots) {
		record("gamesListItem", gameName + ":" + openSlots + ":" + totalSlots);
	}

	@Override
	public void endGamesList() {
		record("endGamesList", "");
	}

	@Override
	public void joinedGame(final String gameName, final String mapName, final long mapChecksum) {
		record("joinedGame", gameName + ":" + mapName + ":" + mapChecksum);
	}

	@Override
	public void joinGameFailed(final JoinGameFailureReason joinGameFailureReason) {
		record("joinGameFailed", joinGameFailureReason.name());
	}

	@Override
	public void gameCreationOk() {
		record("gameCreationOk", "");
	}

	@Override
	public void gameCreationFailed(final GameCreationFailureReason reason) {
		record("gameCreationFailed", reason.name());
	}

	@Override
	public void channelServerMessage(final String userName, final ChannelServerMessageType messageType) {
		record("channelServerMessage", userName + ":" + messageType.name());
	}

	@Override
	public void beginSendMap() {
		record("beginSendMap", "");
	}

	@Override
	public void sendMapData(final int sequenceNumber, final ByteBuffer data) {
		final byte[] bytes = new byte[data.remaining()];
		data.duplicate().get(bytes);
		record("sendMapData", sequenceNumber + ":" + Arrays.toString(bytes));
	}

	@Override
	public void endSendMap(final int sequenceNumber) {
		record("endSendMap", Integer.toString(sequenceNumber));
	}

	@Override
	public void serverErrorMessage(final ServerErrorMessageType messageType) {
		record("serverErrorMessage", messageType.name());
	}

	@Override
	public void gameLobbySlotSetPlayer(final int slot, final String userName) {
		record("gameLobbySlotSetPlayer", slot + ":" + userName);
	}

	@Override
	public void gameLobbySlotSetPlayerType(final int slot, final LobbyPlayerType playerType) {
		record("gameLobbySlotSetPlayerType", slot + ":" + playerType.name());
	}

	@Override
	public void gameLobbySlotSetPlayerRace(final int slot, final int raceItemIndex) {
		record("gameLobbySlotSetPlayerRace", slot + ":" + raceItemIndex);
	}

	@Override
	public void gameLobbyStartGame(final byte[] hostIpAddressBytes, final short hostUdpPort,
			final int yourServerPlayerSlot, final boolean observer) {
		record("gameLobbyStartGame", Arrays.toString(hostIpAddressBytes) + ":" + hostUdpPort + ":"
				+ yourServerPlayerSlot);
	}
}
