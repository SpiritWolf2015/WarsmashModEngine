package com.hiveworkshop.json;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.ByteArrayInputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

/** 职责：用内存字符串与字节流验证 JSONTokener 的索引回退、token 序列、转义与失败原因。 */
public class JSONTokenerContractTest {

	@Test
	public void tokenerTracksIndexesAndBackSteps() {
		final JSONTokener tokener = new JSONTokener("ab\ncd");
		assertEquals(" at 0 [character 1 line 1]", tokener.toString());
		assertTrue(tokener.more());
		assertEquals('a', tokener.next());
		assertEquals('b', tokener.next());
		assertEquals(" at 2 [character 3 line 1]", tokener.toString());
		assertEquals('\n', tokener.next());
		assertEquals(" at 3 [character 0 line 2]", tokener.toString());
		tokener.back();
		assertEquals(" at 2 [character 3 line 1]", tokener.toString());
		assertEquals('\n', tokener.next());
		assertEquals('c', tokener.next());
		assertEquals(" at 4 [character 1 line 2]", tokener.toString());
		assertFalse(tokener.end());
	}

	@Test
	public void tokenerBackRejectsDoubleStepAndStart() {
		final JSONTokener tokener = new JSONTokener("x");
		try {
			tokener.back();
			fail("JSONException expected");
		}
		catch (final JSONException error) {
			assertEquals("Stepping back two steps is not supported", error.getMessage());
		}
		tokener.next();
		tokener.back();
		try {
			tokener.back();
			fail("JSONException expected");
		}
		catch (final JSONException error) {
			assertEquals("Stepping back two steps is not supported", error.getMessage());
		}
		assertEquals('x', tokener.next());
	}

	@Test
	public void tokenerNextMatchesAndReportsMismatch() {
		final JSONTokener tokener = new JSONTokener("ab");
		assertEquals('a', tokener.next('a'));
		try {
			tokener.next('z');
			fail("JSONException expected");
		}
		catch (final JSONException error) {
			assertTrue(error.getMessage().startsWith("Expected 'z' and instead saw 'b'"));
		}
		try {
			tokener.next('q');
			fail("JSONException expected");
		}
		catch (final JSONException error) {
			assertTrue(error.getMessage().startsWith("Expected 'q' and instead saw ''"));
		}
		assertTrue(tokener.end());
	}

	@Test
	public void tokenerNextNHandlesZeroAndBounds() {
		final JSONTokener tokener = new JSONTokener("abc");
		assertEquals("", tokener.next(0));
		assertEquals("ab", tokener.next(2));
		assertEquals('c', tokener.next());
		assertFalse(tokener.end());
		assertEquals(0, tokener.next());
		assertTrue(tokener.end());
		try {
			tokener.next(1);
			fail("JSONException expected");
		}
		catch (final JSONException error) {
			assertTrue(error.getMessage().contains("Substring bounds error"));
		}
	}

	@Test
	public void tokenerNextCleanSkipsWhitespace() {
		final JSONTokener tokener = new JSONTokener(" \t\r\n X");
		assertEquals('X', tokener.nextClean());
		assertEquals(0, tokener.nextClean());
		assertTrue(tokener.end());
		assertFalse(tokener.more());
	}

	@Test
	public void tokenerNextStringDecodesEscapes() {
		final JSONTokener tokener = new JSONTokener("\\b\\t\\n\\f\\r\\u0041\\\"\\'\\\\\\/\"");
		assertEquals("\b\t\n\f\rA\"'\\/", tokener.nextString('"'));
		assertEquals("it", new JSONTokener("it's").nextString('\''));
		assertEquals("", new JSONTokener("\"\"").nextString('"'));
	}

	@Test
	public void tokenerNextStringReportsIllegalInput() {
		try {
			new JSONTokener("\\q").nextString('"');
			fail("JSONException expected");
		}
		catch (final JSONException error) {
			assertTrue(error.getMessage().contains("Illegal escape."));
		}
		try {
			new JSONTokener("\\uZZZZ").nextString('"');
			fail("JSONException expected");
		}
		catch (final JSONException error) {
			assertTrue(error.getMessage().contains("Illegal escape."));
		}
		try {
			new JSONTokener("abc\n").nextString('"');
			fail("JSONException expected");
		}
		catch (final JSONException error) {
			assertTrue(error.getMessage().contains("Unterminated string"));
		}
	}

