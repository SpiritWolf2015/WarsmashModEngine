package com.etheller.warsmash.networking.uberserver;
// 职责：大厅登录、建房与进入对局全流程的端到端集成测试。

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.net.InetSocketAddress;
import java.util.HashSet;
import java.util.Set;

import com.etheller.warsmash.networking.transport.LobbyClientPipeline;
import com.etheller.warsmash.networking.uberserver.users.InRAMUserManager;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;
import net.warsmash.uberserver.GamingNetwork;
import net.warsmash.uberserver.GamingNetworkClientToServerWriter;
import net.warsmash.uberserver.HostedGameVisibility;
import net.warsmash.uberserver.LobbyGameSpeed;
import net.warsmash.uberserver.LobbyPlayerType;
import org.junit.jupiter.api.Test;

public class LobbyEndToEndTest {
	@Test
	public void loginCreateGameAndEnterGame() throws Exception {
		final Set<AcceptedGameListKey> acceptedGames = new HashSet<>();
		acceptedGames.add(new AcceptedGameListKey(GamingNetwork.GAME_ID_BASE, GamingNetwork.GAME_VERSION_DATA));
		final GamingNetworkServerBusinessLogicImpl logic = new GamingNetworkServerBusinessLogicImpl(acceptedGames,
				new InRAMUserManager(), "welcome",
				new LoggingGamingNetworkServerTracker(new PrintStream(new ByteArrayOutputStream())));
		final Channel serverChannel = LobbyServerBootstrap.bind(0,
				new DefaultGamingNetworkServerClientBuilder(logic));
		final int port = ((InetSocketAddress) serverChannel.localAddress()).getPort();
		final RecordingLobbyListener listener = new RecordingLobbyListener();
		final Bootstrap bootstrap = new Bootstrap();
		bootstrap.group(new NioEventLoopGroup(1));
		bootstrap.channel(NioSocketChannel.class);
		bootstrap.handler(new LobbyClientPipeline(listener));
		final Channel client = bootstrap.connect(new InetSocketAddress("127.0.0.1", port)).syncUninterruptibly()
				.channel();
		try {
			final GamingNetworkClientToServerWriter writer = new GamingNetworkClientToServerWriter(client);
			writer.handshake(GamingNetwork.GAME_ID_BASE, GamingNetwork.GAME_VERSION_DATA);
			assertTrue(listener.awaitHandshake());
			final char[] password = "pw".toCharArray();
			writer.createAccount("tester", password);
			assertTrue(listener.awaitAccount());
			writer.login("tester", password);
			assertTrue(listener.awaitLogin());
			writer.createGame(listener.getSessionToken(), "test game", "test map", 4, LobbyGameSpeed.NORMAL,
					HostedGameVisibility.PUBLIC, 0L);
			assertTrue(listener.awaitJoined());
		}
		finally {
			client.close().syncUninterruptibly();
			serverChannel.close().syncUninterruptibly();
		}
	}

	@Test
	public void observerHostStartsAnAllInsaneComputerGame() throws Exception {
		final Set<AcceptedGameListKey> acceptedGames = new HashSet<>();
		acceptedGames.add(new AcceptedGameListKey(GamingNetwork.GAME_ID_BASE, GamingNetwork.GAME_VERSION_DATA));
		final GamingNetworkServerBusinessLogicImpl logic = new GamingNetworkServerBusinessLogicImpl(acceptedGames,
				new InRAMUserManager(), "welcome",
				new LoggingGamingNetworkServerTracker(new PrintStream(new ByteArrayOutputStream())));
		final Channel serverChannel = LobbyServerBootstrap.bind(0,
				new DefaultGamingNetworkServerClientBuilder(logic));
		final int port = ((InetSocketAddress) serverChannel.localAddress()).getPort();
		final RecordingLobbyListener listener = new RecordingLobbyListener();
		final Bootstrap bootstrap = new Bootstrap();
		bootstrap.group(new NioEventLoopGroup(1));
		bootstrap.channel(NioSocketChannel.class);
		bootstrap.handler(new LobbyClientPipeline(listener));
		final Channel client = bootstrap.connect(new InetSocketAddress("127.0.0.1", port)).syncUninterruptibly()
				.channel();
		try {
			final GamingNetworkClientToServerWriter writer = new GamingNetworkClientToServerWriter(client);
			writer.handshake(GamingNetwork.GAME_ID_BASE, GamingNetwork.GAME_VERSION_DATA);
			assertTrue(listener.awaitHandshake());
			final char[] password = "pw".toCharArray();
			writer.createAccount("host", password);
			assertTrue(listener.awaitAccount());
			writer.login("host", password);
			assertTrue(listener.awaitLogin());
			writer.createGame(listener.getSessionToken(), "observer game", "echo", 2, LobbyGameSpeed.NORMAL,
					HostedGameVisibility.PUBLIC, 0L);
			assertTrue(listener.awaitJoined());
			writer.gameLobbySetPlayerSlot(listener.getSessionToken(), 0, LobbyPlayerType.OBSERVER);
			writer.gameLobbySetPlayerSlot(listener.getSessionToken(), 0, LobbyPlayerType.COMPUTER_INSANE);
			writer.gameLobbySetPlayerSlot(listener.getSessionToken(), 1, LobbyPlayerType.COMPUTER_INSANE);
			writer.gameLobbyStartGame(listener.getSessionToken());
			assertTrue(listener.awaitStartGame());
			assertEquals(2, listener.getStartGameSlot());
			assertTrue(listener.isStartGameObserver());
		}
		finally {
			client.close().syncUninterruptibly();
			serverChannel.close().syncUninterruptibly();
		}
	}
}
