package com.etheller.interpreter.ast.value.visitor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;

import com.etheller.interpreter.ast.expression.ArithmeticSigns;
import com.etheller.interpreter.ast.value.ArrayJassType;
import com.etheller.interpreter.ast.value.ArrayJassValue;
import com.etheller.interpreter.ast.value.BooleanJassValue;
import com.etheller.interpreter.ast.value.CodeJassValue;
import com.etheller.interpreter.ast.value.DummyJassValue;
import com.etheller.interpreter.ast.value.HandleJassType;
import com.etheller.interpreter.ast.value.HandleJassValue;
import com.etheller.interpreter.ast.value.IntegerJassValue;
import com.etheller.interpreter.ast.value.JassType;
import com.etheller.interpreter.ast.value.JassTypeVisitor;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.JassValueVisitor;
import com.etheller.interpreter.ast.value.RealJassValue;
import com.etheller.interpreter.ast.value.StaticStructTypeJassValue;
import com.etheller.interpreter.ast.value.StringJassValue;
import com.etheller.interpreter.ast.value.StructJassType;
import com.etheller.interpreter.ast.value.StructJassValue;

import org.junit.jupiter.api.Test;

/** 职责：用固定的十种 JassValue 逐项断言各值 visitor 的返回值、转换结果与失败原因。 */
public class JassValueVisitorDispatchTest {

	private static final JassValue[] VALUES = buildValues();

	private static final String[] NULLS = outcomes("null|null|null|null|null|null|null|null|null|null");

	@Test
	public void typeGettingVisitorReportsDeclaredTypes() {
		assertAll(outcomes("type:integer|type:real|type:boolean|type:string|type:code|type:integer array|type:unit|type:dummy|type:Hero|static:Hero.class"), JassTypeGettingValueVisitor.getInstance());
	}

	@Test
	public void numericVisitorsConvertWithFixedDefaults() {
		assertAll(outcomes("integer:7|integer:2|integer:0|integer:0|integer:0|integer:0|integer:0|integer:0|integer:0|integer:0"), IntegerJassValueVisitor.getInstance());
		assertAll(outcomes("real:7.0|real:2.5|real:0.0|real:0.0|real:0.0|real:0.0|real:0.0|real:0.0|real:0.0|real:0.0"), RealJassValueVisitor.getInstance());
	}

	@Test
	public void booleanVisitorAcceptsOnlyBooleansAndReportsFailures() {
		assertAll(outcomes("throw:IllegalStateException:Unable to convert 7 to boolean|throw:IllegalStateException:Unable to convert 2.5 to boolean|boolean:true|throw:IllegalStateException:Unable to convert *|throw:IllegalStateException:Unable to convert *|throw:IllegalStateException:Unable to convert *|throw:IllegalStateException:Unable to convert unit:payload to boolean|throw:IllegalStateException:Unable to convert *|throw:IllegalStateException:Unable to convert *|throw:IllegalStateException:Unable to convert static class type Hero.class to boolean"),
			BooleanJassValueVisitor.getInstance());
	}

	@Test
	public void stringAndWrappedStringVisitorsSelectOnlyStrings() {
		final String[] expected = NULLS.clone();
		expected[3] = "string:text";
		assertAll(expected, StringJassValueVisitor.getInstance());
		assertAll(expected, WrappedStringJassValueVisitor.getInstance());
	}

	@Test
	public void identityVisitorsSelectOnlyTheirValueKind() {
		final String[] code = NULLS.clone();
		code[4] = "code:9";
		assertAll(code, CodeJassValueVisitor.getInstance());
		final String[] array = NULLS.clone();
		array[5] = "array:integer array";
		assertAll(array, ArrayJassValueVisitor.getInstance());
		final String[] staticType = NULLS.clone();
		staticType[9] = "static:Hero.class";
		assertAll(staticType, StaticStructTypeJassValueVisitor.getInstance());
		final String[] struct = NULLS.clone();
		struct[8] = "struct:Hero";
		assertAll(struct, StructJassValueVisitor.getInstance());
		final String[] baseStruct = NULLS.clone();
		baseStruct[8] = "struct:Hero";
		baseStruct[9] = "static:Hero.class";
		assertAll(baseStruct, BaseStructJassValueVisitor.getInstance());
		assertAll(NULLS, StructSuperJassValueVisitor.getInstance());
	}

	@Test
	public void objectVisitorUnwrapsHandleJavaValue() {
		final String[] expected = NULLS.clone();
		expected[6] = "string:payload";
		assertAll(expected, ObjectJassValueVisitor.getInstance());
	}

