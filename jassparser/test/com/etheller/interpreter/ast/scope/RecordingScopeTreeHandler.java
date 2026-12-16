package com.etheller.interpreter.ast.scope;

import java.util.ArrayList;
import java.util.List;

/** 职责：为作用域解析测试提供具名记录器，记录被访问的候选标识符并返回固定结果。 */
public class RecordingScopeTreeHandler implements ScopeTreeHandler<String> {

	private final List<String> visited = new ArrayList<>();

	private final String result;

	public RecordingScopeTreeHandler(final String result) {
		this.result = result;
	}

	@Override
	public String identifier(final String identifier) {
		this.visited.add(identifier);
		return this.result;
	}

	public List<String> getVisited() {
		return this.visited;
	}
}
