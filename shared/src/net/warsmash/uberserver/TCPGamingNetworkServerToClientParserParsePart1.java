package net.warsmash.uberserver;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import net.warsmash.nio.channels.tcp.TCPClientParser;

public class TCPGamingNetworkServerToClientParserParsePart1 {
	public String username;
	public ByteBuffer data;
	public final TCPGamingNetworkServerToClientParser outer;
	public TCPGamingNetworkServerToClientParserParsePart1(final TCPGamingNetworkServerToClientParser outer, final String username, final ByteBuffer data) {
		this.outer = outer;
		this.username = username;
		this.data = data;

	}

	public void run() {

												final int messageTypeOrdinal = data.getInt();
												ChannelServerMessageType messageType;
												if ((messageTypeOrdinal >= 0) && (messageTypeOrdinal < ChannelServerMessageType.VALUES.length)) {
													messageType = ChannelServerMessageType.VALUES[messageTypeOrdinal];
												}
												else {
													messageType = null;
												}

												this.outer.listener.channelServerMessage(username, messageType);
	}
}
