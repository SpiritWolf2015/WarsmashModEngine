package com.etheller.warsmash.networking;

import java.net.SocketAddress;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.etheller.warsmash.networking.codec.GameInboundMessage;
import com.etheller.warsmash.networking.codec.GameProtocolVersion;
import com.etheller.warsmash.networking.proto.ClientFinishedTurn;
import com.etheller.warsmash.networking.proto.ClientFramesSkipped;
import com.etheller.warsmash.networking.proto.ClientIssueDropItemOnTargetOrder;
import com.etheller.warsmash.networking.proto.ClientIssueDropItemOrder;
import com.etheller.warsmash.networking.proto.ClientIssueGuiPlayerEvent;
import com.etheller.warsmash.networking.proto.ClientIssueImmediateOrder;
import com.etheller.warsmash.networking.proto.ClientIssuePointOrder;
import com.etheller.warsmash.networking.proto.ClientIssueTargetOrder;
import com.etheller.warsmash.networking.proto.ClientJoinGame;
import com.etheller.warsmash.networking.proto.ClientToServerEnvelope;
import com.etheller.warsmash.networking.proto.ClientUnitCancelTraining;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

public class WarsmashServerParser extends SimpleChannelInboundHandler<GameInboundMessage> {
	private static final Logger LOGGER = LogManager.getLogger(WarsmashServerParser.class);

	private final ClientToServerListener listener;

	public WarsmashServerParser(final ClientToServerListener listener) {
		this.listener = listener;
	}

	@Override
	protected void channelRead0(final ChannelHandlerContext ctx, final GameInboundMessage msg) throws Exception {
		final Object value = msg.getEnvelope();
		if (!(value instanceof ClientToServerEnvelope)) {
			return;
		}
		final ClientToServerEnvelope envelope = (ClientToServerEnvelope) value;
		if (envelope.getProtocolVersion() != GameProtocolVersion.CURRENT) {
			LOGGER.error("protocol version mismatch: " + envelope.getProtocolVersion());
			return;
		}
		final SocketAddress sender = msg.getSender();
		if (envelope.hasIssueTargetOrder()) {
			final ClientIssueTargetOrder message = envelope.getIssueTargetOrder();
			this.listener.issueTargetOrder(sender, message.getSessionToken(), message.getUnitHandleId(),
					message.getAbilityHandleId(), message.getOrderId(), message.getTargetHandleId(),
					message.getQueue());
		}
		else if (envelope.hasIssuePointOrder()) {
			final ClientIssuePointOrder message = envelope.getIssuePointOrder();
			this.listener.issuePointOrder(sender, message.getSessionToken(), message.getUnitHandleId(),
					message.getAbilityHandleId(), message.getOrderId(), message.getX(), message.getY(),
					message.getQueue());
		}
		else if (envelope.hasIssueDropItemOrder()) {
			final ClientIssueDropItemOrder message = envelope.getIssueDropItemOrder();
			this.listener.issueDropItemAtPointOrder(sender, message.getSessionToken(), message.getUnitHandleId(),
					message.getAbilityHandleId(), message.getOrderId(), message.getTargetHandleId(),
					message.getX(), message.getY(), message.getQueue());
		}
		else if (envelope.hasIssueDropItemOnTargetOrder()) {
			final ClientIssueDropItemOnTargetOrder message = envelope.getIssueDropItemOnTargetOrder();
			this.listener.issueDropItemAtTargetOrder(sender, message.getSessionToken(), message.getUnitHandleId(),
					message.getAbilityHandleId(), message.getOrderId(), message.getTargetHandleId(),
					message.getTargetHeroHandleId(), message.getQueue());
		}
		else if (envelope.hasIssueImmediateOrder()) {
			final ClientIssueImmediateOrder message = envelope.getIssueImmediateOrder();
			this.listener.issueImmediateOrder(sender, message.getSessionToken(), message.getUnitHandleId(),
					message.getAbilityHandleId(), message.getOrderId(), message.getQueue());
		}
		else if (envelope.hasUnitCancelTraining()) {
			final ClientUnitCancelTraining message = envelope.getUnitCancelTraining();
			this.listener.unitCancelTrainingItem(sender, message.getSessionToken(), message.getUnitHandleId(),
					message.getCancelIndex());
		}
		else if (envelope.hasIssueGuiPlayerEvent()) {
			final ClientIssueGuiPlayerEvent message = envelope.getIssueGuiPlayerEvent();
			this.listener.issueGuiPlayerEvent(sender, message.getSessionToken(), message.getEventId());
		}
		else if (envelope.hasFinishedTurn()) {
			final ClientFinishedTurn message = envelope.getFinishedTurn();
			this.listener.finishedTurn(sender, message.getSessionToken(), message.getGameTurnTick());
		}
		else if (envelope.hasJoinGame()) {
			final ClientJoinGame message = envelope.getJoinGame();
			this.listener.joinGame(sender, message.getSessionToken());
		}
		else if (envelope.hasFramesSkipped()) {
			final ClientFramesSkipped message = envelope.getFramesSkipped();
			this.listener.framesSkipped(message.getSessionToken(), message.getSkippedCount());
		}
		else {
			LOGGER.error("unknown client envelope payload");
		}
	}
}
