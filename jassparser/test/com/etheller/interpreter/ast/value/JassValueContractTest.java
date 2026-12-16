package com.etheller.interpreter.ast.value;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import com.etheller.interpreter.ast.debug.JassException;
import com.etheller.interpreter.ast.execution.JassStackFrame;
import com.etheller.interpreter.ast.qualifier.JassQualifier;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.struct.JassStructMemberType;
import com.etheller.interpreter.ast.value.visitor.HandleJassTypeVisitor;
import com.etheller.interpreter.ast.value.visitor.JassTypeGettingValueVisitor;
import com.etheller.interpreter.ast.value.visitor.StructJassTypeVisitor;
import com.etheller.interpreter.ast.value.visitor.SuperTypeVisitor;

import org.junit.jupiter.api.Test;

/** 职责：验证 JASS 类型与值的名称、零值、可赋值性、成员查询、数组边界与栈帧装配契约。 */
public class JassValueContractTest {

	@Test
	public void primitiveTypesExposeNamesNullValuesAndAssignability() {
		assertEquals("integer", JassType.INTEGER.getName());
		assertEquals("real", JassType.REAL.getName());
		assertEquals("boolean", JassType.BOOLEAN.getName());
		assertEquals("string", JassType.STRING.getName());
		assertEquals("code", JassType.CODE.getName());
		assertEquals("nothing", JassType.NOTHING.getName());
		assertEquals("dummy", JassType.DUMMY.getName());
		assertEquals("structtype", JassType.ANY_STRUCT_TYPE.getName());
		assertSame(IntegerJassValue.ZERO, JassType.INTEGER.getNullValue());
		assertSame(RealJassValue.ZERO, JassType.REAL.getNullValue());
		assertSame(BooleanJassValue.FALSE, JassType.BOOLEAN.getNullValue());
		assertNull(((StringJassValue) JassType.STRING.getNullValue()).getValue());
		assertEquals(-1, ((CodeJassValue) JassType.CODE.getNullValue()).getUserFunctionInstructionPtr());
		assertNull(JassType.ANY_STRUCT_TYPE.getNullValue());
		assertFalse(JassType.INTEGER.isNullable());
		assertFalse(JassType.REAL.isNullable());
		assertFalse(JassType.BOOLEAN.isNullable());
		assertTrue(JassType.STRING.isNullable());
		assertTrue(JassType.CODE.isNullable());
		assertTrue(JassType.ANY_STRUCT_TYPE.isNullable());
		assertTrue(JassType.REAL.isAssignableFrom(JassType.INTEGER));
		assertFalse(JassType.INTEGER.isAssignableFrom(JassType.REAL));
		assertTrue(JassType.INTEGER.isAssignableFrom(JassType.INTEGER));
		assertFalse(JassType.INTEGER.isAssignableFrom(JassType.STRING));
		assertNull(JassType.INTEGER.visit(SuperTypeVisitor.getInstance()));
		assertNull(JassType.NOTHING.visit(StructJassTypeVisitor.getInstance()));
	}

	@Test
	public void primitiveValuesExposeConversionsAndIdentity() {
		assertEquals("7", new IntegerJassValue(7).toString());
		assertEquals("2.5", new RealJassValue(2.5).toString());
		assertEquals("true", BooleanJassValue.TRUE.toString());
		assertEquals("false", BooleanJassValue.FALSE.toString());
		assertEquals(7, IntegerJassValue.of(7).getValue());
		assertEquals(2.5, RealJassValue.of(2.5).getValue(), 0.0001);
		assertEquals("text", StringJassValue.of("text").getValue());
		assertSame(BooleanJassValue.TRUE, BooleanJassValue.of(true));
		assertSame(BooleanJassValue.FALSE, BooleanJassValue.inverse(BooleanJassValue.TRUE));
		assertSame(BooleanJassValue.TRUE, BooleanJassValue.inverse(BooleanJassValue.FALSE));
		assertSame(DummyJassValue.PAUSE_FOR_SLEEP, DummyJassValue.PAUSE_FOR_SLEEP);
		assertEquals("unit:payload", new HandleJassValue(handleType(), "payload").toString());
		assertNull(new HandleJassValue(handleType(), null).getJavaValue());
		assertEquals("CreateUnit", new HandleJassTypeConstructor("CreateUnit").getName());
	}

	@Test
	public void codeValuesCompareInstructionPointersAndMethodValuesCarryThis() {
		final CodeJassValue first = new CodeJassValue(9);
		final CodeJassValue second = new CodeJassValue(9);
		final CodeJassValue other = new CodeJassValue(10);
		assertEquals(9, first.getUserFunctionInstructionPtr().intValue());
		assertEquals(first, second);
		assertEquals(first.hashCode(), second.hashCode());
		assertFalse(first.equals(other));
		assertFalse(first.equals(null));
		assertFalse(first.equals("9"));
		final JassValue thisStruct = IntegerJassValue.ZERO;
		final MethodJassValue method = new MethodJassValue(thisStruct, 9);
		final MethodJassValue sameMethod = new MethodJassValue(thisStruct, 9);
		assertEquals(method, sameMethod);
		assertEquals(method.hashCode(), sameMethod.hashCode());
		assertFalse(method.equals(first));
		assertFalse(method.equals(new MethodJassValue(BooleanJassValue.TRUE, 9)));
		final JassStackFrame stackFrame = new JassStackFrame();
		method.initStack(stackFrame);
		assertEquals(1, stackFrame.contents.size());
		assertSame(thisStruct, stackFrame.peek());
		first.initStack(stackFrame);
		assertEquals(1, stackFrame.contents.size());
	}

