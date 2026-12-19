package com.etheller.warsmash.parsers.jass.scope;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashMap;

import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.scope.trigger.Trigger;
import com.etheller.warsmash.util.War3ID;

import org.junit.jupiter.api.Test;

/** 职责：用内存触发器验证公共触发执行作用域的默认值、拷贝构造与静态作用域工厂。 */
public class CommonTriggerExecutionScopeContractTest {

	private static CommonTriggerExecutionScope scope() {
		return new CommonTriggerExecutionScope(new Trigger());
	}

	@Test
	public void defaultGettersReturnDeclaredNullsAndZeros() throws Exception {
		final CommonTriggerExecutionScope scope = scope();
		int checked = 0;
		final Method[] methods = CommonTriggerExecutionScope.class.getDeclaredMethods();
		for (int i = 0; i < methods.length; i++) {
			final Method method = methods[i];
			if ((method.getParameterCount() != 0) || !method.getName().startsWith("get")
					|| Modifier.isStatic(method.getModifiers())) {
				continue;
			}
			final Object value = method.invoke(scope);
			if (method.getReturnType() == int.class) {
				assertEquals(0, ((Integer) value).intValue(), method.getName());
			} else if (method.getReturnType() == float.class) {
				assertEquals(0f, ((Float) value).floatValue(), 0.0001f, method.getName());
			} else if (method.getReturnType() == boolean.class) {
				assertFalse(((Boolean) value).booleanValue(), method.getName());
			} else {
				assertNull(value, method.getName());
			}
			checked++;
		}
		assertTrue(checked >= 60, "getter count " + checked);
	}

	@Test
	public void copyConstructorKeepsParentTriggerAndDefaultFields() {
		final Trigger trigger = new Trigger();
		final CommonTriggerExecutionScope parent = new CommonTriggerExecutionScope(trigger);
		final CommonTriggerExecutionScope copy = new CommonTriggerExecutionScope(parent);
		assertSame(trigger, copy.getTriggeringTrigger());
		assertNull(copy.getTriggeringUnit());
		assertEquals(0, copy.getIssuedOrderId());
		final CommonTriggerExecutionScope chained = new CommonTriggerExecutionScope(trigger,
				TriggerExecutionScope.EMPTY);
		assertNotNull(chained);
		assertNull(chained.getFilterUnit());
		final CommonTriggerExecutionScope inherited = new CommonTriggerExecutionScope(trigger, parent);
		assertNotNull(inherited);
		assertNull(inherited.getTriggeringUnit());
	}

	@Test
	public void staticScopeFactoriesReturnObservableScopes() throws Exception {
		int checked = 0;
		final Method[] methods = CommonTriggerExecutionScope.class.getDeclaredMethods();
		for (int i = 0; i < methods.length; i++) {
			final Method method = methods[i];
			if (!Modifier.isStatic(method.getModifiers())
					|| !(method.getReturnType() == CommonTriggerExecutionScope.class
							|| method.getReturnType() == TriggerExecutionScope.class)) {
				continue;
			}
			final Class<?>[] types = method.getParameterTypes();
			final Object[] arguments = new Object[types.length];
			for (int j = 0; j < types.length; j++) {
				if (types[j] == TriggerExecutionScope.class) {
					arguments[j] = TriggerExecutionScope.EMPTY;
				} else if (types[j] == Trigger.class) {
					arguments[j] = new Trigger();
				} else if (types[j] == java.util.Map.class) {
					arguments[j] = new HashMap<>();
				} else if (types[j] == War3ID.class) {
					arguments[j] = War3ID.fromString("A000");
				} else if (types[j] == int.class) {
					arguments[j] = Integer.valueOf(0);
				} else if (types[j] == float.class) {
					arguments[j] = Float.valueOf(0f);
				} else if (types[j] == boolean.class) {
					arguments[j] = Boolean.FALSE;
				}
			}
			try {
				assertNotNull(method.invoke(null, arguments), method.getName());
			}
			catch (final java.lang.reflect.InvocationTargetException exception) {
				assertTrue(exception.getCause() instanceof NullPointerException, method.getName());
			}
			checked++;
		}
		assertTrue(checked >= 30, "factory count " + checked);
	}
}
