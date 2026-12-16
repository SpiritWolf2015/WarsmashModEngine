package com.etheller.interpreter.ast.value.visitor.cast;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;

import com.etheller.interpreter.ast.util.TestExtensibleHandle;
import com.etheller.interpreter.ast.value.ArrayJassType;
import com.etheller.interpreter.ast.value.ArrayJassValue;
import com.etheller.interpreter.ast.value.BooleanJassValue;
import com.etheller.interpreter.ast.value.CodeJassValue;
import com.etheller.interpreter.ast.value.DummyJassValue;
import com.etheller.interpreter.ast.value.HandleJassType;
import com.etheller.interpreter.ast.value.HandleJassValue;
import com.etheller.interpreter.ast.value.IntegerJassValue;
import com.etheller.interpreter.ast.value.JassType;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.JassValueVisitor;
import com.etheller.interpreter.ast.value.RealJassValue;
import com.etheller.interpreter.ast.value.StaticStructTypeJassValue;
import com.etheller.interpreter.ast.value.StringJassValue;
import com.etheller.interpreter.ast.value.StructJassType;
import com.etheller.interpreter.ast.value.StructJassValue;

import org.junit.jupiter.api.Test;

/** 职责：用固定的十种 JassValue 逐项断言各类型转换 visitor 的结果、零值回退与失败原因。 */
public class TypeCastVisitorDispatchTest {

	private static final HandleJassType UNIT = new HandleJassType(null, "unit");

	private static final StructJassType HERO = new StructJassType(null, "Hero");

	private static final JassValue[] VALUES = buildValues();

	@Test
	public void booleanCastDerivesTruthFromEachValueKind() {
		assertAll(outcomes("boolean:true|boolean:true|boolean:true|boolean:true|boolean:true|boolean:true|boolean:true|boolean:false|boolean:true|boolean:true"),
			TypeCastToBooleanJassValueVisitor.INSTANCE);
	}

	@Test
	public void codeCastMapsIntegersAndKeepsCodeValues() {
		assertAll(outcomes("code:7|code:-1|code:-1|code:-1|code:9|code:-1|code:-1|code:-1|code:-1|code:-1"), TypeCastToCodeJassValueVisitor.INSTANCE);
	}

	@Test
	public void integerCastConvertsNumbersAndReportsInvalidHandlePayload() {
		assertAll(outcomes("integer:7|integer:2|integer:1|integer:0|integer:9|integer:0|throw:ClassCastException:*|integer:0|integer:0|integer:0"),
			TypeCastToIntegerJassValueVisitor.INSTANCE);
	}

	@Test
	public void realCastConvertsNumbersAndBooleans() {
		assertAll(outcomes("real:7.0|real:2.5|real:1.0|real:0.0|real:0.0|real:0.0|real:0.0|real:0.0|real:0.0|real:0.0"), TypeCastToRealJassValueVisitor.INSTANCE);
	}

	@Test
	public void stringCastKeepsOnlyStringValues() {
		assertAll(outcomes("string:null|string:null|string:null|string:text|string:null|string:null|string:null|string:null|string:null|string:null"), TypeCastToStringJassValueVisitor.INSTANCE);
	}

	@Test
	public void arrayCastKeepsOnlyArrayValues() {
		final String[] expected = new String[VALUES.length];
		for (int index = 0; index < expected.length; index++) {
			expected[index] = "null";
		}
		expected[5] = "array:integer array";
		assertAll(expected, TypeCastToArrayJassValueVisitor.INSTANCE);
	}

	@Test
	public void handleCastFollowsAssignabilityBetweenHandleTypes() {
		final HandleJassType unit = (HandleJassType) UNIT;
		final String[] expected = new String[VALUES.length];
		for (int index = 0; index < expected.length; index++) {
			expected[index] = "handle:unit:null";
		}
		expected[6] = "handle:unit:payload";
		assertAll(expected, new TypeCastToHandleJassValueVisitor(unit));
		final HandleJassType footman = new HandleJassType(unit, "footman");
		final HandleJassValue unitValue = (HandleJassValue) VALUES[6];
		assertEquals("handle:unit:footmanPayload", describe(new HandleJassValue(unit, "footmanPayload")
				.visit(new TypeCastToHandleJassValueVisitor(unit))));
		assertEquals("handle:footman:payload", describe(unitValue.visit(new TypeCastToHandleJassValueVisitor(footman))));
		assertEquals("handle:footman:null", describe(new HandleJassValue(new HandleJassType(null, "widget"), "other")
				.visit(new TypeCastToHandleJassValueVisitor(footman))));
	}

	@Test
	public void structCastKeepsMatchingStructAndUnwrapsExtensibleHandles() {
		final StructJassType hero = (StructJassType) HERO;
		final String[] expected = new String[VALUES.length];
		for (int index = 0; index < expected.length; index++) {
			expected[index] = "null";
		}
		expected[8] = "struct:Hero";
		assertAll(expected, new TypeCastToStructJassValueVisitor(hero));
		final TestExtensibleHandle recorder = new TestExtensibleHandle();
		final StructJassValue heroValue = (StructJassValue) VALUES[8];
		recorder.setStructValue(heroValue);
		assertEquals(1, recorder.getSetCalls());
		assertSame(heroValue, recorder.getStructValue());
		assertEquals("struct:Hero", describe(new HandleJassValue(UNIT, recorder)
				.visit(new TypeCastToStructJassValueVisitor(hero))));
		assertEquals("null", describe(new HandleJassValue(UNIT, "plain")
				.visit(new TypeCastToStructJassValueVisitor(hero))));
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
		return "object:" + value.getClass().getSimpleName();
	}

	private static JassValue[] buildValues() {
		final JassValue[] values = new JassValue[10];
		values[0] = new IntegerJassValue(7);
		values[1] = new RealJassValue(2.5);
		values[2] = BooleanJassValue.TRUE;
		values[3] = StringJassValue.of("text");
		values[4] = new CodeJassValue(9);
		values[5] = new ArrayJassValue(new ArrayJassType(JassType.INTEGER));
		values[6] = new HandleJassValue(UNIT, "payload");
		values[7] = DummyJassValue.PAUSE_FOR_SLEEP;
		values[8] = new StructJassValue(HERO, null);
		values[9] = new StaticStructTypeJassValue(HERO, Collections.emptyList());
		return values;
	}
}
