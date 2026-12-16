package com.etheller.interpreter.ast.execution.instruction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import com.etheller.interpreter.ast.debug.DebuggingJassStatement;
import com.etheller.interpreter.ast.definition.JassFunctionDefinitionBlock;
import com.etheller.interpreter.ast.expression.ArithmeticJassExpression;
import com.etheller.interpreter.ast.expression.ArithmeticSigns;
import com.etheller.interpreter.ast.expression.ArrayRefJassExpression;
import com.etheller.interpreter.ast.expression.FunctionReferenceJassExpression;
import com.etheller.interpreter.ast.expression.JassExpression;
import com.etheller.interpreter.ast.expression.LiteralJassExpression;
import com.etheller.interpreter.ast.expression.NegateJassExpression;
import com.etheller.interpreter.ast.expression.NotJassExpression;
import com.etheller.interpreter.ast.expression.ReferenceJassExpression;
import com.etheller.interpreter.ast.expression.TypeCastJassExpression;
import com.etheller.interpreter.ast.qualifier.JassQualifier;
import com.etheller.interpreter.ast.scope.DefaultScope;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.Scope;
import com.etheller.interpreter.ast.statement.JassArrayedAssignmentStatement;
import com.etheller.interpreter.ast.statement.JassCallExpressionStatement;
import com.etheller.interpreter.ast.statement.JassDoNothingStatement;
import com.etheller.interpreter.ast.statement.JassExitWhenStatement;
import com.etheller.interpreter.ast.statement.JassGlobalDefinitionStatement;
import com.etheller.interpreter.ast.statement.JassGlobalStatement;
import com.etheller.interpreter.ast.statement.JassIfElseStatement;
import com.etheller.interpreter.ast.statement.JassIfStatement;
import com.etheller.interpreter.ast.statement.JassLocalDefinitionStatement;
import com.etheller.interpreter.ast.statement.JassLocalStatement;
import com.etheller.interpreter.ast.statement.JassLoopStatement;
import com.etheller.interpreter.ast.statement.JassReturnNothingStatement;
import com.etheller.interpreter.ast.statement.JassReturnStatement;
import com.etheller.interpreter.ast.statement.JassSetStatement;
import com.etheller.interpreter.ast.statement.JassStatement;
import com.etheller.interpreter.ast.statement.JassThrowStatement;
import com.etheller.interpreter.ast.type.LiteralJassTypeToken;
import com.etheller.interpreter.ast.value.BooleanJassValue;
import com.etheller.interpreter.ast.value.IntegerJassValue;
import com.etheller.interpreter.ast.value.JassType;

import org.junit.jupiter.api.Test;

/** 职责：验证语句到执行指令的分派顺序、局部编号、循环回填与全局声明结果。 */
public class InstructionAppendingTest {

	private final GlobalScope globals = new GlobalScope();

	private final Scope scope = new DefaultScope(this.globals);

	private final List<JassInstruction> instructions = new ArrayList<>();

	private final InstructionAppendingJassStatementVisitor visitor =
			new InstructionAppendingJassStatementVisitor(this.instructions, this.scope, Collections.emptyList());

	private final JassExpression literal = new LiteralJassExpression(new IntegerJassValue(7));

	private final JassExpression condition = new LiteralJassExpression(BooleanJassValue.TRUE);

	private final LiteralJassTypeToken integerType = new LiteralJassTypeToken(JassType.INTEGER);

	@Test
	public void simpleStatementsAppendFixedInstructionSequences() {
		new JassDoNothingStatement().accept(this.visitor);
		assertEquals(1, this.instructions.size());
		assertTrue(this.instructions.get(0) instanceof DoNothingInstruction);
		new JassReturnStatement(this.literal).accept(this.visitor);
		assertTrue(this.instructions.get(1) instanceof PushLiteralInstruction);
		assertTrue(this.instructions.get(2) instanceof ReturnInstruction);
		new JassReturnNothingStatement().accept(this.visitor);
		assertTrue(this.instructions.get(3) instanceof PushLiteralInstruction);
		assertTrue(this.instructions.get(4) instanceof ReturnInstruction);
		new JassCallExpressionStatement(this.literal).accept(this.visitor);
		assertTrue(this.instructions.get(6) instanceof PopInstruction);
		final JassThrowStatement throwing = new JassThrowStatement(1, "common.j", "bad state");
		throwing.accept(this.visitor);
		assertTrue(this.instructions.get(7) instanceof JassThrowInstruction);
		assertNull(new DebuggingJassStatement(3, new JassDoNothingStatement()).accept(this.visitor));
	}

