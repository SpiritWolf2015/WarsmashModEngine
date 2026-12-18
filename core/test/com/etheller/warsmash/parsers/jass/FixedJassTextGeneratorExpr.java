package com.etheller.warsmash.parsers.jass;

/** 职责：为 JASS 文本生成测试提供固定条件表达式的具名内存桩。 */
public class FixedJassTextGeneratorExpr implements JassTextGeneratorExpr {

	private final String expression;

	public FixedJassTextGeneratorExpr(final String expression) {
		this.expression = expression;
	}

	@Override
	public String generateJassEquivalent(final JassTextGenerator jassTextGenerator) {
		return this.expression;
	}
}
