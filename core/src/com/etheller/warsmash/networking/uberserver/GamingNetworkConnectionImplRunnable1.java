package com.etheller.warsmash.networking.uberserver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import net.warsmash.nio.channels.SelectableChannelOpener;
import net.warsmash.nio.channels.WritableOutput;
import net.warsmash.nio.util.ExceptionListener;
import net.warsmash.uberserver.GamingNetwork;
import net.warsmash.uberserver.GamingNetworkClientToServerWriter;
import net.warsmash.uberserver.GamingNetworkConnection;
import net.warsmash.uberserver.GamingNetworkServerToClientListener;
import net.warsmash.uberserver.GamingNetworkServerToClientListener.GamingNetworkServerToClientNotifier;
import net.warsmash.uberserver.HostedGameVisibility;
import net.warsmash.uberserver.LobbyGameSpeed;
import net.warsmash.uberserver.LobbyPlayerType;
import net.warsmash.uberserver.TCPGamingNetworkServerToClientParser;

public class GamingNetworkConnectionImplRunnable1 implements Runnable {
	private final GamingNetworkConnectionImpl outer;

	public GamingNetworkConnectionImplRunnable1(final GamingNetworkConnectionImpl outer) {
		this.outer = outer;
	}

	@Override
	public void run() {
				try {
					while (true) {
						this.outer.selectableChannelOpener.select(100);
					}
				}
				catch (final Exception exc) {
					GamingNetworkConnectionImpl.LOGGER.error("GamingNetworkConnectionImpl network thread terminating due to exception:");
					GamingNetworkConnectionImpl.LOGGER.catching(exc);
					this.outer.stop();
				}
			}
}
