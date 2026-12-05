package com.etheller.warsmash.networking;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.IntIntMap;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.War3MapViewer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerUnitOrderExecutor;

import net.warsmash.networking.udp.OrderedUdpClient;

public class WarsmashClient implements ServerToClientListener, GameTurnManager {
	static final Logger LOGGER = LogManager.getLogger(WarsmashClient.class);

	private final OrderedUdpClient udpClient;
	final War3MapViewer game;
	private final Map<Integer, CPlayerUnitOrderExecutor> indexToExecutor = new HashMap<>();
	int latestCompletedTurn = -1;
	int latestLocallyRequestedTurn = -1;
	private final WarsmashClientWriter writer;
	final Queue<QueuedMessage> queuedMessages = new ArrayDeque<>();
	private final IntIntMap serverSlotToMapSlot;

	public WarsmashClient(final InetAddress serverAddress, final int udpPort, final War3MapViewer game,
			final long sessionToken, final IntIntMap serverSlotToMapSlot) throws UnknownHostException, IOException {
		this.udpClient = new OrderedUdpClient(serverAddress, udpPort, new WarsmashClientParser(this));
		this.game = game;
		this.writer = new WarsmashClientWriter(this.udpClient, sessionToken);
		this.serverSlotToMapSlot = serverSlotToMapSlot;
	}

	private CPlayerUnitOrderExecutor getExecutor(final int serverPlayerIndex) {
		final int mapPlayerIndex = this.serverSlotToMapSlot.get(serverPlayerIndex, -1);
		CPlayerUnitOrderExecutor executor = this.indexToExecutor.get(serverPlayerIndex);
		if (executor == null) {
			executor = new CPlayerUnitOrderExecutor(this.game.simulation, mapPlayerIndex);
			this.indexToExecutor.put(serverPlayerIndex, executor);
		}
		return executor;
	}

	public void startThread() {
		new Thread(this.udpClient).start();
	}

	@Override
	public void acceptJoin(final int playerIndex) {
		LOGGER.error("acceptJoin " + playerIndex);
		this.game.setLocalPlayerServerSlot(playerIndex);
	}

	@Override
	public void issueTargetOrder(final int playerIndex, final int unitHandleId, final int abilityHandleId,
			final int orderId, final int targetHandleId, final boolean queue) {
		final CPlayerUnitOrderExecutor executor = getExecutor(playerIndex);
		Gdx.app.postRunnable(new WarsmashClientAnon1507(this, abilityHandleId, executor, orderId, queue, targetHandleId, unitHandleId));
	}

	@Override
	public void issuePointOrder(final int playerIndex, final int unitHandleId, final int abilityHandleId,
			final int orderId, final float x, final float y, final boolean queue) {
		final CPlayerUnitOrderExecutor executor = getExecutor(playerIndex);
		Gdx.app.postRunnable(new WarsmashClientAnon1506(this, abilityHandleId, executor, orderId, queue, unitHandleId, x, y));

	}

	@Override
	public void issueDropItemAtPointOrder(final int playerIndex, final int unitHandleId, final int abilityHandleId,
			final int orderId, final int targetHandleId, final float x, final float y, final boolean queue) {
		final CPlayerUnitOrderExecutor executor = getExecutor(playerIndex);
		Gdx.app.postRunnable(new WarsmashClientAnon1505(this, abilityHandleId, executor, orderId, queue, targetHandleId, unitHandleId, x, y));
	}

	@Override
	public void issueDropItemAtTargetOrder(final int playerIndex, final int unitHandleId, final int abilityHandleId,
			final int orderId, final int targetHandleId, final int targetHeroHandleId, final boolean queue) {
		final CPlayerUnitOrderExecutor executor = getExecutor(playerIndex);
		Gdx.app.postRunnable(new WarsmashClientAnon1504(this, abilityHandleId, executor, orderId, queue, targetHandleId, targetHeroHandleId, unitHandleId));
	}

	@Override
	public void issueImmediateOrder(final int playerIndex, final int unitHandleId, final int abilityHandleId,
			final int orderId, final boolean queue) {
		final CPlayerUnitOrderExecutor executor = getExecutor(playerIndex);
		Gdx.app.postRunnable(new WarsmashClientAnon1503(this, abilityHandleId, executor, orderId, queue, unitHandleId));
	}

	@Override
	public void unitCancelTrainingItem(final int playerIndex, final int unitHandleId, final int cancelIndex) {
		final CPlayerUnitOrderExecutor executor = getExecutor(playerIndex);
		Gdx.app.postRunnable(new WarsmashClientAnon1502(this, cancelIndex, executor, unitHandleId));
	}

	@Override
	public void issueGuiPlayerEvent(final int playerIndex, final int eventId) {
		final CPlayerUnitOrderExecutor executor = getExecutor(playerIndex);
		Gdx.app.postRunnable(new WarsmashClientAnon1501(this, eventId, executor));
	}

	@Override
	public void finishedTurn(final int gameTurnTick) {
		if (WarsmashConstants.VERBOSE_LOGGING) {
			LOGGER.info("finishedTurn " + gameTurnTick);
		}
		Gdx.app.postRunnable(new WarsmashClientAnon901(this, gameTurnTick));
	}

	@Override
	public void turnCompleted(final int gameTurnTick) {
		if (WarsmashConstants.VERBOSE_LOGGING) {
			LOGGER.info("turnCompleted " + gameTurnTick);
		}
		this.writer.finishedTurn(gameTurnTick);
		this.writer.send();
		this.latestLocallyRequestedTurn = gameTurnTick;
		while (!this.queuedMessages.isEmpty()
				&& (this.queuedMessages.peek().messageTurnTick == this.latestLocallyRequestedTurn)) {
			this.queuedMessages.poll().run();
		}
		if (!this.queuedMessages.isEmpty()) {
			LOGGER.info("stopped with " + this.queuedMessages.peek().messageTurnTick + " != "
					+ this.latestLocallyRequestedTurn);
		}
	}

	@Override
	public void startGame() {
		Gdx.app.postRunnable(new WarsmashClientRunnable1(this));
	}

	@Override
	public void framesSkipped(final float skippedCount) {
		this.writer.framesSkipped((int) skippedCount);
		this.writer.send();
	}

	@Override
	public void heartbeat() {
		// Not doing anything here at the moment. The act of the server sending us that
		// packet
		// will let the middle layer UDP system know to re-request any lost packets
		// based
		// on the heartbeat seq no. But at app layer, here, we can ignore it.
		LOGGER.info("got heartbeat() from server");
	}

	@Override
	public int getLatestCompletedTurn() {
		return this.latestCompletedTurn;
	}

	public WarsmashClientWriter getWriter() {
		return this.writer;
	}

	static abstract class QueuedMessage implements Runnable {
		private final int messageTurnTick;

		public QueuedMessage(final int messageTurnTick) {
			this.messageTurnTick = messageTurnTick;
		}

		public final int getMessageTurnTick() {
			return this.messageTurnTick;
		}

		@Override
		public abstract void run();
	}
}
