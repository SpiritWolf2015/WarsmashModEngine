package com.etheller.interpreter.ast.scope;

import com.etheller.interpreter.ast.scope.LibraryScopeTree.ScopeTreeHandler;
import com.etheller.interpreter.ast.function.UserJassFunction;

public class ScopedScopeFunctionDefinitionLookup implements ScopeTreeHandler<UserJassFunction> {
	private final GlobalScope globalScope;

	public ScopedScopeFunctionDefinitionLookup(final GlobalScope globalScope) {
		this.globalScope = globalScope;
	}

	@Override
	public UserJassFunction identifier(final String identifier) {
		return this.globalScope.getFunctionDefinitionByName(identifier);
	}
}
