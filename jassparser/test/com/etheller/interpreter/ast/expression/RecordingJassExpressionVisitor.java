package com.etheller.interpreter.ast.expression;

/** 职责：为表达式分派测试提供具名记录器，断言 visitor 回调标签与次数。 */
public class RecordingJassExpressionVisitor implements JassExpressionVisitor<String> {

	private int calls;
	private String lastTag;

	@Override
	public String visit(final ArithmeticJassExpression expression) {
		return record("arithmetic");
	}

	@Override
	public String visit(final ArrayRefJassExpression expression) {
		return record("arrayref");
	}

	@Override
	public String visit(final FunctionCallJassExpression expression) {
		return record("functioncall");
	}

	@Override
	public String visit(final MethodCallJassExpression expression) {
		return record("methodcall");
	}

	@Override
	public String visit(final ParentlessMethodCallJassExpression expression) {
		return record("parentlessmethodcall");
	}

	@Override
	public String visit(final FunctionReferenceJassExpression expression) {
		return record("functionreference");
	}

	@Override
	public String visit(final MethodReferenceJassExpression expression) {
		return record("methodreference");
	}

	@Override
	public String visit(final LiteralJassExpression expression) {
		return record("literal");
	}

	@Override
	public String visit(final NegateJassExpression expression) {
		return record("negate");
	}

	@Override
	public String visit(final NotJassExpression expression) {
		return record("not");
	}

	@Override
	public String visit(final ReferenceJassExpression expression) {
		return record("reference");
	}

	@Override
	public String visit(final MemberJassExpression expression) {
		return record("member");
	}

	@Override
	public String visit(final JassNewExpression expression) {
		return record("new");
	}

	@Override
	public String visit(final AllocateAsNewTypeExpression expression) {
		return record("allocate");
	}

	@Override
	public String visit(final ExtendHandleExpression expression) {
		return record("extend");
	}

	@Override
	public String visit(final TypeCastJassExpression expression) {
		return record("typecast");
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
