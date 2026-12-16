package com.etheller.interpreter.ast.definition;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import com.etheller.interpreter.ast.function.JassParameter;
import com.etheller.interpreter.ast.qualifier.JassQualifier;
import com.etheller.interpreter.ast.scope.DefaultScope;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.Scope;
import com.etheller.interpreter.ast.statement.JassStatement;
import com.etheller.interpreter.ast.type.JassTypeToken;
import com.etheller.interpreter.ast.type.LiteralJassTypeToken;
import com.etheller.interpreter.ast.util.JassProgram;
import com.etheller.interpreter.ast.value.JassType;

import org.junit.jupiter.api.Test;

/** 职责：验证各类定义块的字段装配、参数解析、库依赖排序与 define 分派结果。 */
public class DefinitionBlockTest {

	private final JassTypeToken integerType = new LiteralJassTypeToken(JassType.INTEGER);

	private final EnumSet<JassQualifier> qualifiers = EnumSet.noneOf(JassQualifier.class);

	private final List<JassStatement> statements = Collections.emptyList();

	private final List<JassParameterDefinition> parameters = Collections.emptyList();

	@Test
	public void codeDefinitionBlockKeepsLineNumberSourceAndReturnType() {
		final JassCodeDefinitionBlock block = new JassCodeDefinitionBlock(7, "common.j", this.qualifiers, "DoIt",
				this.statements, this.parameters, this.integerType);
		assertEquals(7, block.getLineNo());
		assertEquals("common.j", block.getSourceFile());
		assertSame(this.qualifiers, block.getQualifiers());
		assertEquals("DoIt", block.getName());
		assertTrue(block.getStatements().isEmpty());
		assertTrue(block.getParameterDefinitions().isEmpty());
		assertSame(this.integerType, block.getReturnType());
	}

	@Test
	public void parameterDefinitionsResolveAndUnresolveWithoutLosingTypes() {
		final JassParameterDefinition definition = new JassParameterDefinition(this.integerType, "whichUnit");
		assertEquals("whichUnit", definition.getIdentifier());
		assertSame(this.integerType, definition.getTypeToken());
		final Scope scope = new DefaultScope(new GlobalScope());
		final JassParameter parameter = definition.resolve(scope);
		assertEquals("whichUnit", parameter.getIdentifier());
		assertSame(JassType.INTEGER, parameter.getType());
		assertTrue(parameter.matchesType(new com.etheller.interpreter.ast.value.IntegerJassValue(3)));
		final List<JassParameterDefinition> definitions = new ArrayList<>();
		definitions.add(definition);
		assertEquals(1, JassParameterDefinition.resolve(definitions, scope).size());
		final List<JassParameter> resolvedParameters = new ArrayList<>();
		resolvedParameters.add(parameter);
		assertEquals(1, JassParameterDefinition.unresolve(resolvedParameters).size());
		assertEquals("whichUnit", JassParameterDefinition.unresolve(resolvedParameters).get(0).getIdentifier());
		assertTrue(new LiteralJassTypeToken(JassType.INTEGER).unresolve(Collections.<JassParameter>emptyList())
				.isEmpty());
	}

	@Test
	public void simpleDefinitionBlocksKeepTheirFields() {
		final JassImplementModuleDefinition implement = new JassImplementModuleDefinition("MyModule", true);
		assertEquals("MyModule", implement.getModuleName());
		assertTrue(implement.isOptional());
		final JassLibraryRequirementDefinition requirement = new JassLibraryRequirementDefinition("Base", false);
		assertEquals("Base", requirement.getRequirement());
		assertFalse(requirement.isOptional());
		final JassModuleDefinitionBlock module = new JassModuleDefinitionBlock(this.qualifiers, "MyModule");
		assertEquals("MyModule", module.getName());
		assertSame(this.qualifiers, module.getQualifiers());
		assertTrue(module.getMemberTypeDefinitions().isEmpty());
		assertTrue(module.getMethodDefinitions().isEmpty());
		assertTrue(module.getImplementModuleDefinitions().isEmpty());
		module.add(implement);
		assertEquals(1, module.getImplementModuleDefinitions().size());
		final String methodName = "DoIt";
		final JassMethodDefinitionBlock method = new JassMethodDefinitionBlock(1, "common.j", this.qualifiers,
				methodName, this.statements, this.parameters, this.integerType);
		module.add(method);
		assertEquals(1, module.getMethodDefinitions().size());
		final JassStructDefinitionBlock struct = new JassStructDefinitionBlock(this.qualifiers, "Hero",
				this.integerType);
		assertEquals("Hero", struct.getStructName());
		struct.add(implement);
		struct.add(method);
		assertTrue(struct.getStructName().equals("Hero"));
	}

