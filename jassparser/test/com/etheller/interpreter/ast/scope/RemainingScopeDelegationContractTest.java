package com.etheller.interpreter.ast.scope;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.Collections;
import java.util.EnumSet;

import com.etheller.interpreter.ast.debug.JassException;
import com.etheller.interpreter.ast.definition.JassModuleDefinitionBlock;
import com.etheller.interpreter.ast.function.DefaultNativeFunction;
import com.etheller.interpreter.ast.function.NativeJassFunction;
import com.etheller.interpreter.ast.function.UserJassFunction;
import com.etheller.interpreter.ast.qualifier.JassQualifier;
import com.etheller.interpreter.ast.statement.JassStatement;
import com.etheller.interpreter.ast.type.LiteralJassTypeToken;
import com.etheller.interpreter.ast.value.IntegerJassValue;
import com.etheller.interpreter.ast.value.JassType;
import com.etheller.interpreter.ast.value.StringJassValue;

import org.junit.jupiter.api.Test;

/** 职责：验证命名作用域与结构体作用域的委托、限定名、预处理器常量与失败原因。 */
public class RemainingScopeDelegationContractTest {

	private final GlobalScope globals = new GlobalScope();

	private final Scope parent = new DefaultScope(this.globals);

	private static UserJassFunction emptyFunction() {
		return new UserJassFunction(EnumSet.noneOf(JassQualifier.class), Collections.emptyList(),
				Collections.emptyList(), JassType.NOTHING);
	}

	@Test
	public void structScopeResolvesThistypeAndDelegatesToParent() {
		this.globals.registerHandleType("Pair");
		this.globals.createGlobal("Pair", JassType.INTEGER);
		final StructScope scope = new StructScope(this.parent, "Pair");
		assertSame(this.globals.parseType("Pair"), scope.parseType("thistype"));
		assertSame(JassType.INTEGER, scope.parseType("integer"));
		assertTrue(scope.parseArrayType("integer") instanceof com.etheller.interpreter.ast.value.ArrayJassType);
		assertTrue(scope.parseArrayType("thistype") instanceof com.etheller.interpreter.ast.value.ArrayJassType);
		assertEquals(this.globals.getGlobalId("Pair"), scope.getGlobalId("thistype"));
		assertSame(this.globals.getAssignableGlobal("Pair"), scope.getAssignableGlobal("thistype"));
		assertSame(this.globals.getAssignableGlobal("Pair"), scope.getAssignableGlobalById(0));
		scope.createGlobal(EnumSet.noneOf(JassQualifier.class), "mana", JassType.INTEGER);
		scope.createGlobal(EnumSet.noneOf(JassQualifier.class), "energy", JassType.INTEGER,
				IntegerJassValue.of(3));
		scope.createGlobalArray(EnumSet.noneOf(JassQualifier.class), "items",
				this.globals.parseArrayType("integer"));
		assertNotNull(scope.getAssignableGlobal("energy"));
		assertNull(scope.getFunctionDefinitionByName("missing"));
		assertNull(scope.getUserFunctionInstructionPtr("missing"));
		assertNull(scope.getNativeId("missing"));
		assertNotNull(scope.createException("boom", new IllegalStateException()));
		assertNull(scope.getPreprocessorConstant("missing"));
		assertNotNull(scope.createNestedScope("Nested", true));
		final RecordingScopeTreeHandler handler = new RecordingScopeTreeHandler("resolved");
		assertEquals("resolved", scope.forEachPossibleResolvedIdentifier("plain", handler));
		assertEquals("plain", handler.getVisited().get(0));
	}

	@Test
	public void structScopeDelegatesDefinitionsAndFailures() {
		final StructScope scope = new StructScope(this.parent, "Pair");
		scope.defineFunction(1, "common.j", "DoIt", emptyFunction(), scope);
		assertNotNull(scope.getFunctionDefinitionByName("DoIt"));
		assertEquals(0, scope.getUserFunctionInstructionPtr("DoIt").intValue());
		final NativeJassFunction nativeFunction = new NativeJassFunction(Collections.emptyList(),
				JassType.NOTHING, "Native", new DefaultNativeFunction(JassType.NOTHING));
		scope.defineFunction(1, "common.j", "Native", nativeFunction);
		assertSame(nativeFunction, scope.getNative("Native"));
		scope.defineGlobals(1, "common.j", Collections.<JassStatement>emptyList(), scope);
		scope.loadTypeDefinition("unit", "handle");
		assertNotNull(this.globals.getHandleType("unit"));
		scope.defineModule(new JassModuleDefinitionBlock(EnumSet.noneOf(JassQualifier.class), "Mod"));
		assertNotNull(scope.createException("boom", new IllegalStateException()).getMessage());
	}

