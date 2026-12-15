package com.etheller.warsmash.networking.uberserver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.CRC32C;

import com.etheller.warsmash.networking.codec.GameProtocolVersion;
import com.etheller.warsmash.networking.proto.lobby.LobbyServerToClientEnvelope;
import io.netty.channel.embedded.EmbeddedChannel;
import net.warsmash.uberserver.GamingNetwork;
import net.warsmash.uberserver.HostedGameVisibility;
import net.warsmash.uberserver.LobbyGameSpeed;
import net.warsmash.uberserver.ServerErrorMessageType;
import org.junit.jupiter.api.Test;

// 职责：断言地图上传、完成、请求、订阅与失败分支的 tracker 事件和 envelope。
public class ServerMapFlowTest {
	private GamingNetworkServerBusinessLogicImpl newLogic(final RecordingUserManager manager,
			final RecordingServerTracker tracker) {
		final Set<AcceptedGameListKey> acceptedGames = new HashSet<>();
		acceptedGames.add(new AcceptedGameListKey(GamingNetwork.GAME_ID_BASE, GamingNetwork.GAME_VERSION_DATA));
		return new GamingNetworkServerBusinessLogicImpl(acceptedGames, manager, "welcome", tracker);
	}

	private long login(final GamingNetworkServerBusinessLogicImpl logic, final RecordingServerTracker tracker,
			final RecordingClientConnectionContext context) {
		logic.createAccount("alice", "pw".toCharArray(), context);
		context.getEvents().clear();
		logic.login("alice", "pw".toCharArray(), context);
		tracker.getEvents().clear();
		return context.getSessionToken();
	}

	private LobbyServerToClientEnvelope next(final EmbeddedChannel channel) {
		final LobbyServerToClientEnvelope envelope = channel.readOutbound();
		assertNotNull(envelope);
		assertEquals(GameProtocolVersion.CURRENT, envelope.getProtocolVersion());
		return envelope;
	}

	private void skipLobbyEnvelopes(final EmbeddedChannel channel, final int count) {
		for (int index = 0; index < count; index++) {
			next(channel);
		}
	}

	private long createGame(final GamingNetworkServerBusinessLogicImpl logic, final long token,
			final long checksum, final GamingNetworkServerToClientWriter writer) {
		logic.createGame(token, "game", "map.w3x", 2, LobbyGameSpeed.NORMAL, HostedGameVisibility.PUBLIC,
				checksum, writer);
		return token;
	}

