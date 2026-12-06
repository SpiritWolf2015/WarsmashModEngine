package com.etheller.interpreter.ast.scope;
import static com.etheller.interpreter.ast.scope.LibraryScopeTree.*;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import com.etheller.interpreter.ast.qualifier.JassQualifier;

	public  interface ScopeTreeHandler<T> {
		// 返回非 null 以中断
		public T identifier(String identifier);
	}
