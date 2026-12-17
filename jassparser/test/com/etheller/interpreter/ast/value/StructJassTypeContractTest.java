package com.etheller.interpreter.ast.value;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import com.etheller.interpreter.ast.definition.JassMethodDefinitionBlock;
import com.etheller.interpreter.ast.expression.JassExpression;
import com.etheller.interpreter.ast.expression.LiteralJassExpression;
import com.etheller.interpreter.ast.qualifier.JassQualifier;
import com.etheller.interpreter.ast.scope.DefaultScope;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.Scope;
import com.etheller.interpreter.ast.statement.JassStatement;
import com.etheller.interpreter.ast.struct.JassStructMemberType;
import com.etheller.interpreter.ast.type.LiteralJassTypeToken;
import com.etheller.interpreter.ast.type.NothingJassTypeToken;
import com.etheller.interpreter.ast.value.visitor.StructJassTypeVisitor;

import org.junit.jupiter.api.Test;

/** 职责：验证结构体类型的方法表装配、成员继承、默认方法与按名查询的边界和失败原因。 */
public class StructJassTypeContractTest {

	private final GlobalScope globals = new GlobalScope();

	private final Scope scope = new DefaultScope(this.globals);

	private final LiteralJassExpression seven = new LiteralJassExpression(IntegerJassValue.of(7));

	private static void assertMethodTableIsComplete(final StructJassType type) {
		for (final Integer instructionPtr : type.getMethodTable()) {
			assertTrue(instructionPtr >= 0);
		}
	}

	private static List<JassStructMemberType> members(final String name) {
		final List<JassStructMemberType> members = new ArrayList<>();
		members.add(new JassStructMemberType(EnumSet.noneOf(JassQualifier.class), JassType.INTEGER, name, null));
		return members;
	}

	private JassMethodDefinitionBlock method(final String name) {
		final List<JassStatement> statements = new ArrayList<>();
		statements.add(new com.etheller.interpreter.ast.statement.JassReturnNothingStatement());
		return new JassMethodDefinitionBlock(1, "common.j", EnumSet.noneOf(JassQualifier.class), name, statements,
				Collections.emptyList(), NothingJassTypeToken.INSTANCE);
	}

	@Test
	public void defaultMethodTableExposesAllocateCreateDestroyAndDeallocate() {
		final StructJassType type = new StructJassType(JassType.ANY_STRUCT_TYPE, "Pair");
		type.buildMethodTable(this.scope, Collections.emptyList(), Collections.emptyList());
		assertEquals("Pair", type.getName());
		assertSame(JassType.ANY_STRUCT_TYPE, type.getSuperType());
		assertTrue(type.isNullable());
		assertNull(type.getNullValue());
		assertSame(type, type.visit(StructJassTypeVisitor.getInstance()));
		assertTrue(type.canAccessPrivateMethodsOf(type));
		assertTrue(!type.canAccessPrivateMethodsOf(new StructJassType(JassType.ANY_STRUCT_TYPE, "Other")));
		assertNotNull(type.getMethodByName("allocate"));
		assertNotNull(type.getMethodByName("create"));
		assertNotNull(type.getMethodByName("destroy"));
		assertNotNull(type.getMethodByName("deallocate"));
		assertNull(type.tryGetMethodByName("missing"));
		assertNotNull(type.getMethodTableIndex("allocate"));
		assertNull(type.getMethodTableIndex("missing"));
		assertEquals(type.getMethodTable().size(), type.getMethods().size());
		assertMethodTableIsComplete(type);
		assertTrue(type.getMemberTypes().isEmpty());
		assertEquals(-1, type.tryGetMemberIndexInefficientlyByName("missing"));
	}

	@Test
	public void memberAndMethodLookupsRejectUnknownNamesWithEnglishReasons() {
		final StructJassType type = new StructJassType(JassType.ANY_STRUCT_TYPE, "Pair");
		type.buildMethodTable(this.scope, Collections.emptyList(), members("hp"));
		assertNotNull(type.getMemberByName("hp"));
		assertNull(type.tryGetMemberByName("missing"));
		assertEquals(0, type.getMemberIndexInefficientlyByName("hp"));
		assertEquals(-1, type.tryGetMemberIndexInefficientlyByName("missing"));
		try {
			type.getMemberByName("missing");
			fail("Expected IllegalArgumentException for unknown member");
		}
		catch (final IllegalArgumentException expected) {
			assertEquals("Type 'Pair' has no member 'missing'", expected.getMessage());
		}
		try {
			type.getMemberIndexInefficientlyByName("missing");
			fail("Expected IllegalArgumentException for unknown member index");
		}
		catch (final IllegalArgumentException expected) {
			assertEquals("Type 'Pair' has no member 'missing'", expected.getMessage());
		}
		try {
			type.getMethodByName("missing");
			fail("Expected IllegalArgumentException for unknown method");
		}
		catch (final IllegalArgumentException expected) {
			assertEquals("Type 'Pair' has no method 'missing'", expected.getMessage());
		}
	}

	@Test
	public void derivedTypeInheritsMembersAndOverridesDefaultMethods() {
		final StructJassType parent = new StructJassType(JassType.ANY_STRUCT_TYPE, "Parent");
		parent.buildMethodTable(this.scope, Collections.emptyList(), members("hp"));
		final StaticStructTypeJassValue staticParent = new StaticStructTypeJassValue(parent, Collections.emptyList());
		this.globals.createGlobal("Parent", staticParent, staticParent);
		final StructJassType child = new StructJassType(parent, "Child");
		final StaticStructTypeJassValue staticChild = new StaticStructTypeJassValue(child, Collections.emptyList());
		this.globals.createGlobal("Child", staticChild, staticChild);
		final JassExpression defaultValue = this.seven;
		final List<JassStructMemberType> childMembers = new ArrayList<>();
		childMembers.add(new JassStructMemberType(EnumSet.noneOf(JassQualifier.class), JassType.INTEGER, "level",
				defaultValue));
		final List<JassMethodDefinitionBlock> methods = new ArrayList<>();
		methods.add(this.method("extra"));
		child.buildMethodTable(this.scope, methods, childMembers);
		assertEquals(2, child.getMemberTypes().size());
		assertSame(parent.getMemberByName("hp"), child.getMemberByName("hp"));
		assertSame(defaultValue, child.getMemberByName("level").getDefaultValueExpression());
		assertEquals(1, child.getMemberIndexInefficientlyByName("level"));
		assertNotNull(child.getMethodByName("extra"));
		assertNotNull(child.getMethodByName("deallocate"));
		assertMethodTableIsComplete(child);
	}

	@Test
	public void structTypeVisitorAndTypeTokenResolveConsistently() {
		final StructJassType type = new StructJassType(JassType.ANY_STRUCT_TYPE, "Pair");
		final LiteralJassTypeToken token = new LiteralJassTypeToken(type);
		assertSame(type, token.resolve(this.scope));
		assertSame(type, type.visit(StructJassTypeVisitor.getInstance()));
		assertNull(JassType.INTEGER.visit(StructJassTypeVisitor.getInstance()));
		assertEquals("Pair", type.getName());
	}
}