	@Test
	public void scopedScopeQualifiesNamesAndExposesPreprocessorConstants() {
		final ScopedScope scope = new ScopedScope(new LibraryScopeTree().descend("Lib", true), this.globals);
		assertSame(JassType.INTEGER, scope.parseType("integer"));
		assertTrue(scope.parseArrayType("integer") instanceof com.etheller.interpreter.ast.value.ArrayJassType);
		assertEquals("Lib_", ((StringJassValue) scope.getPreprocessorConstant(GlobalScope.KEYWORD_SCOPE_PREFIX))
				.getValue());
		assertNotNull(scope.getPreprocessorConstant(GlobalScope.KEYWORD_SCOPE_PRIVATE));
		assertNull(scope.getPreprocessorConstant("missing"));
		scope.createGlobal(EnumSet.noneOf(JassQualifier.class), "hp", JassType.INTEGER);
		assertNotNull(scope.getAssignableGlobal("hp"));
		assertTrue(scope.getGlobalId("hp") >= 0);
		scope.createGlobal(EnumSet.noneOf(JassQualifier.class), "energy", JassType.INTEGER,
				IntegerJassValue.of(5));
		scope.createGlobalArray(EnumSet.noneOf(JassQualifier.class), "items",
				this.globals.parseArrayType("integer"));
		assertNotNull(scope.getAssignableGlobalById(scope.getGlobalId("energy")));
		scope.defineFunction(1, "common.j", "DoIt", emptyFunction(), scope);
		assertNotNull(scope.getFunctionDefinitionByName("DoIt"));
		assertNull(scope.getNativeId("missing"));
		assertTrue(scope.createException("boom", new IllegalStateException()) instanceof JassException);
		assertNotNull(scope.createNestedScope("Nested", true));
		final RecordingScopeTreeHandler handler = new RecordingScopeTreeHandler("resolved");
		assertEquals("resolved", scope.forEachPossibleResolvedIdentifier("plain", handler));
	}

	@Test
	public void scopedScopeDelegatesDefinitionsAndNativeLookupFailures() {
		final ScopedScope scope = new ScopedScope(new LibraryScopeTree().descend("Lib", true), this.globals);
		final NativeJassFunction nativeFunction = new NativeJassFunction(Collections.emptyList(),
				JassType.NOTHING, "Native", new DefaultNativeFunction(JassType.NOTHING));
		scope.defineFunction(1, "common.j", "Native", nativeFunction);
		assertEquals(0, scope.getNativeId("Native").intValue());
		assertSame(nativeFunction, scope.getNative("Native"));
		try {
			scope.getNative("missing");
			fail("Expected IllegalArgumentException for missing native");
		}
		catch (final IllegalArgumentException expected) {
			assertEquals("No such native: missing", expected.getMessage());
		}
		scope.defineModule(new JassModuleDefinitionBlock(EnumSet.noneOf(JassQualifier.class), "Mod"));
		scope.loadTypeDefinition("unit", "handle");
		assertNotNull(this.globals.getHandleType("unit"));
		assertNull(scope.getFunctionDefinitionByName("missing"));
		assertNull(scope.getUserFunctionInstructionPtr("missing"));
		assertNull(scope.getAssignableGlobal("missing"));
		scope.createGlobal(EnumSet.noneOf(JassQualifier.class), "hp", JassType.INTEGER);
		assertNotNull(scope.getAssignableGlobalById(0));
		assertEquals(0, scope.defineMethod(1, "common.j", "method", emptyFunction(),
				new com.etheller.interpreter.ast.value.StructJassType(JassType.ANY_STRUCT_TYPE, "Pair"), scope));
		assertSame(JassType.INTEGER, new LiteralJassTypeToken(JassType.INTEGER).resolve(scope));
	}
}
