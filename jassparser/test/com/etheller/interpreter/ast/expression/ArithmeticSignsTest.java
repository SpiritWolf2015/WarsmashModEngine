package com.etheller.interpreter.ast.expression;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.etheller.interpreter.ast.execution.instruction.DoNothingInstruction;
import com.etheller.interpreter.ast.value.BooleanJassValue;
import com.etheller.interpreter.ast.value.IntegerJassValue;
import com.etheller.interpreter.ast.value.JassType;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.RealJassValue;
import com.etheller.interpreter.ast.value.StringJassValue;

import org.junit.jupiter.api.Test;

/** 职责：验证 JASS 算术符号的重载等价类、比较与短路边界、值类型默认值和表达式节点契约。 */
public class ArithmeticSignsTest {

	private static int intValue(final JassValue value) {
		return ((IntegerJassValue) value).getValue();
	}

	private static double realValue(final JassValue value) {
		return ((RealJassValue) value).getValue();
	}

	private static boolean boolValue(final JassValue value) {
		return ((BooleanJassValue) value).getValue();
	}

	private static String stringValue(final JassValue value) {
		return ((StringJassValue) value).getValue();
	}

	@Test
	public void arithmeticOverloadsRespectTypesAndBoundaries() {
		assertEquals(7, intValue(ArithmeticSigns.ADD.apply(new IntegerJassValue(3), new IntegerJassValue(4))));
		assertEquals(-1, intValue(ArithmeticSigns.SUBTRACT.apply(new IntegerJassValue(3), new IntegerJassValue(4))));
		assertEquals(12, intValue(ArithmeticSigns.MULTIPLY.apply(new IntegerJassValue(3), new IntegerJassValue(4))));
		assertEquals(1, intValue(ArithmeticSigns.DIVIDE.apply(new IntegerJassValue(7), new IntegerJassValue(4))));
		assertEquals(0, intValue(ArithmeticSigns.ADD.apply(new IntegerJassValue(0), new IntegerJassValue(0))));

		assertEquals(7.5, realValue(ArithmeticSigns.ADD.apply(new RealJassValue(3.25), new RealJassValue(4.25))), 0.0001);
		assertEquals(7.25, realValue(ArithmeticSigns.ADD.apply(new RealJassValue(3.25), new IntegerJassValue(4))),
				0.0001);
		assertEquals(7.25, realValue(ArithmeticSigns.ADD.apply(new IntegerJassValue(4), new RealJassValue(3.25))),
				0.0001);
		assertEquals(1.0, realValue(ArithmeticSigns.DIVIDE.apply(new RealJassValue(7.5), new RealJassValue(7.5))),
				0.0001);
		assertEquals("Footman", stringValue(ArithmeticSigns.ADD.apply("Foot", "man")));
		assertEquals("", stringValue(ArithmeticSigns.ADD.apply("", "")));
	}

	@Test
	public void comparisonSignsProduceBooleanValues() {
		assertTrue(boolValue(ArithmeticSigns.EQUALS.apply(new IntegerJassValue(3), new IntegerJassValue(3))));
		assertTrue(boolValue(ArithmeticSigns.EQUALS.apply(new RealJassValue(3.0), new IntegerJassValue(3))));
		assertTrue(boolValue(ArithmeticSigns.EQUALS.apply(new IntegerJassValue(3), new RealJassValue(3.0))));
		assertTrue(boolValue(ArithmeticSigns.EQUALS.apply("same", "same")));
		assertEquals(false, boolValue(ArithmeticSigns.EQUALS.apply("same", "other")));
		assertEquals(false, boolValue(ArithmeticSigns.NOT_EQUALS.apply(new IntegerJassValue(3),
				new IntegerJassValue(3))));
		assertTrue(boolValue(ArithmeticSigns.LESS.apply(new IntegerJassValue(2), new IntegerJassValue(3))));
		assertTrue(boolValue(ArithmeticSigns.LESS_OR_EQUALS.apply(new IntegerJassValue(3), new IntegerJassValue(3))));
		assertTrue(boolValue(ArithmeticSigns.GREATER.apply(new RealJassValue(4.5), new RealJassValue(4.0))));
		assertTrue(boolValue(ArithmeticSigns.GREATER_OR_EQUALS.apply(new IntegerJassValue(3),
				new IntegerJassValue(3))));
		assertTrue(boolValue(ArithmeticSigns.EQUALS.apply(BooleanJassValue.TRUE, BooleanJassValue.TRUE)));
		assertEquals(false, boolValue(ArithmeticSigns.EQUALS.apply(BooleanJassValue.TRUE, BooleanJassValue.FALSE)));
	}