	@Test
	public void notVisitorInvertsBooleansAndReportsTypeFailures() {
		assertAll(outcomes("throw:IllegalStateException:Unable to apply not keyword to a variable of type integer|throw:IllegalStateException:Unable to apply not keyword to a variable of type real|boolean:false|throw:IllegalStateException:Unable to apply not keyword to a variable of type string|throw:IllegalStateException:Unable to apply not keyword to a variable of type code|throw:IllegalStateException:Unable to apply not keyword to a variable of an array type|throw:IllegalStateException:Unable to apply not keyword to a variable of type unit|dummy|throw:IllegalStateException:Unable to apply not keyword to a variable of type Hero|throw:IllegalStateException:Unable to apply not keyword to struct type"),
			NotJassValueVisitor.getInstance());
	}

	@Test
	public void negateVisitorNegatesNumbersAndReportsTypeFailures() {
		assertAll(outcomes("integer:-7|real:-2.5|throw:IllegalStateException:Unable to apply numeric unary negative sign to boolean|throw:IllegalStateException:Unable to apply numeric unary negative sign to string|throw:IllegalStateException:Unable to apply numeric unary negative sign to code|throw:IllegalStateException:Unable to apply numeric unary negative sign to array|throw:IllegalStateException:Unable to apply numeric unary negative sign to handle|dummy|throw:IllegalStateException:Unable to apply numeric unary negative sign to struct|throw:IllegalStateException:Unable to apply numeric unary negative sign to struct type"),
			NegateJassValueVisitor.getInstance());
	}

	@Test
	public void arithmeticVisitorDispatchesByLeftHandKind() {
		assertAll(outcomes("integer:8|real:3.5|throw:UnsupportedOperationException:Cannot perform boolean arithmetic on integer|string:text1|throw:UnsupportedOperationException:Invalid types for binary operator: code and integer|throw:UnsupportedOperationException:Cannot perform arithmetic on array|throw:UnsupportedOperationException:Cannot perform handle comparison on integer|dummy|throw:UnsupportedOperationException:Cannot perform struct comparison on integer|throw:UnsupportedOperationException:Cannot perform arithmetic on struct type"),
			ArithmeticJassValueVisitor.INSTANCE.reset(new IntegerJassValue(1), ArithmeticSigns.ADD));
	}

	@Test
	public void arithmeticVisitorWithNullRightHandUsesDeclaredDefaults() {
		final ArithmeticJassValueVisitor visitor = ArithmeticJassValueVisitor.INSTANCE.reset(null,
				ArithmeticSigns.ADD);
		assertVisit("integer:7", visitor, VALUES[0]);
		assertVisit("string:textnull", visitor, VALUES[3]);
		assertVisit("dummy", visitor, VALUES[7]);
		assertVisit("throw:UnsupportedOperationException:Cannot perform arithmetic on array", visitor, VALUES[5]);
		assertVisit("throw:UnsupportedOperationException:Cannot perform arithmetic on struct type", visitor, VALUES[9]);
	}

	@Test
	public void integerAndRealLeftHandVisitorsApplyMatchingOverloads() {
		assertAll(outcomes("integer:14|real:9.5|throw:UnsupportedOperationException:Cannot perform integer arithmetic on boolean|string:7text|throw:UnsupportedOperationException:Cannot perform arithmetic on code|throw:UnsupportedOperationException:Cannot perform arithmetic on array|throw:UnsupportedOperationException:Cannot perform arithmetic on handle|dummy|throw:UnsupportedOperationException:Cannot perform arithmetic on struct|throw:UnsupportedOperationException:Cannot perform arithmetic on struct type"),
			ArithmeticLeftHandIntegerJassValueVisitor.INSTANCE.reset(new IntegerJassValue(7), ArithmeticSigns.ADD));
		assertAll(outcomes("real:9.5|real:5.0|throw:UnsupportedOperationException:Cannot perform integer arithmetic on boolean|string:2.5text|throw:UnsupportedOperationException:Cannot perform arithmetic on code|throw:UnsupportedOperationException:Cannot perform arithmetic on array|throw:UnsupportedOperationException:Cannot perform arithmetic on handle|dummy|throw:UnsupportedOperationException:Cannot perform arithmetic on struct|throw:UnsupportedOperationException:Cannot perform arithmetic on struct type"),
			ArithmeticLeftHandRealJassValueVisitor.INSTANCE.reset(new RealJassValue(2.5), ArithmeticSigns.ADD));
	}

