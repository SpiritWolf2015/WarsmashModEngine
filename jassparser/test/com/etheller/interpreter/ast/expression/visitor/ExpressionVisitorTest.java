package com.etheller.interpreter.ast.expression.visitor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.etheller.interpreter.ast.expression.AllocateAsNewTypeExpression;
import com.etheller.interpreter.ast.expression.ArithmeticJassExpression;
import com.etheller.interpreter.ast.expression.ArithmeticSigns;
import com.etheller.interpreter.ast.expression.ArrayRefJassExpression;
import com.etheller.interpreter.ast.expression.ExtendHandleExpression;
import com.etheller.interpreter.ast.expression.FunctionReferenceJassExpression;
import com.etheller.interpreter.ast.expression.JassExpression;
import com.etheller.interpreter.ast.expression.JassNewExpression;
import com.etheller.interpreter.ast.expression.LiteralJassExpression;
import com.etheller.interpreter.ast.expression.MethodCallJassExpression;
import com.etheller.interpreter.ast.expression.MethodReferenceJassExpression;
import com.etheller.interpreter.ast.expression.NegateJassExpression;
import com.etheller.interpreter.ast.expression.NotJassExpression;
import com.etheller.interpreter.ast.expression.ReferenceJassExpression;
import com.etheller.interpreter.ast.expression.TypeCastJassExpression;
import com.etheller.interpreter.ast.scope.DefaultScope;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.Scope;
import com.etheller.interpreter.ast.statement.JassCallStatement;
import com.etheller.interpreter.ast.statement.JassDoNothingStatement;
import com.etheller.interpreter.ast.statement.JassLoopStatement;
import com.etheller.interpreter.ast.statement.JassReturnStatement;
import com.etheller.interpreter.ast.statement.JassSetStatement;
import com.etheller.interpreter.ast.statement.JassStatement;
import com.etheller.interpreter.ast.value.ArrayJassType;
import com.etheller.interpreter.ast.value.IntegerJassValue;
import com.etheller.interpreter.ast.value.JassType;
import com.etheller.interpreter.ast.value.RealJassValue;
import com.etheller.interpreter.ast.value.StructJassType;

import org.junit.jupiter.api.Test;

/** 职责：断言表达式类型推导与新建类型替换 visitor 的分派结果与替换边界。 */
public class ExpressionVisitorTest {

	private final Scope globals = new DefaultScope(new GlobalScope());

	private final StructJassType hero = new StructJassType(null, "Hero");

	private final LiteralJassExpression integerLiteral = new LiteralJassExpression(new IntegerJassValue(7));

	private final LiteralJassExpression realLiteral = new LiteralJassExpression(new RealJassValue(2.5));

	private final Map<String, JassType> localTypes = buildLocalTypes();

	@Test
	public void typeExpressionVisitorDeducesDeclaredAndPredictedTypes() {
		final JassTypeExpressionVisitor visitor = JassTypeExpressionVisitor.getInstance().reset(this.globals,
				this.localTypes, null);
		assertSame(JassType.INTEGER, this.integerLiteral.accept(visitor));
		assertSame(JassType.REAL, this.realLiteral.accept(visitor));
		assertSame(JassType.INTEGER, new ReferenceJassExpression("hp").accept(visitor));
		assertSame(JassType.NOTHING, new ReferenceJassExpression("unknown").accept(visitor));
		assertSame(JassType.CODE, new FunctionReferenceJassExpression("DoIt").accept(visitor));
		assertSame(JassType.CODE, new MethodReferenceJassExpression(new ReferenceJassExpression("hp"), "DoIt")
				.accept(visitor));
		assertSame(JassType.INTEGER, new NegateJassExpression(this.integerLiteral).accept(visitor));
		assertSame(JassType.REAL, new NotJassExpression(this.realLiteral).accept(visitor));
		assertSame(JassType.INTEGER, new ArithmeticJassExpression(this.integerLiteral, this.integerLiteral,
				ArithmeticSigns.ADD).accept(visitor));
		assertSame(JassType.INTEGER, new ArithmeticJassExpression(this.realLiteral, this.integerLiteral,
				ArithmeticSigns.ADD).accept(visitor));
		assertSame(JassType.REAL, new TypeCastJassExpression(this.integerLiteral, JassType.REAL).accept(visitor));
		assertSame(this.hero, new JassNewExpression(this.hero).accept(visitor));
		assertSame(this.hero, new AllocateAsNewTypeExpression(this.integerLiteral, this.hero).accept(visitor));
		assertSame(this.hero, new ExtendHandleExpression(this.integerLiteral, this.hero).accept(visitor));
		assertSame(JassType.INTEGER, new ArrayRefJassExpression("items", this.integerLiteral).accept(visitor));
	}

