package com.etheller.interpreter.ast.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import com.etheller.interpreter.ast.Assignable;
import com.etheller.interpreter.ast.debug.DebuggingJassFunction;
import com.etheller.interpreter.ast.debug.JassStackElement;
import com.etheller.interpreter.ast.definition.JassMethodDefinitionBlock;
import com.etheller.interpreter.ast.execution.JassThread;
import com.etheller.interpreter.ast.execution.instruction.ArithmeticInstruction;
import com.etheller.interpreter.ast.expression.ArithmeticSigns;
import com.etheller.interpreter.ast.expression.LiteralJassExpression;
import com.etheller.interpreter.ast.function.JassParameter;
import com.etheller.interpreter.ast.function.NativeJassFunction;
import com.etheller.interpreter.ast.function.RecordingAbstractJassFunction;
import com.etheller.interpreter.ast.qualifier.JassQualifier;
import com.etheller.interpreter.ast.scope.DefaultScope;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.Scope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.scope.TypeDefinition;
import com.etheller.interpreter.ast.scope.trigger.RecordingJassFunction;
import com.etheller.interpreter.ast.statement.JassThrowStatement;
import com.etheller.interpreter.ast.type.ArrayJassTypeToken;
import com.etheller.interpreter.ast.type.LiteralJassTypeToken;
import com.etheller.interpreter.ast.type.NothingJassTypeToken;
import com.etheller.interpreter.ast.type.PrimitiveJassTypeToken;
import com.etheller.interpreter.ast.value.BooleanJassValue;
import com.etheller.interpreter.ast.value.CodeJassValue;
import com.etheller.interpreter.ast.value.DummyJassValue;
import com.etheller.interpreter.ast.value.IntegerJassValue;
import com.etheller.interpreter.ast.value.JassType;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.RealJassValue;
import com.etheller.interpreter.ast.value.StringJassValue;
import com.etheller.interpreter.ast.value.visitor.ArithmeticJassValueVisitor;
import com.etheller.interpreter.ast.value.visitor.cast.TypeCastToIntegerJassValueVisitor;

import org.junit.jupiter.api.Test;

/** 职责：验证剩余值对象、函数包装、类型 token 与算术/转换 visitor 的边界和失败原因。 */
public class RemainingValueObjectContractTest {

	private final GlobalScope globals = new GlobalScope();

	private final Scope scope = new DefaultScope(this.globals);

	@Test
	public void abstractFunctionValidatesArgumentsAndRecordsLocals() {
		final List<JassParameter> parameters = new ArrayList<>();
		parameters.add(new JassParameter(JassType.INTEGER, "hp"));
		final RecordingAbstractJassFunction function = new RecordingAbstractJassFunction(parameters,
				NothingJassTypeToken.INSTANCE, "hp", IntegerJassValue.of(9));
		assertEquals(9, ((IntegerJassValue) function.call(Collections.<JassValue>singletonList(
				IntegerJassValue.of(3)), this.globals, TriggerExecutionScope.EMPTY)).getValue());
		assertEquals(1, function.getCalls());
		assertEquals(3, ((IntegerJassValue) function.getLocalValue()).getValue());
		assertEquals(1, function.getParameters().size());
		assertSame(NothingJassTypeToken.INSTANCE, function.getReturnType());
		try {
			function.call(Collections.<JassValue>emptyList(), this.globals, TriggerExecutionScope.EMPTY);
			fail("Expected JassException for argument count");
		}
		catch (final RuntimeException expected) {
			assertTrue(expected.getMessage().startsWith("Invalid number of arguments passed to function: 0 != 1"));
		}
		try {
			function.call(Collections.<JassValue>singletonList(StringJassValue.of("bad")), this.globals,
					TriggerExecutionScope.EMPTY);
			fail("Expected JassException for argument type");
		}
		catch (final RuntimeException expected) {
			assertTrue(expected.getMessage().startsWith("Invalid type string for specified argument integer"));
		}
	}

