package com.etheller.warsmash.networking.uberserver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.etheller.warsmash.networking.uberserver.users.PasswordAuthentication;
import org.junit.jupiter.api.Test;

// 职责：断言密码哈希往返、随机盐、非法 token 与代价校验的等价类。
public class PasswordAuthenticationTest {
	@Test
	public void hashAndAuthenticateRoundTrip() {
		final PasswordAuthentication auth = new PasswordAuthentication(1);
		final String token = auth.hash("pw".toCharArray());
		assertTrue(token.startsWith(PasswordAuthentication.ID + "1$"));
		assertEquals("$31$", PasswordAuthentication.ID);
		assertTrue(PasswordAuthentication.authenticate("pw".toCharArray(), token));
		assertFalse(PasswordAuthentication.authenticate("other".toCharArray(), token));
		assertNotEquals(token, auth.hash("pw".toCharArray()));
		assertTrue(PasswordAuthentication.authenticate("pw".toCharArray(),
				auth.hash("pw".toCharArray())));
	}

	@Test
	public void rejectsMalformedToken() {
		try {
			PasswordAuthentication.authenticate("pw".toCharArray(), "not-a-token");
			fail("malformed token must be rejected");
		}
		catch (final IllegalArgumentException expected) {
			assertEquals("Invalid token format", expected.getMessage());
		}
		try {
			PasswordAuthentication.authenticate("pw".toCharArray(), "$31$1$short");
			fail("short token must be rejected");
		}
		catch (final IllegalArgumentException expected) {
			assertEquals("Invalid token format", expected.getMessage());
		}
	}

	@Test
	public void rejectsInvalidCost() {
		try {
			new PasswordAuthentication(32);
			fail("cost above 30 must be rejected");
		}
		catch (final IllegalArgumentException expected) {
			assertEquals("cost: 32", expected.getMessage());
		}
		try {
			new PasswordAuthentication(-1);
			fail("negative cost must be rejected");
		}
		catch (final IllegalArgumentException expected) {
			assertEquals("cost: -1", expected.getMessage());
		}
	}

	@Test
	public void deprecatedOverloadsRoundTrip() {
		final PasswordAuthentication auth = new PasswordAuthentication(0);
		final String token = auth.hash("pw");
		assertTrue(auth.authenticate("pw", token));
		assertFalse(auth.authenticate("other", token));
		assertEquals(16, PasswordAuthentication.DEFAULT_COST);
	}
}
