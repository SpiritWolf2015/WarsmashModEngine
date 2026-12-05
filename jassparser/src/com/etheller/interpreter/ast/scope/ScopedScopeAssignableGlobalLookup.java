package com.etheller.interpreter.ast.scope;

import com.etheller.interpreter.ast.scope.LibraryScopeTree.ScopeTreeHandler;

public class ScopedScopeAssignableGlobalLookup implements ScopeTreeHandler<GlobalScopeAssignable> {
	private final GlobalScope globalScope;

	public ScopedScopeAssignableGlobalLookup(final GlobalScope globalScope) {
		this.globalScope = globalScope;
	}

	@Override
	public GlobalScopeAssignable identifier(final String identifier) {
		return this.globalScope.getAssignableGlobal(identifier);
	}
}
