package com.etheller.interpreter.ast.scope;
import static com.etheller.interpreter.ast.scope.LibraryScopeTree.*;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import com.etheller.interpreter.ast.qualifier.JassQualifier;

	public  final class Node {
		final String namespace;
		final String fullyQualifiedPublicName;
		final List<String> prefixes;

		public Node(final String namespace, final String fullyQualifiedPublicName) {
			this.namespace = namespace;
			this.fullyQualifiedPublicName = fullyQualifiedPublicName;
			this.prefixes = new ArrayList<>();
			// check for private
			this.prefixes.add(getPrivatePrefix());
			// check for public
			this.prefixes.add(getPublicPrefix());
		}

		public String getPrivatePrefix() {
			return this.fullyQualifiedPublicName + this.namespace.hashCode() + "__";
		}

		public String getPublicPrefix() {
			return this.fullyQualifiedPublicName + "_";
		}
	}
