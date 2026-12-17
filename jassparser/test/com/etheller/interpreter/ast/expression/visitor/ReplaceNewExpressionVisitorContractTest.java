package com.etheller.interpreter.ast.expression.visitor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import com.etheller.interpreter.ast.debug.DebuggingJassStatement;
import com.etheller.interpreter.ast.expression.AllocateAsNewTypeExpression;
import com.etheller.interpreter.ast.expression.ArithmeticJassExpression;
import com.etheller.interpreter.ast.expression.ArithmeticSigns;
import com.etheller.interpreter.ast.expression.ArrayRefJassExpression;
import com.etheller.interpreter.ast.expression.ExtendHandleExpression;
import com.etheller.interpreter.ast.expression.FunctionCallJassExpression;
import com.etheller.interpreter.ast.expression.FunctionReferenceJassExpression;
import com.etheller.interpreter.ast.expression.JassExpression;
import com.etheller.interpreter.ast.expression.JassNewExpression;
import com.etheller.interpreter.ast.expression.LiteralJassExpression;
import com.etheller.interpreter.ast.expression.MemberJassExpression;
import com.etheller.interpreter.ast.expression.MethodCallJassExpression;
import com.etheller.interpreter.ast.expression.MethodReferenceJassExpression;
import com.etheller.interpreter.ast.expression.NegateJassExpression;
import com.etheller.interpreter.ast.expression.NotJassExpression;
import com.etheller.interpreter.ast.expression.ParentlessMethodCallJassExpression;
import com.etheller.interpreter.ast.expression.ReferenceJassExpression;
import com.etheller.interpreter.ast.expression.TypeCastJassExpression;
import com.etheller.interpreter.ast.qualifier.JassQualifier;
import com.etheller.interpreter.ast.statement.JassArrayedAssignmentStatement;
import com.etheller.interpreter.ast.statement.JassCallExpressionStatement;
import com.etheller.interpreter.ast.statement.JassCallStatement;
import com.etheller.interpreter.ast.statement.JassDoNothingStatement;
import com.etheller.interpreter.ast.statement.JassExitWhenStatement;
import com.etheller.interpreter.ast.statement.JassGlobalDefinitionStatement;
import com.etheller.interpreter.ast.statement.JassGlobalStatement;
import com.etheller.interpreter.ast.statement.JassIfElseIfStatement;
import com.etheller.interpreter.ast.statement.JassIfElseStatement;
import com.etheller.interpreter.ast.statement.JassIfStatement;
import com.etheller.interpreter.ast.statement.JassLocalDefinitionStatement;
import com.etheller.interpreter.ast.statement.JassLocalStatement;
import com.etheller.interpreter.ast.statement.JassLoopStatement;
import com.etheller.interpreter.ast.statement.JassReturnNothingStatement;
import com.etheller.interpreter.ast.statement.JassReturnStatement;
import com.etheller.interpreter.ast.statement.JassSetMemberStatement;
import com.etheller.interpreter.ast.statement.JassSetStatement;
import com.etheller.interpreter.ast.statement.JassStatement;
import com.etheller.interpreter.ast.statement.JassThrowStatement;
import com.etheller.interpreter.ast.type.LiteralJassTypeToken;
import com.etheller.interpreter.ast.value.IntegerJassValue;
import com.etheller.interpreter.ast.value.JassType;
import com.etheller.interpreter.ast.value.StructJassType;

import org.junit.jupiter.api.Test;

/** 职责：验证 new 表达式替换 visitor 在无变化时保持同一性、有变化时重建节点并替换结构体类型。 */
public class ReplaceNewExpressionVisitorContractTest {

	private final LiteralJassExpression literal = new LiteralJassExpression(IntegerJassValue.of(7));

	private final StructJassType oldType = new StructJassType(JassType.ANY_STRUCT_TYPE, "Pair");

	private final StructJassType newType = new StructJassType(JassType.ANY_STRUCT_TYPE, "Other");

	private final JassNewExpression newExpression = new JassNewExpression(this.oldType);

	private final LiteralJassTypeToken integerType = new LiteralJassTypeToken(JassType.INTEGER);

