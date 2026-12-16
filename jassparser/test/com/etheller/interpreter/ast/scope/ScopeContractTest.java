package com.etheller.interpreter.ast.scope;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.EnumSet;

import com.etheller.interpreter.ast.debug.JassException;
import com.etheller.interpreter.ast.function.JassNativeManager;
import com.etheller.interpreter.ast.function.NativeJassFunction;
import com.etheller.interpreter.ast.qualifier.JassQualifier;
import com.etheller.interpreter.ast.value.ArrayJassType;
import com.etheller.interpreter.ast.value.HandleJassType;
import com.etheller.interpreter.ast.value.IntegerJassValue;
import com.etheller.interpreter.ast.value.JassType;

import org.junit.jupiter.api.Test;

/** 职责：验证全局、默认、命名与结构体作用域的全局变量、类型解析和嵌套命名空间契约。 */
public class ScopeContractTest {

	@Test
	public void globalScopeCreatesAndIndexesGlobalsAndHandleTypes() {
		final GlobalScope globals = new GlobalScope();
		assertEquals(-1, globals.getGlobalId("missing"));
		assertNull(globals.getAssignableGlobal("missing"));
		assertNull(globals.getFunctionDefinitionByName("missing"));
		assertNull(globals.getUserFunctionInstructionPtr("missing"));
		assertNull(globals.getNativeId("missing"));
		assertNotNull(globals.getHandleType("handle"));
		assertSame(JassType.INTEGER, globals.parseType("integer"));
		assertTrue(globals.parseArrayType("integer") instanceof ArrayJassType);
		assertEquals("integer array", globals.parseArrayType("integer").getName());
		assertSame(globals.parseArrayType("integer"), globals.parseArrayType("integer"));
		try {
			globals.parseType("unknown");
			fail("expected RuntimeException for unknown type");
		}
		catch (final RuntimeException exc) {
			assertEquals("Unknown type: unknown", exc.getMessage());
		}
		final HandleJassType unit = globals.registerHandleType("unit");
		assertEquals("unit", unit.getName());
		assertSame(unit, globals.parseType("unit"));
		globals.createGlobal("hp", JassType.INTEGER);
		final GlobalScopeAssignable hp = globals.getAssignableGlobal("hp");
		assertNotNull(hp);
		assertSame(hp, globals.getAssignableGlobalById(globals.getGlobalId("hp")));
		assertEquals(0, ((IntegerJassValue) globals.getGlobal("hp")).getValue());
		globals.createGlobal("level", JassType.INTEGER, new IntegerJassValue(3));
		assertEquals(3, ((IntegerJassValue) globals.getGlobal("level")).getValue());
		globals.createGlobalArray("items", globals.parseArrayType("integer"));
		assertNotNull(globals.getAssignableGlobal("items"));
		globals.setGlobal("hp", new IntegerJassValue(5));
		assertEquals(5, ((IntegerJassValue) globals.getGlobal("hp")).getValue());
		try {
			globals.setGlobal("missing", new IntegerJassValue(1));
			fail("expected RuntimeException for undefined global");
		}
		catch (final RuntimeException exc) {
			assertEquals("Undefined global: missing", exc.getMessage());
		}
		try {
			globals.setGlobal("items", new IntegerJassValue(1));
			fail("expected RuntimeException for array global assignment");
		}
		catch (final RuntimeException exc) {
			assertEquals("Unable to assign array variable: items", exc.getMessage());
		}
	}

