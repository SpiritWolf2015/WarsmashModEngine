package com.etheller.interpreter.ast.definition;
import static com.etheller.interpreter.ast.definition.JassLibraryDefinitionBlock.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import com.etheller.interpreter.ast.qualifier.JassQualifier;
import com.etheller.interpreter.ast.scope.Scope;
import com.etheller.interpreter.ast.statement.JassCallStatement;
import com.etheller.interpreter.ast.statement.JassStatement;
import com.etheller.interpreter.ast.util.JassProgram;
import com.etheller.interpreter.ast.value.BooleanJassValue;
import com.etheller.interpreter.ast.value.JassType;

	public  final class TopoSortNode {
		final JassLibraryDefinitionBlock library;
		final List<TopoSortNode> dependentChildren = new ArrayList<>();
		final Set<TopoSortNode> requirements = new HashSet<>();

		public TopoSortNode(final JassLibraryDefinitionBlock library) {
			this.library = library;
		}
	}
