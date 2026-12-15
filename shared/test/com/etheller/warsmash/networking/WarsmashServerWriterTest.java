package com.etheller.warsmash.networking;
// 职责：对局服务器写入器的各订单字段、单点发送与全体 fan-out 语义测试。

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.LinkedHashSet;
import java.util.Set;

import com.etheller.warsmash.networking.codec.GameOutboundMessage;
import com.etheller.warsmash.networking.codec.GameProtocolVersion;
import com.etheller.warsmash.networking.proto.ServerToClientEnvelope;

import io.netty.channel.embedded.EmbeddedChannel;
import org.junit.jupiter.api.Test;

public class WarsmashServerWriterTest {
	private static final SocketAddress FIRST = new InetSocketAddress("127.0.0.1", 23456);
	private static final SocketAddress SECOND = new InetSocketAddress("127.0.0.1", 23457);

	private static ServerToClientEnvelope take(final EmbeddedChannel channel, final SocketAddress recipient) {
		final Object outbound = channel.readOutbound();
		assertNotNull(outbound);
		final GameOutboundMessage message = (GameOutboundMessage) outbound;
		assertSame(recipient, message.getRecipient());
		final ServerToClientEnvelope envelope = (ServerToClientEnvelope) message.getEnvelope();
		assertEquals(GameProtocolVersion.CURRENT, envelope.getProtocolVersion());
		return envelope;
	}

	@Test
	public void everyOrderIsEncodedAndSentToOneAddress() {
		final EmbeddedChannel channel = new EmbeddedChannel();
		final WarsmashServerWriter writer = new WarsmashServerWriter(channel, new LinkedHashSet<>());
		writer.issueTargetOrder(1, 2, 3, 4, 5, true);
		writer.send(FIRST);
		final ServerToClientEnvelope target = take(channel, FIRST);
		assertEquals(1, target.getIssueTargetOrder().getPlayerIndex());
		assertEquals(2, target.getIssueTargetOrder().getUnitHandleId());
		assertEquals(5, target.getIssueTargetOrder().getTargetHandleId());
		assertTrue(target.getIssueTargetOrder().getQueue());

		writer.issuePointOrder(6, 7, 8, 9, 1.5f, 2.5f, false);
		writer.send(FIRST);
		final ServerToClientEnvelope point = take(channel, FIRST);
		assertEquals(6, point.getIssuePointOrder().getPlayerIndex());
		assertEquals(1.5f, point.getIssuePointOrder().getX());
		assertEquals(2.5f, point.getIssuePointOrder().getY());

		writer.issueDropItemAtPointOrder(10, 11, 12, 13, 14, 3.5f, 4.5f, true);
		writer.send(FIRST);
		assertEquals(14, take(channel, FIRST).getIssueDropItemOrder().getTargetHandleId());

		writer.issueDropItemAtTargetOrder(15, 16, 17, 18, 19, 20, false);
		writer.send(FIRST);
		assertEquals(20, take(channel, FIRST).getIssueDropItemOnTargetOrder().getTargetHeroHandleId());

		writer.issueImmediateOrder(21, 22, 23, 24, true);
		writer.send(FIRST);
		assertEquals(21, take(channel, FIRST).getIssueImmediateOrder().getPlayerIndex());

		writer.unitCancelTrainingItem(25, 26, 27);
		writer.send(FIRST);
		assertEquals(27, take(channel, FIRST).getUnitCancelTraining().getCancelIndex());

		writer.issueGuiPlayerEvent(28, 29);
		writer.send(FIRST);
		assertEquals(29, take(channel, FIRST).getIssueGuiPlayerEvent().getEventId());

		writer.finishedTurn(30);
		writer.send(FIRST);
		assertEquals(30, take(channel, FIRST).getFinishedTurn().getGameTurnTick());

		writer.heartbeat();
		writer.send(FIRST);
		assertTrue(take(channel, FIRST).hasHeartbeat());

		writer.acceptJoin(31);
		writer.send(FIRST);
		assertEquals(31, take(channel, FIRST).getAcceptJoin().getPlayerIndex());

		writer.startGame();
		writer.send(FIRST);
		assertTrue(take(channel, FIRST).hasStartGame());

		writer.send(FIRST);
		writer.send();
		assertNull(channel.readOutbound());
		channel.finishAndReleaseAll();
	}

	@Test
	public void sendFansOutToEveryKnownAddressOnce() {
		final Set<SocketAddress> addresses = new LinkedHashSet<>();
		addresses.add(FIRST);
		addresses.add(SECOND);
		final EmbeddedChannel channel = new EmbeddedChannel();
		final WarsmashServerWriter writer = new WarsmashServerWriter(channel, addresses);
		writer.finishedTurn(41);
		writer.send();
		assertEquals(41, take(channel, FIRST).getFinishedTurn().getGameTurnTick());
		assertEquals(41, take(channel, SECOND).getFinishedTurn().getGameTurnTick());
		assertNull(channel.readOutbound());
		channel.finishAndReleaseAll();
	}
}