	@Test
	public void defaultScopeDelegatesAndValidatesGlobalQualifiers() {
		final GlobalScope globals = new GlobalScope();
		final DefaultScope scope = new DefaultScope(globals);
		assertSame(JassType.INTEGER, scope.parseType("integer"));
		assertEquals("integer array", scope.parseArrayType("integer").getName());
		assertNull(scope.getPreprocessorConstant("missing"));
		assertNull(scope.getFunctionDefinitionByName("missing"));
		scope.createGlobal(EnumSet.noneOf(JassQualifier.class), "hp", JassType.INTEGER);
		assertNotNull(scope.getAssignableGlobal("hp"));
		assertSame(globals.getAssignableGlobal("hp"), scope.getAssignableGlobal("hp"));
		assertSame(globals.getAssignableGlobal("hp"), scope.getAssignableGlobalById(scope.getGlobalId("hp")));
		scope.createGlobal(EnumSet.of(JassQualifier.CONSTANT), "max", JassType.INTEGER);
		assertNotNull(globals.getAssignableGlobal("max"));
		try {
			scope.createGlobal(EnumSet.of(JassQualifier.PRIVATE), "bad", JassType.INTEGER);
			fail("expected IllegalArgumentException for invalid qualifiers");
		}
		catch (final IllegalArgumentException exc) {
			assertTrue(exc.getMessage().startsWith("Invalid qualifiers for global array:"));
		}
		try {
			scope.createGlobalArray(EnumSet.of(JassQualifier.PUBLIC), "badArray", JassType.INTEGER);
			fail("expected IllegalArgumentException for invalid array qualifiers");
		}
		catch (final IllegalArgumentException exc) {
			assertTrue(exc.getMessage().startsWith("Invalid qualifiers for global array:"));
		}
		final JassException exception = scope.createException("boom", new IllegalStateException("cause"));
		assertTrue(exception.getMessage().startsWith("boom"));
		final RecordingScopeTreeHandler handler = new RecordingScopeTreeHandler("resolved");
		assertEquals("resolved", scope.forEachPossibleResolvedIdentifier("plain", handler));
		assertEquals("plain", handler.getVisited().get(0));
		final Scope nested = scope.createNestedScope("MyLib", true);
		assertNotNull(nested);
	}

	@Test
	public void libraryScopeTreeBuildsQualifiedNames() {
		final LibraryScopeTree root = new LibraryScopeTree();
		assertTrue(root.isEmpty());
		assertNull(root.getNamespace());
		assertEquals("plain", root.getQualifiedIdentifier("plain", EnumSet.noneOf(JassQualifier.class)));
		try {
			root.getQualifiedNamePublic("plain");
			fail("expected IllegalStateException for public qualifier at root");
		}
		catch (final IllegalStateException exc) {
			assertEquals("Unable to apply public qualifier outside scope: plain", exc.getMessage());
		}
		final LibraryScopeTree child = root.descend("MyLib", true);
		assertFalse(child.isEmpty());
		assertEquals("MyLib", child.getNamespace());
		assertEquals("MyLib_public", child.getQualifiedNamePublic("public"));
		assertEquals("MyLib_public", child.getQualifiedIdentifier("public", EnumSet.of(JassQualifier.PUBLIC)));
		assertTrue(child.getQualifiedNamePrivate("private").startsWith("MyLib"));
		assertTrue(child.getQualifiedIdentifier("private", EnumSet.of(JassQualifier.PRIVATE))
				.startsWith("MyLib"));
		assertEquals("plain", child.getQualifiedIdentifier("plain", EnumSet.noneOf(JassQualifier.class)));
		final RecordingScopeTreeHandler handler = new RecordingScopeTreeHandler(null);
		final String result = child.forEachPossibleResolvedIdentifier("thing", handler);
		assertNull(result);
		assertFalse(handler.getVisited().isEmpty());
		final Node node = new Node("MyLib", "Outer_MyLib");
		assertEquals("Outer_MyLib_", node.getPublicPrefix());
		assertTrue(node.getPrivatePrefix().startsWith("Outer_MyLib"));
	}

	@Test
	public void scopedAndStructScopesResolveQualifiedIdentifiers() {
		final GlobalScope globals = new GlobalScope();
		final LibraryScopeTree tree = new LibraryScopeTree().descend("MyLib", true);
		final ScopedScope scoped = new ScopedScope(tree, globals);
		scoped.createGlobal(EnumSet.noneOf(JassQualifier.class), "hp", JassType.INTEGER);
		assertNotNull(globals.getAssignableGlobal("hp"));
		assertNotNull(scoped.getAssignableGlobal("hp"));
		assertEquals(globals.getGlobalId("hp"), scoped.getGlobalId("hp"));
		assertNull(scoped.getFunctionDefinitionByName("missing"));
		assertNull(scoped.getUserFunctionInstructionPtr("missing"));
		assertNull(scoped.getPreprocessorConstant("missing"));
		assertNull(scoped.getNativeId("missing"));
		assertSame(JassType.INTEGER, scoped.parseType("integer"));
		assertEquals("integer array", scoped.parseArrayType("integer").getName());
		try {
			scoped.getNative("missing");
			fail("expected IllegalArgumentException for missing native");
		}
		catch (final IllegalArgumentException exc) {
			assertEquals("No such native: missing", exc.getMessage());
		}
		final JassException exception = scoped.createException("boom", new IllegalStateException("cause"));
		assertTrue(exception.getMessage().startsWith("boom"));
		assertNotNull(scoped.createNestedScope("Inner", false));
		final StructScope struct = new StructScope(scoped, "MyLib_Hero");
		assertSame(scoped.parseType("integer"), struct.parseType("integer"));
		assertEquals(scoped.getGlobalId("hp"), struct.getGlobalId("hp"));
		assertSame(scoped.getAssignableGlobal("hp"), struct.getAssignableGlobal("hp"));
		assertSame(scoped.getAssignableGlobalById(scoped.getGlobalId("hp")),
				struct.getAssignableGlobalById(scoped.getGlobalId("hp")));
		assertNull(struct.getFunctionDefinitionByName("missing"));
		assertNull(struct.getNativeId("missing"));
		assertNull(struct.getPreprocessorConstant("missing"));
		assertNotNull(struct.createNestedScope("Inner", false));
	}

