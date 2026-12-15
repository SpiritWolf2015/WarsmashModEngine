package com.etheller.warsmash.fdfparser;

import java.util.HashMap;
import java.util.Map;

/** 职责：把 IncludeFile 路径映射到内存 FDF 文本，避免测试依赖资产文件。 */
public class InMemoryFDFParserBuilder implements FDFParserBuilder {
	private final Map<String, String> sources = new HashMap<>();

	public InMemoryFDFParserBuilder() {
	}

	/** 登记一个 include 路径对应的内存文本。 */
	public void put(final String path, final String text) {
		this.sources.put(path, text);
	}

	@Override
	public FDFParser build(final String path) {
		final String text = this.sources.get(path);
		if (text == null) {
			throw new IllegalArgumentException("unknown include path: " + path);
		}
		return FdfTestSupport.parserOf(text);
	}
}
