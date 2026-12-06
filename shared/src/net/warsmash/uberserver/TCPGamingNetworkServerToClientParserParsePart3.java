package net.warsmash.uberserver;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import net.warsmash.nio.channels.tcp.TCPClientParser;

public class TCPGamingNetworkServerToClientParserParsePart3 {
	public int reasonOrdinal;
	public final TCPGamingNetworkServerToClientParser outer;
	public TCPGamingNetworkServerToClientParserParsePart3(final TCPGamingNetworkServerToClientParser outer, final int reasonOrdinal) {
		this.outer = outer;
		this.reasonOrdinal = reasonOrdinal;

	}

	public void run() {

												HandshakeDeniedReason reason;
												if ((reasonOrdinal >= 0) && (reasonOrdinal < HandshakeDeniedReason.VALUES.length)) {
													reason = HandshakeDeniedReason.VALUES[reasonOrdinal];
												}
												else {
													reason = null;
												}
												this.outer.listener.handshakeDenied(reason);
	}
}
