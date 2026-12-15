package com.etheller.warsmash.networking.uberserver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.nio.ByteBuffer;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.zip.CRC32C;

import com.etheller.warsmash.networking.uberserver.users.UserImpl;
import net.warsmash.map.NetMapDownloader;
import net.warsmash.uberserver.ChannelServerMessageType;
import net.warsmash.uberserver.HostedGameVisibility;
import net.warsmash.uberserver.LobbyGameSpeed;
import net.warsmash.uberserver.LobbyPlayerType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

// 职责：断言游戏槽位分配、大厅重发、消息 fan-out 与地图写读路径。
public class HostedGameTest {
	private SessionImpl newSession(final RecordingUserManager manager, final String username,
			final RecordingClientConnectionContext context) {
		final UserImpl user = manager.createUser(username, "pw".toCharArray());
		return new SessionImpl(user, 1000L, 1L, context);
	}

	private HostedGame newGame(final UserImpl host, final long checksum) {
		return new HostedGame(host, "game", "map.w3x", 4, LobbyGameSpeed.NORMAL,
				HostedGameVisibility.PUBLIC, checksum);
	}

	private void clear(final RecordingClientConnectionContext context) {
		context.getEvents().clear();
	}

	@Test
	public void slotAllocationAndRemoval() {
		final RecordingUserManager manager = new RecordingUserManager();
		final RecordingClientConnectionContext aliceContext = new RecordingClientConnectionContext("addr-1");
		final RecordingClientConnectionContext bobContext = new RecordingClientConnectionContext("addr-2");
		final UserImpl aliceUser = manager.createUser("alice", "pw".toCharArray());
		final SessionImpl alice = new SessionImpl(aliceUser, 1000L, 1L, aliceContext);
		final SessionImpl bob = newSession(manager, "bob", bobContext);
		final HostedGame game = newGame(aliceUser, 0L);
		assertEquals("game", game.getGameName());
		assertEquals("map.w3x", game.mapName);
		assertEquals(4, game.getTotalSlots());
		assertEquals(4, game.userSessionSlots.length);
		assertEquals(4, game.userSessionSlotsGameData.length);
		assertEquals(0, game.getUsedSlots());
		assertTrue(game.isEmpty());
		assertEquals(0, game.addUser(alice));
		assertEquals(1, game.addUser(bob));
		assertEquals(2, game.getUsedSlots());
		assertFalse(game.isEmpty());
		clear(aliceContext);
		clear(bobContext);
		game.removeUser(alice);
		assertEquals(1, game.getUsedSlots());
		assertEquals(LobbyPlayerType.OPEN, game.userSessionSlotsGameData[0].type);
		assertNull(game.userSessionSlots[0]);
		assertEquals(Arrays.asList("gameLobbySlotSetPlayerType(0,OPEN)"), bobContext.getEvents());
		assertEquals(0, aliceContext.getEvents().size());
	}

	@Test
	public void setPlayerSlotTypeRaceAndCanSetRace() {
		final RecordingUserManager manager = new RecordingUserManager();
		final RecordingClientConnectionContext aliceContext = new RecordingClientConnectionContext("addr-1");
		final UserImpl aliceUser = manager.createUser("alice", "pw".toCharArray());
		final SessionImpl alice = new SessionImpl(aliceUser, 1000L, 1L, aliceContext);
		final HostedGame game = newGame(aliceUser, 0L);
		game.addUser(alice);
		clear(aliceContext);
		assertTrue(game.canSetRace(alice, 0));
		assertTrue(game.canSetRace(alice, 1));
		assertFalse(game.canSetRace(newSession(manager, "bob", new RecordingClientConnectionContext("addr-2")), 0));
		game.setPlayerSlotType(1, LobbyPlayerType.CLOSED);
		assertEquals(LobbyPlayerType.CLOSED, game.userSessionSlotsGameData[1].type);
		assertEquals(Arrays.asList("gameLobbySlotSetPlayerType(1,CLOSED)"), aliceContext.getEvents());
		game.setPlayerSlotType(1, LobbyPlayerType.USER);
		assertEquals(LobbyPlayerType.CLOSED, game.userSessionSlotsGameData[1].type);
		clear(aliceContext);
		game.setPlayerRace(2, 3);
		assertEquals(3, game.userSessionSlotsGameData[2].raceItemIndex);
		assertEquals(Arrays.asList("gameLobbySlotSetPlayerRace(2,3)"), aliceContext.getEvents());
		clear(aliceContext);
		game.resendLobby(aliceContext);
		final String typeZero = "gameLobbySlotSetPlayerType(0,USER)";
		final String playerZero = "gameLobbySlotSetPlayer(0,alice)";
		final String typeOne = "gameLobbySlotSetPlayerType(1,CLOSED)";
		final String typeTwo = "gameLobbySlotSetPlayerType(2,OPEN)";
		final String raceTwo = "gameLobbySlotSetPlayerRace(2,3)";
		final String typeThree = "gameLobbySlotSetPlayerType(3,OPEN)";
		assertEquals(Arrays.asList(typeZero, playerZero, typeOne, typeTwo, raceTwo, typeThree),
				aliceContext.getEvents());
	}

