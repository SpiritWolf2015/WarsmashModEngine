package com.etheller.interpreter.ast.scope;

import com.etheller.interpreter.ast.scope.LibraryScopeTree.ScopeTreeHandler;
import com.etheller.interpreter.ast.value.JassType;

public class GlobalScopeTypeLookup implements ScopeTreeHandler<JassType> {
	private final GlobalScope globalScope;

	public GlobalScopeTypeLookup(final GlobalScope globalScope) {
		this.globalScope = globalScope;
	}

	@Override
	public JassType identifier(final String identifier) {
		return this.globalScope.lookupType(identifier);
	}
}
