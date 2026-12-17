package com.etheller.interpreter.ast.execution.instruction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import com.etheller.interpreter.ast.definition.JassMethodDefinitionBlock;
import com.etheller.interpreter.ast.expression.AllocateAsNewTypeExpression;
import com.etheller.interpreter.ast.expression.ArithmeticJassExpression;
import com.etheller.interpreter.ast.expression.ArithmeticSigns;
import com.etheller.interpreter.ast.expression.ExtendHandleExpression;
import com.etheller.interpreter.ast.expression.FunctionCallJassExpression;
import com.etheller.interpreter.ast.expression.FunctionReferenceJassExpression;
import com.etheller.interpreter.ast.expression.JassExpression;
import com.etheller.interpreter.ast.expression.JassNewExpression;
import com.etheller.interpreter.ast.expression.LiteralJassExpression;
import com.etheller.interpreter.ast.expression.MemberJassExpression;
import com.etheller.interpreter.ast.expression.MethodCallJassExpression;
import com.etheller.interpreter.ast.expression.MethodReferenceJassExpression;
import com.etheller.interpreter.ast.expression.ParentlessMethodCallJassExpression;
import com.etheller.interpreter.ast.expression.ReferenceJassExpression;
import com.etheller.interpreter.ast.expression.TypeCastJassExpression;
import com.etheller.interpreter.ast.function.DefaultNativeFunction;
import com.etheller.interpreter.ast.function.NativeJassFunction;
import com.etheller.interpreter.ast.function.UserJassFunction;
import com.etheller.interpreter.ast.qualifier.JassQualifier;
import com.etheller.interpreter.ast.scope.DefaultScope;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.Scope;
import com.etheller.interpreter.ast.statement.JassIfElseIfStatement;
import com.etheller.interpreter.ast.statement.JassIfStatement;
import com.etheller.interpreter.ast.statement.JassSetMemberStatement;
import com.etheller.interpreter.ast.statement.JassStatement;
import com.etheller.interpreter.ast.struct.JassStructMemberType;
import com.etheller.interpreter.ast.type.NothingJassTypeToken;
import com.etheller.interpreter.ast.value.BooleanJassValue;
import com.etheller.interpreter.ast.value.IntegerJassValue;
import com.etheller.interpreter.ast.value.JassType;
import com.etheller.interpreter.ast.value.StaticStructTypeJassValue;
import com.etheller.interpreter.ast.value.StructJassType;

import org.junit.jupiter.api.Test;

/** 职责：验证语句指令追加 visitor 剩余的函数调用、引用、短路、结构体成员与方法分派失败等价类。 */
public class InstructionAppendingRemainingContractTest {

	private final GlobalScope globals = new GlobalScope();

	private final Scope scope = new DefaultScope(this.globals);

	private final List<JassInstruction> instructions = new ArrayList<>();

	private final InstructionAppendingJassStatementVisitor visitor =
			new InstructionAppendingJassStatementVisitor(this.instructions, this.scope, Collections.emptyList());

	private final JassExpression literal = new LiteralJassExpression(IntegerJassValue.of(7));

	private final JassExpression condition = new LiteralJassExpression(BooleanJassValue.TRUE);

	private static List<JassExpression> args(final JassExpression... expressions) {
		return Arrays.asList(expressions);
	}

	private static List<JassStatement> body(final JassStatement... statements) {
		return Arrays.asList(statements);
	}

	private void assertLast(final Class<?> expected) {
		assertTrue(expected.isInstance(this.instructions.get(this.instructions.size() - 1)));
	}

	private void defineFunctions() {
		this.globals.defineFunction(1, "common.j", "DoIt", new UserJassFunction(
				EnumSet.noneOf(JassQualifier.class), Collections.emptyList(), Collections.emptyList(),
				JassType.NOTHING), this.scope);
		this.globals.defineFunction(1, "common.j", "Native", new NativeJassFunction(Collections.emptyList(),
				JassType.NOTHING, "Native", new DefaultNativeFunction(JassType.NOTHING)));
	}

