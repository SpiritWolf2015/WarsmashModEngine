package com.etheller.warsmash.networking;
// 职责：对局服务器 parser 的订单分发、发送地址透传与协议版本语义测试。

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.InetSocketAddress;
import java.net.SocketAddress;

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

import io.netty.channel.embedded.EmbeddedChannel;
import org.junit.jupiter.api.Test;

public class WarsmashServerParserTest {
	private static final SocketAddress SENDER = new InetSocketAddress("127.0.0.1", 23456);

	private static void dispatch(final String name, final String detail, final EmbeddedChannel channel,
			final RecordingClientToServerListener listener, final ClientToServerEnvelope.Builder builder) {
		channel.writeInbound(new GameInboundMessage(SENDER,
				builder.setProtocolVersion(GameProtocolVersion.CURRENT).build()));
		assertEquals(name, listener.getLastEventName());
		assertEquals(detail, listener.getLastDetail());
	}

	@Test
	public void everyClientPayloadIsDispatchedWithSenderAndSessionToken() {
		final String sender = SENDER.toString();
		final RecordingClientToServerListener listener = new RecordingClientToServerListener();
		final EmbeddedChannel channel = new EmbeddedChannel(new WarsmashServerParser(listener));
		dispatch("issueTargetOrder", sender + ":77:1:2:3:4:true", channel, listener, ClientToServerEnvelope.newBuilder()
				.setIssueTargetOrder(ClientIssueTargetOrder.newBuilder().setSessionToken(77L)
						.setUnitHandleId(1).setAbilityHandleId(2).setOrderId(3).setTargetHandleId(4)
						.setQueue(true)));
		dispatch("issuePointOrder", sender + ":77:1:2:3:1.5:2.5:false", channel, listener, ClientToServerEnvelope.newBuilder()
				.setIssuePointOrder(ClientIssuePointOrder.newBuilder().setSessionToken(77L)
						.setUnitHandleId(1).setAbilityHandleId(2).setOrderId(3).setX(1.5f).setY(2.5f)));
		dispatch("issueDropItemAtPointOrder", sender + ":77:1:2:3:4:1.5:2.5:true",
				channel, listener, ClientToServerEnvelope.newBuilder()
				.setIssueDropItemOrder(ClientIssueDropItemOrder.newBuilder().setSessionToken(77L)
						.setUnitHandleId(1).setAbilityHandleId(2).setOrderId(3).setTargetHandleId(4)
						.setX(1.5f).setY(2.5f).setQueue(true)));
		dispatch("issueDropItemAtTargetOrder", sender + ":77:1:2:3:4:5:false",
				channel, listener, ClientToServerEnvelope.newBuilder()
				.setIssueDropItemOnTargetOrder(ClientIssueDropItemOnTargetOrder.newBuilder()
						.setSessionToken(77L).setUnitHandleId(1).setAbilityHandleId(2).setOrderId(3)
						.setTargetHandleId(4).setTargetHeroHandleId(5).setQueue(false)));
		dispatch("issueImmediateOrder", sender + ":77:1:2:3:true", channel, listener, ClientToServerEnvelope.newBuilder()
				.setIssueImmediateOrder(ClientIssueImmediateOrder.newBuilder().setSessionToken(77L)
						.setUnitHandleId(1).setAbilityHandleId(2).setOrderId(3).setQueue(true)));
		dispatch("unitCancelTrainingItem", sender + ":77:1:2", channel, listener, ClientToServerEnvelope.newBuilder()
				.setUnitCancelTraining(ClientUnitCancelTraining.newBuilder().setSessionToken(77L)
						.setUnitHandleId(1).setCancelIndex(2)));
		dispatch("issueGuiPlayerEvent", sender + ":77:2", channel, listener, ClientToServerEnvelope.newBuilder()
				.setIssueGuiPlayerEvent(ClientIssueGuiPlayerEvent.newBuilder().setSessionToken(77L)
						.setEventId(2)));
		dispatch("finishedTurn", sender + ":77:6", channel, listener, ClientToServerEnvelope.newBuilder()
				.setFinishedTurn(ClientFinishedTurn.newBuilder().setSessionToken(77L).setGameTurnTick(6)));
		dispatch("joinGame", sender + ":77", channel, listener, ClientToServerEnvelope.newBuilder()
				.setJoinGame(ClientJoinGame.newBuilder().setSessionToken(77L)));
		dispatch("framesSkipped", "77:3", channel, listener, ClientToServerEnvelope.newBuilder()
				.setFramesSkipped(ClientFramesSkipped.newBuilder().setSessionToken(77L).setSkippedCount(3)));
		assertEquals(10, listener.getEventCount());
		channel.finishAndReleaseAll();
	}

	@Test
	public void wrongEnvelopeVersionMismatchAndEmptyPayloadAreIgnored() {
		final RecordingClientToServerListener listener = new RecordingClientToServerListener();
		final EmbeddedChannel channel = new EmbeddedChannel(new WarsmashServerParser(listener));
		channel.writeInbound(new GameInboundMessage(SENDER, "not an envelope"));
		channel.writeInbound(new GameInboundMessage(SENDER, ClientToServerEnvelope.newBuilder()
				.setProtocolVersion(999).setJoinGame(ClientJoinGame.newBuilder().setSessionToken(77L)).build()));
		channel.writeInbound(new GameInboundMessage(SENDER, ClientToServerEnvelope.newBuilder()
				.setProtocolVersion(GameProtocolVersion.CURRENT).build()));
		assertEquals(0, listener.getEventCount());
		channel.finishAndReleaseAll();
	}
}
