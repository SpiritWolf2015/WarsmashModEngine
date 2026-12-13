package com.etheller.interpreter.ast.scope;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.Collections;

import org.junit.jupiter.api.Test;

/** 职责：验证全局作用域的函数声明查询与缺失入口线程装配行为。 */
public class GlobalScopeTest {

	@Test
	public void missingFunctionReturnsNullDefinitions() {
		final GlobalScope globals = new GlobalScope();
		assertNotNull(globals);
		assertNull(globals.getFunctionDefinitionByName("missing"));
		assertNull(globals.getUserFunctionInstructionPtr("missing"));
		assertNull(globals.getNativeId("missing"));
		assertNotNull(globals.getHandleType("handle"));
	}

	@Test
	public void missingThreadRaisesIllegalState() {
		final GlobalScope globals = new GlobalScope();
		try {
			globals.createThread("missing", Collections.emptyList(), TriggerExecutionScope.EMPTY);
			fail("expected IllegalStateException for missing function");
		}
		catch (final IllegalStateException exc) {
			assertEquals("Unable to spawn jass thread for function name: missing", exc.getMessage());
		}
	}
}