	private StructJassType defineStructWithMethod(final String methodName, final boolean isStatic,
			final boolean privateMember) {
		final StructJassType type = new StructJassType(JassType.ANY_STRUCT_TYPE, "Pair");
		final List<JassStructMemberType> staticMembers = new ArrayList<>();
		staticMembers.add(new JassStructMemberType(
				privateMember ? EnumSet.of(JassQualifier.PRIVATE) : EnumSet.noneOf(JassQualifier.class),
				JassType.INTEGER, "count", null));
		final StaticStructTypeJassValue staticValue = new StaticStructTypeJassValue(type, staticMembers);
		this.globals.createGlobal("Pair", staticValue, staticValue);
		final List<JassStatement> statements = new ArrayList<>();
		statements.add(new com.etheller.interpreter.ast.statement.JassReturnNothingStatement());
		final List<JassMethodDefinitionBlock> methods = new ArrayList<>();
		methods.add(new JassMethodDefinitionBlock(1, "common.j",
				isStatic ? EnumSet.of(JassQualifier.STATIC) : EnumSet.noneOf(JassQualifier.class), methodName,
				statements, Collections.emptyList(), NothingJassTypeToken.INSTANCE));
		type.buildMethodTable(this.scope, methods, Collections.emptyList());
		return type;
	}

	@Test
	public void functionCallsAppendBranchNativeTypeCastAndFailureReasons() {
		this.defineFunctions();
		new com.etheller.interpreter.ast.statement.JassCallStatement("DoIt", args()).accept(this.visitor);
		assertEquals(3, this.instructions.size());
		assertTrue(this.instructions.get(0) instanceof NewStackFrameInstruction);
		assertTrue(this.instructions.get(1) instanceof BranchInstruction);
		this.assertLast(PopInstruction.class);
		this.instructions.clear();
		new com.etheller.interpreter.ast.statement.JassCallStatement("Native", args()).accept(this.visitor);
		assertTrue(this.instructions.get(1) instanceof NativeInstruction);
		this.assertLast(PopInstruction.class);
		this.instructions.clear();
		new FunctionCallJassExpression("DoIt", args()).accept(this.visitor);
		assertTrue(this.instructions.get(1) instanceof BranchInstruction);
		this.instructions.clear();
		new ParentlessMethodCallJassExpression("integer", args(this.literal)).accept(this.visitor);
		assertTrue(this.instructions.get(0) instanceof PushLiteralInstruction);
		this.assertLast(TypeCastInstruction.class);
		this.instructions.clear();
		new com.etheller.interpreter.ast.statement.JassCallStatement("integer", args(this.literal))
				.accept(this.visitor);
		this.assertLast(PopInstruction.class);
		try {
			new com.etheller.interpreter.ast.statement.JassCallStatement("unknown", args(this.literal))
					.accept(this.visitor);
			fail("Expected JassException for undefined one-argument function");
		}
		catch (final RuntimeException expected) {
			assertTrue(expected.getMessage().startsWith("Undefined function: unknown"));
		}
		try {
			new com.etheller.interpreter.ast.statement.JassCallStatement("unknown",
					args(this.literal, this.literal)).accept(this.visitor);
			fail("Expected JassException for undefined multi-argument function");
		}
		catch (final RuntimeException expected) {
			assertTrue(expected.getMessage().startsWith("Undefined function: unknown"));
		}
	}

	@Test
	public void referencesResolveGlobalsAndRejectUnknownIdentifiers() {
		try {
			new ReferenceJassExpression("missing").accept(this.visitor);
			fail("Expected IllegalArgumentException for unknown identifier");
		}
		catch (final IllegalArgumentException expected) {
			assertEquals("No such identifier: missing", expected.getMessage());
		}
		this.globals.createGlobal("hp", JassType.INTEGER);
		new ReferenceJassExpression("hp").accept(this.visitor);
		this.assertLast(GlobalReferenceInstruction.class);
		try {
			new FunctionReferenceJassExpression("missing").accept(this.visitor);
			fail("Expected RuntimeException for unknown function reference");
		}
		catch (final RuntimeException expected) {
			assertEquals("Unable to find function: missing", expected.getMessage());
		}
		this.defineFunctions();
		new FunctionReferenceJassExpression("DoIt").accept(this.visitor);
		this.assertLast(PushLiteralInstruction.class);
	}