	@Test
	public void arrayTypesAndValuesEnforceDefaultsAndBoundaries() {
		final ArrayJassType integerArrayType = new ArrayJassType(JassType.INTEGER);
		assertEquals("integer array", integerArrayType.getName());
		assertSame(JassType.INTEGER, integerArrayType.getPrimitiveType());
		assertNull(integerArrayType.getNullValue());
		assertFalse(integerArrayType.isNullable());
		assertFalse(integerArrayType.isAssignableFrom(JassType.INTEGER));
		assertTrue(integerArrayType.isAssignableFrom(integerArrayType));
		assertNull(integerArrayType.visit(HandleJassTypeVisitor.getInstance()));
		assertNull(integerArrayType.visit(SuperTypeVisitor.getInstance()));
		final ArrayJassValue integers = new ArrayJassValue(integerArrayType);
		assertSame(integerArrayType, integers.getType());
		assertSame(IntegerJassValue.ZERO, integers.get(0));
		final ArrayJassValue reals = new ArrayJassValue(new ArrayJassType(JassType.REAL));
		assertSame(RealJassValue.ZERO, reals.get(1));
		final ArrayJassValue booleans = new ArrayJassValue(new ArrayJassType(JassType.BOOLEAN));
		assertSame(BooleanJassValue.FALSE, booleans.get(2));
		final ArrayJassValue strings = new ArrayJassValue(new ArrayJassType(JassType.STRING));
		assertNull(strings.get(0));
		final GlobalScope globals = new GlobalScope();
		integers.set(globals, 3, new IntegerJassValue(11));
		assertEquals(11, ((IntegerJassValue) integers.get(3)).getValue());
		strings.set(globals, 4, null);
		assertNull(((StringJassValue) strings.get(4)).getValue());
		try {
			integers.set(globals, 5, null);
			fail("expected IllegalStateException for non-nullable array element");
		}
		catch (final IllegalStateException exc) {
			assertEquals("Attempted to set integer array to null in array at index 5!", exc.getMessage());
		}
		try {
			integers.set(globals, 5, new RealJassValue(1.0));
			fail("expected IllegalStateException for wrong array element type");
		}
		catch (final IllegalStateException exc) {
			assertEquals("Illegal type for assignment to integer array: real", exc.getMessage());
		}
		try {
			integers.set(globals, 32768, new IntegerJassValue(1));
			fail("expected JassException for exceeded array size");
		}
		catch (final JassException exc) {
			assertTrue(exc.getMessage().startsWith("Max jass array size exceeded"));
		}
	}

	@Test
	public void handleTypesCarrySuperTypesAndConstructors() {
		final HandleJassType handle = handleType();
		final HandleJassType unit = new HandleJassType(handle, "unit");
		assertEquals("unit", unit.getName());
		assertSame(handle, unit.getSuperType());
		assertTrue(unit.isNullable());
		assertTrue(unit.isAssignableFrom(unit));
		assertTrue(handle.isAssignableFrom(unit));
		assertFalse(unit.isAssignableFrom(handle));
		assertFalse(unit.isAssignableFrom(JassType.INTEGER));
		assertSame(unit, unit.visit(HandleJassTypeVisitor.getInstance()));
		assertNull(unit.visit(StructJassTypeVisitor.getInstance()));
		assertSame(handle, unit.visit(SuperTypeVisitor.getInstance()));
		final HandleJassValue nullValue = unit.getNullValue();
		assertSame(unit, nullValue.getType());
		assertNull(nullValue.getJavaValue());
		assertNull(unit.getConstructorNative());
		assertNull(unit.getDestructorNative());
		final HandleJassTypeConstructor constructor = new HandleJassTypeConstructor("CreateUnit");
		unit.setConstructorNative(constructor);
		unit.setDestructorNative(constructor);
		assertEquals("CreateUnit", unit.getConstructorNative().getName());
		assertSame(constructor, unit.getDestructorNative());
		final HandleJassType child = new HandleJassType(null, "child");
		child.setSuperType(unit);
		assertSame(unit, child.getSuperType());
	}

