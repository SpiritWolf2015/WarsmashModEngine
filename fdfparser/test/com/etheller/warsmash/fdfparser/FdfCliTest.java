package com.etheller.warsmash.fdfparser;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;

import org.junit.jupiter.api.Test;

/** 职责：验证 FDF CLI 入口、文件解析器与语法错误监听器在固定输入下的失败处理语义。 */
public class FdfCliTest {

	@Test
	public void mainWithoutArgsReportsUsageWithoutThrowing() {
		assertTrue(Main.REPORT_SYNTAX_ERRORS);
		try {
			Main.main(new String[0]);
		}
		catch (final RuntimeException exc) {
			fail("main without args must report usage without throwing: " + exc);
		}
	}

	@Test
	public void missingFilePathIsWrappedInRuntimeException() {
		final TestFDFParserBuilder builder = new TestFDFParserBuilder(new MainAnon901());
		try {
			builder.build("does-not-exist.fdf");
			fail("expected RuntimeException for missing file");
		}
		catch (final RuntimeException exc) {
			assertNotNull(exc.getCause());
			assertTrue(exc.getCause() instanceof IOException);
		}
		try {
			Main.main(new String[] { "does-not-exist.fdf" });
		}
		catch (final RuntimeException exc) {
			fail("main must handle the missing file without throwing: " + exc);
		}
	}

	@Test
	public void syntaxErrorListenerReportsMalformedSnippet() {
		final FDFParser parser = FdfTestSupport.parserOf("Frame \"Broken\" { Width 0.5,");
		parser.removeErrorListeners();
		parser.addErrorListener(new MainAnon901());
		try {
			parser.program();
		}
		catch (final RuntimeException exc) {
			fail("syntax error listener must not throw: " + exc);
		}
		assertTrue(parser.getNumberOfSyntaxErrors() > 0);
	}
}
