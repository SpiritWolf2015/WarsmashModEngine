package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CUpgradeClass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.pathing.CBuildingPathingType;

import org.junit.jupiter.api.Test;

/** 职责：用反射装配的固定构造参数验证单位类型值对象的全字段往返。 */
public class CUnitTypeContractTest {

	private static Object argument(final Class<?> type) {
		if (type == int.class) {
			return Integer.valueOf(7);
		}
		if (type == float.class) {
			return Float.valueOf(1.5f);
		}
		if (type == boolean.class) {
			return Boolean.TRUE;
		}
		if (type == String.class) {
			return "Footman";
		}
		if (type == War3ID.class) {
			return War3ID.fromString("hfoo");
		}
		if (type == List.class) {
			return new ArrayList<>();
		}
		if (type == EnumSet.class) {
			return EnumSet.noneOf(CBuildingPathingType.class);
		}
		if (type == EnumMap.class) {
			return new EnumMap(CUpgradeClass.class);
		}
		if (type.isEnum()) {
			return type.getEnumConstants()[0];
		}
		return null;
	}

	private static CUnitType unit() throws Exception {
		final Constructor<?>[] constructors = CUnitType.class.getDeclaredConstructors();
		final Class<?>[] types = constructors[0].getParameterTypes();
		final Object[] arguments = new Object[types.length];
		for (int i = 0; i < types.length; i++) {
			arguments[i] = argument(types[i]);
		}
		return (CUnitType) constructors[0].newInstance(arguments);
	}

	@Test
	public void everyGetterReturnsTheFixedConstructorValue() throws Exception {
		final CUnitType unit = unit();
		int checked = 0;
		final Method[] methods = CUnitType.class.getDeclaredMethods();
		for (int i = 0; i < methods.length; i++) {
			final Method method = methods[i];
			if ((method.getParameterCount() != 0)
					|| !(method.getName().startsWith("get") || method.getName().startsWith("is"))) {
				continue;
			}
			final Object value = method.invoke(unit);
			final Class<?> resultType = method.getReturnType();
			if (resultType == int.class) {
				assertEquals(method.getName().equals("getCargoCapacity") ? 1 : 7,
						((Integer) value).intValue(), method.getName());
			} else if (resultType == float.class) {
				assertEquals(1.5f, ((Float) value).floatValue(), 0.0001f, method.getName());
			} else if (resultType == boolean.class) {
				assertTrue(((Boolean) value).booleanValue(), method.getName());
			} else if (resultType == String.class) {
				assertEquals("Footman", value, method.getName());
			} else if (resultType == War3ID.class) {
				assertEquals(War3ID.fromString("hfoo"), value, method.getName());
			} else if (List.class.isAssignableFrom(resultType)) {
				assertTrue(((List<?>) value).isEmpty(), method.getName());
			} else if (Map.class.isAssignableFrom(resultType)) {
				assertTrue(((Map<?, ?>) value).isEmpty(), method.getName());
			} else if (resultType == EnumSet.class) {
				assertTrue(((EnumSet<?>) value).isEmpty(), method.getName());
			} else if (resultType == BufferedImage.class) {
				assertNull(value, method.getName());
			} else {
				assertNotNull(value, method.getName());
			}
			checked++;
		}
		assertTrue(checked >= 60, "getter count " + checked);
	}
}
