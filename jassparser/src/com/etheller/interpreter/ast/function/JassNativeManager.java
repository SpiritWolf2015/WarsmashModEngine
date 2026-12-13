package com.etheller.interpreter.ast.function;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.etheller.interpreter.ast.definition.JassParameterDefinition;
import com.etheller.interpreter.ast.scope.Scope;
import com.etheller.interpreter.ast.type.JassTypeToken;
import com.etheller.interpreter.ast.value.JassType;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class JassNativeManager {
	private static final Logger LOGGER = LogManager.getLogger(JassNativeManager.class);

	private final Map<String, JassFunction> nameToNativeCode;
	private final Set<String> registeredNativeNames = new HashSet<>();
	private final Set<String> unimplementedNativeNames = new HashSet<>();

	public JassNativeManager() {
		this.nameToNativeCode = new HashMap<>();
	}

	public void createNative(final String name, final JassFunction nativeCode) {
		this.nameToNativeCode.put(name, nativeCode);
	}

	public void registerNativeCode(final int lineNo, final String sourceFile, final String name,
			final List<JassParameterDefinition> parameterDefinitions, final JassTypeToken returnTypeToken,
			final Scope globals) {
		if (this.registeredNativeNames.contains(name)) {
			LOGGER.error("Native already registered: " + name);
			return;
//			throw new RuntimeException("Native already registered: " + name);
		}
		final JassFunction nativeCode = this.nameToNativeCode.remove(name);
		final List<JassParameter> parameters = JassParameterDefinition.resolve(parameterDefinitions, globals);
		final JassType returnType = returnTypeToken.resolve(globals);
		JassFunction effectiveCode = nativeCode;
		if (effectiveCode == null) {
			// 声明了但环境未提供实现时返回声明类型零值，并留待一次有界报告。
			this.unimplementedNativeNames.add(name);
			effectiveCode = new DefaultNativeFunction(returnType);
		}
		globals.defineFunction(lineNo, sourceFile, name,
				new NativeJassFunction(parameters, returnType, name, effectiveCode));
		this.registeredNativeNames.add(name);
	}

	/** 按名称排序给出一次有界英文诊断，列出声明了但环境未提供实现的 native。 */
	public void checkUnregisteredNatives() {
		if (this.unimplementedNativeNames.isEmpty()) {
			return;
		}
		final List<String> names = new ArrayList<>(this.unimplementedNativeNames);
		Collections.sort(names);
		LOGGER.warn("Declared natives without implementation in this environment: " + String.join(", ", names));
	}
}
