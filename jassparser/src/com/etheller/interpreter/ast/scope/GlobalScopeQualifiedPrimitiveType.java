package com.etheller.interpreter.ast.scope;

import com.etheller.interpreter.ast.scope.LibraryScopeTree.ScopeTreeHandler;

public class GlobalScopeQualifiedPrimitiveType implements ScopeTreeHandler<String> {
	private final GlobalScope globalScope;

	public GlobalScopeQualifiedPrimitiveType(final GlobalScope globalScope) {
		this.globalScope = globalScope;
	}

	@Override
	public String identifier(final String identifier) {
		if (this.globalScope.containsType(identifier)) {
			return identifier;
		}
		return null;
	}
}
