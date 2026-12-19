package com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.build;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import org.junit.jupiter.api.Test;

/** 职责：按公开 accept 重载逐个核对两个建造能力禁用访问器的空能力契约。 */
public class BuildAbilityVisitorDispatchContractTest {

	private static int invokeAccepts(final Object visitor, final int expectedCount) throws Exception {
		int count = 0;
		int failures = 0;
		final Method[] methods = visitor.getClass().getDeclaredMethods();
		for (int i = 0; i < methods.length; i++) {
			final Method method = methods[i];
			if (!method.getName().equals("accept") || (method.getParameterCount() != 1) || method.isBridge()) {
				continue;
			}
			count++;
			try {
				assertNull(method.invoke(visitor, new Object[] { null }));
			}
			catch (final InvocationTargetException exception) {
				assertTrue(exception.getCause() instanceof NullPointerException, method.getName());
				failures++;
			}
		}
		assertEquals(expectedCount, count);
		return failures;
	}

	@Test
	public void upgradingVisitorRejectsNullAbilities() throws Exception {
		assertTrue(invokeAccepts(AbilityDisableWhileUpgradingVisitor.INSTANCE, 26) >= 20);
	}

	@Test
	public void constructionVisitorRejectsNullAbilities() throws Exception {
		assertTrue(invokeAccepts(AbilityDisableWhileUnderConstructionVisitor.INSTANCE, 26) >= 20);
	}
}
