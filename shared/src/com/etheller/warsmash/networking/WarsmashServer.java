package com.etheller.warsmash.networking;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

import com.etheller.warsmash.networking.transport.GameServerBootstrap;

import io.netty.channel.Channel;
import net.warsmash.uberserver.GamingNetwork;

public class WarsmashServer implements ClientToServerListener {
	private static final Logger LOGGER = LogManager.getLogger(WarsmashServer.class);

	private static final boolean VERBOSE_LOGGING = false;
	private static final int MAGIC_DELAY_OFFSET = 4; // 4
	private final Channel channel;
	private final Set<SocketAddress> socketAddressesKnown = new HashSet<>();
	private final Map<Long, Integer> sessionTokenToPermittedSlot;
	private final Map<SocketAddress, Integer> clientToTurnFinished = new HashMap<>();
	private final List<Runnable> turnActions = new ArrayList<>();
	final WarsmashServerWriter writer;
	private int currentTurnTick = MAGIC_DELAY_OFFSET;
	private boolean gameStarted = false;
	private long lastServerHeartbeatTime = 0;
	private int joinCount = 0;

	public WarsmashServer(final int port, final Map<Long, Integer> sessionTokenToPermittedSlot) throws IOException {
		this.channel = GameServerBootstrap.bind(port, this);
		this.writer = new WarsmashServerWriter(this.channel, this.socketAddressesKnown);
		this.sessionTokenToPermittedSlot = sessionTokenToPermittedSlot;
	}

	// Useful for if they pass 0 as port and get an auto-assigned one
	public int getPort() {
		return ((InetSocketAddress) this.channel.localAddress()).getPort();
	}

	public InetSocketAddress getLocalAddress() {
		return (InetSocketAddress) this.channel.localAddress();
	}

	public void startThread() {
		// Netty EventLoop 在构造期间绑定通道时已经启动，不再需要额外的接收线程。
	}

	public int getCurrentTurnTick() {
		return this.currentTurnTick;
	}

	public void close() {
		this.channel.close().syncUninterruptibly();
	}

	public void startGame() {
		this.gameStarted = true;
		WarsmashServer.this.writer.startGame();
		WarsmashServer.this.writer.send();
		startTurn();
	}

	private void startTurn() {
		LOGGER.info("sending finishedTurn " + this.currentTurnTick);
		WarsmashServer.this.writer.finishedTurn(this.currentTurnTick);
		WarsmashServer.this.writer.send();
		this.currentTurnTick++;
	}

	private int getPlayerIndex(final SocketAddress sourceAddress, final long sessionToken) {
		final Integer permittedSlot = this.sessionTokenToPermittedSlot.get(sessionToken);
		if (permittedSlot != null) {
			this.socketAddressesKnown.add(sourceAddress);
			return permittedSlot;
		}
		LOGGER.error("received bad session token during game: " + sessionToken);
		return -1;
	}

	@Override
	public void joinGame(final SocketAddress sourceAddress, final long sessionToken) {
		LOGGER.info("joinGame " + sourceAddress);
		final int playerIndex = getPlayerIndex(sourceAddress, sessionToken);
		if (playerIndex == -1) {
			return;
		}
		WarsmashServer.this.writer.acceptJoin(playerIndex);
		WarsmashServer.this.writer.send(sourceAddress);

		this.joinCount++;
		if (this.joinCount == this.sessionTokenToPermittedSlot.size()) {
			startGame();
		}
	}

	@Override
	public void issueTargetOrder(final SocketAddress sourceAddress, final long sessionToken, final int unitHandleId,
			final int abilityHandleId, final int orderId, final int targetHandleId, final boolean queue) {
		LOGGER.info("issueTargetOrder from " + sourceAddress);
		final int playerIndex = getPlayerIndex(sourceAddress, sessionToken);
		if (playerIndex == -1) {
			return;
		}
		this.turnActions.add(new WarsmashServerAnon907(this, abilityHandleId, orderId, playerIndex, queue, targetHandleId, unitHandleId));
	}

	@Override
	public void issuePointOrder(final SocketAddress sourceAddress, final long sessionToken, final int unitHandleId,
			final int abilityHandleId, final int orderId, final float x, final float y, final boolean queue) {
		LOGGER.info("issuePointOrder from " + sourceAddress);
		final int playerIndex = getPlayerIndex(sourceAddress, sessionToken);
		if (playerIndex == -1) {
			return;
		}
		this.turnActions.add(new WarsmashServerAnon906(this, abilityHandleId, orderId, playerIndex, queue, unitHandleId, x, y));
	}

	@Override
	public void issueDropItemAtPointOrder(final SocketAddress sourceAddress, final long sessionToken,
			final int unitHandleId, final int abilityHandleId, final int orderId, final int targetHandleId,
			final float x, final float y, final boolean queue) {
		LOGGER.info("issueDropItemAtPointOrder from " + sourceAddress);
		final int playerIndex = getPlayerIndex(sourceAddress, sessionToken);
		if (playerIndex == -1) {
			return;
		}
		this.turnActions.add(new WarsmashServerAnon905(this, abilityHandleId, orderId, playerIndex, queue, targetHandleId, unitHandleId, x, y));
	}

