package com.etheller.warsmash.networking;

import java.net.SocketAddress;

import com.etheller.warsmash.networking.codec.GameOutboundMessage;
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

import io.netty.channel.Channel;

public class WarsmashClientWriter {
	private final Channel channel;
	private final SocketAddress serverAddress;
	private final long sessionToken;
	private ClientToServerEnvelope pendingEnvelope;

	public WarsmashClientWriter(final Channel channel, final SocketAddress serverAddress, final long sessionToken) {
		this.channel = channel;
		this.serverAddress = serverAddress;
		this.sessionToken = sessionToken;
	}

	private void set(final ClientToServerEnvelope.Builder builder) {
		this.pendingEnvelope = builder.setProtocolVersion(GameProtocolVersion.CURRENT).build();
	}

	public void issueTargetOrder(final int unitHandleId, final int abilityHandleId, final int orderId,
			final int targetHandleId, final boolean queue) {
		set(ClientToServerEnvelope.newBuilder().setIssueTargetOrder(ClientIssueTargetOrder.newBuilder()
				.setSessionToken(this.sessionToken).setUnitHandleId(unitHandleId).setAbilityHandleId(abilityHandleId)
				.setOrderId(orderId).setTargetHandleId(targetHandleId).setQueue(queue)));
	}

	public void issuePointOrder(final int unitHandleId, final int abilityHandleId, final int orderId, final float x,
			final float y, final boolean queue) {
		set(ClientToServerEnvelope.newBuilder().setIssuePointOrder(ClientIssuePointOrder.newBuilder()
				.setSessionToken(this.sessionToken).setUnitHandleId(unitHandleId).setAbilityHandleId(abilityHandleId)
				.setOrderId(orderId).setX(x).setY(y).setQueue(queue)));
	}

	public void issueDropItemAtPointOrder(final int unitHandleId, final int abilityHandleId, final int orderId,
			final int targetHandleId, final float x, final float y, final boolean queue) {
		set(ClientToServerEnvelope.newBuilder().setIssueDropItemOrder(ClientIssueDropItemOrder.newBuilder()
				.setSessionToken(this.sessionToken).setUnitHandleId(unitHandleId).setAbilityHandleId(abilityHandleId)
				.setOrderId(orderId).setTargetHandleId(targetHandleId).setX(x).setY(y).setQueue(queue)));
	}

	public void issueDropItemAtTargetOrder(final int unitHandleId, final int abilityHandleId, final int orderId,
			final int targetHandleId, final int targetHeroHandleId, final boolean queue) {
		set(ClientToServerEnvelope.newBuilder()
				.setIssueDropItemOnTargetOrder(ClientIssueDropItemOnTargetOrder.newBuilder()
						.setSessionToken(this.sessionToken).setUnitHandleId(unitHandleId)
						.setAbilityHandleId(abilityHandleId).setOrderId(orderId).setTargetHandleId(targetHandleId)
						.setTargetHeroHandleId(targetHeroHandleId).setQueue(queue)));
	}

	public void issueImmediateOrder(final int unitHandleId, final int abilityHandleId, final int orderId,
			final boolean queue) {
		set(ClientToServerEnvelope.newBuilder().setIssueImmediateOrder(ClientIssueImmediateOrder.newBuilder()
				.setSessionToken(this.sessionToken).setUnitHandleId(unitHandleId).setAbilityHandleId(abilityHandleId)
				.setOrderId(orderId).setQueue(queue)));
	}

	public void unitCancelTrainingItem(final int unitHandleId, final int cancelIndex) {
		set(ClientToServerEnvelope.newBuilder().setUnitCancelTraining(ClientUnitCancelTraining.newBuilder()
				.setSessionToken(this.sessionToken).setUnitHandleId(unitHandleId).setCancelIndex(cancelIndex)));
	}

	public void issueGuiPlayerEvent(final int eventId) {
		set(ClientToServerEnvelope.newBuilder().setIssueGuiPlayerEvent(ClientIssueGuiPlayerEvent.newBuilder()
				.setSessionToken(this.sessionToken).setEventId(eventId)));
	}

	public void finishedTurn(final int gameTurnTick) {
		set(ClientToServerEnvelope.newBuilder().setFinishedTurn(ClientFinishedTurn.newBuilder()
				.setSessionToken(this.sessionToken).setGameTurnTick(gameTurnTick)));
	}

	public void framesSkipped(final int skippedCount) {
		set(ClientToServerEnvelope.newBuilder().setFramesSkipped(ClientFramesSkipped.newBuilder()
				.setSessionToken(this.sessionToken).setSkippedCount(skippedCount)));
	}

	public void joinGame() {
		set(ClientToServerEnvelope.newBuilder()
				.setJoinGame(ClientJoinGame.newBuilder().setSessionToken(this.sessionToken)));
	}

	public void send() {
		if (this.pendingEnvelope != null) {
			this.channel.writeAndFlush(new GameOutboundMessage(this.serverAddress, this.pendingEnvelope));
			this.pendingEnvelope = null;
		}
	}
}