	@Test
	public void structValuesExposeMembersTypesAndSuperValues() {
		final StructJassType heroType = new StructJassType(null, "Hero");
		assertEquals("Hero", heroType.getName());
		assertNull(heroType.getSuperType());
		assertTrue(heroType.isNullable());
		assertNull(heroType.getNullValue());
		assertSame(heroType, heroType.visit(StructJassTypeVisitor.getInstance()));
		assertTrue(heroType.getMemberTypes().isEmpty());
		assertTrue(heroType.getMethods().isEmpty());
		assertTrue(heroType.getMethodTable().isEmpty());
		assertNull(heroType.tryGetMethodByName("missing"));
		assertNull(heroType.tryGetMemberByName("missing"));
		assertEquals(-1, heroType.tryGetMemberIndexInefficientlyByName("missing"));
		assertTrue(heroType.canAccessPrivateMethodsOf(heroType));
		assertFalse(heroType.canAccessPrivateMethodsOf(new StructJassType(null, "Other")));
		assertFalse(heroType.isAssignableFrom(JassType.INTEGER));
		try {
			heroType.getMemberByName("missing");
			fail("expected IllegalArgumentException for missing member");
		}
		catch (final IllegalArgumentException exc) {
			assertEquals("Type 'Hero' has no member 'missing'", exc.getMessage());
		}
		try {
			heroType.getMemberIndexInefficientlyByName("missing");
			fail("expected IllegalArgumentException for missing member index");
		}
		catch (final IllegalArgumentException exc) {
			assertEquals("Type 'Hero' has no member 'missing'", exc.getMessage());
		}
		try {
			heroType.getMethodByName("missing");
			fail("expected IllegalArgumentException for missing method");
		}
		catch (final IllegalArgumentException exc) {
			assertEquals("Type 'Hero' has no method 'missing'", exc.getMessage());
		}
		final StructJassValue heroValue = new StructJassValue(heroType, null);
		assertSame(heroType, heroValue.getType());
		assertNull(heroValue.getSuperValue());
		assertSame(heroType, heroValue.visit(JassTypeGettingValueVisitor.getInstance()));
		final StructJassType childType = new StructJassType(heroType, "Child");
		heroValue.allocateAsNewType(childType);
		assertSame(childType, heroValue.getType());
		final BaseStructJassValue base = new BaseStructJassValue(memberTypes());
		assertEquals(0, ((IntegerJassValue) base.getMember(0)).getValue());
		base.setMember(0, new IntegerJassValue(4));
		assertEquals(4, ((IntegerJassValue) base.getMember(0)).getValue());
		base.allocateAsNewType(memberTypes());
		assertEquals(4, ((IntegerJassValue) base.getMember(0)).getValue());
	}

	@Test
	public void staticStructTypeValueResolvesMembersAndTypeContract() {
		final StructJassType heroType = new StructJassType(null, "Hero");
		final List<JassStructMemberType> memberTypes = memberTypes();
		final StaticStructTypeJassValue staticType = new StaticStructTypeJassValue(heroType, memberTypes);
		assertSame(heroType, staticType.getStaticType());
		assertEquals("Hero.class", staticType.getName());
		assertFalse(staticType.isNullable());
		assertSame(staticType, staticType.getNullValue());
		assertTrue(staticType.isAssignableFrom(staticType));
		assertTrue(staticType.isAssignableFrom(JassType.ANY_STRUCT_TYPE));
		assertFalse(staticType.isAssignableFrom(JassType.INTEGER));
		assertSame(memberTypes.get(0), staticType.getMemberByName("hp"));
		assertSame(memberTypes.get(0), staticType.tryGetMemberByName("hp"));
		assertNull(staticType.tryGetMemberByName("missing"));
		assertEquals(0, staticType.getMemberIndexInefficientlyByName("hp"));
		assertEquals(-1, staticType.tryGetMemberIndexInefficientlyByName("missing"));
		assertSame(staticType, staticType.visit(JassTypeGettingValueVisitor.getInstance()));
		try {
			staticType.getMemberByName("missing");
			fail("expected IllegalArgumentException for missing static member");
		}
		catch (final IllegalArgumentException exc) {
			assertEquals("Type 'Hero' has no member 'missing'", exc.getMessage());
		}
		try {
			staticType.getMemberIndexInefficientlyByName("missing");
			fail("expected IllegalArgumentException for missing static member index");
		}
		catch (final IllegalArgumentException exc) {
			assertEquals("Type 'Hero' has no static member 'missing'", exc.getMessage());
		}
		assertTrue(JassType.ANY_STRUCT_TYPE.isAssignableFrom(staticType));
		assertFalse(JassType.ANY_STRUCT_TYPE.isAssignableFrom(JassType.INTEGER));
		final JassStructStatements statements = new JassStructStatements();
		statements.add(memberTypes.get(0));
		assertEquals(1, statements.getMemberTypes().size());
		assertTrue(statements.getMethods().isEmpty());
	}

	private static HandleJassType handleType() {
		return new HandleJassType(null, "unit");
	}

	private static List<JassStructMemberType> memberTypes() {
		final List<JassStructMemberType> memberTypes = new ArrayList<>();
		memberTypes.add(new JassStructMemberType(EnumSet.noneOf(JassQualifier.class), JassType.INTEGER, "hp", null));
		return memberTypes;
	}
}
