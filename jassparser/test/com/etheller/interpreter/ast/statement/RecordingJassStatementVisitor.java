package com.etheller.interpreter.ast.statement;

import com.etheller.interpreter.ast.debug.DebuggingJassStatement;

/** 职责：为语句分派测试提供具名记录器，断言 visitor 回调标签与次数。 */
public class RecordingJassStatementVisitor implements JassStatementVisitor<String> {

	private int calls;
	private String lastTag;

	@Override
	public String visit(final JassArrayedAssignmentStatement statement) {
		return record("arrayedassignment");
	}

	@Override
	public String visit(final JassCallExpressionStatement statement) {
		return record("callexpression");
	}

	@Override
	public String visit(final JassCallStatement statement) {
		return record("call");
	}

	@Override
	public String visit(final JassDoNothingStatement statement) {
		return record("donothing");
	}

	@Override
	public String visit(final JassExitWhenStatement statement) {
		return record("exitwhen");
	}

	@Override
	public String visit(final JassIfElseIfStatement statement) {
		return record("ifelseif");
	}

	@Override
	public String visit(final JassIfElseStatement statement) {
		return record("ifelse");
	}

	@Override
	public String visit(final JassIfStatement statement) {
		return record("if");
	}

	@Override
	public String visit(final JassLocalDefinitionStatement statement) {
		return record("localdefinition");
	}

	@Override
	public String visit(final JassLocalStatement statement) {
		return record("local");
	}

	@Override
	public String visit(final JassLoopStatement statement) {
		return record("loop");
	}

	@Override
	public String visit(final JassReturnNothingStatement statement) {
		return record("returnnothing");
	}

	@Override
	public String visit(final JassReturnStatement statement) {
		return record("return");
	}

	@Override
	public String visit(final JassSetStatement statement) {
		return record("set");
	}

	@Override
	public String visit(final JassSetMemberStatement statement) {
		return record("setmember");
	}

	@Override
	public String visit(final DebuggingJassStatement statement) {
		return record("debugging");
	}

	@Override
	public String visit(final JassGlobalDefinitionStatement statement) {
		return record("globaldefinition");
	}

	@Override
	public String visit(final JassGlobalStatement statement) {
		return record("global");
	}

	@Override
	public String visit(final JassThrowStatement statement) {
		return record("throw");
	}

	public int getCalls() {
		return this.calls;
	}

	public String getLastTag() {
		return this.lastTag;
	}

	private String record(final String tag) {
		this.calls++;
		this.lastTag = tag;
		return tag;
	}
}
