package com.etheller.interpreter.ast.scope;

import com.etheller.interpreter.ast.scope.LibraryScopeTree.ScopeTreeHandler;
import com.etheller.interpreter.ast.definition.JassModuleDefinitionBlock;

public class GlobalScopeModuleLookup implements ScopeTreeHandler<JassModuleDefinitionBlock> {
	private final GlobalScope globalScope;

	public GlobalScopeModuleLookup(final GlobalScope globalScope) {
		this.globalScope = globalScope;
	}

	@Override
	public JassModuleDefinitionBlock identifier(final String identifier) {
		return this.globalScope.lookupModule(identifier);
	}
}
