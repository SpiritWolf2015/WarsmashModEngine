package com.etheller.warsmash.networking;
// 职责：对局客户端 parser 的订单分发、协议版本与非 envelope 消息语义测试。

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.InetSocketAddress;
import java.net.SocketAddress;

import com.etheller.warsmash.networking.codec.GameInboundMessage;
import com.etheller.warsmash.networking.codec.GameProtocolVersion;
import com.etheller.warsmash.networking.proto.ServerAcceptJoin;
import com.etheller.warsmash.networking.proto.ServerFinishedTurn;
import com.etheller.warsmash.networking.proto.ServerHeartbeat;
import com.etheller.warsmash.networking.proto.ServerIssueDropItemOnTargetOrder;
import com.etheller.warsmash.networking.proto.ServerIssueDropItemOrder;
import com.etheller.warsmash.networking.proto.ServerIssueGuiPlayerEvent;
import com.etheller.warsmash.networking.proto.ServerIssueImmediateOrder;
import com.etheller.warsmash.networking.proto.ServerIssuePointOrder;
import com.etheller.warsmash.networking.proto.ServerIssueTargetOrder;
import com.etheller.warsmash.networking.proto.ServerStartGame;
import com.etheller.warsmash.networking.proto.ServerToClientEnvelope;
import com.etheller.warsmash.networking.proto.ServerUnitCancelTraining;

import io.netty.channel.embedded.EmbeddedChannel;
import org.junit.jupiter.api.Test;

public class WarsmashClientParserTest {
	private static final SocketAddress SENDER = new InetSocketAddress("127.0.0.1", 23456);

	private static void dispatch(final String name, final String detail, final EmbeddedChannel channel,
			final RecordingServerToClientListener listener, final ServerToClientEnvelope.Builder builder) {
		channel.writeInbound(new GameInboundMessage(SENDER,
				builder.setProtocolVersion(GameProtocolVersion.CURRENT).build()));
		assertEquals(name, listener.getLastEventName());
		assertEquals(detail, listener.getLastDetail());
	}

	@Test
	public void everyServerPayloadIsDispatchedWithItsFields() {
		final RecordingServerToClientListener listener = new RecordingServerToClientListener();
		final EmbeddedChannel channel = new EmbeddedChannel(new WarsmashClientParser(listener));
		dispatch("issueTargetOrder", "1:2:3:4:5:true", channel, listener, ServerToClientEnvelope.newBuilder()
				.setIssueTargetOrder(ServerIssueTargetOrder.newBuilder().setPlayerIndex(1).setUnitHandleId(2)
						.setAbilityHandleId(3).setOrderId(4).setTargetHandleId(5).setQueue(true)));
		dispatch("issuePointOrder", "1:2:3:4:1.5:2.5:false", channel, listener, ServerToClientEnvelope.newBuilder()
				.setIssuePointOrder(ServerIssuePointOrder.newBuilder().setPlayerIndex(1).setUnitHandleId(2)
						.setAbilityHandleId(3).setOrderId(4).setX(1.5f).setY(2.5f)));
		dispatch("issueDropItemAtPointOrder", "1:2:3:4:5:1.5:2.5:true", channel, listener, ServerToClientEnvelope.newBuilder()
				.setIssueDropItemOrder(ServerIssueDropItemOrder.newBuilder().setPlayerIndex(1)
						.setUnitHandleId(2).setAbilityHandleId(3).setOrderId(4).setTargetHandleId(5)
						.setX(1.5f).setY(2.5f).setQueue(true)));
		dispatch("issueDropItemAtTargetOrder", "1:2:3:4:5:6:true", channel, listener, ServerToClientEnvelope.newBuilder()
				.setIssueDropItemOnTargetOrder(ServerIssueDropItemOnTargetOrder.newBuilder().setPlayerIndex(1)
						.setUnitHandleId(2).setAbilityHandleId(3).setOrderId(4).setTargetHandleId(5)
						.setTargetHeroHandleId(6).setQueue(true)));
		dispatch("issueImmediateOrder", "1:2:3:4:true", channel, listener, ServerToClientEnvelope.newBuilder()
				.setIssueImmediateOrder(ServerIssueImmediateOrder.newBuilder().setPlayerIndex(1)
						.setUnitHandleId(2).setAbilityHandleId(3).setOrderId(4).setQueue(true)));
		dispatch("unitCancelTrainingItem", "1:2:3", channel, listener, ServerToClientEnvelope.newBuilder()
				.setUnitCancelTraining(ServerUnitCancelTraining.newBuilder().setPlayerIndex(1)
						.setUnitHandleId(2).setCancelIndex(3)));
		dispatch("issueGuiPlayerEvent", "1:2", channel, listener, ServerToClientEnvelope.newBuilder()
				.setIssueGuiPlayerEvent(ServerIssueGuiPlayerEvent.newBuilder().setPlayerIndex(1)
						.setEventId(2)));
		dispatch("finishedTurn", "7", channel, listener, ServerToClientEnvelope.newBuilder()
				.setFinishedTurn(ServerFinishedTurn.newBuilder().setGameTurnTick(7)));
		dispatch("acceptJoin", "9", channel, listener, ServerToClientEnvelope.newBuilder()
				.setAcceptJoin(ServerAcceptJoin.newBuilder().setPlayerIndex(9)));
		dispatch("startGame", "", channel, listener, ServerToClientEnvelope.newBuilder()
				.setStartGame(ServerStartGame.getDefaultInstance()));
		dispatch("heartbeat", "", channel, listener, ServerToClientEnvelope.newBuilder()
				.setHeartbeat(ServerHeartbeat.getDefaultInstance()));
		assertEquals(11, listener.getEventCount());
		channel.finishAndReleaseAll();
	}

	@Test
	public void wrongEnvelopeVersionMismatchAndEmptyPayloadAreIgnored() {
		final RecordingServerToClientListener listener = new RecordingServerToClientListener();
		final EmbeddedChannel channel = new EmbeddedChannel(new WarsmashClientParser(listener));
		channel.writeInbound(new GameInboundMessage(SENDER, "not an envelope"));
		channel.writeInbound(new GameInboundMessage(SENDER, ServerToClientEnvelope.newBuilder()
				.setProtocolVersion(999).setHeartbeat(ServerHeartbeat.getDefaultInstance()).build()));
		channel.writeInbound(new GameInboundMessage(SENDER, ServerToClientEnvelope.newBuilder()
				.setProtocolVersion(GameProtocolVersion.CURRENT).build()));
		assertEquals(0, listener.getEventCount());
		channel.finishAndReleaseAll();
	}
}
