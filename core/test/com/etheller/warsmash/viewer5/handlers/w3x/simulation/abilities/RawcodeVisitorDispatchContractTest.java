package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.ability.GetABAbilityByRawcodeVisitor;

import org.junit.jupiter.api.Test;

/** 职责：按公开 accept 重载逐个核对两个 rawcode 访问器的空返回与非空能力对象契约。 */
public class RawcodeVisitorDispatchContractTest {

	private static int invokeAccepts(final Object visitor, final int expectedCount) throws Exception {
		int count = 0;
		int nullReturns = 0;
		int contractFailures = 0;
		final Method[] methods = visitor.getClass().getDeclaredMethods();
		for (int i = 0; i < methods.length; i++) {
			final Method method = methods[i];
			if (!method.getName().equals("accept") || (method.getParameterCount() != 1) || method.isBridge()) {
				continue;
			}
			count++;
			try {
				assertNull(method.invoke(visitor, new Object[] { null }));
				nullReturns++;
			}
			catch (final InvocationTargetException exception) {
				assertTrue(exception.getCause() instanceof NullPointerException);
				contractFailures++;
			}
		}
		assertEquals(expectedCount, count);
		assertEquals(expectedCount, nullReturns + contractFailures);
		return contractFailures;
	}

	@Test
	public void levelingAbilityVisitorRejectsNullWhereAliasIsRead() throws Exception {
		final GetAbilityByRawcodeVisitor visitor = GetAbilityByRawcodeVisitor.getInstance();
		assertSame(visitor, visitor.reset(War3ID.fromString("A000")));
		assertTrue(invokeAccepts(visitor, 26) >= 10);
		assertSame(visitor, visitor.reset(War3ID.fromString("Aral")));
		assertTrue(invokeAccepts(visitor, 26) >= 10);
	}

	@Test
	public void abilityBuilderVisitorRejectsNullOnlyForActiveAbility() throws Exception {
		final GetABAbilityByRawcodeVisitor visitor = GetABAbilityByRawcodeVisitor.getInstance();
		assertSame(visitor, visitor.reset(War3ID.fromString("A000")));
		assertEquals(1, invokeAccepts(visitor, 26));
		assertEquals(7, CAbilityCategory.VALUES.length);
		assertEquals(0, CAbilityCategory.ATTACK.getHandleId());
		assertEquals(6, CAbilityDisableType.VALUES.length);
		assertEquals(16, CAbilityDisableType.ATTACKDISABLED.getMask());
		assertEquals(2, CAbilityDisableType.TRANSFORMATION.getHandleId());
		assertEquals(7, JassOrderButtonType.VALUES.length);
		assertSame(JassOrderButtonType.MENU, JassOrderButtonType.valueOf("MENU"));
	}
}
