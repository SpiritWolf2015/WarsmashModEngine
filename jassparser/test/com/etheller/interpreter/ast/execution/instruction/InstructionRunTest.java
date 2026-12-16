package com.etheller.interpreter.ast.execution.instruction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.etheller.interpreter.ast.debug.JassException;
import com.etheller.interpreter.ast.definition.JassMethodDefinitionBlock;
import com.etheller.interpreter.ast.execution.JassStackFrame;
import com.etheller.interpreter.ast.execution.JassThread;
import com.etheller.interpreter.ast.expression.ArithmeticSigns;
import com.etheller.interpreter.ast.function.DefaultNativeFunction;
import com.etheller.interpreter.ast.function.NativeJassFunction;
import com.etheller.interpreter.ast.qualifier.JassQualifier;
import com.etheller.interpreter.ast.scope.DefaultScope;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.struct.JassStructMemberType;
import com.etheller.interpreter.ast.util.TestExtensibleHandle;
import com.etheller.interpreter.ast.value.ArrayJassType;
import com.etheller.interpreter.ast.value.ArrayJassValue;
import com.etheller.interpreter.ast.value.BooleanJassValue;
import com.etheller.interpreter.ast.value.HandleJassType;
import com.etheller.interpreter.ast.value.HandleJassValue;
import com.etheller.interpreter.ast.value.IntegerJassValue;
import com.etheller.interpreter.ast.value.JassType;
import com.etheller.interpreter.ast.value.MethodJassValue;
import com.etheller.interpreter.ast.value.RealJassValue;
import com.etheller.interpreter.ast.value.StringJassValue;
import com.etheller.interpreter.ast.value.StructJassType;
import com.etheller.interpreter.ast.value.StructJassValue;
import com.etheller.interpreter.ast.value.visitor.cast.TypeCastToIntegerJassValueVisitor;

import org.junit.jupiter.api.Test;

/** 职责：用固定栈帧与作用域断言执行指令的指针跳转、栈内容、类型转换与失败原因。 */
public class InstructionRunTest {

	private final GlobalScope globals = new GlobalScope();

	private final IntegerJassValue seven = new IntegerJassValue(7);

	@Test
	public void stackInstructionsPushDuplicatePopAndDoNothing() {
		final JassThread thread = thread();
		new PushLiteralInstruction(this.seven).run(thread);
		assertEquals(1, thread.stackFrame.contents.size());
		assertSame(this.seven, thread.stackFrame.peek());
		PeekInstruction.INSTANCE.run(thread);
		assertEquals(2, thread.stackFrame.contents.size());
		assertSame(this.seven, thread.stackFrame.peek());
		PopInstruction.INSTANCE.run(thread);
		assertEquals(1, thread.stackFrame.contents.size());
		DoNothingInstruction.INSTANCE.run(thread);
		BeginLoopInstruction unusedLoopMarker = new BeginLoopInstruction();
		unusedLoopMarker.run(thread);
		assertEquals(1, thread.stackFrame.contents.size());
		PopInstruction.INSTANCE.run(thread);
		assertEquals(0, thread.stackFrame.contents.size());
	}

	@Test
	public void branchInstructionsMoveInstructionPointerByCondition() {
		final JassThread thread = thread();
		new BranchInstruction(5).run(thread);
		assertEquals(5, thread.instructionPtr);
		assertEquals("BranchInstruction [newInstructionPointer=5]", new BranchInstruction(5).toString());
		try {
			new BranchInstruction(-1);
			fail("expected IllegalStateException for invalid branch target");
		}
		catch (final IllegalStateException exc) {
			assertEquals("Cannot branch to nowhere!", exc.getMessage());
		}
		thread.stackFrame.push(BooleanJassValue.TRUE);
		new ConditionalBranchInstruction(7).run(thread);
		assertEquals(7, thread.instructionPtr);
		assertEquals(0, thread.stackFrame.contents.size());
		thread.stackFrame.push(BooleanJassValue.FALSE);
		new ConditionalBranchInstruction(9).run(thread);
		assertEquals(7, thread.instructionPtr);
		thread.stackFrame.push(BooleanJassValue.FALSE);
		new InvertedConditionalBranchInstruction(11).run(thread);
		assertEquals(11, thread.instructionPtr);
		thread.stackFrame.push(BooleanJassValue.TRUE);
		new InvertedConditionalBranchInstruction(13).run(thread);
		assertEquals(11, thread.instructionPtr);
		final JassThread failing = thread();
		failing.stackFrame.push(this.seven);
		try {
			new ConditionalBranchInstruction(3).run(failing);
			fail("expected IllegalStateException for non-boolean branch condition");
		}
		catch (final IllegalStateException exc) {
			assertTrue(exc.getMessage().startsWith("Unable to convert"));
		}
	}

