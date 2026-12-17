package com.etheller.interpreter.ast.expression.visitor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.etheller.interpreter.ast.definition.JassMethodDefinitionBlock;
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
import com.etheller.interpreter.ast.function.UserJassFunction;
import com.etheller.interpreter.ast.qualifier.JassQualifier;
import com.etheller.interpreter.ast.scope.DefaultScope;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.Scope;
import com.etheller.interpreter.ast.statement.JassReturnNothingStatement;
import com.etheller.interpreter.ast.statement.JassStatement;
import com.etheller.interpreter.ast.struct.JassStructMemberType;
import com.etheller.interpreter.ast.type.NothingJassTypeToken;
import com.etheller.interpreter.ast.value.BooleanJassValue;
import com.etheller.interpreter.ast.value.IntegerJassValue;
import com.etheller.interpreter.ast.value.JassType;
import com.etheller.interpreter.ast.value.StaticStructTypeJassValue;
import com.etheller.interpreter.ast.value.StructJassType;

import org.junit.jupiter.api.Test;

/** 职责：验证表达式类型推导 visitor 的标识符解析、方法返回类型与各节点分派。 */
public class JassTypeExpressionVisitorContractTest {

	private final GlobalScope globals = new GlobalScope();

	private final Scope scope = new DefaultScope(this.globals);

	private final Map<String, JassType> locals = new HashMap<>();

	private final JassTypeExpressionVisitor visitor = new JassTypeExpressionVisitor();

	private final JassExpression integer = new LiteralJassExpression(IntegerJassValue.of(7));

	private final JassExpression bool = new LiteralJassExpression(BooleanJassValue.TRUE);

	private static List<JassExpression> args(final JassExpression... expressions) {
		return java.util.Arrays.asList(expressions);
	}

	private StructJassType defineStruct() {
		final StructJassType type = new StructJassType(JassType.ANY_STRUCT_TYPE, "Pair");
		final List<JassStructMemberType> staticMembers = new ArrayList<>();
		staticMembers.add(new JassStructMemberType(EnumSet.noneOf(JassQualifier.class), JassType.REAL, "weight",
				null));
		final StaticStructTypeJassValue staticValue = new StaticStructTypeJassValue(type, staticMembers);
		this.globals.createGlobal("Pair", staticValue, staticValue);
		final List<JassStatement> statements = new ArrayList<>();
		statements.add(new JassReturnNothingStatement());
		final List<JassMethodDefinitionBlock> methods = new ArrayList<>();
		methods.add(new JassMethodDefinitionBlock(1, "common.j", EnumSet.of(JassQualifier.STATIC), "size",
				statements, Collections.emptyList(), NothingJassTypeToken.INSTANCE));
		type.buildMethodTable(this.scope, methods, Collections.emptyList());
		return type;
	}

	@Test
	public void identifierTypesResolveLocalsGlobalsStructMembersAndDefaults() {
		this.visitor.reset(this.scope, this.locals, null);
		assertSame(JassType.NOTHING, new ReferenceJassExpression("missing").accept(this.visitor));
		this.locals.put("hp", JassType.INTEGER);
		assertSame(JassType.INTEGER, new ReferenceJassExpression("hp").accept(this.visitor));
		final StructJassType structType = new StructJassType(JassType.ANY_STRUCT_TYPE, "Holder");
		final List<JassStructMemberType> memberTypes = new ArrayList<>();
		memberTypes.add(new JassStructMemberType(EnumSet.noneOf(JassQualifier.class), JassType.INTEGER, "level",
				null));
		structType.buildMethodTable(this.scope, Collections.emptyList(), memberTypes);
		this.locals.put(GlobalScope.KEYNAME_THIS, structType);
		assertSame(structType, new ReferenceJassExpression(GlobalScope.KEYWORD_THIS).accept(this.visitor));
		assertSame(JassType.INTEGER, new ReferenceJassExpression("level").accept(this.visitor));
		this.globals.createGlobal("mana", JassType.REAL);
		assertSame(JassType.REAL, new ReferenceJassExpression("mana").accept(this.visitor));
		this.globals.createGlobalArray("items", this.globals.parseArrayType("integer"));
		assertSame(JassType.INTEGER, new ArrayRefJassExpression("items", this.integer).accept(this.visitor));
	}

	@Test
	public void expressionNodesDispatchToPredictedAndDeclaredTypes() {
		this.visitor.reset(this.scope, this.locals, null);
		assertSame(JassType.INTEGER, this.integer.accept(this.visitor));
		assertSame(JassType.INTEGER, new NegateJassExpression(this.integer).accept(this.visitor));
		assertSame(JassType.BOOLEAN, new NotJassExpression(this.bool).accept(this.visitor));
		assertSame(JassType.INTEGER,
				new ArithmeticJassExpression(this.integer, this.integer, ArithmeticSigns.ADD).accept(this.visitor));
		assertSame(JassType.REAL,
				new ArithmeticJassExpression(new LiteralJassExpression(new com.etheller.interpreter.ast.value
						.RealJassValue(2.5)), new LiteralJassExpression(new com.etheller.interpreter.ast.value
						.RealJassValue(1.5)), ArithmeticSigns.ADD).accept(this.visitor));
		assertSame(JassType.CODE, new FunctionReferenceJassExpression("DoIt").accept(this.visitor));
		assertSame(JassType.CODE, new MethodReferenceJassExpression(this.integer, "size").accept(this.visitor));
		assertSame(JassType.REAL, new TypeCastJassExpression(this.integer, JassType.REAL).accept(this.visitor));
	}

	@Test
	public void structAndFunctionTypesResolveMethodReturnTypes() {
		final StructJassType type = this.defineStruct();
		this.globals.defineFunction(1, "common.j", "DoIt", new UserJassFunction(
				EnumSet.noneOf(JassQualifier.class), Collections.emptyList(), Collections.emptyList(),
				JassType.REAL), this.scope);
		this.visitor.reset(this.scope, this.locals, type);
		final StaticStructTypeJassValue staticValue =
				(StaticStructTypeJassValue) this.globals.getGlobal("Pair");
		final LiteralJassExpression structLiteral = new LiteralJassExpression(staticValue);
		assertSame(type, new JassNewExpression(type).accept(this.visitor));
		assertSame(type, new AllocateAsNewTypeExpression(this.integer, type).accept(this.visitor));
		assertSame(type, new ExtendHandleExpression(this.integer, type).accept(this.visitor));
		assertSame(JassType.REAL, new FunctionCallJassExpression("DoIt", args()).accept(this.visitor));
		assertSame(JassType.NOTHING, new MethodCallJassExpression(structLiteral, "size", args())
				.accept(this.visitor));
		assertSame(JassType.REAL, new MemberJassExpression(structLiteral, "weight").accept(this.visitor));
		assertSame(JassType.REAL, new ReferenceJassExpression("weight").accept(this.visitor));
		assertSame(JassType.NOTHING, new ParentlessMethodCallJassExpression("size", args())
				.accept(this.visitor));
		this.locals.put(GlobalScope.KEYNAME_THIS, type);
		assertSame(JassType.NOTHING, new ParentlessMethodCallJassExpression("size", args())
				.accept(this.visitor));
		assertEquals(1, this.locals.size());
		assertNull(this.locals.get("missing"));
	}
}
