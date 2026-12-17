package com.hiveworkshop.json;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

/** 职责：用内存文本缓冲验证 JSON 对象与数组的序列化、缩进写出、构造入口、转换与英文失败原因。 */
public class JsonSerializationContractTest {

	@Test
	public void objectWritersEmitCompactAndIndentedText() throws Exception {
		final JSONObject single = new JSONObject();
		single.put("a", 1);
		assertEquals("{\"a\":1}", single.toString());
		assertEquals("{\"a\": 1}", single.toString(2));
		final StringWriter compact = new StringWriter();
		assertSame(compact, single.write(compact));
		assertEquals("{\"a\":1}", compact.toString());

		final JSONObject nested = new JSONObject();
		nested.put("int", 7);
		nested.put("string", "a\"b");
		nested.put("array", new JSONArray().put(1).put("x"));
		final StringWriter indented = new StringWriter();
		nested.write(indented, 2, 0);
		final String text = indented.toString();
		assertTrue(text.startsWith("{\n"));
		assertTrue(text.contains("\"string\":\"a\\\"b\"") || text.contains("\"string\": \"a\\\"b\""));
		assertTrue(text.contains("\"array\""));
		assertTrue(text.endsWith("}"));
		assertEquals(text, nested.toString(2));
		assertEquals(new JSONObject(text).getInt("int"), 7);
	}

	@Test
	public void staticConvertersAndWrapKeepTypedEquivalenceClasses() throws Exception {
		assertEquals("", JSONObject.stringToValue(""));
		assertEquals(Boolean.TRUE, JSONObject.stringToValue("TRUE"));
		assertEquals(Boolean.FALSE, JSONObject.stringToValue("false"));
		assertEquals(JSONObject.NULL, JSONObject.stringToValue("null"));
		assertEquals(Integer.valueOf(7), JSONObject.stringToValue("7"));
		assertEquals(Long.valueOf(4294967296L), JSONObject.stringToValue("4294967296"));
		assertEquals(Double.valueOf(2.5), JSONObject.stringToValue("2.5"));
		assertEquals("text", JSONObject.stringToValue("text"));
		assertEquals("1e999", JSONObject.stringToValue("1e999"));
		assertEquals("\"a\\nb\"", JSONObject.quote("a\nb"));
		assertEquals("1", JSONObject.valueToString(Integer.valueOf(1)));
		assertEquals("\"x\"", JSONObject.valueToString("x"));
		assertEquals("null", JSONObject.valueToString(null));
		assertSame(JSONObject.NULL, JSONObject.wrap(null));
		assertSame(JSONObject.NULL, JSONObject.wrap(JSONObject.NULL));
		final List<String> values = new ArrayList<>(Arrays.asList("a", "b"));
		assertTrue(JSONObject.wrap(values) instanceof JSONArray);
		assertTrue(JSONObject.wrap(new int[] { 1, 2 }) instanceof JSONArray);
		final Map<String, Object> map = new HashMap<>();
		map.put("k", 3);
		assertTrue(JSONObject.wrap(map) instanceof JSONObject);
		assertTrue(((String) JSONObject.wrap(new Object())).startsWith("java.lang.Object@"));
		assertEquals("MONDAY", JSONObject.wrap(java.time.DayOfWeek.MONDAY).toString());
	}

