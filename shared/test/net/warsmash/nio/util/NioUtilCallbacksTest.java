package net.warsmash.nio.util;
// 职责：回调接口与默认异常监听器的可观察行为测试。

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class NioUtilCallbacksTest {

	@Test
	public void callbackAndDisconnectListenerCountInvocations() {
		final RecordingCallback callback = new RecordingCallback();
		final Callback asCallback = callback;
		final DisconnectListener asListener = callback;
		asCallback.call();
		asCallback.call();
		asListener.disconnected();
		assertEquals(2, callback.getCallCount());
		assertEquals(1, callback.getDisconnectCount());
	}

	@Test
	public void defaultExceptionListenerWrapsTheCause() {
		final Exception cause = new Exception("boom");
		Exception captured = null;
		try {
			ExceptionListener.THROW_RUNTIME.caught(cause);
		}
		catch (final RuntimeException exc) {
			captured = (Exception) exc.getCause();
		}
		assertNotNull(captured);
		assertSame(cause, captured);
		assertTrue(ExceptionListener.THROW_RUNTIME instanceof ExceptionListenerAnon201);
	}
}
