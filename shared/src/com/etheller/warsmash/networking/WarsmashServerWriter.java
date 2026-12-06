package com.etheller.warsmash.networking;

import java.net.SocketAddress;
import java.util.Set;

import com.etheller.warsmash.networking.codec.GameOutboundMessage;
import com.etheller.warsmash.networking.codec.GameProtocolVersion;
import com.etheller.warsmash.networking.proto.ServerAcceptJoin;
import com.etheller.warsmash.networking.proto.ServerFinishedTurn;
import com.etheller.warsmash.networking.proto.ServerIssueDropItemOnTargetOrder;
import com.etheller.warsmash.networking.proto.ServerIssueDropItemOrder;
import com.etheller.warsmash.networking.proto.ServerIssueGuiPlayerEvent;
import com.etheller.warsmash.networking.proto.ServerIssueImmediateOrder;
import com.etheller.warsmash.networking.proto.ServerIssuePointOrder;
import com.etheller.warsmash.networking.proto.ServerIssueTargetOrder;
import com.etheller.warsmash.networking.proto.ServerStartGame;
import com.etheller.warsmash.networking.proto.ServerToClientEnvelope;
import com.etheller.warsmash.networking.proto.ServerUnitCancelTraining;

import io.netty.channel.Channel;

public class WarsmashServerWriter implements ServerToClientListener {
	private final Channel channel;
	private final Set<SocketAddress> allKnownAddressesToSend;
	private ServerToClientEnvelope pendingEnvelope;

	public WarsmashServerWriter(final Channel channel, final Set<SocketAddress> allKnownAddressesToSend) {
		this.channel = channel;
		this.allKnownAddressesToSend = allKnownAddressesToSend;
	}

	private void set(final ServerToClientEnvelope.Builder builder) {
		this.pendingEnvelope = builder.setProtocolVersion(GameProtocolVersion.CURRENT).build();
	}

	@Override
	public void issueTargetOrder(final int playerIndex, final int unitHandleId, final int abilityHandleId,
			final int orderId, final int targetHandleId, final boolean queue) {
		set(ServerToClientEnvelope.newBuilder().setIssueTargetOrder(ServerIssueTargetOrder.newBuilder()
				.setPlayerIndex(playerIndex).setUnitHandleId(unitHandleId).setAbilityHandleId(abilityHandleId)
				.setOrderId(orderId).setTargetHandleId(targetHandleId).setQueue(queue)));
	}

	@Override
	public void issuePointOrder(final int playerIndex, final int unitHandleId, final int abilityHandleId,
			final int orderId, final float x, final float y, final boolean queue) {
		set(ServerToClientEnvelope.newBuilder().setIssuePointOrder(ServerIssuePointOrder.newBuilder()
				.setPlayerIndex(playerIndex).setUnitHandleId(unitHandleId).setAbilityHandleId(abilityHandleId)
				.setOrderId(orderId).setX(x).setY(y).setQueue(queue)));
	}

	@Override
	public void issueDropItemAtPointOrder(final int playerIndex, final int unitHandleId, final int abilityHandleId,
			final int orderId, final int targetHandleId, final float x, final float y, final boolean queue) {
		set(ServerToClientEnvelope.newBuilder().setIssueDropItemOrder(ServerIssueDropItemOrder.newBuilder()
				.setPlayerIndex(playerIndex).setUnitHandleId(unitHandleId).setAbilityHandleId(abilityHandleId)
				.setOrderId(orderId).setTargetHandleId(targetHandleId).setX(x).setY(y).setQueue(queue)));
	}

	@Override
	public void issueDropItemAtTargetOrder(final int playerIndex, final int unitHandleId, final int abilityHandleId,
			final int orderId, final int targetHandleId, final int targetHeroHandleId, final boolean queue) {
		set(ServerToClientEnvelope.newBuilder()
				.setIssueDropItemOnTargetOrder(ServerIssueDropItemOnTargetOrder.newBuilder()
						.setPlayerIndex(playerIndex).setUnitHandleId(unitHandleId)
						.setAbilityHandleId(abilityHandleId).setOrderId(orderId).setTargetHandleId(targetHandleId)
						.setTargetHeroHandleId(targetHeroHandleId).setQueue(queue)));
	}

	@Override
	public void issueImmediateOrder(final int playerIndex, final int unitHandleId, final int abilityHandleId,
			final int orderId, final boolean queue) {
		set(ServerToClientEnvelope.newBuilder().setIssueImmediateOrder(ServerIssueImmediateOrder.newBuilder()
				.setPlayerIndex(playerIndex).setUnitHandleId(unitHandleId).setAbilityHandleId(abilityHandleId)
				.setOrderId(orderId).setQueue(queue)));
	}

	@Override
	public void unitCancelTrainingItem(final int playerIndex, final int unitHandleId, final int cancelIndex) {
		set(ServerToClientEnvelope.newBuilder().setUnitCancelTraining(ServerUnitCancelTraining.newBuilder()
				.setPlayerIndex(playerIndex).setUnitHandleId(unitHandleId).setCancelIndex(cancelIndex)));
	}

	@Override
	public void issueGuiPlayerEvent(final int playerIndex, final int eventId) {
		set(ServerToClientEnvelope.newBuilder().setIssueGuiPlayerEvent(ServerIssueGuiPlayerEvent.newBuilder()
				.setPlayerIndex(playerIndex).setEventId(eventId)));
	}

	@Override
	public void finishedTurn(final int gameTurnTick) {
		set(ServerToClientEnvelope.newBuilder()
				.setFinishedTurn(ServerFinishedTurn.newBuilder().setGameTurnTick(gameTurnTick)));
	}

	@Override
	public void heartbeat() {
		set(ServerToClientEnvelope.newBuilder().setHeartbeat(
				com.etheller.warsmash.networking.proto.ServerHeartbeat.getDefaultInstance()));
	}

	@Override
	public void acceptJoin(final int playerIndex) {
		set(ServerToClientEnvelope.newBuilder()
				.setAcceptJoin(ServerAcceptJoin.newBuilder().setPlayerIndex(playerIndex)));
	}

	@Override
	public void startGame() {
		set(ServerToClientEnvelope.newBuilder().setStartGame(ServerStartGame.getDefaultInstance()));
	}

	public void send(final SocketAddress sourceAddress) {
		if (this.pendingEnvelope != null) {
			this.channel.writeAndFlush(new GameOutboundMessage(sourceAddress, this.pendingEnvelope));
			this.pendingEnvelope = null;
		}
	}

	public void send() {
		if (this.pendingEnvelope != null) {
			for (final SocketAddress address : this.allKnownAddressesToSend) {
				this.channel.writeAndFlush(new GameOutboundMessage(address, this.pendingEnvelope));
			}
			this.pendingEnvelope = null;
		}
	}
}
