package com.etheller.interpreter.ast.scope;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import com.etheller.interpreter.ast.debug.JassStackElement;
import com.etheller.interpreter.ast.definition.JassImplementModuleDefinition;
import com.etheller.interpreter.ast.definition.JassMethodDefinitionBlock;
import com.etheller.interpreter.ast.definition.JassModuleDefinitionBlock;
import com.etheller.interpreter.ast.execution.JassThread;
import com.etheller.interpreter.ast.expression.LiteralJassExpression;
import com.etheller.interpreter.ast.function.DefaultNativeFunction;
import com.etheller.interpreter.ast.function.NativeJassFunction;
import com.etheller.interpreter.ast.function.UserJassFunction;
import com.etheller.interpreter.ast.qualifier.JassQualifier;
import com.etheller.interpreter.ast.scope.trigger.RecordingJassFunction;
import com.etheller.interpreter.ast.scope.trigger.RecordingTriggerBooleanExpression;
import com.etheller.interpreter.ast.scope.trigger.Trigger;
import com.etheller.interpreter.ast.scope.variableevent.CLimitOp;
import com.etheller.interpreter.ast.statement.JassStatement;
import com.etheller.interpreter.ast.struct.JassStructMemberTypeDefinition;
import com.etheller.interpreter.ast.type.LiteralJassTypeToken;
import com.etheller.interpreter.ast.type.NothingJassTypeToken;
import com.etheller.interpreter.ast.value.ArrayJassType;
import com.etheller.interpreter.ast.value.IntegerJassValue;
import com.etheller.interpreter.ast.value.JassType;
import com.etheller.interpreter.ast.value.StructJassType;

import org.junit.jupiter.api.Test;

/** 职责：验证全局作用域的栈与行号、类型装载、结构体/模块定义、函数指针与线程/触发器回调边界。 */
public class GlobalScopeRemainingContractTest {

	private final GlobalScope globals = new GlobalScope();

	private final Scope scope = new DefaultScope(this.globals);

	private static UserJassFunction emptyFunction() {
		return new UserJassFunction(EnumSet.noneOf(JassQualifier.class), Collections.emptyList(),
				Collections.emptyList(), JassType.NOTHING);
	}

	@Test
	public void stackAndLineNumbersTrackNamedElements() {
		assertEquals(-1, this.globals.getLineNumber());
		this.globals.pushJassStack(new JassStackElement("common.j", "DoIt", 3));
		assertEquals(1, this.globals.getJassStack().size());
		assertEquals(1, this.globals.copyJassStack().size());
		assertEquals("DoIt", this.globals.copyJassStack().get(0).getFunctionName());
		this.globals.setLineNumber(9);
		assertEquals(9, this.globals.getLineNumber());
		this.globals.popJassStack();
		assertTrue(this.globals.copyJassStack().isEmpty());
	}

	@Test
	public void typeQueriesAndTypeDefinitionLoadingAssertReasons() {
		assertSame(JassType.INTEGER, this.globals.parseType("integer"));
		assertSame(this.globals.getHandleType("handle"), this.globals.parseType("handle"));
		assertTrue(this.globals.parseArrayType("integer") instanceof ArrayJassType);
		assertSame(this.globals.parseArrayType("integer"), this.globals.parseArrayType("integer"));
		final LibraryScopeTree tree = new LibraryScopeTree();
		assertSame(JassType.REAL, this.globals.parseType("real", tree));
		assertTrue(this.globals.parseArrayType("real", tree) instanceof ArrayJassType);
		try {
			this.globals.parseType("unknown", tree);
			fail("Expected RuntimeException for unknown type");
		}
		catch (final RuntimeException expected) {
			assertEquals("Unknown type: unknown", expected.getMessage());
		}
		try {
			this.globals.parseArrayType("unknown", tree);
			fail("Expected RuntimeException for unknown array type");
		}
		catch (final RuntimeException expected) {
			assertEquals("Unknown type for array: unknown", expected.getMessage());
		}
		this.globals.loadTypeDefinition("unit", "handle");
		assertNotNull(this.globals.getHandleType("unit"));
		assertSame(this.globals.parseType("handle"), this.globals.getHandleType("unit").getSuperType());
		try {
			this.globals.loadTypeDefinition("widget", "missing");
			fail("Expected RuntimeException for unknown supertype");
		}
		catch (final RuntimeException expected) {
			assertEquals("type widget cannot extend unknown type missing", expected.getMessage());
		}
		try {
			this.globals.loadTypeDefinition("widget", "integer");
			fail("Expected RuntimeException for primitive supertype");
		}
		catch (final RuntimeException expected) {
			assertEquals("type widget cannot extend primitive type integer", expected.getMessage());
		}
	}

