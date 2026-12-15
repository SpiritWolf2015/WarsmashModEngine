package com.etheller.warsmash.networking;
// 职责：对局客户端写入器的各订单字段、会话令牌与发送语义测试。

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.InetSocketAddress;
import java.net.SocketAddress;

import com.etheller.warsmash.networking.codec.GameOutboundMessage;
import com.etheller.warsmash.networking.codec.GameProtocolVersion;
import com.etheller.warsmash.networking.proto.ClientToServerEnvelope;

import io.netty.channel.embedded.EmbeddedChannel;
import org.junit.jupiter.api.Test;

public class WarsmashClientWriterTest {
	private static final SocketAddress SERVER = new InetSocketAddress("127.0.0.1", 6115);

	private static ClientToServerEnvelope take(final WarsmashClientWriter writer,
			final EmbeddedChannel channel) {
		writer.send();
		final Object outbound = channel.readOutbound();
		assertNotNull(outbound);
		final GameOutboundMessage message = (GameOutboundMessage) outbound;
		assertSame(SERVER, message.getRecipient());
		final ClientToServerEnvelope envelope = (ClientToServerEnvelope) message.getEnvelope();
		assertEquals(GameProtocolVersion.CURRENT, envelope.getProtocolVersion());
		return envelope;
	}

	@Test
	public void everyOrderIsEncodedWithTheSessionTokenAndSentOnce() {
		final EmbeddedChannel channel = new EmbeddedChannel();
		final WarsmashClientWriter writer = new WarsmashClientWriter(channel, SERVER, 77L);
		writer.issueTargetOrder(1, 2, 3, 4, true);
		final ClientToServerEnvelope target = take(writer, channel);
		assertEquals(ClientToServerEnvelope.PayloadCase.ISSUE_TARGET_ORDER, target.getPayloadCase());
		assertEquals(77L, target.getIssueTargetOrder().getSessionToken());
		assertEquals(1, target.getIssueTargetOrder().getUnitHandleId());
		assertEquals(2, target.getIssueTargetOrder().getAbilityHandleId());
		assertEquals(3, target.getIssueTargetOrder().getOrderId());
		assertEquals(4, target.getIssueTargetOrder().getTargetHandleId());
		assertTrue(target.getIssueTargetOrder().getQueue());
		assertNull(channel.readOutbound());

		writer.issuePointOrder(5, 6, 7, 1.5f, 2.5f, false);
		final ClientToServerEnvelope point = take(writer, channel);
		assertEquals(5, point.getIssuePointOrder().getUnitHandleId());
		assertEquals(7, point.getIssuePointOrder().getOrderId());
		assertEquals(1.5f, point.getIssuePointOrder().getX());
		assertEquals(2.5f, point.getIssuePointOrder().getY());
		assertFalse(point.getIssuePointOrder().getQueue());

		writer.issueDropItemAtPointOrder(8, 9, 10, 11, 3.5f, 4.5f, true);
		final ClientToServerEnvelope dropPoint = take(writer, channel);
		assertEquals(8, dropPoint.getIssueDropItemOrder().getUnitHandleId());
		assertEquals(11, dropPoint.getIssueDropItemOrder().getTargetHandleId());
		assertEquals(3.5f, dropPoint.getIssueDropItemOrder().getX());
		assertEquals(4.5f, dropPoint.getIssueDropItemOrder().getY());

		writer.issueDropItemAtTargetOrder(12, 13, 14, 15, 16, false);
		final ClientToServerEnvelope dropTarget = take(writer, channel);
		assertEquals(12, dropTarget.getIssueDropItemOnTargetOrder().getUnitHandleId());
		assertEquals(15, dropTarget.getIssueDropItemOnTargetOrder().getTargetHandleId());
		assertEquals(16, dropTarget.getIssueDropItemOnTargetOrder().getTargetHeroHandleId());

		writer.issueImmediateOrder(17, 18, 19, true);
		final ClientToServerEnvelope immediate = take(writer, channel);
		assertEquals(17, immediate.getIssueImmediateOrder().getUnitHandleId());
		assertEquals(19, immediate.getIssueImmediateOrder().getOrderId());
		assertTrue(immediate.getIssueImmediateOrder().getQueue());

		writer.unitCancelTrainingItem(20, 21);
		assertEquals(21, take(writer, channel).getUnitCancelTraining().getCancelIndex());
		writer.issueGuiPlayerEvent(22);
		assertEquals(22, take(writer, channel).getIssueGuiPlayerEvent().getEventId());
		writer.finishedTurn(23);
		assertEquals(23, take(writer, channel).getFinishedTurn().getGameTurnTick());
		writer.framesSkipped(24);
		assertEquals(24, take(writer, channel).getFramesSkipped().getSkippedCount());
		writer.joinGame();
		assertEquals(77L, take(writer, channel).getJoinGame().getSessionToken());
		writer.send();
		assertNull(channel.readOutbound());
		channel.finishAndReleaseAll();
	}
}