	@Test
	public void booleanAndStringLeftHandVisitorsRejectNonMatchingOperands() {
		assertAll(outcomes("throw:UnsupportedOperationException:Cannot perform boolean arithmetic on integer|throw:UnsupportedOperationException:Cannot perform boolean arithmetic on real|throw:UnsupportedOperationException:Cannot perform numeric arithmetic on boolean|throw:UnsupportedOperationException:Cannot perform arithmetic on string|throw:UnsupportedOperationException:Cannot perform arithmetic on code|throw:UnsupportedOperationException:Cannot perform arithmetic on array|throw:UnsupportedOperationException:Cannot perform arithmetic on handle|dummy|throw:UnsupportedOperationException:Cannot perform arithmetic on struct|throw:UnsupportedOperationException:Cannot perform arithmetic on struct type"),
			ArithmeticLeftHandBooleanJassValueVisitor.INSTANCE.reset(BooleanJassValue.TRUE, ArithmeticSigns.ADD));
		assertAll(outcomes("string:text7|string:text2.5|throw:UnsupportedOperationException:Cannot perform string operation on boolean|string:texttext|throw:UnsupportedOperationException:Cannot perform string operation on code|throw:UnsupportedOperationException:Cannot perform string operation on array|throw:UnsupportedOperationException:Cannot perform string operation on handle|dummy|throw:UnsupportedOperationException:Cannot perform arithmetic on struct|throw:UnsupportedOperationException:Cannot perform arithmetic on struct type"),
			ArithmeticLeftHandStringJassValueVisitor.INSTANCE.reset(StringJassValue.of("text"), ArithmeticSigns.ADD));
	}

	@Test
	public void codeAndNullLeftHandVisitorsReportOperandKinds() {
		assertAll(outcomes("throw:UnsupportedOperationException:Invalid types for binary operator: code and integer|throw:UnsupportedOperationException:Invalid types for binary operator: code and real|throw:UnsupportedOperationException:Invalid types for binary operator: code and boolean|throw:UnsupportedOperationException:Invalid types for binary operator: code and string|throw:UnsupportedOperationException:Cannot perform arithmetic on code|throw:UnsupportedOperationException:Invalid types for binary operator: code and array|throw:UnsupportedOperationException:Invalid types for binary operator: code and handle|dummy|throw:UnsupportedOperationException:Cannot perform arithmetic on struct|throw:UnsupportedOperationException:Cannot perform arithmetic on struct type"),
			ArithmeticLeftHandCodeJassValueVisitor.INSTANCE.reset(new CodeJassValue(9), ArithmeticSigns.ADD));
		assertAll(outcomes("throw:UnsupportedOperationException:Invalid binary operation: null and integer|throw:UnsupportedOperationException:Invalid binary operation: null and real|throw:UnsupportedOperationException:Invalid binary operation: null and boolean|string:nulltext|throw:UnsupportedOperationException:Invalid binary operation: null and code|throw:UnsupportedOperationException:Invalid binary operation: null and array|throw:UnsupportedOperationException:Cannot perform arithmetic on handle|dummy|throw:UnsupportedOperationException:Cannot perform arithmetic on struct|throw:UnsupportedOperationException:Cannot perform arithmetic on struct type"),
			ArithmeticLeftHandNullJassValueVisitor.INSTANCE.reset(ArithmeticSigns.ADD));
	}

	@Test
	public void handleAndStructLeftHandVisitorsCompareOnlyCompatibleKinds() {
		assertAll(outcomes("throw:UnsupportedOperationException:Cannot perform handle comparison on integer|throw:UnsupportedOperationException:Cannot perform handle comparison on real|throw:UnsupportedOperationException:Cannot perform handle comparison on boolean|throw:UnsupportedOperationException:Cannot perform handle comparison on string|throw:UnsupportedOperationException:Cannot perform handle comparison on code|throw:UnsupportedOperationException:Cannot perform handle comparison on array|throw:UnsupportedOperationException:Cannot perform arithmetic on handle|dummy|throw:UnsupportedOperationException:Cannot perform arithmetic on handle|throw:UnsupportedOperationException:Cannot perform arithmetic on struct type"),
			ArithmeticLeftHandHandleJassValueVisitor.INSTANCE.reset((HandleJassValue) VALUES[6],
					ArithmeticSigns.ADD));
		assertAll(outcomes("throw:UnsupportedOperationException:Cannot perform struct comparison on integer|throw:UnsupportedOperationException:Cannot perform struct comparison on real|throw:UnsupportedOperationException:Cannot perform struct comparison on boolean|throw:UnsupportedOperationException:Cannot perform struct comparison on string|throw:UnsupportedOperationException:Cannot perform struct comparison on code|throw:UnsupportedOperationException:Cannot perform struct comparison on array|throw:UnsupportedOperationException:Cannot perform arithmetic on struct|dummy|throw:UnsupportedOperationException:Cannot perform arithmetic on struct|throw:UnsupportedOperationException:Cannot perform arithmetic on struct type"),
			ArithmeticLeftHandStructJassValueVisitor.INSTANCE.reset((StructJassValue) VALUES[8],
					ArithmeticSigns.ADD));
	}

