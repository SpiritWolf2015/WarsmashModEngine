package com.etheller.warsmash.networking.uberserver;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

import net.warsmash.uberserver.AccountCreationFailureReason;
import net.warsmash.uberserver.ChannelServerMessageType;
import net.warsmash.uberserver.GameCreationFailureReason;
import net.warsmash.uberserver.GamingNetworkClientConnectionContext;
import net.warsmash.uberserver.HandshakeDeniedReason;
import net.warsmash.uberserver.JoinGameFailureReason;
import net.warsmash.uberserver.LobbyPlayerType;
import net.warsmash.uberserver.LoginFailureReason;
import net.warsmash.uberserver.ServerErrorMessageType;

// 职责：内存连接上下文，按调用顺序记录事件名与参数，供大厅业务逻辑断言。
public class RecordingClientConnectionContext implements GamingNetworkClientConnectionContext {
	private final List<String> events = new ArrayList<>();
	private final String addressString;
	private long sessionToken;
	private String welcomeMessage;
	private int gamesListItemCount;
	private int mapDataSequenceNumber = -1;
	private int mapDataLength = -1;
	private byte[] startGameIpAddress;
	private short startGameUdpPort;
	private int startGamePlayerSlot = -1;
private int observerSlot = -1;
private String observerUserName = "";
	private boolean disconnected;

	public RecordingClientConnectionContext(final String addressString) {
		this.addressString = addressString;
	}

	public List<String> getEvents() {
		return this.events;
	}

	public long getSessionToken() {
		return this.sessionToken;
	}

	public String getWelcomeMessage() {
		return this.welcomeMessage;
	}

	public int getGamesListItemCount() {
		return this.gamesListItemCount;
	}

	public int getMapDataSequenceNumber() {
		return this.mapDataSequenceNumber;
	}

	public int getMapDataLength() {
		return this.mapDataLength;
	}

	public byte[] getStartGameIpAddress() {
		return this.startGameIpAddress;
	}

	public short getStartGameUdpPort() {
		return this.startGameUdpPort;
	}

	public int getStartGamePlayerSlot() {
		return this.startGamePlayerSlot;
	}

	public boolean isDisconnected() {
		return this.disconnected;
	}

	private void addEvent(final String event) {
		this.events.add(event);
	}

	@Override
	public String getAddressString() {
		return this.addressString;
	}

	@Override
	public void handshakeAccepted() {
		addEvent("handshakeAccepted()");
	}

	@Override
	public void handshakeDenied(final HandshakeDeniedReason reason) {
		addEvent("handshakeDenied(" + reason + ")");
	}

	@Override
	public void accountCreationOk() {
		addEvent("accountCreationOk()");
	}

	@Override
	public void accountCreationFailed(final AccountCreationFailureReason reason) {
		addEvent("accountCreationFailed(" + reason + ")");
	}

	@Override
	public void loginOk(final long sessionToken, final String welcomeMessage) {
		this.sessionToken = sessionToken;
		this.welcomeMessage = welcomeMessage;
		addEvent("loginOk(" + sessionToken + "," + welcomeMessage + ")");
	}

	@Override
	public void loginFailed(final LoginFailureReason loginFailureReason) {
		addEvent("loginFailed(" + loginFailureReason + ")");
	}

	@Override
	public void joinedChannel(final String channelName) {
		addEvent("joinedChannel(" + channelName + ")");
	}

	@Override
	public void badSession() {
		addEvent("badSession()");
	}

	@Override
	public void channelMessage(final String userName, final String message) {
		addEvent("channelMessage(" + userName + "," + message + ")");
	}

	@Override
	public void channelEmote(final String userName, final String message) {
		addEvent("channelEmote(" + userName + "," + message + ")");
	}

	@Override
	public void beginGamesList() {
		addEvent("beginGamesList()");
	}

	@Override
	public void gamesListItem(final String gameName, final int openSlots, final int totalSlots) {
		this.gamesListItemCount++;
		addEvent("gamesListItem(" + gameName + "," + openSlots + "," + totalSlots + ")");
	}

	@Override
	public void endGamesList() {
		addEvent("endGamesList()");
	}

	@Override
	public void joinedGame(final String gameName, final String mapName, final long mapChecksum) {
		addEvent("joinedGame(" + gameName + "," + mapName + "," + mapChecksum + ")");
	}

	@Override
	public void joinGameFailed(final JoinGameFailureReason joinGameFailureReason) {
		addEvent("joinGameFailed(" + joinGameFailureReason + ")");
	}

	@Override
	public void gameCreationOk() {
		addEvent("gameCreationOk()");
	}

	@Override
	public void gameCreationFailed(final GameCreationFailureReason reason) {
		addEvent("gameCreationFailed(" + reason + ")");
	}

	@Override
	public void channelServerMessage(final String userName, final ChannelServerMessageType messageType) {
		addEvent("channelServerMessage(" + userName + "," + messageType + ")");
	}

	@Override
	public void beginSendMap() {
		addEvent("beginSendMap()");
	}

	@Override
	public void sendMapData(final int sequenceNumber, final ByteBuffer data) {
		this.mapDataSequenceNumber = sequenceNumber;
		this.mapDataLength = data.remaining();
		addEvent("sendMapData(" + sequenceNumber + "," + data.remaining() + ")");
	}

	@Override
	public void endSendMap(final int sequenceNumber) {
		addEvent("endSendMap(" + sequenceNumber + ")");
	}

	@Override
	public void serverErrorMessage(final ServerErrorMessageType messageType) {
		addEvent("serverErrorMessage(" + messageType + ")");
	}

	@Override
	public void gameLobbySlotSetPlayer(final int slot, final String userName) {
		addEvent("gameLobbySlotSetPlayer(" + slot + "," + userName + ")");
	}

	@Override
	public void gameLobbySlotSetPlayerType(final int slot, final LobbyPlayerType playerType) {
		addEvent("gameLobbySlotSetPlayerType(" + slot + "," + playerType + ")");
	}

	@Override
	public void gameLobbySlotSetPlayerRace(final int slot, final int raceItemIndex) {
		addEvent("gameLobbySlotSetPlayerRace(" + slot + "," + raceItemIndex + ")");
	}

	@Override
	public void gameLobbyStartGame(final byte[] hostIpAddressBytes, final short hostUdpPort,
			final int yourServerPlayerSlot, final boolean observer) {
		this.startGameIpAddress = hostIpAddressBytes;
		this.startGameUdpPort = hostUdpPort;
		this.startGamePlayerSlot = yourServerPlayerSlot;
addEvent("gameLobbyStartGame(" + hostUdpPort + "," + yourServerPlayerSlot + ")");
}

@Override
public void gameLobbySetObserver(final int slot, final String userName) {
this.observerSlot = slot;
this.observerUserName = userName;
}

	@Override
	public void disconnected() {
		this.disconnected = true;
		addEvent("disconnected()");
	}
}
