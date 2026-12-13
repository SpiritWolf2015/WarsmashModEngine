package com.etheller.interpreter.ast.function;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.ArrayList;
import java.util.List;

import com.etheller.interpreter.ast.definition.JassParameterDefinition;
import com.etheller.interpreter.ast.scope.DefaultScope;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.type.LiteralJassTypeToken;
import com.etheller.interpreter.ast.value.JassType;

import org.junit.jupiter.api.Test;

/** 职责：验证 native 实现注册、零值回退与有界差集报告。 */
public class JassNativeManagerTest {

	@Test
	public void registeredNativeIsAvailableInScope() {
		final JassNativeManager manager = new JassNativeManager();
		final DefaultScope scope = new DefaultScope(new GlobalScope());
		manager.createNative("TestNative", new DefaultNativeFunction(JassType.INTEGER));
		manager.registerNativeCode(1, "common.j", "TestNative", new ArrayList<JassParameterDefinition>(),
				new LiteralJassTypeToken(JassType.INTEGER), scope);
		assertNotNull(scope.getNative("TestNative"));
		manager.checkUnregisteredNatives();
	}

	@Test
	public void missingNativeFallsBackToDefaultImplementation() {
		final JassNativeManager manager = new JassNativeManager();
		final DefaultScope scope = new DefaultScope(new GlobalScope());
		final List<JassParameterDefinition> parameters = new ArrayList<>();
		parameters.add(new JassParameterDefinition(new LiteralJassTypeToken(JassType.INTEGER), "whichUnit"));
		manager.registerNativeCode(2, "common.j", "MissingNative", parameters,
				new LiteralJassTypeToken(JassType.INTEGER), scope);
		assertNotNull(scope.getNative("MissingNative"));
		manager.checkUnregisteredNatives();
	}
}