	private final ReplaceNewExpressionVisitor visitor = new ReplaceNewExpressionVisitor(this.newType);

	private static List<JassExpression> args(final JassExpression... expressions) {
		return Arrays.asList(expressions);
	}

	private static List<JassStatement> body(final JassStatement... statements) {
		return Arrays.asList(statements);
	}

	private void assertNewType(final JassExpression expression) {
		assertTrue(expression instanceof JassNewExpression);
		assertSame(this.newType, ((JassNewExpression) expression).getType());
	}

	@Test
	public void unchangedExpressionsKeepIdentity() {
		final JassExpression[] expressions = { this.literal, new ReferenceJassExpression("hp"),
				new FunctionReferenceJassExpression("DoIt"),
				new ArithmeticJassExpression(this.literal, this.literal, ArithmeticSigns.ADD),
				new ArrayRefJassExpression("items", this.literal),
				new FunctionCallJassExpression("DoIt", args(this.literal)),
				new MethodCallJassExpression(this.literal, "method", args(this.literal)),
				new ParentlessMethodCallJassExpression("method", args(this.literal)),
				new MethodReferenceJassExpression(this.literal, "method"), new NegateJassExpression(this.literal),
				new NotJassExpression(this.literal), new MemberJassExpression(this.literal, "member"),
				new AllocateAsNewTypeExpression(this.newExpression, this.oldType),
				new ExtendHandleExpression(this.newExpression, this.oldType),
				new TypeCastJassExpression(this.literal, JassType.REAL) };
		for (final JassExpression expression : expressions) {
			assertSame(expression, expression.accept(this.visitor));
		}
	}

	@Test
	public void changedExpressionsRebuildChildrenAndReplaceType() {
		final JassNewExpression replaced = (JassNewExpression) this.newExpression.accept(this.visitor);
		assertNotSame(this.newExpression, replaced);
		this.assertNewType(replaced);
		final ArithmeticJassExpression arithmetic = new ArithmeticJassExpression(this.newExpression, this.literal,
				ArithmeticSigns.ADD);
		final ArithmeticJassExpression newArithmetic = (ArithmeticJassExpression) arithmetic.accept(this.visitor);
		assertNotSame(arithmetic, newArithmetic);
		assertSame(this.literal, newArithmetic.getRightExpression());
		assertSame(ArithmeticSigns.ADD, newArithmetic.getArithmeticSign());
		this.assertNewType(newArithmetic.getLeftExpression());
		final ArrayRefJassExpression arrayRef = new ArrayRefJassExpression("items", this.newExpression);
		final ArrayRefJassExpression newArrayRef = (ArrayRefJassExpression) arrayRef.accept(this.visitor);
		assertEquals("items", newArrayRef.getIdentifier());
		this.assertNewType(newArrayRef.getIndexExpression());
		final FunctionCallJassExpression call = new FunctionCallJassExpression("DoIt", args(this.newExpression));
		final FunctionCallJassExpression newCall = (FunctionCallJassExpression) call.accept(this.visitor);
		assertEquals("DoIt", newCall.getFunctionName());
		this.assertNewType(newCall.getArguments().get(0));
		final MethodCallJassExpression methodCall = new MethodCallJassExpression(this.newExpression, "method",
				args(this.literal));
		final MethodCallJassExpression newMethodCall = (MethodCallJassExpression) methodCall.accept(this.visitor);
		assertEquals("method", newMethodCall.getFunctionName());
		this.assertNewType(newMethodCall.getStructExpression());
		final MethodCallJassExpression argumentCall = (MethodCallJassExpression) new MethodCallJassExpression(
				this.literal, "method", args(this.newExpression)).accept(this.visitor);
		this.assertNewType(argumentCall.getArguments().get(0));
		final ParentlessMethodCallJassExpression parentless = new ParentlessMethodCallJassExpression("method",
				args(this.newExpression));
		final ParentlessMethodCallJassExpression newParentless =
				(ParentlessMethodCallJassExpression) parentless.accept(this.visitor);
		assertEquals("method", newParentless.getFunctionName());
		this.assertNewType(newParentless.getArguments().get(0));
		final MethodReferenceJassExpression methodReference =
				new MethodReferenceJassExpression(this.newExpression, "method");
		this.assertNewType(((MethodReferenceJassExpression) methodReference.accept(this.visitor))
				.getStructExpression());
		this.assertNewType(((NegateJassExpression) new NegateJassExpression(this.newExpression).accept(this.visitor))
				.getExpression());
		this.assertNewType(((NotJassExpression) new NotJassExpression(this.newExpression).accept(this.visitor))
				.getExpression());
		final MemberJassExpression member = new MemberJassExpression(this.newExpression, "member");
		final MemberJassExpression newMember = (MemberJassExpression) member.accept(this.visitor);
		assertEquals("member", newMember.getIdentifier());
		this.assertNewType(newMember.getStructExpression());
		final TypeCastJassExpression typeCast = new TypeCastJassExpression(this.newExpression, JassType.REAL);
		final TypeCastJassExpression newTypeCast = (TypeCastJassExpression) typeCast.accept(this.visitor);
		assertSame(JassType.REAL, newTypeCast.getCastToType());
		this.assertNewType(newTypeCast.getValueExpression());
	}

