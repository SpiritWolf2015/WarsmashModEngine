package com.etheller.warsmash.networking;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.io.IOException;
import java.net.SocketAddress;
import java.nio.ByteBuffer;

import net.warsmash.networking.udp.OrderedUdpServerListener;

public class WarsmashServerParser implements OrderedUdpServerListener {
	private static final Logger LOGGER = LogManager.getLogger(WarsmashServerParser.class);


	private final ClientToServerListener listener;

	public WarsmashServerParser(final ClientToServerListener clientToServerListener) throws IOException {
		this.listener = clientToServerListener;
	}

	@Override
	public void parse(final SocketAddress sourceAddress, final ByteBuffer buffer) {
		final int initialLimit = buffer.limit();
		try {
			while (buffer.hasRemaining()) {
				final int length = buffer.getInt();
				if (length > buffer.remaining()) {
					// this packet is junk to us, so we will skip and continue (drop system will
					// handle it)
					LOGGER.error("Got mismatched protocol length " + length + " > " + buffer.remaining() + "!!");
					break;
				}
				final int protocol = buffer.getInt();
								{
					final Object _sw174 = protocol;
						if ((((Number) _sw174).intValue() == ClientToServerProtocol.ISSUE_TARGET_ORDER)) {
							 {
												final long sessionToken = buffer.getLong();
												final int unitHandleId = buffer.getInt();
												final int abilityHandleId = buffer.getInt();
												final int orderId = buffer.getInt();
												final int targetHandleId = buffer.getInt();
												final boolean queue = buffer.get() == 1;
												this.listener.issueTargetOrder(sourceAddress, sessionToken, unitHandleId, abilityHandleId, orderId,
														targetHandleId, queue);

											}

						}
						else if ((((Number) _sw174).intValue() == ClientToServerProtocol.ISSUE_POINT_ORDER)) {
							 {
												final long sessionToken = buffer.getLong();
												final int unitHandleId = buffer.getInt();
												final int abilityHandleId = buffer.getInt();
												final int orderId = buffer.getInt();
												final float x = buffer.getFloat();
												final float y = buffer.getFloat();
												final boolean queue = buffer.get() == 1;
												this.listener.issuePointOrder(sourceAddress, sessionToken, unitHandleId, abilityHandleId, orderId,
														x, y, queue);

											}

						}
						else if ((((Number) _sw174).intValue() == ClientToServerProtocol.ISSUE_DROP_ITEM_ORDER)) {
							 {
												final long sessionToken = buffer.getLong();
												final int unitHandleId = buffer.getInt();
												final int abilityHandleId = buffer.getInt();
												final int orderId = buffer.getInt();
												final int targetHandleId = buffer.getInt();
												final float x = buffer.getFloat();
												final float y = buffer.getFloat();
												final boolean queue = buffer.get() == 1;
												this.listener.issueDropItemAtPointOrder(sourceAddress, sessionToken, unitHandleId, abilityHandleId,
														orderId, targetHandleId, x, y, queue);

											}

						}
						else if ((((Number) _sw174).intValue() == ClientToServerProtocol.ISSUE_DROP_ITEM_ON_TARGET_ORDER)) {
							 {
												final long sessionToken = buffer.getLong();
												final int unitHandleId = buffer.getInt();
												final int abilityHandleId = buffer.getInt();
												final int orderId = buffer.getInt();
												final int targetHandleId = buffer.getInt();
												final int targetHeroHandleId = buffer.getInt();
												final boolean queue = buffer.get() == 1;
												this.listener.issueDropItemAtTargetOrder(sourceAddress, sessionToken, unitHandleId, abilityHandleId,
														orderId, targetHandleId, targetHeroHandleId, queue);

											}

						}
						else if ((((Number) _sw174).intValue() == ClientToServerProtocol.ISSUE_IMMEDIATE_ORDER)) {
							 {
												final long sessionToken = buffer.getLong();
												final int unitHandleId = buffer.getInt();
												final int abilityHandleId = buffer.getInt();
												final int orderId = buffer.getInt();
												final boolean queue = buffer.get() == 1;
												this.listener.issueImmediateOrder(sourceAddress, sessionToken, unitHandleId, abilityHandleId,
														orderId, queue);

											}

						}
						else if ((((Number) _sw174).intValue() == ClientToServerProtocol.UNIT_CANCEL_TRAINING)) {
							 {
												final long sessionToken = buffer.getLong();
												final int unitHandleId = buffer.getInt();
												final int cancelIndex = buffer.getInt();
												this.listener.unitCancelTrainingItem(sourceAddress, sessionToken, unitHandleId, cancelIndex);

											}

						}
						else if ((((Number) _sw174).intValue() == ClientToServerProtocol.ISSUE_GUI_PLAYER_EVENT)) {
							 {
												final long sessionToken = buffer.getLong();
												final int eventId = buffer.getInt();
												this.listener.issueGuiPlayerEvent(sourceAddress, sessionToken, eventId);

											}

						}
						else if ((((Number) _sw174).intValue() == ClientToServerProtocol.FINISHED_TURN)) {
							 {
												final long sessionToken = buffer.getLong();
												final int gameTurnTick = buffer.getInt();
												this.listener.finishedTurn(sourceAddress, sessionToken, gameTurnTick);

											}

						}
						else if ((((Number) _sw174).intValue() == ClientToServerProtocol.JOIN_GAME)) {
							 {
												final long sessionToken = buffer.getLong();
												this.listener.joinGame(sourceAddress, sessionToken);

											}

						}
						else if ((((Number) _sw174).intValue() == ClientToServerProtocol.FRAMES_SKIPPED)) {
							 {
												final long sessionToken = buffer.getLong();
												final int nFramesSkipped = buffer.getInt();
												this.listener.framesSkipped(sessionToken, nFramesSkipped);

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

	@Override
	public void cantReplay(final SocketAddress sourceAddress, final int seqNo) {
		throw new IllegalStateException("Cant replay " + seqNo + " to " + sourceAddress + " !");
	}
}