	private static String[] outcomes(final String joined) {
		return joined.split("[|]");
	}

	private static void assertAll(final String[] expected, final JassValueVisitor<?> visitor) {
		assertEquals(VALUES.length, expected.length);
		for (int index = 0; index < VALUES.length; index++) {
			assertVisit(expected[index], visitor, VALUES[index]);
		}
	}

	private static void assertVisit(final String expected, final JassValueVisitor<?> visitor, final JassValue value) {
		final String actual = describeVisit(visitor, value);
		if (expected.endsWith("*")) {
			final String prefix = expected.substring(0, expected.length() - 1);
			assertTrue(actual.startsWith(prefix), "expected prefix '" + expected + "' but got '" + actual + "'");
		} else {
			assertEquals(expected, actual);
		}
	}

	private static String describeVisit(final JassValueVisitor<?> visitor, final JassValue value) {
		try {
			return describe(value.visit(visitor));
		}
		catch (final RuntimeException exc) {
			return "throw:" + exc.getClass().getSimpleName() + ":" + exc.getMessage();
		}
	}

	private static String describe(final Object value) {
		if (value == null) {
			return "null";
		}
		if (value instanceof IntegerJassValue) {
			return "integer:" + ((IntegerJassValue) value).getValue();
		}
		if (value instanceof RealJassValue) {
			return "real:" + ((RealJassValue) value).getValue();
		}
		if (value instanceof BooleanJassValue) {
			return "boolean:" + ((BooleanJassValue) value).getValue();
		}
		if (value instanceof StringJassValue) {
			return "string:" + ((StringJassValue) value).getValue();
		}
		if (value instanceof CodeJassValue) {
			return "code:" + ((CodeJassValue) value).getUserFunctionInstructionPtr();
		}
		if (value instanceof ArrayJassValue) {
			return "array:" + ((ArrayJassValue) value).getType().getName();
		}
		if (value instanceof HandleJassValue) {
			final HandleJassValue handle = (HandleJassValue) value;
			return "handle:" + handle.getType().getName() + ":" + handle.getJavaValue();
		}
		if (value instanceof DummyJassValue) {
			return "dummy";
		}
		if (value instanceof StructJassValue) {
			return "struct:" + ((StructJassValue) value).getType().getName();
		}
		if (value instanceof StaticStructTypeJassValue) {
			return "static:" + ((StaticStructTypeJassValue) value).getName();
		}
		if (value instanceof JassType) {
			return "type:" + ((JassType) value).getName();
		}
		if (value instanceof Integer) {
			return "integer:" + value;
		}
		if (value instanceof Double) {
			return "real:" + value;
		}
		if (value instanceof Boolean) {
			return "boolean:" + value;
		}
		if (value instanceof String) {
			return "string:" + value;
		}
		if (value instanceof JassTypeVisitor) {
			return "visitor:" + value.getClass().getSimpleName();
		}
		return "object:" + value.getClass().getSimpleName();
	}

	private static JassValue[] buildValues() {
		final HandleJassType unit = new HandleJassType(null, "unit");
		final StructJassType hero = new StructJassType(null, "Hero");
		final JassValue[] values = new JassValue[10];
		values[0] = new IntegerJassValue(7);
		values[1] = new RealJassValue(2.5);
		values[2] = BooleanJassValue.TRUE;
		values[3] = StringJassValue.of("text");
		values[4] = new CodeJassValue(9);
		values[5] = new ArrayJassValue(new ArrayJassType(JassType.INTEGER));
		values[6] = new HandleJassValue(unit, "payload");
		values[7] = DummyJassValue.PAUSE_FOR_SLEEP;
		values[8] = new StructJassValue(hero, null);
		values[9] = new StaticStructTypeJassValue(hero, Collections.emptyList());
		return values;
	}
}
