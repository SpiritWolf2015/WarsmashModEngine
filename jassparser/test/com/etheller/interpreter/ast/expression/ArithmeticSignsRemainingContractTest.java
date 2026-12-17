package com.etheller.interpreter.ast.expression;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.etheller.interpreter.ast.value.BooleanJassValue;
import com.etheller.interpreter.ast.value.CodeJassValue;
import com.etheller.interpreter.ast.value.HandleJassType;
import com.etheller.interpreter.ast.value.HandleJassValue;
import com.etheller.interpreter.ast.value.IntegerJassValue;
import com.etheller.interpreter.ast.value.JassType;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.RealJassValue;
import com.etheller.interpreter.ast.value.StringJassValue;
import com.etheller.interpreter.ast.value.StructJassType;
import com.etheller.interpreter.ast.value.StructJassValue;

import org.junit.jupiter.api.Test;

/** 职责：验证算术符号全部重载的数值、布尔、比较、相等边界与英文失败原因。 */
public class ArithmeticSignsRemainingContractTest {

	private static final Object TOKEN = new Object();

	private static final Object OTHER_TOKEN = new Object();

	private static final HandleJassType HANDLE_TYPE = new HandleJassType(null, "handle");

	private static final String BOOLEAN_ARITHMETIC = "Cannot perform numeric arithmetic on boolean";

	private static final String STRING_ARITHMETIC = "Cannot perform arithmetic on string";

	private static final String HANDLE_ARITHMETIC = "Cannot perform arithmetic on handle";

	private static final String STRUCT_ARITHMETIC = "Cannot perform arithmetic on struct";

	private static final String CODE_ARITHMETIC = "Cannot perform arithmetic on code";

	private static final String BOOLEAN_NUMBER = "Cannot perform boolean arithmetic on number";

	private static final String BOOLEAN_STRING = "Cannot perform boolean arithmetic on string";

	private static final String BOOLEAN_HANDLE = "Cannot perform boolean arithmetic on handle";

	private static final String BOOLEAN_CODE = "Cannot perform boolean arithmetic on code";

	private static final String INVALID_OPERATOR = "Invalid type for specified operator";

	private final HandleJassValue handle = new HandleJassValue(HANDLE_TYPE, TOKEN);

	private final HandleJassValue sameHandle = new HandleJassValue(HANDLE_TYPE, TOKEN);

	private final HandleJassValue otherHandle = new HandleJassValue(HANDLE_TYPE, OTHER_TOKEN);

	private final CodeJassValue code = new CodeJassValue(7);

	private final StructJassType structType = new StructJassType(JassType.ANY_STRUCT_TYPE, "Pair");

	private final StructJassValue struct = new StructJassValue(this.structType, this.handle);

	private final StructJassValue emptyStruct = new StructJassValue(this.structType, null);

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

	private static JassValue applyNumeric(final ArithmeticSign sign, final int overload, final double left,
			final int leftInt, final double right, final int rightInt) {
		if (overload == 1) {
			return sign.apply(new RealJassValue(left), new RealJassValue(right));
		}
		if (overload == 2) {
			return sign.apply(new RealJassValue(left), new IntegerJassValue(rightInt));
		}
		if (overload == 3) {
			return sign.apply(new IntegerJassValue(leftInt), new RealJassValue(right));
		}
		if (overload == 4) {
			return sign.apply(new IntegerJassValue(leftInt), new IntegerJassValue(rightInt));
		}
		return null;
	}

	private JassValue apply(final ArithmeticSign sign, final int overload) {
		if (overload == 0) {
			return sign.apply(BooleanJassValue.TRUE, BooleanJassValue.FALSE);
		}
		if ((overload >= 1) && (overload <= 4)) {
			return applyNumeric(sign, overload, 7.0, 7, 3.5, 3);
		}
		if (overload == 5) {
			return sign.apply("Foot", "man");
		}
		if (overload == 6) {
			return sign.apply(this.handle, this.sameHandle);
		}
		if (overload == 7) {
			return sign.apply(this.code, this.code);
		}
		if (overload == 8) {
			return sign.apply(this.handle, this.struct);
		}
		if (overload == 9) {
			return sign.apply(this.struct, this.handle);
		}
		if (overload == 10) {
			return sign.apply(this.struct, this.struct);
		}
		return null;
	}

	private void assertUnsupported(final ArithmeticSign sign, final int overload, final String message) {
		try {
			this.apply(sign, overload);
			fail("Expected UnsupportedOperationException for overload " + overload);
		}
		catch (final UnsupportedOperationException expected) {
			assertEquals(message, expected.getMessage());
		}
	}

	private void assertUnsupportedTable(final ArithmeticSign[] signs, final String[] messages) {
		for (final ArithmeticSign sign : signs) {
			for (int overload = 0; overload < messages.length; overload++) {
				if (messages[overload] != null) {
					this.assertUnsupported(sign, overload, messages[overload]);
				}
			}
		}
	}

