package com.etheller.warsmash.networking;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;

import com.etheller.warsmash.networking.transport.GameClientBootstrap;

import io.netty.channel.Channel;
import net.warsmash.uberserver.GamingNetwork;

public class WarsmashClientTestingUtility implements ServerToClientListener {
	private static final Logger LOGGER = LogManager.getLogger(WarsmashClientTestingUtility.class);

	private final Channel channel;
	private final WarsmashClientWriter writer;
	private int myTurn = -1;

	public WarsmashClientTestingUtility(final InetAddress serverHost, final int udpSingleGamePort,
			final long sessionToken) throws IOException {
		this.channel = GameClientBootstrap.bind(this);
		this.writer = new WarsmashClientWriter(this.channel, new InetSocketAddress(serverHost, udpSingleGamePort),
				sessionToken);
	}

	public void startThread() {
		// Netty EventLoop 在构造期间绑定通道时已经启动。
	}

	public WarsmashClientWriter getWriter() {
		return writer;
	}

	@Override
	public void acceptJoin(final int playerIndex) {
		LOGGER.info("WarsmashClientTestingUtility.acceptJoin");
		LOGGER.info("playerIndex = " + playerIndex);
	}

	@Override
	public void issueTargetOrder(final int playerIndex, final int unitHandleId, final int abilityHandleId,
			final int orderId, final int targetHandleId, final boolean queue) {
		LOGGER.info("WarsmashClientTestingUtility.issueTargetOrder");
		LOGGER.info("playerIndex = " + playerIndex + ", unitHandleId = " + unitHandleId + ", abilityHandleId = "
				+ abilityHandleId + ", orderId = " + orderId + ", targetHandleId = " + targetHandleId + ", queue = "
				+ queue);
	}

	@Override
	public void issuePointOrder(final int playerIndex, final int unitHandleId, final int abilityHandleId,
			final int orderId, final float x, final float y, final boolean queue) {
		LOGGER.info("WarsmashClientTestingUtility.issuePointOrder");
		LOGGER.info("playerIndex = " + playerIndex + ", unitHandleId = " + unitHandleId + ", abilityHandleId = "
				+ abilityHandleId + ", orderId = " + orderId + ", x = " + x + ", y = " + y + ", queue = " + queue);
	}

	@Override
	public void issueDropItemAtPointOrder(final int playerIndex, final int unitHandleId, final int abilityHandleId,
			final int orderId, final int targetHandleId, final float x, final float y, final boolean queue) {
		LOGGER.info("WarsmashClientTestingUtility.issueDropItemAtPointOrder");
		LOGGER.info("playerIndex = " + playerIndex + ", unitHandleId = " + unitHandleId + ", abilityHandleId = "
				+ abilityHandleId + ", orderId = " + orderId + ", targetHandleId = " + targetHandleId + ", x = " + x
				+ ", y = " + y + ", queue = " + queue);
	}

	@Override
	public void issueDropItemAtTargetOrder(final int playerIndex, final int unitHandleId, final int abilityHandleId,
			final int orderId, final int targetHandleId, final int targetHeroHandleId, final boolean queue) {
		LOGGER.info("WarsmashClientTestingUtility.issueDropItemAtTargetOrder");
		LOGGER.info("playerIndex = " + playerIndex + ", unitHandleId = " + unitHandleId + ", abilityHandleId = "
				+ abilityHandleId + ", orderId = " + orderId + ", targetHandleId = " + targetHandleId
				+ ", targetHeroHandleId = " + targetHeroHandleId + ", queue = " + queue);
	}

	@Override
	public void issueImmediateOrder(final int playerIndex, final int unitHandleId, final int abilityHandleId,
			final int orderId, final boolean queue) {
		LOGGER.info("WarsmashClientTestingUtility.issueImmediateOrder");
		LOGGER.info("playerIndex = " + playerIndex + ", unitHandleId = " + unitHandleId + ", abilityHandleId = "
				+ abilityHandleId + ", orderId = " + orderId + ", queue = " + queue);
	}

	@Override
	public void unitCancelTrainingItem(final int playerIndex, final int unitHandleId, final int cancelIndex) {
		LOGGER.info("WarsmashClientTestingUtility.unitCancelTrainingItem");
		LOGGER.info(
				"playerIndex = " + playerIndex + ", unitHandleId = " + unitHandleId + ", cancelIndex = " + cancelIndex);
	}

	@Override
	public void issueGuiPlayerEvent(final int playerIndex, final int eventId) {
		LOGGER.info("WarsmashClientTestingUtility.issueGuiPlayerEvent");
		LOGGER.info("playerIndex = " + playerIndex + ", eventId = " + eventId);
	}

	@Override
	public void startGame() {
		LOGGER.info("WarsmashClientTestingUtility.startGame");
		LOGGER.info("");
	}

	@Override
	public void finishedTurn(final int gameTurnTick) {
		LOGGER.info("WarsmashClientTestingUtility.finishedTurn");
		LOGGER.info("gameTurnTick = " + gameTurnTick);

		while (myTurn <= gameTurnTick) {
			myTurn++;
			if ((myTurn % 4) == 3) {
				writer.issuePointOrder(999, 1234, 8192, 0, 0, false);
			}
			writer.finishedTurn(myTurn);
			writer.send();
		}
	}

	@Override
	public void heartbeat() {
		LOGGER.info("WarsmashClientTestingUtility.heartbeat");
		LOGGER.info("");
	}

	public static void main(final String[] args) {
		final long sessionToken = 1337002L;
		try {
			final InetAddress localHost = InetAddress.getByName("creative.etheller.com");
			final int udpSingleGamePort = GamingNetwork.UDP_SINGLE_GAME_PORT;
			final WarsmashClientTestingUtility warsmashClientTestingUtility = new WarsmashClientTestingUtility(
					localHost, udpSingleGamePort, sessionToken);
			warsmashClientTestingUtility.startThread();
			final WarsmashClientWriter writer = warsmashClientTestingUtility.getWriter();
			writer.joinGame();
			writer.send();
		}
		catch (final IOException e) {
			throw new RuntimeException(e);
		}
	}
}
