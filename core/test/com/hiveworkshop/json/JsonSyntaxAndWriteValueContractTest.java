package com.hiveworkshop.json;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.StringWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

/** 职责：验证 JSONObject 构造语法失败原因与写出器多类型值分派。 */
public class JsonSyntaxAndWriteValueContractTest {

	private static void expectSyntaxError(final String text, final String messagePart) {
		try {
			new JSONObject(new JSONTokener(text));
			fail("Expected a syntax error for: " + text);
		}
		catch (final JSONException exception) {
			final String detail = "[" + messagePart + "] in [" + exception.getMessage() + "]";
			assertTrue(exception.getMessage().contains(messagePart), detail);
		}
	}

	@Test
	public void tokenerConstructorReportsEverySyntaxFailure() {
		expectSyntaxError("notJson", "A JSONObject text must begin with '{'");
		expectSyntaxError("{", "A JSONObject text must end with '}'");
		expectSyntaxError("{ \"a\": 1", "Expected a ',' or '}'");
		expectSyntaxError("{ \"a\": 1, \"a\": 2 }", "Duplicate key \"a\"");
		expectSyntaxError("{ \"a\" 1 }", "Expected a ':' after a key");
	}

	@Test
	public void mapConstructorRejectsNullKeysAndAcceptsNullMap() {
		assertEquals(0, new JSONObject((Map<?, ?>) null).length());
		final Map<String, Object> values = new HashMap<>();
		values.put(null, "value");
		try {
			new JSONObject(values);
			fail("Expected a null map key to be rejected");
		}
		catch (final NullPointerException exception) {
			assertEquals("Null key.", exception.getMessage());
		}
	}

	@Test
	public void writeValueDispatchesNullNumbersAndStrings() throws Exception {
		final StringWriter writer = new StringWriter();
		JSONObject.writeValue(writer, null, 0, 0);
		assertEquals("null", writer.toString());
		final StringWriter numbers = new StringWriter();
		JSONObject.writeValue(numbers, new FractionNumber(), 0, 0);
		assertEquals("\"1/2\"", numbers.toString());
		final StringWriter quoted = new StringWriter();
		JSONObject.writeValue(quoted, new NullJsonString(), 0, 0);
		assertEquals("\"null-json-string\"", quoted.toString());
	}

	@Test
	public void writeValueDispatchesMapsCollectionsAndArrays() throws Exception {
		final Map<String, Object> values = new HashMap<>();
		values.put("k", Integer.valueOf(1));
		final StringWriter mapWriter = new StringWriter();
		JSONObject.writeValue(mapWriter, values, 0, 0);
		assertEquals("{\"k\":1}", mapWriter.toString());
		final List<String> list = new ArrayList<>();
		list.add("a");
		final StringWriter listWriter = new StringWriter();
		JSONObject.writeValue(listWriter, list, 0, 0);
		assertEquals("[\"a\"]", listWriter.toString());
		final StringWriter arrayWriter = new StringWriter();
		JSONObject.writeValue(arrayWriter, new int[] { 1, 2 }, 0, 0);
		assertEquals("[1,2]", arrayWriter.toString());
	}

	@Test
	public void writeValueDispatchesEnumAndBooleanValues() throws Exception {
		final StringWriter writer = new StringWriter();
		JSONObject.writeValue(writer, java.time.DayOfWeek.MONDAY, 0, 0);
		assertEquals("\"MONDAY\"", writer.toString());
		final StringWriter boolWriter = new StringWriter();
		JSONObject.writeValue(boolWriter, Boolean.TRUE, 0, 0);
		assertEquals("true", boolWriter.toString());
	}
}