	@Test
	public void numericSignsProduceTypedResultsAndRejectUnsupportedOperands() {
		final ArithmeticSign[] signs = { ArithmeticSigns.ADD, ArithmeticSigns.SUBTRACT, ArithmeticSigns.MULTIPLY,
				ArithmeticSigns.DIVIDE };
		final double[][] realResults = { { 10.5, 10.0, 10.5 }, { 3.5, 4.0, 3.5 }, { 24.5, 21.0, 24.5 },
				{ 2.0, 2.3333333333333335, 2.0 } };
		final int[] intResults = { 10, 4, 21, 2 };
		for (int signIndex = 0; signIndex < signs.length; signIndex++) {
			final ArithmeticSign sign = signs[signIndex];
			assertEquals(realResults[signIndex][0], realValue(applyNumeric(sign, 1, 7.0, 7, 3.5, 3)), 0.0000001);
			assertEquals(realResults[signIndex][1], realValue(applyNumeric(sign, 2, 7.0, 7, 3.5, 3)), 0.0000001);
			assertEquals(realResults[signIndex][2], realValue(applyNumeric(sign, 3, 7, 7, 3.5, 3)), 0.0000001);
			assertEquals(intResults[signIndex], intValue(applyNumeric(sign, 4, 7.0, 7, 3.5, 3)));
		}
		assertEquals("Footman", stringValue(ArithmeticSigns.ADD.apply("Foot", "man")));
		final String[] numericMessages = { BOOLEAN_ARITHMETIC, null, null, null, null, null, HANDLE_ARITHMETIC,
				CODE_ARITHMETIC, HANDLE_ARITHMETIC, STRUCT_ARITHMETIC, STRUCT_ARITHMETIC };
		this.assertUnsupportedTable(new ArithmeticSign[] { ArithmeticSigns.ADD }, numericMessages);
		final String[] strictMessages = { BOOLEAN_ARITHMETIC, null, null, null, null, STRING_ARITHMETIC,
				HANDLE_ARITHMETIC, CODE_ARITHMETIC, HANDLE_ARITHMETIC, STRUCT_ARITHMETIC, STRUCT_ARITHMETIC };
		this.assertUnsupportedTable(new ArithmeticSign[] { ArithmeticSigns.SUBTRACT, ArithmeticSigns.MULTIPLY,
				ArithmeticSigns.DIVIDE }, strictMessages);
	}

	@Test
	public void booleanSignsFollowTruthTableAndRejectNonBooleanOperands() {
		final ArithmeticSign[] signs = { ArithmeticSigns.OR, ArithmeticSigns.AND };
		assertTrue(boolValue(ArithmeticSigns.OR.apply(BooleanJassValue.TRUE, BooleanJassValue.FALSE)));
		assertTrue(boolValue(ArithmeticSigns.OR.apply(BooleanJassValue.FALSE, BooleanJassValue.TRUE)));
		assertTrue(boolValue(ArithmeticSigns.OR.apply(BooleanJassValue.TRUE, BooleanJassValue.TRUE)));
		assertFalse(boolValue(ArithmeticSigns.OR.apply(BooleanJassValue.FALSE, BooleanJassValue.FALSE)));
		assertTrue(boolValue(ArithmeticSigns.AND.apply(BooleanJassValue.TRUE, BooleanJassValue.TRUE)));
		assertFalse(boolValue(ArithmeticSigns.AND.apply(BooleanJassValue.TRUE, BooleanJassValue.FALSE)));
		assertFalse(boolValue(ArithmeticSigns.AND.apply(BooleanJassValue.FALSE, BooleanJassValue.TRUE)));
		assertFalse(boolValue(ArithmeticSigns.AND.apply(BooleanJassValue.FALSE, BooleanJassValue.FALSE)));
		assertSame(BooleanJassValue.TRUE, ArithmeticSigns.OR.getShortCircuitValue());
		assertSame(BooleanJassValue.FALSE, ArithmeticSigns.AND.getShortCircuitValue());
		final String[] messages = { null, BOOLEAN_NUMBER, BOOLEAN_NUMBER, BOOLEAN_NUMBER, BOOLEAN_NUMBER,
				BOOLEAN_STRING, BOOLEAN_HANDLE, BOOLEAN_CODE, HANDLE_ARITHMETIC, STRUCT_ARITHMETIC,
				STRUCT_ARITHMETIC };
		this.assertUnsupportedTable(signs, messages);
	}

