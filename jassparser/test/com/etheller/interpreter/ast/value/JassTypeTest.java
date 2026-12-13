package com.etheller.interpreter.ast.value;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

/** 职责：验证基础 JASS 类型的名称与零值契约。 */
public class JassTypeTest {

	@Test
	public void primitiveTypesExposeNameAndNullValue() {
		assertEquals("integer", JassType.INTEGER.getName());
		assertEquals("real", JassType.REAL.getName());
		assertNotNull(JassType.INTEGER.getNullValue());
		assertNotNull(JassType.STRING.getNullValue());
		assertNotNull(JassType.BOOLEAN.getNullValue());
	}
}