	@Test
	public void unchangedStatementsKeepIdentity() {
		final JassStatement[] statements = { new JassDoNothingStatement(), new JassReturnNothingStatement(),
				new JassThrowStatement(2, "common.j", "boom"), new JassLocalStatement("hp", this.integerType),
				new JassGlobalStatement(EnumSet.noneOf(JassQualifier.class), "mana", this.integerType),
				new JassArrayedAssignmentStatement("items", this.literal, this.literal),
				new JassCallExpressionStatement(this.literal),
				new JassCallStatement("DoIt", args(this.literal)), new JassExitWhenStatement(this.literal),
				new JassIfStatement(this.literal, body(new JassDoNothingStatement())),
				new JassIfElseStatement(this.literal, body(new JassDoNothingStatement()),
						body(new JassDoNothingStatement())),
				new JassIfElseIfStatement(this.literal, body(new JassDoNothingStatement()),
						new JassIfStatement(this.literal, body(new JassDoNothingStatement()))),
				new JassLocalDefinitionStatement("level", this.integerType, this.literal),
				new JassLoopStatement(body(new JassDoNothingStatement())), new JassReturnStatement(this.literal),
				new JassSetStatement("hp", this.literal),
				new JassSetMemberStatement(this.literal, "member", this.literal),
				new DebuggingJassStatement(3, new JassDoNothingStatement()),
				new JassGlobalDefinitionStatement(EnumSet.noneOf(JassQualifier.class), "energy", this.integerType,
						this.literal) };
		for (final JassStatement statement : statements) {
			assertSame(statement, statement.accept(this.visitor));
		}
		final List<JassStatement> unchanged = new ArrayList<>();
		unchanged.add(new JassDoNothingStatement());
		assertSame(unchanged, this.visitor.acceptAll(unchanged));
	}