	@Test
	public void comparisonSignsAssertNumericOverloadsAndInvalidOperators() {
		final ArithmeticSign[] signs = { ArithmeticSigns.LESS, ArithmeticSigns.LESS_OR_EQUALS, ArithmeticSigns.GREATER,
				ArithmeticSigns.GREATER_OR_EQUALS };
		final boolean[] lessThanResults = { true, true, false, false };
		final boolean[] equalResults = { false, true, false, true };
		for (int signIndex = 0; signIndex < signs.length; signIndex++) {
			final ArithmeticSign sign = signs[signIndex];
			for (int overload = 1; overload <= 4; overload++) {
				assertEquals(lessThanResults[signIndex],
						boolValue(applyNumeric(sign, overload, 2.0, 2, 3.0, 3)));
				assertEquals(equalResults[signIndex], boolValue(applyNumeric(sign, overload, 3.0, 3, 3.0, 3)));
			}
		}
		final String[] messages = { INVALID_OPERATOR, null, null, null, null, INVALID_OPERATOR, INVALID_OPERATOR,
				INVALID_OPERATOR, INVALID_OPERATOR, INVALID_OPERATOR, INVALID_OPERATOR };
		this.assertUnsupportedTable(signs, messages);
	}

	@Test
	public void equalitySignsAssertTypedOverloadsAndNullBoundaries() {
		final ArithmeticSign[] signs = { ArithmeticSigns.EQUALS, ArithmeticSigns.NOT_EQUALS };
		for (final ArithmeticSign sign : signs) {
			final boolean equalExpected = sign == ArithmeticSigns.EQUALS;
			for (int overload = 1; overload <= 4; overload++) {
				assertEquals(equalExpected, boolValue(applyNumeric(sign, overload, 3.0, 3, 3.0, 3)));
				assertEquals(!equalExpected, boolValue(applyNumeric(sign, overload, 3.0, 3, 4.0, 4)));
			}
			assertEquals(equalExpected, boolValue(sign.apply("same", "same")));
			assertEquals(!equalExpected, boolValue(sign.apply("same", "other")));
			assertEquals(equalExpected, boolValue(sign.apply(BooleanJassValue.TRUE, BooleanJassValue.TRUE)));
			assertEquals(equalExpected, boolValue(sign.apply(this.handle, this.sameHandle)));
			assertEquals(!equalExpected, boolValue(sign.apply(this.handle, this.otherHandle)));
			assertEquals(equalExpected, boolValue(sign.apply(this.code, new CodeJassValue(7))));
			assertEquals(!equalExpected, boolValue(sign.apply(this.code, new CodeJassValue(8))));
			assertEquals(equalExpected, boolValue(sign.apply(this.struct, this.struct)));
			assertEquals(!equalExpected, boolValue(sign.apply(this.struct, this.emptyStruct)));
			assertEquals(equalExpected, boolValue(sign.apply(this.struct, this.handle)));
			assertEquals(!equalExpected, boolValue(sign.apply(this.struct, this.otherHandle)));
			assertEquals(equalExpected, boolValue(sign.apply(this.handle, this.struct)));
			assertEquals(!equalExpected, boolValue(sign.apply(this.emptyStruct, this.handle)));
			assertEquals(equalExpected, boolValue(sign.apply((String) null, (String) null)));
			assertEquals(!equalExpected, boolValue(sign.apply((String) null, "value")));
			assertEquals(!equalExpected, boolValue(sign.apply("value", (String) null)));
			assertEquals(equalExpected, boolValue(sign.apply((CodeJassValue) null, (CodeJassValue) null)));
			assertEquals(!equalExpected, boolValue(sign.apply((CodeJassValue) null, this.code)));
			assertEquals(!equalExpected, boolValue(sign.apply(this.code, (CodeJassValue) null)));
		}
	}

	@Test
	public void predictTypeAndShortCircuitValuesCoverEverySign() {
		final ArithmeticSign[] signs = ArithmeticSigns.values();
		assertEquals(12, signs.length);
		for (final ArithmeticSign sign : signs) {
			final JassType predicted = sign.predictType(JassType.INTEGER, JassType.STRING);
			assertTrue((predicted == JassType.STRING) || (predicted == JassType.INTEGER)
					|| (predicted == JassType.REAL) || (predicted == JassType.BOOLEAN));
		}
		assertSame(JassType.STRING, ArithmeticSigns.ADD.predictType(JassType.STRING, JassType.REAL));
		assertSame(JassType.INTEGER, ArithmeticSigns.SUBTRACT.predictType(JassType.INTEGER, JassType.STRING));
		assertSame(JassType.INTEGER, ArithmeticSigns.MULTIPLY.predictType(JassType.INTEGER, JassType.REAL));
		assertSame(JassType.REAL, ArithmeticSigns.DIVIDE.predictType(JassType.REAL, JassType.REAL));
		assertSame(JassType.BOOLEAN, ArithmeticSigns.LESS.predictType(JassType.REAL, JassType.REAL));
		assertSame(JassType.BOOLEAN, ArithmeticSigns.EQUALS.predictType(JassType.STRING, JassType.STRING));
		assertNull(ArithmeticSigns.ADD.getShortCircuitValue());
		assertNull(ArithmeticSigns.LESS_OR_EQUALS.getShortCircuitValue());
		assertNull(ArithmeticSigns.GREATER_OR_EQUALS.getShortCircuitValue());
		assertNull(ArithmeticSigns.EQUALS.getShortCircuitValue());
		assertNull(ArithmeticSigns.NOT_EQUALS.getShortCircuitValue());
	}
}
