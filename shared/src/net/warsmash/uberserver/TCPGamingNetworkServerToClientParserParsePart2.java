package net.warsmash.uberserver;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import net.warsmash.nio.channels.tcp.TCPClientParser;

public class TCPGamingNetworkServerToClientParserParsePart2 {
	public int lobbySlot;
	public ByteBuffer data;
	public final TCPGamingNetworkServerToClientParser outer;
	public TCPGamingNetworkServerToClientParserParsePart2(final TCPGamingNetworkServerToClientParser outer, final int lobbySlot, final ByteBuffer data) {
		this.outer = outer;
		this.lobbySlot = lobbySlot;
		this.data = data;

	}

	public void run() {

												final int playerTypeOrdinal = data.getInt();
												LobbyPlayerType playerType;
												if ((playerTypeOrdinal >= 0) && (playerTypeOrdinal < LobbyPlayerType.VALUES.length)) {
													playerType = LobbyPlayerType.VALUES[playerTypeOrdinal];
												}
												else {
													playerType = null;
												}
												this.outer.listener.gameLobbySlotSetPlayerType(lobbySlot, playerType);
	}
}