	@Test
	public void typeExpressionVisitorReportsMissingMethodReturnType() {
		final Map<String, JassType> types = new HashMap<>();
		types.put("obj", this.hero);
		final JassTypeExpressionVisitor visitor = JassTypeExpressionVisitor.getInstance().reset(this.globals, types,
				null);
		try {
			new MethodCallJassExpression(new ReferenceJassExpression("obj"), "DoIt", new ArrayList<>()).accept(visitor);
			fail("expected IllegalArgumentException for missing method");
		}
		catch (final IllegalArgumentException exc) {
			assertEquals("Type 'Hero' has no method 'DoIt'", exc.getMessage());
		}
	}

	@Test
	public void typeExpressionVisitorResolvesThisKeywordAndMissingLocals() {
		final Map<String, JassType> types = new HashMap<>();
		types.put(GlobalScope.KEYNAME_THIS, this.hero);
		final JassTypeExpressionVisitor visitor = JassTypeExpressionVisitor.getInstance().reset(this.globals, types,
				null);
		assertSame(this.hero, new ReferenceJassExpression(GlobalScope.KEYWORD_THIS).accept(visitor));
		assertSame(JassType.NOTHING, new ReferenceJassExpression("hp").accept(visitor));
		assertSame(JassType.NOTHING, new ReferenceJassExpression("unknown").accept(visitor));
	}

	@Test
	public void replaceNewVisitorSubstitutesOnlyNewExpressions() {
		final StructJassType child = new StructJassType(this.hero, "Child");
		final ReplaceNewExpressionVisitor visitor = new ReplaceNewExpressionVisitor(child);
		final JassNewExpression newExpression = new JassNewExpression(this.hero);
		final JassExpression replaced = newExpression.accept(visitor);
		assertNotSame(newExpression, replaced);
		assertSame(child, ((JassNewExpression) replaced).getType());
		assertSame(this.integerLiteral, this.integerLiteral.accept(visitor));
		final ArithmeticJassExpression arithmetic = new ArithmeticJassExpression(newExpression,
				this.integerLiteral, ArithmeticSigns.ADD);
		final JassExpression replacedArithmetic = arithmetic.accept(visitor);
		assertNotSame(arithmetic, replacedArithmetic);
		assertSame(child, ((JassNewExpression) ((ArithmeticJassExpression) replacedArithmetic).getLeftExpression())
				.getType());
		assertSame(this.integerLiteral, ((ArithmeticJassExpression) replacedArithmetic).getRightExpression());
		final ArithmeticJassExpression plain = new ArithmeticJassExpression(this.integerLiteral,
				this.integerLiteral, ArithmeticSigns.ADD);
		assertSame(plain, plain.accept(visitor));
		final TypeCastJassExpression cast = new TypeCastJassExpression(newExpression, JassType.REAL);
		final TypeCastJassExpression replacedCast = (TypeCastJassExpression) cast.accept(visitor);
		assertNotSame(cast, replacedCast);
		assertSame(JassType.REAL, replacedCast.getCastToType());
	}

	@Test
	public void replaceNewVisitorRewritesStatementsOnlyWhenChildrenChange() {
		final StructJassType child = new StructJassType(this.hero, "Child");
		final ReplaceNewExpressionVisitor visitor = new ReplaceNewExpressionVisitor(child);
		final JassNewExpression newExpression = new JassNewExpression(this.hero);
		final JassDoNothingStatement nothing = new JassDoNothingStatement();
		assertSame(nothing, nothing.accept(visitor));
		final List<JassExpression> arguments = new ArrayList<>();
		arguments.add(newExpression);
		final JassCallStatement call = new JassCallStatement("DoIt", arguments);
		final JassCallStatement replacedCall = (JassCallStatement) call.accept(visitor);
		assertNotSame(call, replacedCall);
		assertEquals("DoIt", replacedCall.getFunctionName());
		assertSame(child, ((JassNewExpression) replacedCall.getArguments().get(0)).getType());
		final JassSetStatement set = new JassSetStatement("value", this.integerLiteral);
		assertSame(set, set.accept(visitor));
		final JassReturnStatement returning = new JassReturnStatement(newExpression);
		assertNotSame(returning, returning.accept(visitor));
		final List<JassStatement> body = new ArrayList<>();
		body.add(new JassDoNothingStatement());
		final JassLoopStatement loop = new JassLoopStatement(body);
		assertSame(loop, loop.accept(visitor));
	}

	private Map<String, JassType> buildLocalTypes() {
		final Map<String, JassType> types = new HashMap<>();
		types.put("hp", JassType.INTEGER);
		types.put("items", new ArrayJassType(JassType.INTEGER));
		return types;
	}
}