	@Test
	public void libraryAndScopeBlocksKeepNamesAndOrderDependencies() {
		final List<JassLibraryDefinitionBlock> libraries = new ArrayList<>();
		final JassLibraryDefinitionBlock base = library("Base", Collections.emptyList(), true);
		final List<JassLibraryRequirementDefinition> requirements = new ArrayList<>();
		requirements.add(new JassLibraryRequirementDefinition("Base", false));
		final JassLibraryDefinitionBlock derived = library("Derived", requirements, false);
		libraries.add(derived);
		libraries.add(base);
		assertEquals("Derived", derived.getLibraryName());
		assertEquals("initDerived", derived.getInitializerName());
		assertFalse(derived.isOnce());
		assertEquals(1, derived.getRequirements().size());
		assertTrue(derived.getBlocks().isEmpty());
		assertTrue(base.isOnce());
		JassLibraryDefinitionBlock.topologicalSort(libraries);
		assertEquals(2, libraries.size());
		assertEquals("Base", libraries.get(0).getLibraryName());
		assertEquals("Derived", libraries.get(1).getLibraryName());
		final TopoSortNode node = new TopoSortNode(base);
		assertNotNull(node);
		final JassScopeDefinitionBlock scopeBlock = new JassScopeDefinitionBlock(1, "common.j", "MyScope",
				Collections.emptyList(), "initScope");
		assertEquals("initScope", scopeBlock.getInitializerName());
		assertTrue(scopeBlock.getBlocks().isEmpty());
	}

	@Test
	public void topologicalSortReportsMissingRequiredAndDuplicateLibraries() {
		final List<JassLibraryDefinitionBlock> missing = new ArrayList<>();
		final List<JassLibraryRequirementDefinition> requirements = new ArrayList<>();
		requirements.add(new JassLibraryRequirementDefinition("Absent", false));
		missing.add(library("Needs", requirements, false));
		try {
			JassLibraryDefinitionBlock.topologicalSort(missing);
			fail("expected IllegalStateException for missing requirement");
		}
		catch (final IllegalStateException exc) {
			assertEquals("library Needs requires Absent, but \"Absent\" was not found!", exc.getMessage());
		}
		final List<JassLibraryDefinitionBlock> duplicates = new ArrayList<>();
		duplicates.add(library("Same", Collections.emptyList(), false));
		duplicates.add(library("Same", Collections.emptyList(), false));
		try {
			JassLibraryDefinitionBlock.topologicalSort(duplicates);
			fail("expected IllegalStateException for duplicate library");
		}
		catch (final IllegalStateException exc) {
			assertEquals("Library declared multiple times: Same", exc.getMessage());
		}
	}

	@Test
	public void defineDispatchesToScopeAndProgram() {
		final GlobalScope globals = new GlobalScope();
		final DefaultScope scope = new DefaultScope(globals);
		final JassProgram program = new JassProgram();
		final JassTypeDefinitionBlock typeBlock = new JassTypeDefinitionBlock("unit", "handle");
		typeBlock.define(scope, program);
		assertEquals("unit", globals.parseType("unit").getName());
		final JassNativeDefinitionBlock nativeBlock = new JassNativeDefinitionBlock(1, "common.j", "TestNative",
				this.parameters, this.integerType);
		nativeBlock.define(scope, program);
		assertNotNull(globals.getNativeId("TestNative"));
		final JassFunctionDefinitionBlock functionBlock = new JassFunctionDefinitionBlock(1, "common.j",
				this.qualifiers, "DoIt", this.statements, this.parameters, this.integerType);
		functionBlock.define(scope, program);
		assertNotNull(globals.getFunctionDefinitionByName("DoIt"));
		assertNotNull(globals.getUserFunctionInstructionPtr("DoIt"));
		final JassGlobalsDefinitionBlock globalsBlock = new JassGlobalsDefinitionBlock(1, "common.j",
				this.statements);
		globalsBlock.define(scope, program);
		final JassModuleDefinitionBlock module = new JassModuleDefinitionBlock(this.qualifiers, "MyModule");
		module.define(scope, program);
		final JassScopeDefinitionBlock scopeBlock = new JassScopeDefinitionBlock(1, "common.j", "MyScope",
				Collections.emptyList(), null);
		scopeBlock.define(scope, program);
		final JassLibraryDefinitionBlock library = new JassLibraryDefinitionBlock(1, "common.j", "MyLib",
				Collections.emptyList(), Collections.<JassDefinitionBlock>emptyList(), null, false);
		library.define(scope, program);
		assertNotNull(globals.getAssignableGlobal("LIBRARY_MyLib"));
		final JassStructDefinitionBlock struct = new JassStructDefinitionBlock(this.qualifiers, "Hero",
				new com.etheller.interpreter.ast.type.NothingJassTypeToken());
		struct.define(scope, program);
		assertNotNull(globals.parseType("Hero"));
	}

	private JassLibraryDefinitionBlock library(final String name,
			final List<JassLibraryRequirementDefinition> requirements, final boolean once) {
		return new JassLibraryDefinitionBlock(1, "common.j", name, requirements,
				Collections.<JassDefinitionBlock>emptyList(), "init" + name, once);
	}
}