	@Test
	public void localScopeAndAssignableRejectUndefinedAndIncompatibleValues() {
		final LocalScope locals = new LocalScope();
		assertNull(locals.getAssignableLocal("missing"));
		locals.createLocal("hp", JassType.INTEGER);
		assertNull(locals.getLocal("hp"));
		locals.setLocal("hp", new IntegerJassValue(5));
		assertEquals(5, ((IntegerJassValue) locals.getLocal("hp")).getValue());
		assertSame(JassType.INTEGER, locals.getAssignableLocal("hp").getType());
		locals.createLocal("name", JassType.STRING, new com.etheller.interpreter.ast.value.StringJassValue("Footman"));
		assertEquals("Footman", ((com.etheller.interpreter.ast.value.StringJassValue) locals.getLocal("name"))
				.getValue());
		try {
			locals.getLocal("missing");
			fail("expected RuntimeException for undefined local");
		}
		catch (final RuntimeException exc) {
			assertEquals("Undefined local variable: missing", exc.getMessage());
		}
		try {
			locals.setLocal("hp", new com.etheller.interpreter.ast.value.StringJassValue("bad"));
			fail("expected RuntimeException for incompatible local assignment");
		}
		catch (final RuntimeException exc) {
			assertEquals("Incompatible types string != integer", exc.getMessage());
		}
	}

	@Test
	public void triggerExecutionScopeAndLookupHandlersFollowGlobalScope() {
		final TriggerExecutionScope empty = TriggerExecutionScope.EMPTY;
		assertNull(empty.getTriggeringTrigger());
		final com.etheller.interpreter.ast.scope.trigger.Trigger trigger =
				new com.etheller.interpreter.ast.scope.trigger.Trigger();
		final TriggerExecutionScope scope = new TriggerExecutionScope(trigger);
		assertSame(trigger, scope.getTriggeringTrigger());
		final GlobalScope globals = new GlobalScope();
		assertSame(JassType.INTEGER, new GlobalScopeTypeLookup(globals).identifier("integer"));
		assertNull(new GlobalScopeTypeLookup(globals).identifier("missing"));
		assertNull(new GlobalScopeModuleLookup(globals).identifier("missing"));
		assertNull(new ScopedScopeAssignableGlobalLookup(globals).identifier("missing"));
		assertNull(new ScopedScopeFunctionDefinitionLookup(globals).identifier("missing"));
		assertNull(new ScopedScopeInstructionPtrLookup(globals).identifier("missing"));
		assertEquals("integer", new GlobalScopeQualifiedPrimitiveType(globals).identifier("integer"));
		final JassNativeManager manager = new JassNativeManager();
		final String nativeName = "TestNative";
		final NativeJassFunction nativeFunction = new NativeJassFunction(new ArrayList<>(), JassType.INTEGER,
				nativeName, new com.etheller.interpreter.ast.function.DefaultNativeFunction(JassType.INTEGER));
		globals.defineFunction(1, "common.j", "TestNative", nativeFunction);
		assertEquals(0, globals.getNativeId("TestNative").intValue());
		assertSame(nativeFunction, globals.getNativeById(0));
		assertNotNull(new DefaultScope(globals).getNative("TestNative"));
		manager.checkUnregisteredNatives();
	}
}
