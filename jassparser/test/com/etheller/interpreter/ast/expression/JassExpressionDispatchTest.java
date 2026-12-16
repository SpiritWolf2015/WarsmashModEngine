package com.etheller.interpreter.ast.expression;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.ArrayList;
import java.util.List;

import com.etheller.interpreter.ast.value.IntegerJassValue;
import com.etheller.interpreter.ast.value.JassType;
import com.etheller.interpreter.ast.value.StructJassType;

import org.junit.jupiter.api.Test;

/** 职责：验证各表达式节点的 visitor 分派标签、回调次数与字段装配契约。 */
public class JassExpressionDispatchTest {

	private final RecordingJassExpressionVisitor recorder = new RecordingJassExpressionVisitor();

	private final LiteralJassExpression literal = new LiteralJassExpression(new IntegerJassValue(7));

	private final ReferenceJassExpression reference = new ReferenceJassExpression("someGlobal");

	private final StructJassType hero = new StructJassType(null, "Hero");

	private final List<JassExpression> arguments = buildArguments();

	@Test
	public void simpleExpressionsDispatchOnceAndExposeFields() {
		assertEquals("literal", this.literal.accept(this.recorder));
		assertEquals(7, ((IntegerJassValue) this.literal.getValue()).getValue());
		assertEquals("reference", this.reference.accept(this.recorder));
		assertEquals("someGlobal", this.reference.getIdentifier());
		assertEquals(2, this.recorder.getCalls());
		assertEquals("reference", this.recorder.getLastTag());
	}

	@Test
	public void arithmeticAndUnaryExpressionsDispatchOnceAndExposeOperands() {
		final ArithmeticJassExpression arithmetic = new ArithmeticJassExpression(this.literal, this.reference,
				ArithmeticSigns.ADD);
		assertEquals("arithmetic", arithmetic.accept(this.recorder));
		assertSame(this.literal, arithmetic.getLeftExpression());
		assertSame(this.reference, arithmetic.getRightExpression());
		assertSame(ArithmeticSigns.ADD, arithmetic.getArithmeticSign());
		final NegateJassExpression negate = new NegateJassExpression(this.literal);
		assertEquals("negate", negate.accept(this.recorder));
		assertSame(this.literal, negate.getExpression());
		final NotJassExpression not = new NotJassExpression(this.literal);
		assertEquals("not", not.accept(this.recorder));
		assertSame(this.literal, not.getExpression());
		assertEquals(3, this.recorder.getCalls());
		assertEquals("not", this.recorder.getLastTag());
	}

	@Test
	public void callAndReferenceExpressionsDispatchOnceAndExposeNames() {
		final FunctionCallJassExpression functionCall = new FunctionCallJassExpression("DoIt", this.arguments);
		assertEquals("functioncall", functionCall.accept(this.recorder));
		assertEquals("DoIt", functionCall.getFunctionName());
		assertEquals(1, functionCall.getArguments().size());
		final ParentlessMethodCallJassExpression parentless = new ParentlessMethodCallJassExpression("DoIt",
				this.arguments);
		assertEquals("parentlessmethodcall", parentless.accept(this.recorder));
		assertEquals("DoIt", parentless.getFunctionName());
		assertEquals(1, parentless.getArguments().size());
		final FunctionReferenceJassExpression functionReference = new FunctionReferenceJassExpression("DoIt");
		assertEquals("functionreference", functionReference.accept(this.recorder));
		assertEquals("DoIt", functionReference.getIdentifier());
		final ArrayRefJassExpression arrayRef = new ArrayRefJassExpression("items", this.literal);
		assertEquals("arrayref", arrayRef.accept(this.recorder));
		assertEquals("items", arrayRef.getIdentifier());
		assertSame(this.literal, arrayRef.getIndexExpression());
		assertEquals(4, this.recorder.getCalls());
		assertEquals("arrayref", this.recorder.getLastTag());
	}

	@Test
	public void memberExpressionsDispatchOnceAndExposeParents() {
		final MethodCallJassExpression methodCall = new MethodCallJassExpression(this.reference, "DoIt",
				this.arguments);
		assertEquals("methodcall", methodCall.accept(this.recorder));
		assertSame(this.reference, methodCall.getStructExpression());
		assertEquals("DoIt", methodCall.getFunctionName());
		assertEquals(1, methodCall.getArguments().size());
		final MethodReferenceJassExpression methodReference = new MethodReferenceJassExpression(this.reference, "DoIt");
		assertEquals("methodreference", methodReference.accept(this.recorder));
		assertSame(this.reference, methodReference.getStructExpression());
		assertEquals("DoIt", methodReference.getIdentifier());
		final MemberJassExpression member = new MemberJassExpression(this.reference, "hp");
		assertEquals("member", member.accept(this.recorder));
		assertSame(this.reference, member.getStructExpression());
		assertEquals("hp", member.getIdentifier());
		assertEquals(3, this.recorder.getCalls());
		assertEquals("member", this.recorder.getLastTag());
	}

	@Test
	public void structAndCastExpressionsDispatchOnceAndExposeTypes() {
		final JassNewExpression newExpression = new JassNewExpression(this.hero);
		assertEquals("new", newExpression.accept(this.recorder));
		assertSame(this.hero, newExpression.getType());
		final AllocateAsNewTypeExpression allocate = new AllocateAsNewTypeExpression(this.reference, this.hero);
		assertEquals("allocate", allocate.accept(this.recorder));
		assertSame(this.reference, allocate.getOriginalValue());
		assertSame(this.hero, allocate.getType());
		final ExtendHandleExpression extend = new ExtendHandleExpression(this.reference, this.hero);
		assertEquals("extend", extend.accept(this.recorder));
		assertSame(this.reference, extend.getOriginalValue());
		assertSame(this.hero, extend.getType());
		final TypeCastJassExpression cast = new TypeCastJassExpression(this.literal, JassType.REAL);
		assertEquals("typecast", cast.accept(this.recorder));
		assertSame(this.literal, cast.getValueExpression());
		assertSame(JassType.REAL, cast.getCastToType());
		assertEquals(4, this.recorder.getCalls());
		assertEquals("typecast", this.recorder.getLastTag());
	}

	private static List<JassExpression> buildArguments() {
		final List<JassExpression> arguments = new ArrayList<>();
		arguments.add(new LiteralJassExpression(new IntegerJassValue(1)));
		return arguments;
	}
}