	@Test
	public void expressionStatementsAppendOperatorsAndReferences() {
		this.globals.createGlobal("hp", JassType.INTEGER);
		new ReferenceJassExpression("hp").accept(this.visitor);
		assertTrue(this.instructions.get(0) instanceof GlobalReferenceInstruction);
		new NegateJassExpression(this.literal).accept(this.visitor);
		assertTrue(this.instructions.get(2) instanceof NegateInstruction);
		new NotJassExpression(this.condition).accept(this.visitor);
		assertTrue(this.instructions.get(4) instanceof NotInstruction);
		new ArithmeticJassExpression(this.literal, this.literal, ArithmeticSigns.ADD).accept(this.visitor);
		assertTrue(this.instructions.get(7) instanceof ArithmeticInstruction);
		final JassFunctionDefinitionBlock function = new JassFunctionDefinitionBlock(1, "common.j",
				EnumSet.noneOf(JassQualifier.class), "DoIt", Collections.emptyList(), Collections.emptyList(),
				this.integerType);
		function.define(this.scope, new com.etheller.interpreter.ast.util.JassProgram());
		final int before = this.instructions.size();
		new FunctionReferenceJassExpression("DoIt").accept(this.visitor);
		assertEquals(before + 1, this.instructions.size());
		assertTrue(this.instructions.get(this.instructions.size() - 1) instanceof PushLiteralInstruction);
		new TypeCastJassExpression(this.literal, JassType.REAL).accept(this.visitor);
		assertTrue(this.instructions.get(this.instructions.size() - 1) instanceof TypeCastInstruction);
	}

	@Test
	public void localStatementsRegisterLocalIdsAndInsertTypeChecks() {
		assertEquals(-1, this.visitor.getLocalId("hp"));
		final JassLocalStatement local = new JassLocalStatement("hp", this.integerType);
		local.accept(this.visitor);
		assertEquals(0, this.visitor.getLocalId("hp"));
		assertTrue(this.instructions.get(0) instanceof PushLiteralInstruction);
		final JassLocalDefinitionStatement definition = new JassLocalDefinitionStatement("level", this.integerType,
				this.literal);
		definition.accept(this.visitor);
		assertEquals(1, this.visitor.getLocalId("level"));
		assertTrue(this.instructions.get(this.instructions.size() - 1) instanceof TypeCheckInstruction);
		new JassSetStatement("hp", this.literal).accept(this.visitor);
		assertTrue(this.instructions.get(this.instructions.size() - 1) instanceof LocalAssignmentInstruction);
	}

	@Test
	public void globalStatementsCreateGlobalsInScope() {
		final JassGlobalStatement global = new JassGlobalStatement(EnumSet.noneOf(JassQualifier.class), "mana",
				this.integerType);
		global.accept(this.visitor);
		assertEquals(0, this.instructions.size());
		assertTrue(this.globals.getGlobalId("mana") >= 0);
		final JassGlobalDefinitionStatement definition = new JassGlobalDefinitionStatement(
				EnumSet.noneOf(JassQualifier.class), "energy", this.integerType, this.literal);
		definition.accept(this.visitor);
		assertEquals(2, this.instructions.size());
		assertTrue(this.instructions.get(0) instanceof PushLiteralInstruction);
		assertTrue(this.instructions.get(1) instanceof GlobalAssignmentInstruction);
	}

	@Test
	public void controlFlowStatementsBackfillBranchTargets() {
		final List<JassStatement> body = new ArrayList<>();
		body.add(new JassDoNothingStatement());
		new JassIfStatement(this.condition, body).accept(this.visitor);
		assertTrue(this.instructions.get(1) instanceof InvertedConditionalBranchInstruction);
		new JassIfElseStatement(this.condition, body, body).accept(this.visitor);
		assertTrue(this.instructions.get(this.instructions.size() - 2) instanceof BranchInstruction);
		final List<JassStatement> loopBody = new ArrayList<>();
		loopBody.add(new JassExitWhenStatement(this.condition));
		new JassLoopStatement(loopBody).accept(this.visitor);
		assertTrue(this.instructions.get(this.instructions.size() - 1) instanceof BranchInstruction);
		for (final JassInstruction instruction : this.instructions) {
			assertTrue(instruction != null);
		}
	}

	@Test
	public void arrayStatementsAppendAssignmentAndReferenceInstructions() {
		this.globals.createGlobalArray("items", this.globals.parseArrayType("integer"));
		new JassArrayedAssignmentStatement("items", this.literal, this.literal).accept(this.visitor);
		assertTrue(this.instructions.get(this.instructions.size() - 1) instanceof GlobalArrayAssignmentInstruction);
		final int before = this.instructions.size();
		new ArrayRefJassExpression("items", this.literal).accept(this.visitor);
		assertTrue(this.instructions.size() > before);
		assertTrue(this.instructions.get(this.instructions.size() - 1) instanceof ArrayReferenceInstruction);
	}
}
