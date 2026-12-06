package net.warsmash.uberserver;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import net.warsmash.nio.channels.tcp.TCPClientParser;

public class TCPGamingNetworkServerToClientParserParsePart5 {
	public int reasonOrdinal;
	public final TCPGamingNetworkServerToClientParser outer;
	public TCPGamingNetworkServerToClientParserParsePart5(final TCPGamingNetworkServerToClientParser outer, final int reasonOrdinal) {
		this.outer = outer;
		this.reasonOrdinal = reasonOrdinal;

	}

	public void run() {

												LoginFailureReason reason;
												if ((reasonOrdinal >= 0) && (reasonOrdinal < LoginFailureReason.VALUES.length)) {
													reason = LoginFailureReason.VALUES[reasonOrdinal];
												}
												else {
													reason = null;
												}
												this.outer.listener.loginFailed(reason);
	}
}