	@Test
	public void defineStructAssemblesTypeMethodsGlobalsAndModules() {
		final JassModuleDefinitionBlock module = new JassModuleDefinitionBlock(
				EnumSet.noneOf(JassQualifier.class), "Mod");
		module.add(new JassStructMemberTypeDefinition(EnumSet.noneOf(JassQualifier.class),
				new LiteralJassTypeToken(JassType.INTEGER), "fromModule", null));
		this.globals.defineModule("Mod", module);
		final List<JassStructMemberTypeDefinition> memberDefinitions = new ArrayList<>();
		memberDefinitions.add(new JassStructMemberTypeDefinition(EnumSet.noneOf(JassQualifier.class),
				new LiteralJassTypeToken(JassType.INTEGER), "hp",
				new LiteralJassExpression(IntegerJassValue.of(3))));
		memberDefinitions.add(new JassStructMemberTypeDefinition(EnumSet.of(JassQualifier.STATIC),
				new LiteralJassTypeToken(JassType.INTEGER), "count",
				new LiteralJassExpression(IntegerJassValue.of(5))));
		final List<JassImplementModuleDefinition> modules = new ArrayList<>();
		modules.add(new JassImplementModuleDefinition("Mod", false));
		modules.add(new JassImplementModuleDefinition("Missing", true));
		final List<JassStatement> statements = new ArrayList<>();
		statements.add(new com.etheller.interpreter.ast.statement.JassReturnNothingStatement());
		final List<JassMethodDefinitionBlock> methods = new ArrayList<>();
		methods.add(new JassMethodDefinitionBlock(1, "common.j", EnumSet.noneOf(JassQualifier.class), "extra",
				statements, Collections.emptyList(), NothingJassTypeToken.INSTANCE));
		this.globals.defineStruct(EnumSet.noneOf(JassQualifier.class), "Pair",
				new LiteralJassTypeToken(JassType.ANY_STRUCT_TYPE), memberDefinitions, modules, methods, this.scope);
		final StructJassType type = (StructJassType) this.globals.parseType("Pair");
		assertEquals("Pair", type.getName());
		assertNotNull(type.getMethodByName("extra"));
		assertNotNull(type.getMemberByName("hp"));
		assertNotNull(type.getMemberByName("fromModule"));
		assertNotNull(this.globals.getAssignableGlobal("Pair"));
		assertNotNull(this.globals.getUserFunctionInstructionPtr("{init-globals}"));
	}

	@Test
	public void functionAndNativeDefinitionsRegisterPointers() {
		final DefaultNativeFunction implementation = new DefaultNativeFunction(JassType.NOTHING);
		final NativeJassFunction nativeFunction = new NativeJassFunction(Collections.emptyList(),
				JassType.NOTHING, "Native", implementation);
		this.globals.defineFunction(1, "common.j", "Native", nativeFunction);
		assertEquals(0, this.globals.getNativeId("Native").intValue());
		assertSame(nativeFunction, this.globals.getNativeById(0));
		assertNull(this.globals.getFunctionDefinitionByName("Native"));
		this.globals.defineFunction(2, "common.j", "DoIt", emptyFunction(), this.scope);
		assertNotNull(this.globals.getFunctionDefinitionByName("DoIt"));
		assertEquals(0, this.globals.getUserFunctionInstructionPtr("DoIt").intValue());
	}

	@Test
	public void threadsRunDefinedInstructionsAndCaptureReturnValues() {
		this.globals.defineFunction(1, "common.j", "DoIt", emptyFunction(), this.scope);
		final JassThread named = this.globals.createThread("DoIt", Collections.emptyList(),
				TriggerExecutionScope.EMPTY);
		assertEquals(0, named.instructionPtr);
		assertEquals(-1, named.stackFrame.returnAddressInstructionPtr);
		assertNull(this.globals.getCurrentThread());
		this.globals.runThreadUntilCompletion(named);
		assertEquals(-1, named.instructionPtr);
		assertNull(this.globals.getCurrentThread());
		final JassThread queued = this.globals.createThread(0, TriggerExecutionScope.EMPTY);
		this.globals.queueThread(queued);
		assertTrue(this.globals.runThreads());
		final JassThread capturing = this.globals.createThreadCapturingReturnValue(0,
				Collections.singletonList(IntegerJassValue.of(4)), TriggerExecutionScope.EMPTY);
		assertEquals(1, capturing.stackFrame.contents.size());
		assertNotNull(capturing.stackFrame.stackBase);
		final com.etheller.interpreter.ast.value.JassValue returned =
				this.globals.runThreadUntilCompletionAndReadReturnValue(capturing, "capture",
						IntegerJassValue.ZERO);
		assertNotNull(returned);
		final JassThread codeThread = this.globals.createThread(new com.etheller.interpreter.ast.value.CodeJassValue(0),
				TriggerExecutionScope.EMPTY);
		assertEquals(0, codeThread.instructionPtr);
		this.globals.yieldCurrentThread();
		assertNull(this.globals.getCurrentThread());
		assertTrue(this.globals.copyJassStack().isEmpty());
	}

	@Test
	public void triggersAndVariableEventsObserveCallbacksAndFailures() {
		final Trigger trigger = new Trigger();
		final RecordingJassFunction action = new RecordingJassFunction(IntegerJassValue.ZERO);
		trigger.addAction(action);
		this.globals.createGlobal("hp", JassType.INTEGER);
		final com.etheller.interpreter.ast.scope.trigger.RemovableTriggerEvent event =
				this.globals.registerVariableEvent(trigger, "hp", CLimitOp.EQUAL, 3.0);
		assertNotNull(event);
		this.globals.setGlobal("hp", IntegerJassValue.of(3));
		this.globals.replayQueuedTriggers();
		assertEquals(1, action.getCalls());
		final RecordingTriggerBooleanExpression failing = new RecordingTriggerBooleanExpression(false);
		this.globals.queueTrigger(failing, TriggerExecutionScope.EMPTY, trigger, TriggerExecutionScope.EMPTY,
				TriggerExecutionScope.EMPTY);
		assertEquals(1, failing.getCalls());
		assertEquals(1, action.getCalls());
		trigger.setEnabled(false);
		this.globals.queueTrigger(null, TriggerExecutionScope.EMPTY, trigger, TriggerExecutionScope.EMPTY,
				TriggerExecutionScope.EMPTY);
		assertEquals(1, action.getCalls());
		assertFalse(trigger.isEnabled());
		try {
			this.globals.registerVariableEvent(trigger, "missing", CLimitOp.EQUAL, 3.0);
			fail("Expected IllegalArgumentException for missing variable");
		}
		catch (final IllegalArgumentException expected) {
			assertEquals("registerVariableEvent failed to find var with name: \"missing\"", expected.getMessage());
		}
	}
}
