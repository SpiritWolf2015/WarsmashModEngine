package com.etheller.interpreter.ast.value;

public class StringJassValue implements JassValue {
	public static final JassValue EMPTY_STRING = StringJassValue.of("");
	private final String value;

	public static StringJassValue of(final String value) {
		// 以后这里可以做 jass 那种确保不创建
		// 重复实例的傻处理，也许吧
		return new StringJassValue(value);
	}

	public StringJassValue(final String value) {
		this.value = value;
	}

	public String getValue() {
		return this.value;
	}

	@Override
	public <TYPE> TYPE visit(final JassValueVisitor<TYPE> visitor) {
		return visitor.accept(this);
	}
}