	@Test
	public void constructorsSimilarityAndMapViewsKeepFieldContracts() throws Exception {
		final JSONObject fromString = new JSONObject("{\"a\":1,\"b\":[2,3]}");
		assertEquals(1, fromString.getInt("a"));
		assertEquals(2, fromString.getJSONArray("b").length());
		final JSONObject fromTokener = new JSONObject(new JSONTokener("{\"c\":true}"));
		assertEquals(true, fromTokener.getBoolean("c"));
		final Map<String, Object> map = new HashMap<>();
		map.put("d", 4);
		assertEquals(4, new JSONObject(map).getInt("d"));
		final JSONObject source = new JSONObject();
		source.put("a", 1);
		source.put("b", "x");
		assertEquals(1, new JSONObject(source, new String[] { "a" }).length());
		assertEquals(2, source.toMap().size());
		assertEquals(1, source.toMap().get("a"));
		assertNull(source.toJSONArray(null));
		assertEquals(2, source.toJSONArray(new JSONArray().put("a").put("b")).length());
		assertTrue(source.similar(new JSONObject("{\"a\":1,\"b\":\"x\"}")));
		assertTrue(!source.similar(new JSONObject("{\"a\":1}")));
		assertTrue(!source.similar("text"));
		final JSONObject nested = new JSONObject();
		nested.put("child", source);
		assertTrue(nested.similar(new JSONObject("{\"child\":{\"a\":1,\"b\":\"x\"}}")));
		assertTrue(!nested.similar(new JSONObject("{\"child\":{\"a\":2,\"b\":\"x\"}}")));
	}

	@Test
	public void invalidSerializationReportsEnglishReasons() throws Exception {
		final JSONObject throwing = new JSONObject();
		throwing.put("bad", new NamedJsonString("text", true));
		try {
			throwing.toString(2);
			fail("Expected JSONException for failing JSONString");
		}
		catch (final JSONException expected) {
			assertTrue(expected.getMessage().startsWith("Unable to write JSONObject value for key: bad"));
		}
		final JSONObject array = new JSONObject();
		array.put("list", new JSONArray().put(new NamedJsonString("text", true)));
		assertNull(array.toString());
		try {
			new JSONObject("{bad");
			fail("Expected JSONException for malformed input");
		}
		catch (final JSONException expected) {
			assertTrue(expected.getMessage().length() > 0);
		}
	}

	@Test
	public void arrayWritersJoinAndIndexedPutsKeepText() throws Exception {
		final JSONArray array = new JSONArray();
		assertEquals("[]", array.toString());
		assertEquals("", array.join(","));
		array.put(1);
		array.put("x");
		assertEquals("[1,\"x\"]", array.toString());
		assertEquals("1,\"x\"", array.join(","));
		assertEquals("[\n  1,\n  \"x\"\n]", array.toString(2));
		final StringWriter writer = new StringWriter();
		assertSame(writer, array.write(writer));
		assertEquals("[1,\"x\"]", writer.toString());
		array.put(0, 9);
		assertEquals(9, array.getInt(0));
		array.put(2, true);
		assertEquals(3, array.length());
		assertEquals(true, array.getBoolean(2));
		assertEquals(9, array.optInt(0, -1));
		assertEquals(-1, array.optInt(9, -1));
		assertEquals("x", array.optString(1, "def"));
		assertEquals("def", array.optString(9, "def"));
		assertNull(array.opt(9));
		assertEquals(1, array.toJSONObject(new JSONArray().put("first")).length());
		assertNull(array.toJSONObject(null));
		assertEquals(9, array.query("/0"));
		assertEquals("x", array.optQuery("/1"));
		assertNull(array.optQuery("/9"));
	}

	@Test
	public void arrayIndexedGettersReportEnglishFailureReasons() throws Exception {
		final JSONArray array = new JSONArray();
		array.put(7);
		array.put("3.5");
		array.put(new JSONObject().put("k", 1));
		assertEquals(7, array.getInt(0));
		assertEquals(3.5d, array.getDouble(1), 0.0001);
		assertTrue(array.optBoolean(0, true));
		assertEquals(1, array.getJSONObject(2).getInt("k"));
		try {
			array.get(9);
			fail("Expected JSONException for missing index");
		}
		catch (final JSONException expected) {
			assertTrue(expected.getMessage().contains("9"));
		}
		try {
			array.getString(0);
			fail("Expected JSONException for non-string");
		}
		catch (final JSONException expected) {
			assertTrue(expected.getMessage().length() > 0);
		}
		try {
			array.getJSONArray(0);
			fail("Expected JSONException for non-array");
		}
		catch (final JSONException expected) {
			assertTrue(expected.getMessage().length() > 0);
		}
	}
}
