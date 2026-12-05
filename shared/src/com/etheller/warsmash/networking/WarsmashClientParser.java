package com.etheller.warsmash.networking;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.nio.ByteBuffer;

import net.warsmash.networking.udp.OrderedUdpClientListener;

public class WarsmashClientParser implements OrderedUdpClientListener {
	private static final Logger LOGGER = LogManager.getLogger(WarsmashClientParser.class);

	private final ServerToClientListener listener;

	public WarsmashClientParser(final ServerToClientListener listener) {
		this.listener = listener;
	}

	@Override
	public void cantReplay(final int seqNo) {
		throw new IllegalStateException("Cant replay seqNo=" + seqNo + " !");
	}

	@Override
	public void parse(final ByteBuffer buffer) {
		final int initialLimit = buffer.limit();
		try {
			while (buffer.hasRemaining()) {
				final int length = buffer.getInt();
				if (length > buffer.remaining()) {
					// this packet is junk to us, so we will skip and continue (drop system will
					// handle it)
					LOGGER.error("Got mismatched protocol length " + length + " > " + buffer.remaining() + "!!");
				}
				final int protocol = buffer.getInt();
								{
					final Object _sw173 = protocol;
						if ((((Number) _sw173).intValue() == ServerToClientProtocol.ISSUE_TARGET_ORDER)) {
							 {
												final int playerIndex = buffer.getInt();
												final int unitHandleId = buffer.getInt();
												final int abilityHandleId = buffer.getInt();
												final int orderId = buffer.getInt();
												final int targetHandleId = buffer.getInt();
												final boolean queue = buffer.get() == 1;
												this.listener.issueTargetOrder(playerIndex, unitHandleId, abilityHandleId, orderId, targetHandleId,
														queue);

											}

						}
						else if ((((Number) _sw173).intValue() == ServerToClientProtocol.ISSUE_POINT_ORDER)) {
							 {
												final int playerIndex = buffer.getInt();
												final int unitHandleId = buffer.getInt();
												final int abilityHandleId = buffer.getInt();
												final int orderId = buffer.getInt();
												final float x = buffer.getFloat();
												final float y = buffer.getFloat();
												final boolean queue = buffer.get() == 1;
												this.listener.issuePointOrder(playerIndex, unitHandleId, abilityHandleId, orderId, x, y, queue);

											}

						}
						else if ((((Number) _sw173).intValue() == ServerToClientProtocol.ISSUE_DROP_ITEM_ORDER)) {
							 {
												final int playerIndex = buffer.getInt();
												final int unitHandleId = buffer.getInt();
												final int abilityHandleId = buffer.getInt();
												final int orderId = buffer.getInt();
												final int targetHandleId = buffer.getInt();
												final float x = buffer.getFloat();
												final float y = buffer.getFloat();
												final boolean queue = buffer.get() == 1;
												this.listener.issueDropItemAtPointOrder(playerIndex, unitHandleId, abilityHandleId, orderId,
														targetHandleId, x, y, queue);

											}

						}
						else if ((((Number) _sw173).intValue() == ServerToClientProtocol.ISSUE_DROP_ITEM_ON_TARGET_ORDER)) {
							 {
												final int playerIndex = buffer.getInt();
												final int unitHandleId = buffer.getInt();
												final int abilityHandleId = buffer.getInt();
												final int orderId = buffer.getInt();
												final int targetHandleId = buffer.getInt();
												final int targetHeroHandleId = buffer.getInt();
												final boolean queue = buffer.get() == 1;
												this.listener.issueDropItemAtTargetOrder(playerIndex, unitHandleId, abilityHandleId, orderId,
														targetHandleId, targetHeroHandleId, queue);

											}

						}
						else if ((((Number) _sw173).intValue() == ServerToClientProtocol.ISSUE_IMMEDIATE_ORDER)) {
							 {
												final int playerIndex = buffer.getInt();
												final int unitHandleId = buffer.getInt();
												final int abilityHandleId = buffer.getInt();
												final int orderId = buffer.getInt();
												final boolean queue = buffer.get() == 1;
												this.listener.issueImmediateOrder(playerIndex, unitHandleId, abilityHandleId, orderId, queue);

											}

						}
						else if ((((Number) _sw173).intValue() == ServerToClientProtocol.UNIT_CANCEL_TRAINING)) {
							 {
												final int playerIndex = buffer.getInt();
												final int unitHandleId = buffer.getInt();
												final int cancelIndex = buffer.getInt();
												this.listener.unitCancelTrainingItem(playerIndex, unitHandleId, cancelIndex);

											}

						}
						else if ((((Number) _sw173).intValue() == ServerToClientProtocol.ISSUE_GUI_PLAYER_EVENT)) {
							 {
												final int playerIndex = buffer.getInt();
												final int eventId = buffer.getInt();
												this.listener.issueGuiPlayerEvent(playerIndex, eventId);

											}

						}
						else if ((((Number) _sw173).intValue() == ServerToClientProtocol.FINISHED_TURN)) {
							 {
												final int gameTurnTick = buffer.getInt();
												this.listener.finishedTurn(gameTurnTick);

											}

						}
						else if ((((Number) _sw173).intValue() == ServerToClientProtocol.ACCEPT_JOIN)) {
							 {
												final int playerIndex = buffer.getInt();
												this.listener.acceptJoin(playerIndex);

											}

						}
						else if ((((Number) _sw173).intValue() == ServerToClientProtocol.START_GAME)) {
							 {
												this.listener.startGame();

											}

						}
						else if ((((Number) _sw173).intValue() == ServerToClientProtocol.HEARTBEAT)) {
							 {
												this.listener.heartbeat();

											}


						}
						else {

												LOGGER.error("Got unknown protocol: " + protocol);


						}
				}
			}
		}
		finally {
			buffer.position(initialLimit);
		}
	}
}
