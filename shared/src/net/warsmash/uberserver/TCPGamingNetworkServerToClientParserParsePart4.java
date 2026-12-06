package net.warsmash.uberserver;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import net.warsmash.nio.channels.tcp.TCPClientParser;

public class TCPGamingNetworkServerToClientParserParsePart4 {
	public int reasonOrdinal;
	public final TCPGamingNetworkServerToClientParser outer;
	public TCPGamingNetworkServerToClientParserParsePart4(final TCPGamingNetworkServerToClientParser outer, final int reasonOrdinal) {
		this.outer = outer;
		this.reasonOrdinal = reasonOrdinal;

	}

	public void run() {

												AccountCreationFailureReason reason;
												if ((reasonOrdinal >= 0) && (reasonOrdinal < AccountCreationFailureReason.VALUES.length)) {
													reason = AccountCreationFailureReason.VALUES[reasonOrdinal];
												}
												else {
													reason = null;
												}
												this.outer.listener.accountCreationFailed(reason);
	}
}