	@Test
	public void setPlayerSlotMovesUser() {
		final RecordingUserManager manager = new RecordingUserManager();
		final RecordingClientConnectionContext aliceContext = new RecordingClientConnectionContext("addr-1");
		final RecordingClientConnectionContext bobContext = new RecordingClientConnectionContext("addr-2");
		final UserImpl aliceUser = manager.createUser("alice", "pw".toCharArray());
		final SessionImpl alice = new SessionImpl(aliceUser, 1000L, 1L, aliceContext);
		final SessionImpl bob = newSession(manager, "bob", bobContext);
		final HostedGame game = newGame(aliceUser, 0L);
		game.addUser(alice);
		game.addUser(bob);
		clear(aliceContext);
		clear(bobContext);
		game.setPlayerSlot(alice, 2);
		assertNull(game.userSessionSlots[0]);
		assertSame(alice, game.userSessionSlots[2]);
		assertEquals(LobbyPlayerType.OPEN, game.userSessionSlotsGameData[0].type);
		assertEquals(LobbyPlayerType.USER, game.userSessionSlotsGameData[2].type);
		assertEquals(2, game.getUsedSlots());
		final String openZero = "gameLobbySlotSetPlayerType(0,OPEN)";
		final String userTwo = "gameLobbySlotSetPlayerType(2,USER)";
		final String playerTwo = "gameLobbySlotSetPlayer(2,alice)";
		assertEquals(Arrays.asList(openZero, userTwo, playerTwo), aliceContext.getEvents());
		assertEquals(Arrays.asList(openZero, userTwo, playerTwo), bobContext.getEvents());
	}

	@Test
	public void lobbyResendAndMessageFanOut() {
		final RecordingUserManager manager = new RecordingUserManager();
		final RecordingClientConnectionContext aliceContext = new RecordingClientConnectionContext("addr-1");
		final RecordingClientConnectionContext bobContext = new RecordingClientConnectionContext("addr-2");
		final UserImpl aliceUser = manager.createUser("alice", "pw".toCharArray());
		final SessionImpl alice = new SessionImpl(aliceUser, 1000L, 1L, aliceContext);
		final SessionImpl bob = newSession(manager, "bob", bobContext);
		final HostedGame game = newGame(aliceUser, 0L);
		game.addUser(alice);
		game.addUser(bob);
		clear(aliceContext);
		clear(bobContext);
		game.sendMessage("alice", "hello");
		assertEquals(Arrays.asList("channelMessage(alice,hello)"), aliceContext.getEvents());
		assertEquals(Arrays.asList("channelMessage(alice,hello)"), bobContext.getEvents());
		clear(aliceContext);
		clear(bobContext);
		game.sendEmote("bob", "waves");
		assertEquals(Arrays.asList("channelEmote(bob,waves)"), aliceContext.getEvents());
		assertEquals(Arrays.asList("channelEmote(bob,waves)"), bobContext.getEvents());
		clear(aliceContext);
		clear(bobContext);
		game.sendServerMessage("alice", ChannelServerMessageType.JOIN_GAME);
		assertEquals(Arrays.asList("channelServerMessage(alice,JOIN_GAME)"), aliceContext.getEvents());
		assertEquals(Arrays.asList("channelServerMessage(alice,JOIN_GAME)"), bobContext.getEvents());
	}

	@Test
	public void mapWriteReadDoneAndSendMap(@TempDir final Path tempDir) {
		final byte[] payload = new byte[] { 1, 2, 3, 4, 5, 6, 7, 8 };
		final CRC32C crc = new CRC32C();
		crc.update(payload);
		final RecordingUserManager manager = new RecordingUserManager();
		final RecordingClientConnectionContext context = new RecordingClientConnectionContext("addr-1");
		final UserImpl aliceUser = manager.createUser("alice", "pw".toCharArray());
		final SessionImpl alice = new SessionImpl(aliceUser, 1000L, 1L, context);
		final HostedGame game = newGame(aliceUser, crc.getValue());
		final File mapFile = tempDir.resolve("map.dat").toFile();
		game.mapFile = mapFile;
		game.mapDownloader = new NetMapDownloader(mapFile);
		assertFalse(game.isMapFullyLoaded());
		game.addUser(alice);
		clear(context);
		game.writeMap(alice.getToken(), 0, ByteBuffer.wrap(payload));
		assertTrue(mapFile.exists());
		assertEquals(payload.length, mapFile.length());
		assertTrue(game.mapDone(alice.getToken(), 1));
		assertTrue(game.isMapFullyLoaded());
		game.sendMap(context);
		final String mapDataEvent = "sendMapData(0," + payload.length + ")";
		assertEquals(Arrays.asList("beginSendMap()", mapDataEvent, "endSendMap(1)"), context.getEvents());
		assertEquals(0, context.getMapDataSequenceNumber());
		assertEquals(payload.length, context.getMapDataLength());
		clear(context);
		game.addPlayerAwaitingMap(alice);
		assertEquals(1, game.userSessionsAwaitingMap.size());
		game.sendMapToAwaitingUsers();
		assertTrue(game.userSessionsAwaitingMap.isEmpty());
		assertEquals("beginSendMap()", context.getEvents().get(0));
		assertTrue(context.getEvents().contains("gameLobbySlotSetPlayerType(0,USER)"));
		game.onCloseGame();
		assertFalse(mapFile.exists());
	}

	@Test
	public void mapDoneRejectsWrongChecksum(@TempDir final Path tempDir) {
		final byte[] payload = new byte[] { 9, 8, 7 };
		final RecordingUserManager manager = new RecordingUserManager();
		final UserImpl aliceUser = manager.createUser("alice", "pw".toCharArray());
		final HostedGame game = newGame(aliceUser, 123456L);
		final File mapFile = tempDir.resolve("map.dat").toFile();
		game.mapFile = mapFile;
		game.mapDownloader = new NetMapDownloader(mapFile);
		game.writeMap(1L, 0, ByteBuffer.wrap(payload));
		assertFalse(game.mapDone(1L, 1));
		assertFalse(game.isMapFullyLoaded());
		game.onCloseGame();
		assertFalse(mapFile.exists());
	}
}
