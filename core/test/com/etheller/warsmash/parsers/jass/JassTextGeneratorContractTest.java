package com.etheller.warsmash.parsers.jass;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/** 职责：验证 JASS 文本生成器的固定表达式、局部声明、匿名函数与写出结果。 */
public class JassTextGeneratorContractTest {

	private static String finished(final JassTextGeneratorImpl1 generator) {
		final StringWriter buffer = new StringWriter();
		generator.finish(new PrintWriter(buffer));
		return buffer.toString();
	}

	@Test
	public void userDataHelpersEmitFixedExpressions() {
		final JassTextGeneratorImpl1 generator = new JassTextGeneratorImpl1("MyAbility");
		assertEquals("GetLocalStoreInteger(myLocalStore, \"hp\")",
				generator.getUserData("hp", JassTextGeneratorType.Integer));
		assertEquals("GetLocalStoreBoolean(myLocalStore, keyExpr)",
				generator.getUserDataExpr("keyExpr", JassTextGeneratorType.Boolean));
		assertEquals("SetLocalStoreUnitHandle(myLocalStore, \"u\", caster)",
				generator.setUserData("u", JassTextGeneratorType.UnitHandle, "caster"));
		assertEquals("SetLocalStoreString(myLocalStore, keyExpr, value)",
				generator.setUserDataExpr("keyExpr", JassTextGeneratorType.String, "value"));
		assertEquals("GetLocalStoreAbilityHandle(myLocalStore, AB_LOCAL_STORE_KEY_ABILITY)",
				generator.getAbility());
		assertEquals("castId", generator.getCastId());
		assertEquals("caster", generator.getCaster());
		assertEquals("myLocalStore", generator.getTriggerLocalStore());
	}

	@Test
	public void localDeclarationAndPrintlnAppearInFinishedOutput() {
		final JassTextGeneratorImpl1 generator = new JassTextGeneratorImpl1("MyAbility");
		assertEquals("x", generator.declareLocal("integer", "x"));
		generator.println("call First()");
		assertEquals("y", generator.declareLocal("unit", "y"));
		final String text = finished(generator);
		assertTrue(text.contains("    local integer x"));
		assertTrue(text.contains("    local unit y"));
		assertTrue(text.contains("call First()"));
	}

	@Test
	public void anonymousFunctionNamesAreSequentialAndNullSafe() {
		final JassTextGeneratorImpl1 generator = new JassTextGeneratorImpl1("MyAbility");
		assertNull(generator.createAnonymousFunction(null, "empty"));
		final List<JassTextGeneratorStmt> actions = new ArrayList<>();
		actions.add(new FixedJassTextGeneratorStmt("DoSomething()"));
		assertEquals("MyAbility_action_Func000", generator.createAnonymousFunction(actions, "action"));
		assertEquals("MyAbility_other_Func001", generator.createAnonymousFunction(actions, "other"));
		final String text = finished(generator);
		assertTrue(text.contains("function MyAbility_action_Func000 takes nothing returns nothing"));
		assertTrue(text.contains("    call DoSomething()"));
		assertTrue(text.contains("endfunction"));
	}

	@Test
	public void anonymousBooleanFunctionEmitsConditionBranches() {
		final JassTextGeneratorImpl1 generator = new JassTextGeneratorImpl1("MyAbility");
		final List<JassTextGeneratorExpr> conditions = new ArrayList<>();
		conditions.add(new FixedJassTextGeneratorExpr("isReady"));
		assertEquals("MyAbility_cond_Func000",
				generator.createAnonymousBooleanFunction(conditions, "cond"));
		final String text = finished(generator);
		assertTrue(text.contains("    if not isReady then"));
		assertTrue(text.contains("        return false"));
		assertTrue(text.contains("    endif"));
	}

	@Test
	public void functionPointerHandlesNullName() {
		final JassTextGeneratorImpl1 generator = new JassTextGeneratorImpl1("MyAbility");
		assertEquals("null", generator.functionPointerByName(null));
		assertEquals("function MyAbility_action_Func000", generator.functionPointerByName("MyAbility_action_Func000"));
		assertEquals(12, JassTextGeneratorType.values().length);
	}
}
