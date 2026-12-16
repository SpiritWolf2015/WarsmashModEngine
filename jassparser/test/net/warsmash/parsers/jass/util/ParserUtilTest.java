package net.warsmash.parsers.jass.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import com.etheller.interpreter.ast.definition.JassDefinitionBlock;
import com.etheller.interpreter.ast.definition.JassLibraryDefinitionBlock;
import com.etheller.interpreter.ast.definition.JassLibraryRequirementDefinition;
import com.etheller.interpreter.ast.definition.JassScopeDefinitionBlock;
import com.etheller.interpreter.ast.definition.JassTypeDefinitionBlock;
import com.etheller.interpreter.ast.qualifier.JassQualifier;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.util.InitializationDiagnostics;
import com.etheller.interpreter.ast.util.JassProgram;
import com.etheller.interpreter.ast.util.JassSettings;
import com.etheller.interpreter.ast.value.CodeJassValue;
import com.etheller.interpreter.ast.value.HandleJassType;
import com.etheller.interpreter.ast.value.HandleJassValue;
import com.etheller.interpreter.ast.value.IntegerJassValue;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.RealJassValue;
import com.etheller.interpreter.ast.value.StringJassValue;

import org.junit.jupiter.api.Test;

/** 职责：验证 runner 工具函数、初始化诊断与程序装配分派的固定输入结果。 */
public class ParserUtilTest {

	private final GlobalScope globals = new GlobalScope();

	private final TriggerExecutionScope triggerScope = TriggerExecutionScope.EMPTY;

	@Test
	public void runnerConversionsReturnStringValuesForFixedArguments() {
		final List<JassValue> realArguments = arguments(new RealJassValue(2.5));
		assertEquals("2.5", ((StringJassValue) new SmashJassRunnerAnon203().call(realArguments, this.globals,
				this.triggerScope)).getValue());
		final List<JassValue> integerArguments = arguments(new IntegerJassValue(7));
		assertEquals("7", ((StringJassValue) new SmashJassRunnerAnon204().call(integerArguments, this.globals,
				this.triggerScope)).getValue());
		final String unitName = "Footman";
		final List<JassValue> objectArguments = arguments(new HandleJassValue(new HandleJassType(null, "unit"),
				unitName));
		assertEquals("Footman", ((StringJassValue) new SmashJassRunnerAnon207().call(objectArguments, this.globals,
				this.triggerScope)).getValue());
		assertEquals("Some Test Unit", ((HandleJassValue) new SmashJassRunnerAnon208(
				new HandleJassType(null, "unit")).call(Collections.emptyList(), this.globals, this.triggerScope))
				.getJavaValue());
	}

	@Test
	public void runnerLoggingAndThreadHelpersAcceptEmptyInputs() {
		assertNull(new SmashJassRunnerAnon205().call(Collections.emptyList(), this.globals, this.triggerScope));
		assertNull(new SmashJassRunnerAnon206().call(Collections.emptyList(), this.globals, this.triggerScope));
		assertNull(new SmashJassRunnerAnon202().call(arguments(new CodeJassValue(3)), this.globals,
				this.triggerScope));
		assertTrue(SmashJassRunner.REPORT_SYNTAX_ERRORS);
	}

	@Test
	public void initializationDiagnosticsAcceptBoundedKeysAndDetectScriptPaths() {
		assertTrue(InitializationDiagnostics.isJassScriptPath("Scripts/common.j"));
		assertTrue(InitializationDiagnostics.isJassScriptPath("COMMON.J"));
		assertFalse(InitializationDiagnostics.isJassScriptPath("Scripts/common.txt"));
		InitializationDiagnostics.reportScriptHit("Scripts/common.j");
		InitializationDiagnostics.reportScriptMiss("Scripts/missing.j");
		InitializationDiagnostics.reportThreadAssembly("main", true);
		InitializationDiagnostics.reportMissingThread("config");
		InitializationDiagnostics.reportObjectCount("units", 4);
		assertEquals(32768, JassSettings.MAX_ARRAY_SIZE);
		assertTrue(JassSettings.CHECK_TYPES);
		assertFalse(JassSettings.LOG_FUNCTION_DEFINITIONS);
	}

	@Test
	public void jassProgramClassifiesDefinitionBlocks() {
		final JassProgram program = new JassProgram();
		assertSame(program.getGlobalScope(), program.getGlobals());
		final JassLibraryDefinitionBlock library = new JassLibraryDefinitionBlock(1, "common.j", "MyLib",
				Collections.<JassLibraryRequirementDefinition>emptyList(), Collections.<JassDefinitionBlock>emptyList(),
				null, false);
		final JassScopeDefinitionBlock scopeBlock = new JassScopeDefinitionBlock(1, "common.j", "MyScope",
				Collections.emptyList(), null);
		final JassTypeDefinitionBlock typeBlock = new JassTypeDefinitionBlock("unit", "handle");
		final List<JassDefinitionBlock> blocks = new ArrayList<>();
		blocks.add(library);
		blocks.add(scopeBlock);
		blocks.add(typeBlock);
		program.addAll(blocks);
		assertEquals(1, program.libraries.size());
		assertEquals(1, program.scopes.size());
		assertEquals(1, program.everythingElse.size());
		assertSame(library, program.libraries.get(0));
		assertSame(typeBlock, program.everythingElse.get(0));
		program.initialize();
		assertTrue(EnumSet.noneOf(JassQualifier.class).isEmpty());
	}

	private static List<JassValue> arguments(final JassValue value) {
		final List<JassValue> arguments = new ArrayList<>();
		arguments.add(value);
		return arguments;
	}
}
