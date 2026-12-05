package com.etheller.warsmash.fdfparser;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

import com.etheller.warsmash.parsers.fdf.datamodel.FrameDefinition;
import com.etheller.warsmash.parsers.fdf.datamodel.FrameTemplateEnvironment;

public class Main {
	static final Logger LOGGER = LogManager.getLogger(Main.class);

	static final boolean REPORT_SYNTAX_ERRORS = true;

	public static void main(final String[] args) {
		if (args.length < 1) {
			LOGGER.error("Usage: <Filename>");
			return;
		}
		try {
			final BaseErrorListener errorListener = new MainAnon901();
			final FrameTemplateEnvironment templates = new FrameTemplateEnvironment();
			final TestFDFParserBuilder testFDFParserBuilder = new TestFDFParserBuilder(errorListener);
			final FrameDefinitionVisitor fdfVisitor = new FrameDefinitionVisitor(templates, testFDFParserBuilder);
			final FDFParser firstFileParser = testFDFParserBuilder.build(args[0]);
			fdfVisitor.visit(firstFileParser.program());
			final FrameDefinition bnetChat = templates.getFrame("BattleNetTextAreaTemplate");
			LOGGER.info("Value of BattleNetTextAreaTemplate: " + bnetChat);
		}
		catch (final Exception exc) {
			LOGGER.error(exc.getMessage());
		}
	}

}
