package com.etheller.interpreter.ast.scope;
import static com.etheller.interpreter.ast.scope.ScopedScope.*;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.etheller.interpreter.ast.debug.JassException;
import com.etheller.interpreter.ast.definition.JassImplementModuleDefinition;
import com.etheller.interpreter.ast.definition.JassMethodDefinitionBlock;
import com.etheller.interpreter.ast.definition.JassModuleDefinitionBlock;
import com.etheller.interpreter.ast.function.NativeJassFunction;
import com.etheller.interpreter.ast.function.UserJassFunction;
import com.etheller.interpreter.ast.qualifier.JassQualifier;
import com.etheller.interpreter.ast.scope.ScopeTreeHandler;
import com.etheller.interpreter.ast.statement.JassStatement;
import com.etheller.interpreter.ast.struct.JassStructMemberTypeDefinition;
import com.etheller.interpreter.ast.type.JassTypeToken;
import com.etheller.interpreter.ast.value.JassType;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.StringJassValue;
import com.etheller.interpreter.ast.value.StructJassType;

	public final class ScopedScopeGlobalIdGetter implements ScopeTreeHandler<Boolean> {
public final ScopedScope outer;
	public ScopedScopeGlobalIdGetter(final ScopedScope outer) {
this.outer = outer;
}

		 int id;

		public ScopedScopeGlobalIdGetter reset() {
			this.id = -1;
			return this;
		}

		@Override
		public Boolean identifier(final String possibleIdentifier) {
			this.id = this.outer.globalScope.getGlobalId(possibleIdentifier);
			if (this.id != -1) {
				return Boolean.TRUE;
			}
			return null;
		}
	}