	@Test
	public void nativeFunctionDelegatesCallAndExposesMetadata() {
		final RecordingJassFunction delegate = new RecordingJassFunction(IntegerJassValue.of(4));
		final NativeJassFunction function = new NativeJassFunction(Collections.emptyList(),
				JassType.INTEGER, "Native", delegate);
		assertEquals("Native", function.getName());
		assertSame(JassType.INTEGER, function.getReturnType());
		assertSame(delegate, function.getImplementation());
		assertTrue(function.getParameters().isEmpty());
		assertEquals(4, ((IntegerJassValue) function.call(Collections.emptyList(), this.globals,
				TriggerExecutionScope.EMPTY)).getValue());
		assertEquals(1, delegate.getCalls());
	}

	@Test
	public void interfaceMethodsAndDebuggingFunctionsKeepStatementsAndStack() {
		final JassMethodDefinitionBlock withDefault = JassMethodDefinitionBlock.createInterfaceMethod(3, "common.j",
				EnumSet.noneOf(JassQualifier.class), "withDefault", Collections.emptyList(),
				NothingJassTypeToken.INSTANCE, new LiteralJassExpression(IntegerJassValue.of(7)));
		assertEquals(1, withDefault.getStatements().size());
		final JassMethodDefinitionBlock withoutDefault = JassMethodDefinitionBlock.createInterfaceMethod(
				4, "common.j", EnumSet.noneOf(JassQualifier.class), "withoutDefault",
				Collections.emptyList(), NothingJassTypeToken.INSTANCE, null);
		assertTrue(withoutDefault.getStatements().get(0) instanceof
				com.etheller.interpreter.ast.debug.DebuggingJassStatement);
		assertTrue(((com.etheller.interpreter.ast.debug.DebuggingJassStatement) withoutDefault.getStatements()
				.get(0)).getDelegate() instanceof JassThrowStatement);
		final RecordingJassFunction delegate = new RecordingJassFunction(IntegerJassValue.ZERO);
		final DebuggingJassFunction debugging = new DebuggingJassFunction(7, "common.j", "DoIt", delegate);
		assertEquals(7, debugging.getLineNo());
		assertEquals("common.j", debugging.getSourceFile());
		assertEquals("DoIt", debugging.getFunctionName());
		assertSame(delegate, debugging.getDelegate());
		debugging.call(Collections.emptyList(), this.globals, TriggerExecutionScope.EMPTY);
		assertEquals(1, delegate.getCalls());
		assertTrue(this.globals.copyJassStack().isEmpty());
		assertTrue(this.globals.getJassStack().isEmpty());
	}

	@Test
	public void typeTokensStackElementsAndCodeValuesKeepFields() {
		assertSame(JassType.INTEGER, new LiteralJassTypeToken(JassType.INTEGER).resolve(this.scope));
		assertSame(JassType.INTEGER, new PrimitiveJassTypeToken("integer").resolve(this.scope));
		assertTrue(new ArrayJassTypeToken("integer").resolve(this.scope) instanceof
				com.etheller.interpreter.ast.value.ArrayJassType);
		assertNotNull(new TypeDefinition("unit", "handle"));
		final JassStackElement element = new JassStackElement("common.j", "DoIt", 4);
		assertEquals("common.j", element.getSourceFile());
		assertEquals("DoIt", element.getFunctionName());
		element.setLineNumber(11);
		assertEquals(11, element.getLineNumber());
		assertTrue(element.toString().contains("DoIt"));
		final CodeJassValue code = new CodeJassValue(7);
		assertEquals(7, code.getUserFunctionInstructionPtr().intValue());
		assertEquals(new CodeJassValue(7), code);
		assertTrue(!code.equals(new CodeJassValue(8)));
		assertTrue(!code.equals(null));
		final JassThread thread = this.globals.createThread(0, TriggerExecutionScope.EMPTY);
		code.initStack(thread.stackFrame);
		assertNotNull(thread.stackFrame);
	}