	@Test
	public void changedStatementsRebuildChildrenKeepFieldsAndReplaceType() {
		final JassArrayedAssignmentStatement arrayed = new JassArrayedAssignmentStatement("items", this.newExpression,
				this.literal);
		final JassArrayedAssignmentStatement newArrayed =
				(JassArrayedAssignmentStatement) arrayed.accept(this.visitor);
		assertEquals("items", newArrayed.getIdentifier());
		assertSame(this.literal, newArrayed.getExpression());
		this.assertNewType(newArrayed.getIndexExpression());
		final JassArrayedAssignmentStatement valueArrayed = (JassArrayedAssignmentStatement) new
				JassArrayedAssignmentStatement("items", this.literal, this.newExpression).accept(this.visitor);
		this.assertNewType(valueArrayed.getExpression());
		this.assertNewType(((JassCallExpressionStatement) new JassCallExpressionStatement(this.newExpression)
				.accept(this.visitor)).getExpression());
		final JassCallStatement call = new JassCallStatement("DoIt", args(this.newExpression));
		final JassCallStatement newCall = (JassCallStatement) call.accept(this.visitor);
		assertEquals("DoIt", newCall.getFunctionName());
		this.assertNewType(newCall.getArguments().get(0));
		this.assertNewType(((JassExitWhenStatement) new JassExitWhenStatement(this.newExpression)
				.accept(this.visitor)).getExpression());
		final JassIfStatement ifStatement = new JassIfStatement(this.newExpression,
				body(new JassDoNothingStatement()));
		final JassIfStatement newIf = (JassIfStatement) ifStatement.accept(this.visitor);
		assertNotSame(ifStatement, newIf);
		this.assertNewType(newIf.getCondition());
		assertSame(ifStatement.getThenStatements(), newIf.getThenStatements());
		final JassIfElseStatement ifElse = new JassIfElseStatement(this.literal,
				body(new JassSetStatement("hp", this.newExpression)), body(new JassDoNothingStatement()));
		final JassIfElseStatement newIfElse = (JassIfElseStatement) ifElse.accept(this.visitor);
		assertNotSame(ifElse, newIfElse);
		assertSame(this.literal, newIfElse.getCondition());
		assertSame(ifElse.getElseStatements(), newIfElse.getElseStatements());
		this.assertNewType(((JassSetStatement) newIfElse.getThenStatements().get(0)).getExpression());
		final JassIfElseIfStatement elseif = new JassIfElseIfStatement(this.literal,
				body(new JassDoNothingStatement()), new JassIfStatement(this.newExpression, Collections.emptyList()));
		final JassIfElseIfStatement newElseif = (JassIfElseIfStatement) elseif.accept(this.visitor);
		assertNotSame(elseif, newElseif);
		assertSame(elseif.getThenStatements(), newElseif.getThenStatements());
		this.assertNewType(((JassIfStatement) newElseif.getElseifTail()).getCondition());
		this.assertNewType(((JassLocalDefinitionStatement) new JassLocalDefinitionStatement("level",
				this.integerType, this.newExpression).accept(this.visitor)).getExpression());
		final JassLoopStatement loop = new JassLoopStatement(body(new JassSetStatement("hp", this.newExpression)));
		final JassLoopStatement newLoop = (JassLoopStatement) loop.accept(this.visitor);
		assertNotSame(loop, newLoop);
		this.assertNewType(((JassSetStatement) newLoop.getStatements().get(0)).getExpression());
		this.assertNewType(((JassReturnStatement) new JassReturnStatement(this.newExpression).accept(this.visitor))
				.getExpression());
		final JassSetStatement set = new JassSetStatement("hp", this.newExpression);
		final JassSetStatement newSet = (JassSetStatement) set.accept(this.visitor);
		assertEquals("hp", newSet.getIdentifier());
		this.assertNewType(newSet.getExpression());
		final JassSetMemberStatement setMember = new JassSetMemberStatement(this.newExpression, "member",
				this.literal);
		final JassSetMemberStatement newSetMember = (JassSetMemberStatement) setMember.accept(this.visitor);
		assertEquals("member", newSetMember.getIdentifier());
		assertSame(this.literal, newSetMember.getExpression());
		this.assertNewType(newSetMember.getStructExpression());
		final DebuggingJassStatement debugging = new DebuggingJassStatement(3,
				new JassSetStatement("hp", this.newExpression));
		final DebuggingJassStatement newDebugging = (DebuggingJassStatement) debugging.accept(this.visitor);
		assertEquals(3, newDebugging.getLineNo());
		this.assertNewType(((JassSetStatement) newDebugging.getDelegate()).getExpression());
		final JassGlobalDefinitionStatement global = new JassGlobalDefinitionStatement(
				EnumSet.noneOf(JassQualifier.class), "energy", this.integerType, this.newExpression);
		final JassGlobalDefinitionStatement newGlobal = (JassGlobalDefinitionStatement) global.accept(this.visitor);
		assertEquals("energy", newGlobal.getIdentifier());
		assertSame(this.integerType, newGlobal.getType());
		this.assertNewType(newGlobal.getExpression());
		final List<JassStatement> changed = new ArrayList<>();
		changed.add(new JassSetStatement("hp", this.newExpression));
		final List<JassStatement> accepted = this.visitor.acceptAll(changed);
		assertNotSame(changed, accepted);
		assertEquals(1, accepted.size());
		this.assertNewType(((JassSetStatement) accepted.get(0)).getExpression());
	}
}
