package com.etheller.warsmash.viewer5.handlers.w3x.simulation.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import com.etheller.warsmash.util.War3ID;

import org.junit.jupiter.api.Test;

/** 职责：验证近战 UI 激活接收器的 12 类失败分派、错误文本与音效键契约。 */
public class MeleeUIActivationReceiverContractTest {

	private static Object[] arguments(final Class<?>[] types) {
		final Object[] values = new Object[types.length];
		for (int i = 0; i < types.length; i++) {
			if (types[i] == int.class) {
				values[i] = Integer.valueOf(2);
			} else if (types[i] == float.class) {
				values[i] = Float.valueOf(1f);
			} else if (types[i] == String.class) {
				values[i] = "Nogold";
			} else if (types[i] == War3ID.class) {
				values[i] = War3ID.fromString("hfoo");
			}
		}
		return values;
	}

	private static int invokeCallbacks(final MeleeUIAbilityActivationReceiver receiver, final int expected)
			throws Exception {
		int count = 0;
		final Method[] methods = receiver.getClass().getDeclaredMethods();
		for (int i = 0; i < methods.length; i++) {
			final Method method = methods[i];
			if ((method.getReturnType() != void.class) || method.getName().startsWith("onClick")
					|| method.getName().equals("reset")) {
				continue;
			}
			count++;
			try {
				method.invoke(receiver, arguments(method.getParameterTypes()));
			}
			catch (final InvocationTargetException exception) {
				assertTrue(exception.getCause() instanceof NullPointerException);
			}
		}
		assertEquals(expected, count);
		return count;
	}

	@Test
	public void everyFailureDispatchesPlayerIndexAndErrorKey() throws Exception {
		final FixedCommandErrorListener listener = new FixedCommandErrorListener();
		final FixedUiSoundLookup sounds = new FixedUiSoundLookup();
		final MeleeUIAbilityActivationReceiver receiver = new MeleeUIAbilityActivationReceiver(3, sounds);
		assertSame(receiver, receiver.reset(listener, null, null));
		assertFalse(receiver.isUseOk());
		assertEquals(12, invokeCallbacks(receiver, 12));
		assertEquals(11, listener.messages.size());
		assertEquals(11, listener.players.size());
		assertEquals(11, sounds.keys.size());
		assertEquals(Integer.valueOf(3), listener.players.get(0));
		assertTrue(sounds.keys.contains("Nogold"));
		assertTrue(listener.messages.contains("Cooldown"));
		assertTrue(sounds.keys.contains("Cooldown"));
		receiver.useOk();
		assertTrue(receiver.isUseOk());
		receiver.reset(listener, null, null);
		assertFalse(receiver.isUseOk());
	}

	@Test
	public void onClickUsesTheProvidedListenerBeforeSoundLookup() {
		final FixedCommandErrorListener listener = new FixedCommandErrorListener();
		final FixedUiSoundLookup sounds = new FixedUiSoundLookup();
		final MeleeUIAbilityActivationReceiver receiver = new MeleeUIAbilityActivationReceiver(5, sounds);
		try {
			receiver.onClick(listener, null, null, "Nogold");
		}
		catch (final NullPointerException exception) {
			assertEquals("Nogold", listener.messages.get(0));
			assertEquals(Integer.valueOf(5), listener.players.get(0));
			assertEquals("Nogold", sounds.keys.get(0));
		}
	}
}