	@Test
	public void arithmeticAndUnaryInstructionsApplyFixedOperands() {
		final JassThread thread = thread();
		thread.stackFrame.push(new IntegerJassValue(3));
		thread.stackFrame.push(new IntegerJassValue(4));
		new ArithmeticInstruction(ArithmeticSigns.ADD).run(thread);
		assertEquals(7, ((IntegerJassValue) thread.stackFrame.peek()).getValue());
		new NegateInstruction().run(thread);
		assertEquals(-7, ((IntegerJassValue) thread.stackFrame.peek()).getValue());
		thread.stackFrame.push(BooleanJassValue.TRUE);
		new NotInstruction().run(thread);
		assertSame(BooleanJassValue.FALSE, thread.stackFrame.peek());
		final JassThread nullThread = threadWithNullOperands();
		new ArithmeticInstruction(ArithmeticSigns.ADD).run(nullThread);
		assertEquals("nullnull", ((StringJassValue) nullThread.stackFrame.peek()).getValue());
	}

	@Test
	public void metadataInstructionsSetDebugLineReturnAddressAndFunctionName() {
		final JassThread thread = thread();
		new SetDebugLineNoInstruction(12).run(thread);
		assertEquals(12, thread.stackFrame.debugLineNo);
		new SetReturnAddrInstruction(9).run(thread);
		assertEquals(9, thread.stackFrame.returnAddressInstructionPtr);
		final BeginFunctionInstruction begin = new BeginFunctionInstruction(3, "common.j", "DoIt");
		begin.run(thread);
		assertSame(begin, thread.stackFrame.functionNameMetaData);
		assertEquals(3, begin.getLineNo());
		assertEquals("common.j", begin.getSourceFile());
		assertEquals("DoIt", begin.getName());
		assertEquals("BeginFunctionInstruction [lineNo=3, sourceFile=common.j, name=DoIt]", begin.toString());
		final JassThread empty = thread();
		empty.stackFrame = null;
		try {
			begin.run(empty);
			fail("expected IllegalStateException for missing stack frame");
		}
		catch (final IllegalStateException exc) {
			assertNull(exc.getMessage());
		}
	}

	@Test
	public void globalAndLocalInstructionsReadAndWriteByIndex() {
		this.globals.createGlobal("hp", JassType.INTEGER);
		final int globalId = this.globals.getGlobalId("hp");
		final JassThread thread = thread();
		new GlobalReferenceInstruction(globalId).run(thread);
		assertEquals(0, ((IntegerJassValue) thread.stackFrame.peek()).getValue());
		PopInstruction.INSTANCE.run(thread);
		thread.stackFrame.push(new IntegerJassValue(5));
		new GlobalAssignmentInstruction(globalId).run(thread);
		assertEquals(5, ((IntegerJassValue) this.globals.getGlobal("hp")).getValue());
		thread.stackFrame.push(new IntegerJassValue(8));
		new LocalReferenceInstruction(0).run(thread);
		assertEquals(2, thread.stackFrame.contents.size());
		thread.stackFrame.push(new IntegerJassValue(9));
		new LocalAssignmentInstruction(0).run(thread);
		assertEquals(9, ((IntegerJassValue) thread.stackFrame.contents.get(0)).getValue());
		final JassThread arrayThread = thread();
		new DeclareLocalArrayInstruction(new ArrayJassType(JassType.INTEGER)).run(arrayThread);
		assertTrue(arrayThread.stackFrame.peek() instanceof ArrayJassValue);
		arrayThread.stackFrame.push(new IntegerJassValue(2));
		arrayThread.stackFrame.push(new IntegerJassValue(11));
		new LocalArrayAssignmentInstruction(0).run(arrayThread);
		assertEquals(11, ((IntegerJassValue) ((ArrayJassValue) arrayThread.stackFrame.contents.get(0)).get(2))
				.getValue());
		arrayThread.stackFrame.push(new IntegerJassValue(-1));
		arrayThread.stackFrame.push(new IntegerJassValue(3));
		try {
			new LocalArrayAssignmentInstruction(0).run(arrayThread);
			fail("expected JassException for illegal local array index");
		}
		catch (final JassException exc) {
			assertTrue(exc.getMessage().startsWith("Attempted to assign 0[-1]"));
		}
	}

