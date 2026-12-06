package net.warsmash.uberserver;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import net.warsmash.nio.channels.tcp.TCPClientParser;

public class TCPGamingNetworkServerToClientParserParsePart6 {
	public int reasonOrdinal;
	public final TCPGamingNetworkServerToClientParser outer;
	public TCPGamingNetworkServerToClientParserParsePart6(final TCPGamingNetworkServerToClientParser outer, final int reasonOrdinal) {
		this.outer = outer;
		this.reasonOrdinal = reasonOrdinal;

	}

	public void run() {

												JoinGameFailureReason reason;
												if ((reasonOrdinal >= 0) && (reasonOrdinal < JoinGameFailureReason.VALUES.length)) {
													reason = JoinGameFailureReason.VALUES[reasonOrdinal];
												}
												else {
													reason = null;
												}
												this.outer.listener.joinGameFailed(reason);
	}
}
