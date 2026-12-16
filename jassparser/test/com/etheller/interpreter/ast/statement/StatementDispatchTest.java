package com.etheller.interpreter.ast.statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import com.etheller.interpreter.ast.debug.DebuggingJassStatement;
import com.etheller.interpreter.ast.expression.JassExpression;
import com.etheller.interpreter.ast.expression.LiteralJassExpression;
import com.etheller.interpreter.ast.expression.ReferenceJassExpression;
import com.etheller.interpreter.ast.qualifier.JassQualifier;
import com.etheller.interpreter.ast.type.LiteralJassTypeToken;
import com.etheller.interpreter.ast.value.IntegerJassValue;
import com.etheller.interpreter.ast.value.JassType;

import org.junit.jupiter.api.Test;

/** 职责：验证各语句节点的 visitor 分派标签、回调次数与字段装配契约。 */
public class StatementDispatchTest {

	private final RecordingJassStatementVisitor recorder = new RecordingJassStatementVisitor();

	private final JassExpression expression = new LiteralJassExpression(new IntegerJassValue(7));

	private final JassExpression other = new ReferenceJassExpression("value");

	private final LiteralJassTypeToken type = new LiteralJassTypeToken(JassType.INTEGER);

	private final List<JassExpression> arguments = buildArguments();

	private final List<JassStatement> body = buildBody();

	@Test
	public void assignmentAndCallStatementsDispatchOnceAndExposeFields() {
		final JassArrayedAssignmentStatement arrayed = new JassArrayedAssignmentStatement("items", this.expression,
				this.other);
		assertEquals("arrayedassignment", arrayed.accept(this.recorder));
		assertEquals("items", arrayed.getIdentifier());
		assertSame(this.expression, arrayed.getIndexExpression());
		assertSame(this.other, arrayed.getExpression());
		final JassCallExpressionStatement callExpression = new JassCallExpressionStatement(this.expression);
		assertEquals("callexpression", callExpression.accept(this.recorder));
		assertSame(this.expression, callExpression.getExpression());
		final JassCallStatement call = new JassCallStatement("DoIt", this.arguments);
		assertEquals("call", call.accept(this.recorder));
		assertEquals("DoIt", call.getFunctionName());
		assertEquals(1, call.getArguments().size());
		final JassSetStatement set = new JassSetStatement("value", this.expression);
		assertEquals("set", set.accept(this.recorder));
		assertEquals("value", set.getIdentifier());
		assertSame(this.expression, set.getExpression());
		final JassSetMemberStatement setMember = new JassSetMemberStatement(this.other, "hp", this.expression);
		assertEquals("setmember", setMember.accept(this.recorder));
		assertSame(this.other, setMember.getStructExpression());
		assertEquals("hp", setMember.getIdentifier());
		assertSame(this.expression, setMember.getExpression());
		assertEquals(5, this.recorder.getCalls());
		assertEquals("setmember", this.recorder.getLastTag());
	}

	@Test
	public void controlFlowStatementsDispatchOnceAndExposeBodies() {
		final JassDoNothingStatement nothing = new JassDoNothingStatement();
		assertEquals("donothing", nothing.accept(this.recorder));
		final JassExitWhenStatement exitWhen = new JassExitWhenStatement(this.expression);
		assertEquals("exitwhen", exitWhen.accept(this.recorder));
		assertSame(this.expression, exitWhen.getExpression());
		final JassIfStatement ifStatement = new JassIfStatement(this.expression, this.body);
		assertEquals("if", ifStatement.accept(this.recorder));
		assertSame(this.expression, ifStatement.getCondition());
		assertEquals(1, ifStatement.getThenStatements().size());
		final JassIfElseStatement ifElse = new JassIfElseStatement(this.expression, this.body, this.body);
		assertEquals("ifelse", ifElse.accept(this.recorder));
		assertEquals(1, ifElse.getElseStatements().size());
		final JassIfElseIfStatement ifElseIf = new JassIfElseIfStatement(this.expression, this.body, nothing);
		assertEquals("ifelseif", ifElseIf.accept(this.recorder));
		assertSame(nothing, ifElseIf.getElseifTail());
		final JassLoopStatement loop = new JassLoopStatement(this.body);
		assertEquals("loop", loop.accept(this.recorder));
		assertEquals(1, loop.getStatements().size());
		assertEquals(6, this.recorder.getCalls());
		assertEquals("loop", this.recorder.getLastTag());
	}

	@Test
	public void declarationAndReturnStatementsDispatchOnceAndExposeFields() {
		final JassLocalStatement local = new JassLocalStatement("hp", this.type);
		assertEquals("local", local.accept(this.recorder));
		assertEquals("hp", local.getIdentifier());
		assertSame(this.type, local.getType());
		final JassLocalDefinitionStatement localDefinition = new JassLocalDefinitionStatement("hp", this.type,
				this.expression);
		assertEquals("localdefinition", localDefinition.accept(this.recorder));
		assertSame(this.expression, localDefinition.getExpression());
		final JassGlobalStatement global = new JassGlobalStatement(EnumSet.noneOf(JassQualifier.class), "hp", this.type);
		assertEquals("global", global.accept(this.recorder));
		assertEquals("hp", global.getIdentifier());
		assertTrueEmpty(global.getQualifiers());
		final JassGlobalDefinitionStatement globalDefinition = new JassGlobalDefinitionStatement(
				EnumSet.noneOf(JassQualifier.class), "hp", this.type, this.expression);
		assertEquals("globaldefinition", globalDefinition.accept(this.recorder));
		assertSame(this.expression, globalDefinition.getExpression());
		final JassReturnStatement returning = new JassReturnStatement(this.expression);
		assertEquals("return", returning.accept(this.recorder));
		assertSame(this.expression, returning.getExpression());
		final JassReturnNothingStatement returnNothing = new JassReturnNothingStatement();
		assertEquals("returnnothing", returnNothing.accept(this.recorder));
		assertEquals(6, this.recorder.getCalls());
		assertEquals("returnnothing", this.recorder.getLastTag());
	}

	@Test
	public void debuggingAndThrowStatementsDispatchOnceAndExposeMetadata() {
		final DebuggingJassStatement debugging = new DebuggingJassStatement(12, new JassDoNothingStatement());
		assertEquals("debugging", debugging.accept(this.recorder));
		assertEquals(12, debugging.getLineNo());
		assertEquals("donothing", debugging.getDelegate().accept(this.recorder));
		final JassThrowStatement throwing = new JassThrowStatement(7, "common.j", "bad state");
		assertEquals("throw", throwing.accept(this.recorder));
		assertEquals(7, throwing.getLineNo());
		assertEquals("common.j", throwing.getSourceFile());
		assertEquals("bad state", throwing.getExceptionMessage());
		assertEquals(3, this.recorder.getCalls());
		assertEquals("throw", this.recorder.getLastTag());
	}

	private static void assertTrueEmpty(final EnumSet<JassQualifier> qualifiers) {
		assertEquals(0, qualifiers.size());
	}

	private static List<JassExpression> buildArguments() {
		final List<JassExpression> arguments = new ArrayList<>();
		arguments.add(new LiteralJassExpression(new IntegerJassValue(1)));
		return arguments;
	}

	private static List<JassStatement> buildBody() {
		final List<JassStatement> body = new ArrayList<>();
		body.add(new JassDoNothingStatement());
		return body;
	}
}