	@Test
	public void arithmeticAndCastVisitorsDispatchedOverValueKinds() {
		final ArithmeticJassValueVisitor adding = ArithmeticJassValueVisitor.INSTANCE.reset(
				IntegerJassValue.of(3), ArithmeticSigns.ADD);
		assertEquals(10, ((IntegerJassValue) IntegerJassValue.of(7).visit(adding)).getValue());
		assertEquals(7, ((IntegerJassValue) IntegerJassValue.of(7).visit(
				ArithmeticJassValueVisitor.INSTANCE.reset(null, ArithmeticSigns.ADD))).getValue());
		assertEquals(5.5, ((RealJassValue) RealJassValue.of(2.5).visit(ArithmeticJassValueVisitor.INSTANCE
				.reset(RealJassValue.of(3.0), ArithmeticSigns.ADD))).getValue(), 0.0001);
		assertTrue(BooleanJassValue.TRUE.visit(ArithmeticJassValueVisitor.INSTANCE.reset(null,
				ArithmeticSigns.EQUALS)) instanceof BooleanJassValue);
		assertSame(DummyJassValue.PAUSE_FOR_SLEEP, DummyJassValue.PAUSE_FOR_SLEEP.visit(adding));
		try {
			new com.etheller.interpreter.ast.value.ArrayJassValue(
					(com.etheller.interpreter.ast.value.ArrayJassType) this.globals.parseArrayType("integer"))
					.visit(adding);
			fail("Expected UnsupportedOperationException for array arithmetic");
		}
		catch (final UnsupportedOperationException expected) {
			assertEquals("Cannot perform arithmetic on array", expected.getMessage());
		}
		assertEquals(2, ((IntegerJassValue) RealJassValue.of(2.5)
				.visit(TypeCastToIntegerJassValueVisitor.INSTANCE)).getValue());
		assertEquals(1, ((IntegerJassValue) BooleanJassValue.TRUE
				.visit(TypeCastToIntegerJassValueVisitor.INSTANCE)).getValue());
		assertEquals(0, ((IntegerJassValue) StringJassValue.of("7")
				.visit(TypeCastToIntegerJassValueVisitor.INSTANCE)).getValue());
		assertEquals(7, ((IntegerJassValue) new CodeJassValue(7)
				.visit(TypeCastToIntegerJassValueVisitor.INSTANCE)).getValue());
		assertEquals(0, ((IntegerJassValue) DummyJassValue.PAUSE_FOR_SLEEP
				.visit(TypeCastToIntegerJassValueVisitor.INSTANCE)).getValue());
	}

	@Test
	public void arithmeticInstructionHandlesNullOperandsAndAssignableRejectsNull() {
		final JassThread thread = this.globals.createThread(0, TriggerExecutionScope.EMPTY);
		thread.stackFrame.push(null);
		thread.stackFrame.push(null);
		new ArithmeticInstruction(ArithmeticSigns.EQUALS).run(thread);
		assertEquals(1, thread.stackFrame.contents.size());
		assertTrue(thread.stackFrame.pop() instanceof BooleanJassValue);
		final Assignable assignable = new Assignable(JassType.INTEGER);
		assignable.setValue(IntegerJassValue.of(3));
		assertEquals(3, ((IntegerJassValue) assignable.getValue()).getValue());
		assertSame(JassType.INTEGER, assignable.getType());
		try {
			assignable.setValue(null);
			fail("Expected RuntimeException for null assignment");
		}
		catch (final RuntimeException expected) {
			assertEquals("Type integer cannot be assigned to null!", expected.getMessage());
		}
		try {
			assignable.setValue(StringJassValue.of("bad"));
			fail("Expected RuntimeException for incompatible assignment");
		}
		catch (final RuntimeException expected) {
			assertEquals("Incompatible types string != integer", expected.getMessage());
		}
		assertNull(new Assignable(JassType.NOTHING).getValue());
	}
}
