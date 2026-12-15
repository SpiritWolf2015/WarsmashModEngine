package com.etheller.warsmash.networking.uberserver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.etheller.warsmash.networking.uberserver.users.UserImpl;
import com.etheller.warsmash.networking.uberserver.users.UserRanking;
import com.etheller.warsmash.networking.uberserver.users.UserStats;
import net.warsmash.uberserver.PasswordResetFailureReason;
import org.junit.jupiter.api.Test;

// 职责：断言用户值对象的字段往返、变更通知次数、战绩累积与密码重置协作。
public class UserImplTest {
	@Test
	public void settersNotifyOnceEach() {
		final RecordingUserManager manager = new RecordingUserManager();
		final UserImpl user = new UserImpl("alice", "hash-a", 1, "user-hash-a", manager);
		assertEquals(0, manager.getUpdateCount());
		user.setUsername("alice2");
		assertEquals("alice2", user.getUsername());
		assertEquals(1, manager.getUpdateCount());
		user.setPasswordHash("hash-b");
		assertEquals("hash-b", user.getPasswordHash());
		assertEquals(2, manager.getUpdateCount());
		final UserStats stats = new UserStats();
		user.setUserStats(stats);
		assertSame(stats, user.getUserStats());
		assertEquals(3, manager.getUpdateCount());
		final UserRanking ranking = new UserRanking();
		user.setUserRanking(ranking);
		assertSame(ranking, user.getUserRanking());
		assertEquals(4, manager.getUpdateCount());
		user.setLevel(4);
		assertEquals(4, user.getLevel());
		assertEquals(5, manager.getUpdateCount());
		user.addFriend("bob");
		assertEquals("bob", user.getFriendUsernames().get(0));
		assertEquals(1, user.getFriendUsernames().size());
		assertEquals(6, manager.getUpdateCount());
		user.addExperience(10);
		assertEquals(10, user.getExperience());
		assertEquals(7, manager.getUpdateCount());
	}

	@Test
	public void addWinAndLossAccumulateStats() {
		final RecordingUserManager manager = new RecordingUserManager();
		final UserImpl user = new UserImpl("alice", "hash", 1, "user-hash", manager);
		user.addWin(true);
		assertEquals(1, user.getUserStats().getGamesPlayed());
		assertEquals(1, user.getUserStats().getGamesWon());
		assertEquals(0, user.getUserStats().getGamesLost());
		assertEquals(1, user.getUserRanking().getRankedGamesPlayed());
		assertEquals(1, user.getUserRanking().getRankedGamesWon());
		assertEquals(0, user.getUserRanking().getRankedGamesLost());
		assertEquals(225, user.getExperience());
		assertEquals(1, manager.getUpdateCount());
		user.addLoss(false);
		assertEquals(2, user.getUserStats().getGamesPlayed());
		assertEquals(1, user.getUserStats().getGamesWon());
		assertEquals(1, user.getUserStats().getGamesLost());
		assertEquals(1, user.getUserRanking().getRankedGamesPlayed());
		assertEquals(0, user.getUserRanking().getRankedGamesLost());
		assertEquals(350, user.getExperience());
		assertEquals(2, manager.getUpdateCount());
		user.addWin(false);
		assertEquals(2, user.getUserStats().getGamesWon());
		assertEquals(1, user.getUserRanking().getRankedGamesWon());
		assertEquals(575, user.getExperience());
		assertEquals(3, manager.getUpdateCount());
	}

	@Test
	public void addExperienceLevelsUp() {
		final RecordingUserManager manager = new RecordingUserManager();
		final UserImpl user = new UserImpl("alice", "hash", 1, "user-hash", manager);
		assertEquals(1, user.getLevel());
		user.addExperience(39999);
		assertEquals(1, user.getLevel());
		assertEquals(39999, user.getExperience());
		user.addExperience(1);
		assertEquals(2, user.getLevel());
		assertEquals(40000, user.getExperience());
		assertEquals(2, manager.getUpdateCount());
	}

	@Test
	public void resumeTransientFieldsSwitchesListener() {
		final RecordingUserManager first = new RecordingUserManager();
		final RecordingUserManager second = new RecordingUserManager();
		final UserImpl user = new UserImpl("alice", "hash", 1, "user-hash", first);
		user.resumeTransientFields(second);
		user.setUsername("alice2");
		assertEquals(0, first.getUpdateCount());
		assertEquals(1, second.getUpdateCount());
	}

	@Test
	public void managerCreateUserAndPasswordReset() {
		final RecordingUserManager manager = new RecordingUserManager();
		final UserImpl alice = manager.createUser("alice", "pw".toCharArray());
		assertNotNull(alice);
		assertEquals(1, manager.getCreateCallCount());
		assertEquals(1, manager.getUserCount());
		assertEquals(1, alice.getId());
		assertSame(alice, manager.getUserByName("alice"));
		assertEquals(null, manager.createUser("alice", "pw".toCharArray()));
		assertEquals(2, manager.getCreateCallCount());
		assertEquals(1, manager.getUserCount());
		final RecordingPasswordResetListener listener = new RecordingPasswordResetListener();
		manager.passwordReset("alice", "pw".toCharArray(), "new-pw".toCharArray(), listener);
		assertEquals(1, manager.getResetCallCount());
		assertEquals("alice", manager.getLastResetUsername());
		assertEquals(1, listener.getResetOkCount());
		assertEquals(0, listener.getResetFailedCount());
		assertNotEquals("pw", alice.getPasswordHash());
		assertEquals(1, manager.getUpdateCount());
		manager.passwordReset("alice", "bad".toCharArray(), "other".toCharArray(), listener);
		assertEquals(1, listener.getResetFailedCount());
		assertEquals(PasswordResetFailureReason.INVALID_CREDENTIALS, listener.getLastFailureReason());
		manager.passwordReset("unknown", "pw".toCharArray(), "other".toCharArray(), listener);
		assertEquals(2, listener.getResetFailedCount());
		assertEquals(PasswordResetFailureReason.UNKNOWN_USER, listener.getLastFailureReason());
		assertEquals(3, manager.getResetCallCount());
		assertEquals("unknown", manager.getLastResetUsername());
	}
}
