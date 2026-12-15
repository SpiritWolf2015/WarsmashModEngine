package com.etheller.warsmash.fdfparser;

import com.etheller.warsmash.parsers.fdf.datamodel.FrameDefinition;
import com.etheller.warsmash.parsers.fdf.datamodel.FrameTemplateEnvironment;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

/** 职责：为 FDF 解析链路测试提供全内存的 parser 与 visitor 构造。 */
public class FdfTestSupport {

	private FdfTestSupport() {
	}

	/** 用内存文本构造 parser，不读取任何资产文件或临时文件。 */
	public static FDFParser parserOf(final String text) {
		return new FDFParser(new CommonTokenStream(new FDFLexer(CharStreams.fromString(text))));
	}

	/** 用预置的 include 映射构造 visitor。 */
	public static FrameDefinitionVisitor visitor(final FrameTemplateEnvironment templates,
			final FDFParserBuilder builder) {
		return new FrameDefinitionVisitor(templates, builder);
	}

	/** 构造不带 include 的 visitor，适用于只含本文件语句的片段。 */
	public static FrameDefinitionVisitor visitor(final FrameTemplateEnvironment templates) {
		return new FrameDefinitionVisitor(templates, new InMemoryFDFParserBuilder());
	}

	/** 解析并访问整份内存 FDF 文本，先断言无语法错误再返回结果。 */
	public static FrameDefinition parse(final String text, final FrameTemplateEnvironment templates,
			final FDFParserBuilder builder) {
		final FDFParser parser = parserOf(text);
		if (parser.getNumberOfSyntaxErrors() != 0) {
			throw new IllegalArgumentException("FDF snippet has syntax errors: " + text);
		}
		return visitor(templates, builder).visit(parser.program());
	}
}