	@Override
	public void issueDropItemAtTargetOrder(final SocketAddress sourceAddress, final long sessionToken,
			final int unitHandleId, final int abilityHandleId, final int orderId, final int targetHandleId,
			final int targetHeroHandleId, final boolean queue) {
		LOGGER.info("issueDropItemAtTargetOrder from " + sourceAddress);
		final int playerIndex = getPlayerIndex(sourceAddress, sessionToken);
		if (playerIndex == -1) {
			return;
		}
		this.turnActions.add(new WarsmashServerAnon904(this, abilityHandleId, orderId, playerIndex, queue, targetHandleId, targetHeroHandleId, unitHandleId));
	}

	@Override
	public void issueImmediateOrder(final SocketAddress sourceAddress, final long sessionToken, final int unitHandleId,
			final int abilityHandleId, final int orderId, final boolean queue) {
		LOGGER.info("issueImmediateOrder from " + sourceAddress);
		final int playerIndex = getPlayerIndex(sourceAddress, sessionToken);
		if (playerIndex == -1) {
			return;
		}
		this.turnActions.add(new WarsmashServerAnon903(this, abilityHandleId, orderId, playerIndex, queue, unitHandleId));
	}

	@Override
	public void unitCancelTrainingItem(final SocketAddress sourceAddress, final long sessionToken,
			final int unitHandleId, final int cancelIndex) {
		LOGGER.info("unitCancelTrainingItem from " + sourceAddress);
		final int playerIndex = getPlayerIndex(sourceAddress, sessionToken);
		if (playerIndex == -1) {
			return;
		}
		this.turnActions.add(new WarsmashServerAnon902(this, cancelIndex, playerIndex, unitHandleId));
	}

	@Override
	public void issueGuiPlayerEvent(final SocketAddress sourceAddress, final long sessionToken, final int eventId) {
		LOGGER.info("issueGuiPlayerEvent from " + sourceAddress);
		final int playerIndex = getPlayerIndex(sourceAddress, sessionToken);
		if (playerIndex == -1) {
			return;
		}
		this.turnActions.add(new WarsmashServerAnon901(this, eventId, playerIndex));
	}

	@Override
	public void finishedTurn(final SocketAddress sourceAddress, final long sessionToken, final int clientGameTurnTick) {
		final int gameTurnTick = clientGameTurnTick + MAGIC_DELAY_OFFSET;
		if (VERBOSE_LOGGING) {
			LOGGER.info("finishedTurn(" + gameTurnTick + ") from " + sourceAddress);
		}
		if (!this.gameStarted) {
			throw new IllegalStateException(
					"Client should not send us finishedTurn() message when game has not started!");
		}
		this.clientToTurnFinished.put(sourceAddress, gameTurnTick);
		boolean allDone = true;
		for (final SocketAddress clientAddress : this.socketAddressesKnown) {
			final Integer turnFinishedValue = this.clientToTurnFinished.get(clientAddress);
			if ((turnFinishedValue == null) || (turnFinishedValue < gameTurnTick)) {
				allDone = false;
			}
		}
		if (allDone) {
			for (final Runnable turnAction : this.turnActions) {
				turnAction.run();
			}
			this.turnActions.clear();
			startTurn();
		}
	}

	@Override
	public void framesSkipped(final long sessionToken, final int nFramesSkipped) {
		if (this.sessionTokenToPermittedSlot.containsKey(sessionToken)) {
			// dont care for now
			final long currentTimeMillis = System.currentTimeMillis();
			if ((currentTimeMillis - this.lastServerHeartbeatTime) > 3000) {
				// 3 seconds of frame skipping, make sure we keep in contact with client
				LOGGER.info("sending server heartbeat()");
				WarsmashServer.this.writer.heartbeat();
				WarsmashServer.this.writer.send();
				this.lastServerHeartbeatTime = currentTimeMillis;
			}
		}
	}

	public static void main(final String[] args) {
		try {
			final Map<Long, Integer> sessionTokenToPermittedSlot = new HashMap<>();
			sessionTokenToPermittedSlot.put(1337001L, 0);
			sessionTokenToPermittedSlot.put(1337002L, 1);
			final WarsmashServer server = new WarsmashServer(GamingNetwork.UDP_SINGLE_GAME_PORT,
					sessionTokenToPermittedSlot);
			server.startThread();

			final Scanner scanner = new Scanner(System.in);
			while (scanner.hasNextLine()) {
				final String line = scanner.nextLine();
				if ("start".equals(line)) {
					server.startGame();
					break;
				}
			}
			scanner.close();
		}
		catch (final IOException e) {
			LOGGER.catching(e);
		}
	}
}
