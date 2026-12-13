package com.etheller.interpreter.ast.util;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

/** 职责：验证 JASS 程序对象的作用域与 native 管理器装配。 */
public class JassProgramTest {

	@Test
	public void programExposesScopeAndNativeManager() {
		final JassProgram program = new JassProgram();
		assertNotNull(program.getGlobals());
		assertSame(program.getGlobals(), program.getGlobalScope());
		assertNotNull(program.getJassNativeManager());
		program.initialize();
	}
}