	@Test
	public void booleanSignsRespectTruthTableAndShortCircuitValues() {
		assertTrue(boolValue(ArithmeticSigns.OR.apply(BooleanJassValue.TRUE, BooleanJassValue.FALSE)));
		assertEquals(false, boolValue(ArithmeticSigns.OR.apply(BooleanJassValue.FALSE, BooleanJassValue.FALSE)));
		assertEquals(false, boolValue(ArithmeticSigns.AND.apply(BooleanJassValue.TRUE, BooleanJassValue.FALSE)));
		assertTrue(boolValue(ArithmeticSigns.AND.apply(BooleanJassValue.TRUE, BooleanJassValue.TRUE)));
		assertSame(BooleanJassValue.TRUE, ArithmeticSigns.OR.getShortCircuitValue());
		assertSame(BooleanJassValue.FALSE, ArithmeticSigns.AND.getShortCircuitValue());
		assertNull(ArithmeticSigns.ADD.getShortCircuitValue());
		assertNull(ArithmeticSigns.EQUALS.getShortCircuitValue());
	}

	@Test
	public void predictTypeFollowsOperandTypes() {
		assertSame(JassType.STRING, ArithmeticSigns.ADD.predictType(JassType.STRING, JassType.INTEGER));
		assertSame(JassType.STRING, ArithmeticSigns.ADD.predictType(JassType.INTEGER, JassType.STRING));
		assertSame(JassType.INTEGER, ArithmeticSigns.ADD.predictType(JassType.INTEGER, JassType.REAL));
		assertSame(JassType.REAL, ArithmeticSigns.ADD.predictType(JassType.REAL, JassType.REAL));
		assertSame(JassType.BOOLEAN, ArithmeticSigns.LESS.predictType(JassType.INTEGER, JassType.INTEGER));
		assertSame(JassType.BOOLEAN, ArithmeticSigns.AND.predictType(JassType.BOOLEAN, JassType.BOOLEAN));
		assertEquals(12, ArithmeticSigns.values().length);
	}

	@Test
	public void unsupportedOperandCombinationsThrow() {
		try {
			ArithmeticSigns.ADD.apply(BooleanJassValue.TRUE, BooleanJassValue.FALSE);
			fail("Expected UnsupportedOperationException for boolean arithmetic");
		}
		catch (final UnsupportedOperationException expected) {
			assertTrue(expected.getMessage().contains("boolean"));
		}
		try {
			ArithmeticSigns.DIVIDE.apply("left", "right");
			fail("Expected UnsupportedOperationException for string arithmetic");
		}
		catch (final UnsupportedOperationException expected) {
			assertTrue(expected.getMessage().contains("string"));
		}
	}

	@Test
	public void valueFactoriesAndDefaultsKeepBoundaryForms() {
		assertEquals(0, IntegerJassValue.ZERO.getValue());
		assertEquals(5, IntegerJassValue.of(5).getValue());
		assertEquals("5", IntegerJassValue.of(5).toString());
		assertEquals(0.0, ((RealJassValue) RealJassValue.ZERO).getValue(), 0.0);
		assertEquals(2.5, RealJassValue.of(2.5).getValue(), 0.0);
		assertEquals("2.5", RealJassValue.of(2.5).toString());
		assertEquals("", ((StringJassValue) StringJassValue.EMPTY_STRING).getValue());
		assertSame(BooleanJassValue.TRUE, BooleanJassValue.of(true));
		assertSame(BooleanJassValue.FALSE, BooleanJassValue.of(false));
		assertSame(BooleanJassValue.FALSE, BooleanJassValue.inverse(BooleanJassValue.TRUE));
		assertSame(BooleanJassValue.TRUE, BooleanJassValue.inverse(BooleanJassValue.FALSE));
	}

	@Test
	public void expressionNodesKeepChildrenAndInstructionAcceptsNullThread() {
		final JassValue literal = IntegerJassValue.of(7);
		final LiteralJassExpression value = new LiteralJassExpression(literal);
		assertSame(literal, value.getValue());
		final ArithmeticJassExpression sum = new ArithmeticJassExpression(value, value, ArithmeticSigns.ADD);
		assertSame(value, sum.getLeftExpression());
		assertSame(value, sum.getRightExpression());
		assertSame(ArithmeticSigns.ADD, sum.getArithmeticSign());
		assertSame(value, new NotJassExpression(value).getExpression());
		assertSame(value, new NegateJassExpression(value).getExpression());
		DoNothingInstruction.INSTANCE.run(null);
		assertSame(DoNothingInstruction.INSTANCE, DoNothingInstruction.INSTANCE);
	}
}
