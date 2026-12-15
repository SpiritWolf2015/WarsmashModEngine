package com.etheller.warsmash.networking.uberserver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etheller.warsmash.networking.uberserver.users.User;
import com.etheller.warsmash.networking.uberserver.users.UserImpl;
import com.etheller.warsmash.networking.uberserver.users.UserRank;
import com.etheller.warsmash.networking.uberserver.users.UserRanking;
import com.etheller.warsmash.networking.uberserver.users.UserStats;
import net.warsmash.uberserver.LobbyPlayerType;
import org.junit.jupiter.api.Test;

// 职责：断言大厅值对象的相等性、字段往返、会话 token 与枚举等价类。
public class ServerValueObjectsTest {
	@Test
	public void acceptedGameListKeyEqualityAndText() {
		final AcceptedGameListKey key = new AcceptedGameListKey("WAR3", 102202);
		final AcceptedGameListKey same = new AcceptedGameListKey("WAR3", 102202);
		final AcceptedGameListKey otherVersion = new AcceptedGameListKey("WAR3", 1);
		final AcceptedGameListKey otherGame = new AcceptedGameListKey("W3XP", 102202);
		assertEquals("WAR3", key.getGameId());
		assertEquals(102202, key.getVersion());
		assertEquals(key, key);
		assertEquals(key, same);
		assertEquals(key.hashCode(), same.hashCode());
		assertNotEquals(key, otherVersion);
		assertNotEquals(key, otherGame);
		assertNotEquals(key, null);
		assertNotEquals(key, "WAR3");
		assertEquals("AcceptedGameListKey{gameId='WAR3', version=102202}", key.toString());
		assertFalse(key.toString().contains("W3XP"));
		assertNotEquals(key.hashCode(), otherVersion.hashCode());
	}

	@Test
	public void acceptedGameListKeyHandlesNullGameId() {
		final AcceptedGameListKey nullId = new AcceptedGameListKey(null, 7);
		final AcceptedGameListKey otherNullId = new AcceptedGameListKey(null, 7);
		assertEquals(nullId, otherNullId);
		assertEquals(nullId.hashCode(), otherNullId.hashCode());
		assertEquals(null, nullId.getGameId());
		assertEquals(7, nullId.getVersion());
		assertNotEquals(nullId, new AcceptedGameListKey("WAR3", 7));
	}

	@Test
	public void sessionImplFieldsAndToken() {
		final RecordingUserManager manager = new RecordingUserManager();
		final User user = manager.createUser("alice", "pw".toCharArray());
		final RecordingClientConnectionContext first = new RecordingClientConnectionContext("addr-1");
		final RecordingClientConnectionContext second = new RecordingClientConnectionContext("addr-2");
		final long timestamp = 123456789L;
		final long secretKey = 0x1234L;
		final SessionImpl session = new SessionImpl(user, timestamp, secretKey, first);
		assertSame(user, session.getUser());
		assertSame(first, session.mostRecentConnectionContext);
		assertEquals(timestamp, session.getTimestamp());
		assertEquals(timestamp, session.getLastActiveTime());
		assertEquals(timestamp & 0xFFFFFFFFL, session.getToken() & 0xFFFFFFFFL);
		final long high = (session.getToken() & 0xFFFFFFFF00000000L) >>> 32;
		assertEquals((secretKey + "alice".hashCode()) & 0xFFFFFFFFL, high & 0xFFFFFFFFL);
		assertEquals(session.getToken(), session.getToken());
		session.notifyUsed(second);
		assertSame(second, session.mostRecentConnectionContext);
		assertTrue(session.getLastActiveTime() >= timestamp);
		assertEquals(session.getToken(), session.getToken());
	}

	@Test
	public void hostedGamePlayerDataDefaults() {
		final HostedGamePlayerData data = new HostedGamePlayerData();
		assertEquals(LobbyPlayerType.OPEN, data.type);
		assertEquals(-1, data.raceItemIndex);
		data.type = LobbyPlayerType.COMPUTER_NEWBIE;
		data.raceItemIndex = 3;
		assertEquals(LobbyPlayerType.COMPUTER_NEWBIE, data.type);
		assertEquals(3, data.raceItemIndex);
	}

	@Test
	public void failureAndRankEnums() {
		assertEquals(4, LobbyActionFailureReason.values().length);
		assertEquals(LobbyActionFailureReason.NOT_HOST, LobbyActionFailureReason.valueOf("NOT_HOST"));
		assertEquals(LobbyActionFailureReason.NO_SESSION_GAME, LobbyActionFailureReason.values()[2]);
		assertEquals(6, UserRank.values().length);
		assertEquals(UserRank.BRONZE, UserRank.valueOf("BRONZE"));
		assertEquals(UserRank.BEST, UserRank.values()[5]);
	}

	@Test
	public void userStatsAndRankingFieldRoundTrip() {
		final UserStats stats = new UserStats();
		assertEquals(0, stats.getGamesPlayed());
		assertEquals(0, stats.getGamesWon());
		assertEquals(0, stats.getGamesLost());
		stats.setGamesPlayed(9);
		stats.setGamesWon(5);
		stats.setGamesLost(4);
		assertEquals(9, stats.getGamesPlayed());
		assertEquals(5, stats.getGamesWon());
		assertEquals(4, stats.getGamesLost());
		final UserRanking ranking = new UserRanking();
		assertEquals(0, ranking.getRankedGamesWon());
		assertEquals(0, ranking.getRankedGamesLost());
		assertEquals(0, ranking.getRankedGamesPlayed());
		ranking.setRankedGamesWon(3);
		ranking.setRankedGamesLost(2);
		ranking.setRankedGamesPlayed(5);
		assertEquals(3, ranking.getRankedGamesWon());
		assertEquals(2, ranking.getRankedGamesLost());
		assertEquals(5, ranking.getRankedGamesPlayed());
	}

	@Test
	public void userImplConstructedFields() {
		final RecordingUserManager manager = new RecordingUserManager();
		final UserImpl user = new UserImpl("bob", "stored-hash", 7, "user-hash", manager);
		assertEquals("bob", user.getUsername());
		assertEquals("stored-hash", user.getPasswordHash());
		assertEquals(7, user.getId());
		assertEquals("user-hash", user.getHash());
		assertEquals(1, user.getLevel());
		assertEquals(0, user.getExperience());
		assertTrue(user.getFriendUsernames().isEmpty());
		assertEquals(0, manager.getUpdateCount());
	}
}
