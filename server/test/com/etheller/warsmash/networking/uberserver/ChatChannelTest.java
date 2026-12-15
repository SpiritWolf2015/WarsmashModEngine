package com.etheller.warsmash.networking.uberserver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;

import com.etheller.warsmash.networking.uberserver.users.UserImpl;
import org.junit.jupiter.api.Test;

// 职责：断言聊天频道的成员管理与消息、表情 fan-out 语义。
public class ChatChannelTest {
	private SessionImpl newSession(final RecordingUserManager manager, final String username,
			final RecordingClientConnectionContext context) {
		final UserImpl user = manager.createUser(username, "pw".toCharArray());
		return new SessionImpl(user, 1000L, 1L, context);
	}

	@Test
	public void addRemoveAndFanOut() {
		final RecordingUserManager manager = new RecordingUserManager();
		final RecordingClientConnectionContext aliceContext = new RecordingClientConnectionContext("addr-1");
		final RecordingClientConnectionContext bobContext = new RecordingClientConnectionContext("addr-2");
		final SessionImpl alice = newSession(manager, "alice", aliceContext);
		final SessionImpl bob = newSession(manager, "bob", bobContext);
		final ChatChannel channel = new ChatChannel("General");
		assertEquals("General", channel.channelName);
		assertTrue(channel.isEmpty());
		channel.addUser(alice);
		channel.addUser(bob);
		assertFalse(channel.isEmpty());
		assertEquals(2, channel.userSessions.size());
		channel.sendMessage("alice", "hello");
		assertEquals(Arrays.asList("channelMessage(alice,hello)"), aliceContext.getEvents());
		assertEquals(Arrays.asList("channelMessage(alice,hello)"), bobContext.getEvents());
		aliceContext.getEvents().clear();
		bobContext.getEvents().clear();
		channel.sendEmote("bob", "waves");
		assertEquals(Arrays.asList("channelEmote(bob,waves)"), aliceContext.getEvents());
		assertEquals(Arrays.asList("channelEmote(bob,waves)"), bobContext.getEvents());
		channel.removeUser(bob);
		assertFalse(channel.isEmpty());
		assertEquals(1, channel.userSessions.size());
		aliceContext.getEvents().clear();
		channel.sendMessage("alice", "solo");
		assertEquals(Arrays.asList("channelMessage(alice,solo)"), aliceContext.getEvents());
		assertEquals(Arrays.asList("channelEmote(bob,waves)"), bobContext.getEvents());
		channel.removeUser(alice);
		assertTrue(channel.isEmpty());
		assertEquals(0, channel.userSessions.size());
	}
}
