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

public class DataSourceFDFParserBuilderAnon901 extends BaseErrorListener {
	private final DataSourceFDFParserBuilder outer;
	private final String path;

	public DataSourceFDFParserBuilderAnon901(final DataSourceFDFParserBuilder outer, final String path) {
		this.outer = outer;
		this.path = path;
	}

			@Override
			public void syntaxError(final Recognizer<?, ?> recognizer, final Object offendingSymbol, final int line,
					final int charPositionInLine, final String msg, final RecognitionException e) {
				String sourceName = this.path;
				if (!sourceName.isEmpty()) {
					sourceName = String.format("%s:%d:%d: ", sourceName, line, charPositionInLine);
				}

				DataSourceFDFParserBuilder.LOGGER.error(sourceName + "line " + line + ":" + charPositionInLine + " " + msg);
			}
		}
