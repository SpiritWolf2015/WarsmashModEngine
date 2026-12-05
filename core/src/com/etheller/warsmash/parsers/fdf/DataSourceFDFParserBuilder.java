package com.etheller.warsmash.parsers.fdf;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.io.IOException;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

import com.etheller.warsmash.datasources.DataSource;
import com.etheller.warsmash.fdfparser.FDFLexer;
import com.etheller.warsmash.fdfparser.FDFParser;
import com.etheller.warsmash.fdfparser.FDFParserBuilder;

public class DataSourceFDFParserBuilder implements FDFParserBuilder {
	static final Logger LOGGER = LogManager.getLogger(DataSourceFDFParserBuilder.class);

	private final DataSource dataSource;

	public DataSourceFDFParserBuilder(final DataSource dataSource) {
		this.dataSource = dataSource;
	}

	@Override
	public FDFParser build(final String path) {
		FDFLexer lexer;
		try {
			lexer = new FDFLexer(CharStreams.fromStream(this.dataSource.getResourceAsStream(path)));
		}
		catch (final IOException e) {
			throw new RuntimeException(e);
		}
		final FDFParser fdfParser = new FDFParser(new CommonTokenStream(lexer));
		final BaseErrorListener errorListener = new DataSourceFDFParserBuilderAnon901(this, path);
		fdfParser.addErrorListener(errorListener);
		return fdfParser;
	}
}