	@Test
	public void shortCircuitAndElseIfAppendConditionalBranches() {
		new ArithmeticJassExpression(this.condition, this.condition, ArithmeticSigns.OR).accept(this.visitor);
		assertTrue(this.instructions.get(0) instanceof PushLiteralInstruction);
		assertTrue(this.instructions.get(1) instanceof PeekInstruction);
		assertTrue(this.instructions.get(2) instanceof ConditionalBranchInstruction);
		assertTrue(this.instructions.get(this.instructions.size() - 1) instanceof ArithmeticInstruction);
		this.instructions.clear();
		new ArithmeticJassExpression(this.condition, this.condition, ArithmeticSigns.AND).accept(this.visitor);
		assertTrue(this.instructions.get(2) instanceof InvertedConditionalBranchInstruction);
		this.instructions.clear();
		final JassIfElseIfStatement elseif = new JassIfElseIfStatement(this.condition,
				body(new com.etheller.interpreter.ast.statement.JassDoNothingStatement()),
				new JassIfStatement(this.condition, Collections.emptyList()));
		elseif.accept(this.visitor);
		assertTrue(this.instructions.get(1) instanceof InvertedConditionalBranchInstruction);
		assertTrue(this.instructions.get(3) instanceof BranchInstruction);
		assertTrue(this.instructions.get(5) instanceof InvertedConditionalBranchInstruction);
	}

	@Test
	public void structExpressionsAppendMemberMethodAndAllocationInstructions() {
		final StructJassType type = this.defineStructWithMethod("extra", true, false);
		final StaticStructTypeJassValue staticValue =
				(StaticStructTypeJassValue) this.globals.getGlobal("Pair");
		final LiteralJassExpression structLiteral = new LiteralJassExpression(staticValue);
		new MemberJassExpression(structLiteral, "count").accept(this.visitor);
		this.assertLast(StructMemberReferenceInstruction.class);
		this.instructions.clear();
		new JassSetMemberStatement(structLiteral, "count", this.literal).accept(this.visitor);
		this.assertLast(SetStructMemberInstruction.class);
		this.instructions.clear();
		new MethodCallJassExpression(structLiteral, "extra", args()).accept(this.visitor);
		assertTrue(this.instructions.get(0) instanceof NewStackFrameInstruction);
		assertTrue(this.instructions.get(1) instanceof BranchInstruction);
		this.instructions.clear();
		new MethodReferenceJassExpression(structLiteral, "extra").accept(this.visitor);
		this.assertLast(PushLiteralInstruction.class);
		this.instructions.clear();
		new JassNewExpression(type).accept(this.visitor);
		this.assertLast(AllocateInstruction.class);
		this.instructions.clear();
		new AllocateAsNewTypeExpression(this.literal, type).accept(this.visitor);
		this.assertLast(AllocateStructAsNewTypeInstruction.class);
		this.instructions.clear();
		new ExtendHandleExpression(this.literal, type).accept(this.visitor);
		this.assertLast(ExtendHandleInstruction.class);
		this.instructions.clear();
		new TypeCastJassExpression(this.literal, JassType.INTEGER).accept(this.visitor);
		this.assertLast(TypeCastInstruction.class);
	}

	@Test
	public void structAccessFailuresReportEnglishReasons() {
		this.defineStructWithMethod("extra", true, true);
		final StaticStructTypeJassValue staticValue =
				(StaticStructTypeJassValue) this.globals.getGlobal("Pair");
		final LiteralJassExpression structLiteral = new LiteralJassExpression(staticValue);
		try {
			new MemberJassExpression(structLiteral, "count").accept(this.visitor);
			fail("Expected JassException for private member access");
		}
		catch (final RuntimeException expected) {
			assertTrue(expected.getMessage()
					.startsWith("Attempted to access private member when it is not allowed: count"));
		}
		try {
			new TypeCastJassExpression(this.literal, JassType.ANY_STRUCT_TYPE).accept(this.visitor);
			fail("Expected IllegalArgumentException for unsupported cast");
		}
		catch (final IllegalArgumentException expected) {
			assertEquals("Unable to build code for casting to type: structtype", expected.getMessage());
		}
	}

	@Test
	public void enclosingStructTypeRejectsNonStaticMethodWithoutThis() {
		final StructJassType type = this.defineStructWithMethod("extra", false, false);
		final StaticStructTypeJassValue staticType = new StaticStructTypeJassValue(type, Collections.emptyList());
		this.globals.createGlobal("thistype", staticType, staticType);
		final List<JassInstruction> localInstructions = new ArrayList<>();
		final InstructionAppendingJassStatementVisitor enclosingVisitor =
				new InstructionAppendingJassStatementVisitor(localInstructions, this.scope, Collections.emptyList());
		try {
			new ParentlessMethodCallJassExpression("extra", args()).accept(enclosingVisitor);
			fail("Expected JassException for nonstatic method without this");
		}
		catch (final RuntimeException expected) {
			assertTrue(expected.getMessage()
					.startsWith("Attempt to call nonstatic method without 'this' context: extra"));
		}
		assertNull(this.globals.getCurrentThread());
	}
}
