package com.etheller.interpreter.ast.scope;

import com.etheller.interpreter.ast.scope.LibraryScopeTree.ScopeTreeHandler;

public class ScopedScopeInstructionPtrLookup implements ScopeTreeHandler<Integer> {
	private final GlobalScope globalScope;

	public ScopedScopeInstructionPtrLookup(final GlobalScope globalScope) {
		this.globalScope = globalScope;
	}

	@Override
	public Integer identifier(final String identifier) {
		return this.globalScope.getUserFunctionInstructionPtr(identifier);
	}
}
