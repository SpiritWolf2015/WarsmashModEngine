package com.etheller.warsmash.networking;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.etheller.warsmash.networking.codec.GameInboundMessage;
import com.etheller.warsmash.networking.codec.GameProtocolVersion;
import com.etheller.warsmash.networking.proto.ServerAcceptJoin;
import com.etheller.warsmash.networking.proto.ServerFinishedTurn;
import com.etheller.warsmash.networking.proto.ServerIssueDropItemOnTargetOrder;
import com.etheller.warsmash.networking.proto.ServerIssueDropItemOrder;
import com.etheller.warsmash.networking.proto.ServerIssueGuiPlayerEvent;
import com.etheller.warsmash.networking.proto.ServerIssueImmediateOrder;
import com.etheller.warsmash.networking.proto.ServerIssuePointOrder;
import com.etheller.warsmash.networking.proto.ServerIssueTargetOrder;
import com.etheller.warsmash.networking.proto.ServerToClientEnvelope;
import com.etheller.warsmash.networking.proto.ServerUnitCancelTraining;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

public class WarsmashClientParser extends SimpleChannelInboundHandler<GameInboundMessage> {
	private static final Logger LOGGER = LogManager.getLogger(WarsmashClientParser.class);

	private final ServerToClientListener listener;

	public WarsmashClientParser(final ServerToClientListener listener) {
		this.listener = listener;
	}

	@Override
	protected void channelRead0(final ChannelHandlerContext ctx, final GameInboundMessage msg) throws Exception {
		final Object value = msg.getEnvelope();
		if (!(value instanceof ServerToClientEnvelope)) {
			return;
		}
		final ServerToClientEnvelope envelope = (ServerToClientEnvelope) value;
		if (envelope.getProtocolVersion() != GameProtocolVersion.CURRENT) {
			LOGGER.error("protocol version mismatch: " + envelope.getProtocolVersion());
			return;
		}
		if (envelope.hasIssueTargetOrder()) {
			final ServerIssueTargetOrder message = envelope.getIssueTargetOrder();
			this.listener.issueTargetOrder(message.getPlayerIndex(), message.getUnitHandleId(),
					message.getAbilityHandleId(), message.getOrderId(), message.getTargetHandleId(),
					message.getQueue());
		}
		else if (envelope.hasIssuePointOrder()) {
			final ServerIssuePointOrder message = envelope.getIssuePointOrder();
			this.listener.issuePointOrder(message.getPlayerIndex(), message.getUnitHandleId(),
					message.getAbilityHandleId(), message.getOrderId(), message.getX(), message.getY(),
					message.getQueue());
		}
		else if (envelope.hasIssueDropItemOrder()) {
			final ServerIssueDropItemOrder message = envelope.getIssueDropItemOrder();
			this.listener.issueDropItemAtPointOrder(message.getPlayerIndex(), message.getUnitHandleId(),
					message.getAbilityHandleId(), message.getOrderId(), message.getTargetHandleId(),
					message.getX(), message.getY(), message.getQueue());
		}
		else if (envelope.hasIssueDropItemOnTargetOrder()) {
			final ServerIssueDropItemOnTargetOrder message = envelope.getIssueDropItemOnTargetOrder();
			this.listener.issueDropItemAtTargetOrder(message.getPlayerIndex(), message.getUnitHandleId(),
					message.getAbilityHandleId(), message.getOrderId(), message.getTargetHandleId(),
					message.getTargetHeroHandleId(), message.getQueue());
		}
		else if (envelope.hasIssueImmediateOrder()) {
			final ServerIssueImmediateOrder message = envelope.getIssueImmediateOrder();
			this.listener.issueImmediateOrder(message.getPlayerIndex(), message.getUnitHandleId(),
					message.getAbilityHandleId(), message.getOrderId(), message.getQueue());
		}
		else if (envelope.hasUnitCancelTraining()) {
			final ServerUnitCancelTraining message = envelope.getUnitCancelTraining();
			this.listener.unitCancelTrainingItem(message.getPlayerIndex(), message.getUnitHandleId(),
					message.getCancelIndex());
		}
		else if (envelope.hasIssueGuiPlayerEvent()) {
			final ServerIssueGuiPlayerEvent message = envelope.getIssueGuiPlayerEvent();
			this.listener.issueGuiPlayerEvent(message.getPlayerIndex(), message.getEventId());
		}
		else if (envelope.hasFinishedTurn()) {
			final ServerFinishedTurn message = envelope.getFinishedTurn();
			this.listener.finishedTurn(message.getGameTurnTick());
		}
		else if (envelope.hasAcceptJoin()) {
			final ServerAcceptJoin message = envelope.getAcceptJoin();
			this.listener.acceptJoin(message.getPlayerIndex());
		}
		else if (envelope.hasStartGame()) {
			this.listener.startGame();
		}
		else if (envelope.hasHeartbeat()) {
			this.listener.heartbeat();
		}
		else {
			LOGGER.error("unknown server envelope payload");
		}
	}
}