	@Test
	public void tokenerNextToTrimsAndBacksUp() {
		final JSONTokener tokener = new JSONTokener("  key : value ; rest");
		assertEquals("key", tokener.nextTo(':'));
		assertEquals(':', tokener.next());
		assertEquals("value", tokener.nextTo(';'));
		assertEquals(';', tokener.next());
		assertEquals("rest", tokener.nextTo(':'));

		final JSONTokener multi = new JSONTokener("alpha=beta,gamma");
		assertEquals("alpha", multi.nextTo("=,"));
		assertEquals('=', multi.next());
		assertEquals("beta", multi.nextTo("=,"));
		assertEquals(',', multi.next());
		assertEquals("gamma", multi.nextTo("=,"));

		final JSONTokener line = new JSONTokener("abc\ndef");
		assertEquals("abc", line.nextTo('\0'));
		assertEquals('\n', line.next());
		assertEquals("def", line.nextTo('\0'));
	}

	@Test
	public void tokenerNextValueParsesTypedTokens() {
		assertEquals("s", new JSONTokener("\"s\"").nextValue());
		assertEquals("q", new JSONTokener("'q'").nextValue());
		assertEquals(1, ((JSONObject) new JSONTokener("{\"a\":1}").nextValue()).getInt("a"));
		assertEquals(2, ((JSONArray) new JSONTokener("[1,2]").nextValue()).getInt(1));
		assertEquals(Boolean.TRUE, new JSONTokener("true").nextValue());
		assertEquals(Boolean.FALSE, new JSONTokener("false").nextValue());
		assertEquals(JSONObject.NULL, new JSONTokener("null").nextValue());
		assertEquals(Integer.valueOf(42), new JSONTokener("42").nextValue());
		assertEquals(Double.valueOf(1.5), new JSONTokener("1.5").nextValue());
		try {
			new JSONTokener(" ,").nextValue();
			fail("JSONException expected");
		}
		catch (final JSONException error) {
			assertTrue(error.getMessage().contains("Missing value"));
		}
	}

	@Test
	public void tokenerSkipToRestoresPosition() {
		final JSONTokener tokener = new JSONTokener("abc:def");
		assertEquals(':', tokener.skipTo(':'));
		assertEquals(':', tokener.next());
		assertEquals('d', tokener.next());

		final JSONTokener missing = new JSONTokener("abc");
		assertEquals(0, missing.skipTo(':'));
		assertEquals('a', missing.next());
		assertEquals('b', missing.next());
	}

	@Test
	public void tokenerStreamConstructorsAndDehexchar() {
		final JSONTokener streamTokener = new JSONTokener(
				new ByteArrayInputStream("{\"a\":1}".getBytes(StandardCharsets.UTF_8)));
		assertEquals(1, ((JSONObject) streamTokener.nextValue()).getInt("a"));
		final JSONTokener readerTokener = new JSONTokener(new StringReader("[7]"));
		assertEquals(7, ((JSONArray) readerTokener.nextValue()).getInt(0));

		assertEquals(0, JSONTokener.dehexchar('0'));
		assertEquals(9, JSONTokener.dehexchar('9'));
		assertEquals(10, JSONTokener.dehexchar('A'));
		assertEquals(15, JSONTokener.dehexchar('F'));
		assertEquals(10, JSONTokener.dehexchar('a'));
		assertEquals(15, JSONTokener.dehexchar('f'));
		assertEquals(-1, JSONTokener.dehexchar('z'));
	}

	@Test
	public void tokenerSyntaxErrorCarriesCauseAndExceptionConstructors() {
		final JSONTokener tokener = new JSONTokener("x");
		final IllegalArgumentException cause = new IllegalArgumentException("root cause");
		final JSONException error = tokener.syntaxError("bad ", cause);
		assertTrue(error.getMessage().startsWith("bad "));
		assertTrue(error.getMessage().contains(" at "));
		assertSame(cause, error.getCause());
		assertEquals("plain", new JSONException("plain").getMessage());
		assertEquals("root cause", new JSONException(cause).getMessage());
		assertSame(cause, new JSONException(cause).getCause());
		assertEquals("pointer", new JSONPointerException("pointer").getMessage());
		assertSame(cause, new JSONPointerException("pointer", cause).getCause());
	}
}
