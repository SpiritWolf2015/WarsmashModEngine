package com.etheller.interpreter.ast.value;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.Collections;

import com.etheller.interpreter.ast.value.visitor.ArrayPrimitiveTypeVisitor;
import com.etheller.interpreter.ast.value.visitor.ArrayTypeVisitor;
import com.etheller.interpreter.ast.value.visitor.HandleJassTypeVisitor;
import com.etheller.interpreter.ast.value.visitor.HandleTypeSuperTypeLoadingVisitor;
import com.etheller.interpreter.ast.value.visitor.StaticStructTypeJassTypeVisitor;
import com.etheller.interpreter.ast.value.visitor.StructJassTypeVisitor;
import com.etheller.interpreter.ast.value.visitor.SuperTypeVisitor;
import com.etheller.interpreter.ast.value.visitor.cast.TypeCastConverterGettingJassTypeVisitor;

import org.junit.jupiter.api.Test;

/** 职责：用固定类型集合断言各 JassTypeVisitor 的分派结果、超类型装载与转换选择器。 */
public class JassTypeVisitorDispatchTest {

	private static final JassType[] TYPES = buildTypes();

	private static final String[] NULLS = outcomes("null|null|null|null|null|null|null|null|null|null|null|null|null|null") ;

	@Test
	public void arrayTypeVisitorsSelectOnlyArrayTypes() {
		final String[] expected = NULLS.clone();
		expected[8] = "type:integer array";
		assertAll(expected, ArrayTypeVisitor.getInstance());
		final String[] primitiveExpected = NULLS.clone();
		primitiveExpected[8] = "type:integer";
		assertAll(primitiveExpected, ArrayPrimitiveTypeVisitor.getInstance());
	}

	@Test
	public void identityTypeVisitorsSelectTheirOwnKind() {
		final String[] handleExpected = NULLS.clone();
		handleExpected[9] = "type:unit";
		handleExpected[12] = "type:footman";
		assertAll(handleExpected, HandleJassTypeVisitor.getInstance());
		final String[] structExpected = NULLS.clone();
		structExpected[10] = "type:Hero";
		structExpected[13] = "type:Child";
		assertAll(structExpected, StructJassTypeVisitor.getInstance());
		final String[] staticExpected = NULLS.clone();
		staticExpected[11] = "type:Hero.class";
		assertAll(staticExpected, StaticStructTypeJassTypeVisitor.getInstance());
	}

	@Test
	public void superTypeVisitorReturnsDeclaredSuperTypes() {
		final String[] expected = NULLS.clone();
		expected[12] = "type:unit";
		expected[13] = "type:Hero";
		assertAll(expected, SuperTypeVisitor.getInstance());
	}

	@Test
	public void structAssignabilityVisitorFollowsSuperTypeChain() {
		final String[] expected = new String[NULLS.length];
		for (int index = 0; index < expected.length; index++) {
			expected[index] = "boolean:false";
		}
		expected[10] = "boolean:true";
		expected[13] = "boolean:true";
		assertAll(expected, StructAssignabilityTypeVisitor.INSTANCE.reset((StructJassType) TYPES[10]));
	}

	@Test
	public void castConverterSelectorMapsEachTypeKind() {
		final String[] expected = NULLS.clone();
		expected[0] = "visitor:TypeCastToIntegerJassValueVisitor";
		expected[1] = "visitor:TypeCastToRealJassValueVisitor";
		expected[2] = "visitor:TypeCastToStringJassValueVisitor";
		expected[3] = "visitor:TypeCastToCodeJassValueVisitor";
		expected[4] = "visitor:TypeCastToBooleanJassValueVisitor";
		expected[8] = "visitor:TypeCastToArrayJassValueVisitor";
		expected[9] = "visitor:TypeCastToHandleJassValueVisitor";
		expected[10] = "visitor:TypeCastToStructJassValueVisitor";
		expected[12] = "visitor:TypeCastToHandleJassValueVisitor";
		expected[13] = "visitor:TypeCastToStructJassValueVisitor";
		assertAll(expected, TypeCastConverterGettingJassTypeVisitor.INSTANCE);
	}

	@Test
	public void superTypeLoadingVisitorMutatesOnlyHandleTypes() {
		final HandleJassType newSuperType = new HandleJassType(null, "widget");
		final HandleTypeSuperTypeLoadingVisitor visitor = new HandleTypeSuperTypeLoadingVisitor().reset(newSuperType);
		final HandleJassType unit = new HandleJassType(null, "unit");
		final HandleJassType footman = new HandleJassType(unit, "footman");
		final JassType[] localTypes = {
			JassType.INTEGER, JassType.REAL, new ArrayJassType(JassType.INTEGER), unit,
			new StructJassType(null, "Hero"), footman };
		for (final JassType type : localTypes) {
			assertEquals("null", describe(type.visit(visitor)));
		}
		assertSame(newSuperType, unit.getSuperType());
		assertSame(newSuperType, footman.getSuperType());
	}

	private static String[] outcomes(final String joined) {
		return joined.split("[|]");
	}

	private static void assertAll(final String[] expected, final JassTypeVisitor<?> visitor) {
		assertEquals(TYPES.length, expected.length);
		for (int index = 0; index < TYPES.length; index++) {
			assertEquals(expected[index], describe(TYPES[index].visit(visitor)), "type index " + index);
		}
	}

	private static String describe(final Object value) {
		if (value == null) {
			return "null";
		}
		if (value instanceof JassType) {
			return "type:" + ((JassType) value).getName();
		}
		if (value instanceof Boolean) {
			return "boolean:" + value;
		}
		if (value instanceof JassValueVisitor) {
			return "visitor:" + value.getClass().getSimpleName();
		}
		return "object:" + value.getClass().getSimpleName();
	}

	private static JassType[] buildTypes() {
		final HandleJassType unit = new HandleJassType(null, "unit");
		final StructJassType hero = new StructJassType(null, "Hero");
		final JassType[] types = new JassType[14];
		types[0] = JassType.INTEGER;
		types[1] = JassType.REAL;
		types[2] = JassType.STRING;
		types[3] = JassType.CODE;
		types[4] = JassType.BOOLEAN;
		types[5] = JassType.NOTHING;
		types[6] = JassType.DUMMY;
		types[7] = JassType.ANY_STRUCT_TYPE;
		types[8] = new ArrayJassType(JassType.INTEGER);
		types[9] = unit;
		types[10] = hero;
		types[11] = new StaticStructTypeJassValue(hero, Collections.emptyList());
		types[12] = new HandleJassType(unit, "footman");
		types[13] = new StructJassType(hero, "Child");
		return types;
	}
}