	@Test
	public void globalArrayInstructionsHonorBoundsAndReportFailures() {
		this.globals.createGlobalArray("items", this.globals.parseArrayType("integer"));
		final int globalId = this.globals.getGlobalId("items");
		final JassThread thread = thread();
		thread.stackFrame.push(new IntegerJassValue(3));
		thread.stackFrame.push(new IntegerJassValue(6));
		new GlobalArrayAssignmentInstruction(globalId).run(thread);
		final ArrayJassValue array = (ArrayJassValue) this.globals.getGlobalById(globalId);
		assertEquals(6, ((IntegerJassValue) array.get(3)).getValue());
		assertEquals(0, thread.stackFrame.contents.size());
		this.globals.createGlobal("plain", JassType.INTEGER);
		final JassThread notArray = thread();
		notArray.stackFrame.push(new IntegerJassValue(0));
		notArray.stackFrame.push(new IntegerJassValue(1));
		try {
			new GlobalArrayAssignmentInstruction(this.globals.getGlobalId("plain")).run(notArray);
			fail("expected JassException for non-array global");
		}
		catch (final JassException exc) {
			assertTrue(exc.getMessage().startsWith("Not an array"));
		}
		final JassThread reading = thread();
		reading.stackFrame.push(array);
		reading.stackFrame.push(new IntegerJassValue(3));
		new ArrayReferenceInstruction().run(reading);
		assertEquals(6, ((IntegerJassValue) reading.stackFrame.peek()).getValue());
		final JassThread badReference = thread();
		badReference.stackFrame.push(null);
		badReference.stackFrame.push(new IntegerJassValue(0));
		try {
			new ArrayReferenceInstruction().run(badReference);
			fail("expected RuntimeException for uninitialized array");
		}
		catch (final RuntimeException exc) {
			assertEquals("Unable to use subscript on uninitialized variable", exc.getMessage());
		}
	}

	@Test
	public void typeCastAndTypeCheckInstructionsConvertAndRejectTypes() {
		final JassThread thread = thread();
		thread.stackFrame.push(new RealJassValue(2.5));
		new TypeCastInstruction(TypeCastToIntegerJassValueVisitor.INSTANCE, IntegerJassValue.ZERO).run(thread);
		assertEquals(2, ((IntegerJassValue) thread.stackFrame.peek()).getValue());
		thread.stackFrame.push(null);
		new TypeCastInstruction(TypeCastToIntegerJassValueVisitor.INSTANCE, IntegerJassValue.ZERO).run(thread);
		assertSame(IntegerJassValue.ZERO, thread.stackFrame.pop());
		thread.stackFrame.push(new IntegerJassValue(3));
		new TypeCheckInstruction(JassType.INTEGER).run(thread);
		assertEquals(2, thread.stackFrame.contents.size());
		thread.stackFrame.push(new StringJassValue("bad"));
		try {
			new TypeCheckInstruction(JassType.INTEGER).run(thread);
			fail("expected RuntimeException for incompatible type check");
		}
		catch (final RuntimeException exc) {
			assertEquals("Incompatible types string != integer", exc.getMessage());
		}
		thread.stackFrame.push(null);
		try {
			new TypeCheckInstruction(JassType.INTEGER).run(thread);
			fail("expected RuntimeException for null type check");
		}
		catch (final RuntimeException exc) {
			assertEquals("Type integer cannot be assigned to null!", exc.getMessage());
		}
	}

