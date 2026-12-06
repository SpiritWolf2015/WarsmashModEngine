package com.etheller.warsmash.networking.uberserver;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.Charset;
import java.util.HashSet;
import java.util.Set;

import com.etheller.warsmash.networking.uberserver.users.InRAMUserManager;

import net.warsmash.uberserver.GamingNetwork;

public class GamingNetworkServerMain {
	public static void main(final String[] args) {
		final Set<AcceptedGameListKey> acceptedGames = new HashSet<>();
		acceptedGames.add(new AcceptedGameListKey(GamingNetwork.GAME_ID_BASE, GamingNetwork.GAME_VERSION_DATA));
		acceptedGames.add(new AcceptedGameListKey(GamingNetwork.GAME_ID_XPAC, GamingNetwork.GAME_VERSION_DATA));
		final InRAMUserManager inRAMUserManager = new InRAMUserManager();
		final String welcomeMessage = "Thank you for connecting to the first draft of the Warsmash game server.";
		try (final PrintStream logWriter = new PrintStream(new FileOutputStream("CommandLog.log", true), true,
				Charset.defaultCharset())) {
			final TCPGamingNetworkServer tcpGamingNetworkServer = new TCPGamingNetworkServer(
					new DefaultGamingNetworkServerClientBuilder(
							new GamingNetworkServerBusinessLogicImpl(acceptedGames, inRAMUserManager, welcomeMessage,
									new LoggingGamingNetworkServerTracker(logWriter))));
			tcpGamingNetworkServer.start();
			tcpGamingNetworkServer.getChannel().closeFuture().syncUninterruptibly();
		}
		catch (final IOException e) {
			throw new RuntimeException(e);
		}
	}
}
