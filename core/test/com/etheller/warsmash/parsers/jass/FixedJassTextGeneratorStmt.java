package com.etheller.warsmash.parsers.jass;

/** 职责：为 JASS 文本生成测试提供固定语句行的具名内存桩。 */
public class FixedJassTextGeneratorStmt implements JassTextGeneratorStmt {

	private final String line;

	public FixedJassTextGeneratorStmt(final String line) {
		this.line = line;
	}

	@Override
	public void generateJassEquivalent(final int indent, final JassTextGenerator jassTextGenerator) {
		jassTextGenerator.println("    call " + this.line);
	}
}