	@Test
	public void structInstructionsAllocateExtendAndAccessMembers() {
		final StructJassType hero = new StructJassType(JassType.INTEGER, "Hero");
		final List<JassStructMemberType> memberTypes = new ArrayList<>();
		memberTypes.add(new JassStructMemberType(EnumSet.noneOf(JassQualifier.class), JassType.INTEGER, "hp", null));
		hero.buildMethodTable(new DefaultScope(new GlobalScope()), new ArrayList<JassMethodDefinitionBlock>(),
				memberTypes);
		assertTrue(hero.getMethodTable().size() > 0);
		final StructJassType child = new StructJassType(hero, "Child");
		final JassThread thread = thread();
		new AllocateInstruction(hero).run(thread);
		final StructJassValue value = (StructJassValue) thread.stackFrame.peek();
		assertSame(hero, value.getType());
		new AllocateStructAsNewTypeInstruction(child).run(thread);
		assertSame(child, value.getType());
		final JassThread memberThread = thread();
		memberThread.stackFrame.push(new IntegerJassValue(4));
		memberThread.stackFrame.push(value);
		new SetStructMemberInstruction(0).run(memberThread);
		assertEquals(0, memberThread.stackFrame.contents.size());
		final JassThread structThread = thread();
		structThread.stackFrame.push(value);
		new StructMemberReferenceInstruction(0).run(structThread);
		assertEquals(4, ((IntegerJassValue) structThread.stackFrame.peek()).getValue());
		final JassThread methodThread = thread();
		methodThread.stackFrame.push(new StructJassValue(hero, null));
		new MethodReferenceInstruction(0).run(methodThread);
		assertTrue(methodThread.stackFrame.peek() instanceof MethodJassValue);
		final JassThread virtualThread = thread();
		virtualThread.stackFrame.push(new StructJassValue(hero, null));
		new VirtualBranchInstruction(0, 0).run(virtualThread);
		assertTrue(virtualThread.instructionPtr >= 0);
		final TestExtensibleHandle recorder = new TestExtensibleHandle();
		final HandleJassType unit = new HandleJassType(null, "unit");
		final JassThread handleThread = thread();
		handleThread.stackFrame.push(new HandleJassValue(unit, recorder));
		new ExtendHandleInstruction(child).run(handleThread);
		assertEquals(1, recorder.getSetCalls());
		assertSame(child, ((StructJassValue) handleThread.stackFrame.peek()).getType());
		final JassThread plainHandle = thread();
		plainHandle.stackFrame.push(new HandleJassValue(unit, "plain"));
		new ExtendHandleInstruction(child).run(plainHandle);
		assertSame(child, ((StructJassValue) plainHandle.stackFrame.peek()).getType());
	}

	@Test
	public void frameAndThrowInstructionsRestoreStackAndReportFailure() {
		final JassThread thread = thread();
		thread.stackFrame.push(new IntegerJassValue(1));
		thread.stackFrame.push(new IntegerJassValue(2));
		new NewStackFrameInstruction(9, 2).run(thread);
		assertEquals(0, thread.stackFrame.stackBase.contents.size());
		assertEquals(2, thread.stackFrame.contents.size());
		assertEquals(9, thread.stackFrame.returnAddressInstructionPtr);
		PopInstruction.INSTANCE.run(thread);
		ReturnInstruction.INSTANCE.run(thread);
		assertEquals(1, thread.stackFrame.contents.size());
		assertEquals(9, thread.instructionPtr);
		try {
			new JassThrowInstruction("bad state").run(thread);
			fail("expected JassException for explicit throw");
		}
		catch (final JassException exc) {
			assertTrue(exc.getMessage().startsWith("bad state"));
		}
	}

	@Test
	public void nativeInstructionCallsRegisteredImplementationAndReturns() {
		final String nativeName = "TestNative";
		final NativeJassFunction function = new NativeJassFunction(new ArrayList<>(), JassType.INTEGER,
				nativeName, new DefaultNativeFunction(JassType.INTEGER));
		this.globals.defineFunction(1, "common.j", nativeName, function);
		final JassThread thread = thread();
		thread.stackFrame.stackBase = new JassStackFrame();
		new NativeInstruction(0, 0).run(thread);
		assertEquals(1, thread.stackFrame.contents.size());
		assertSame(JassType.INTEGER.getNullValue(), thread.stackFrame.peek());
	}

	@Test
	public void localsAndLoopImplKeepTheirAssemblyState() {
		final Map<String, Integer> ids = new HashMap<>();
		ids.put("hp", 0);
		final Map<String, JassType> types = new HashMap<>();
		types.put("hp", JassType.INTEGER);
		final Locals locals = new Locals(ids, types, 1);
		assertNotNull(locals);
		final LoopImpl loop = new LoopImpl();
		assertNotNull(loop);
		assertTrue(loop.exitWhenInstPtrs.isEmpty());
	}

	private JassThread thread() {
		return this.globals.createThread(0, TriggerExecutionScope.EMPTY);
	}

	private JassThread threadWithNullOperands() {
		final JassThread thread = thread();
		thread.stackFrame.push(null);
		thread.stackFrame.push(null);
		return thread;
	}
}