	@Test
	public void mapOperationsFailWithoutGame() {
		final RecordingUserManager manager = new RecordingUserManager();
		final RecordingServerTracker tracker = new RecordingServerTracker();
		final GamingNetworkServerBusinessLogicImpl logic = newLogic(manager, tracker);
		final RecordingClientConnectionContext context = new RecordingClientConnectionContext("addr-1");
		final long token = login(logic, tracker, context);
		final EmbeddedChannel channel = new EmbeddedChannel();
		final GamingNetworkServerToClientWriter writer = new GamingNetworkServerToClientWriter(channel);
		logic.uploadMapData(token, 0, ByteBuffer.wrap(new byte[] { 1 }), writer);
		final LobbyServerToClientEnvelope upload = next(channel);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.SERVER_ERROR_MESSAGE, upload.getPayloadCase());
		assertEquals(ServerErrorMessageType.ERROR_HANDLING_REQUEST.ordinal(),
				upload.getServerErrorMessage().getMessageTypeValue());
		assertEquals("updateMapFailedNoGame(" + writer.getAddressString() + ",alice)",
				tracker.getEvents().get(0));
		logic.mapDone(token, 1, writer);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.SERVER_ERROR_MESSAGE, next(channel).getPayloadCase());
		assertEquals("mapDoneFailedNoGame(" + writer.getAddressString() + ",alice)",
				tracker.getEvents().get(1));
		logic.requestMap(token, writer);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.SERVER_ERROR_MESSAGE, next(channel).getPayloadCase());
		assertEquals("requestMapFailedNoGame(" + writer.getAddressString() + ",alice)",
				tracker.getEvents().get(2));
		channel.finishAndReleaseAll();
	}

	@Test
	public void badSessionOnMapOperations() {
		final RecordingUserManager manager = new RecordingUserManager();
		final RecordingServerTracker tracker = new RecordingServerTracker();
		final GamingNetworkServerBusinessLogicImpl logic = newLogic(manager, tracker);
		final EmbeddedChannel channel = new EmbeddedChannel();
		final GamingNetworkServerToClientWriter writer = new GamingNetworkServerToClientWriter(channel);
		logic.uploadMapData(99L, 0, ByteBuffer.wrap(new byte[] { 1 }), writer);
		logic.mapDone(99L, 1, writer);
		logic.requestMap(99L, writer);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.BAD_SESSION, next(channel).getPayloadCase());
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.BAD_SESSION, next(channel).getPayloadCase());
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.BAD_SESSION, next(channel).getPayloadCase());
		final String badSessionEvent = "badSession(" + writer.getAddressString() + ")";
		assertEquals(Arrays.asList(badSessionEvent, badSessionEvent, badSessionEvent), tracker.getEvents());
		channel.finishAndReleaseAll();
	}

	@Test
	public void subscribesForMapWhenNotLoaded() {
		final RecordingUserManager manager = new RecordingUserManager();
		final RecordingServerTracker tracker = new RecordingServerTracker();
		final GamingNetworkServerBusinessLogicImpl logic = newLogic(manager, tracker);
		final RecordingClientConnectionContext context = new RecordingClientConnectionContext("addr-1");
		final long token = login(logic, tracker, context);
		final EmbeddedChannel channel = new EmbeddedChannel();
		final GamingNetworkServerToClientWriter writer = new GamingNetworkServerToClientWriter(channel);
		createGame(logic, token, 0L, writer);
		skipLobbyEnvelopes(channel, 6);
		logic.requestMap(token, writer);
		assertNull(channel.readOutbound());
		assertTrue(tracker.getEvents().contains("subscribedForMap(" + writer.getAddressString() + ",alice)"));
		logic.leaveGame(token, writer);
		channel.finishAndReleaseAll();
	}

	@Test
	public void uploadMapDoneAndRequestMapSucceeds() {
		final byte[] payload = new byte[] { 3, 1, 4, 1, 5, 9, 2, 6 };
		final CRC32C crc = new CRC32C();
		crc.update(payload);
		final RecordingUserManager manager = new RecordingUserManager();
		final RecordingServerTracker tracker = new RecordingServerTracker();
		final GamingNetworkServerBusinessLogicImpl logic = newLogic(manager, tracker);
		final RecordingClientConnectionContext context = new RecordingClientConnectionContext("addr-1");
		final long token = login(logic, tracker, context);
		final EmbeddedChannel channel = new EmbeddedChannel();
		final GamingNetworkServerToClientWriter writer = new GamingNetworkServerToClientWriter(channel);
		createGame(logic, token, crc.getValue(), writer);
		skipLobbyEnvelopes(channel, 6);
		logic.uploadMapData(token, 0, ByteBuffer.wrap(payload), writer);
		assertNull(channel.readOutbound());
		assertTrue(tracker.getEvents().contains("writeMap(" + writer.getAddressString() + ",alice)"));
		logic.mapDone(token, 1, writer);
		assertNull(channel.readOutbound());
		assertTrue(tracker.getEvents().contains("uploadMapSucceeded(" + writer.getAddressString()
				+ ",alice)"));
		logic.requestMap(token, writer);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.BEGIN_SEND_MAP, next(channel).getPayloadCase());
		final LobbyServerToClientEnvelope data = next(channel);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.SEND_MAP_DATA, data.getPayloadCase());
		assertEquals(0, data.getSendMapData().getSequenceNumber());
		assertEquals(payload.length, data.getSendMapData().getData().size());
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.END_SEND_MAP, next(channel).getPayloadCase());
		skipLobbyEnvelopes(channel, 3);
		assertNull(channel.readOutbound());
		assertTrue(tracker.getEvents().contains("sentMap(" + writer.getAddressString() + ",alice)"));
		logic.leaveGame(token, writer);
		channel.finishAndReleaseAll();
	}

	@Test
	public void mapDoneWithWrongChecksumClosesGame() {
		final byte[] payload = new byte[] { 7, 7, 7 };
		final RecordingUserManager manager = new RecordingUserManager();
		final RecordingServerTracker tracker = new RecordingServerTracker();
		final GamingNetworkServerBusinessLogicImpl logic = newLogic(manager, tracker);
		final RecordingClientConnectionContext context = new RecordingClientConnectionContext("addr-1");
		final long token = login(logic, tracker, context);
		final EmbeddedChannel channel = new EmbeddedChannel();
		final GamingNetworkServerToClientWriter writer = new GamingNetworkServerToClientWriter(channel);
		createGame(logic, token, 999L, writer);
		skipLobbyEnvelopes(channel, 6);
		logic.uploadMapData(token, 0, ByteBuffer.wrap(payload), writer);
		logic.mapDone(token, 1, writer);
		final LobbyServerToClientEnvelope joined = next(channel);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.JOINED_CHANNEL, joined.getPayloadCase());
		assertEquals("Default Channel", joined.getJoinedChannel().getChannelName());
		final LobbyServerToClientEnvelope error = next(channel);
		assertEquals(LobbyServerToClientEnvelope.PayloadCase.SERVER_ERROR_MESSAGE, error.getPayloadCase());
		assertEquals(ServerErrorMessageType.UPLOAD_MAP_FAILED.ordinal(),
				error.getServerErrorMessage().getMessageTypeValue());
		assertTrue(tracker.getEvents().contains("uploadMapFailed(" + writer.getAddressString() + ",alice)"));
		assertTrue(tracker.getEvents().contains("joinedChannel(" + writer.getAddressString()
				+ ",alice,Default Channel)"));
		channel.finishAndReleaseAll();
	}
}
