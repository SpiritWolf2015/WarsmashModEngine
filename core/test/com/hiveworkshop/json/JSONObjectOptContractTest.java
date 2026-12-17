package com.hiveworkshop.json;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

/** 职责：用固定值组合验证 JSONObject 的 put 重载、opt/get 类型转换、查询与英文失败原因。 */
public class JSONObjectOptContractTest {

	private JSONObject populated() throws Exception {
		final JSONObject object = new JSONObject();
		object.put("bool", true);
		object.put("int", 7);
		object.put("long", 8L);
		object.put("double", 2.5d);
		object.put("float", 1.5f);
		object.put("string", "value");
		object.put("numeric", "3.5");
		object.put("collection", Arrays.asList("a", "b"));
		final Map<String, Object> map = new HashMap<>();
		map.put("inner", 9);
		object.put("map", map);
		object.put("array", new JSONArray());
		object.put("object", new JSONObject());
		object.put("enum", "MONDAY");
		object.put("nullValue", JSONObject.NULL);
		return object;
	}

	@Test
	public void optionalGettersReturnTypedValuesAndDefaults() throws Exception {
		final JSONObject object = populated();
		assertEquals("value", object.opt("string"));
		assertNull(object.opt("missing"));
		assertEquals("value", object.optString("string"));
		assertEquals("", object.optString("missing"));
		assertEquals("def", object.optString("missing", "def"));
		assertEquals("def", object.optString("nullValue", "def"));
		assertEquals(true, object.optBoolean("bool"));
		assertEquals(true, object.optBoolean("missing", true));
		assertEquals(false, object.optBoolean("missing"));
		assertEquals(7, object.optInt("int"));
		assertEquals(9, object.optInt("missing", 9));
		assertEquals(8L, object.optLong("long"));
		assertEquals(10L, object.optLong("missing", 10L));
		assertEquals(2.5d, object.optDouble("double"), 0.0001);
		assertEquals(3.5d, object.optDouble("numeric"), 0.0001);
		assertEquals(1.5f, object.optFloat("float"), 0.0001f);
		assertEquals(4.5d, object.optDouble("missing", 4.5d), 0.0001);
		assertEquals(3, object.optInt("numeric"));
		assertEquals(7, object.optNumber("int").intValue());
		assertEquals(9, object.optNumber("missing", Integer.valueOf(9)).intValue());
		assertTrue(object.optJSONArray("array") != null);
		assertEquals(2, object.optJSONArray("collection").length());
		assertTrue(object.optJSONObject("object") != null);
		assertNull(object.optJSONObject("missing"));
		assertEquals(DayOfWeek.MONDAY, object.optEnum(DayOfWeek.class, "enum"));
		assertEquals(DayOfWeek.FRIDAY, object.optEnum(DayOfWeek.class, "missing", DayOfWeek.FRIDAY));
		assertEquals(new BigInteger("7"), object.optBigInteger("int", BigInteger.ONE));
		assertEquals(new BigDecimal("2.5"), object.optBigDecimal("double", BigDecimal.ONE));
	}

	@Test
	public void requiredGettersReportEnglishFailureReasons() throws Exception {
		final JSONObject object = populated();
		assertEquals(true, object.getBoolean("bool"));
		assertEquals(7, object.getInt("int"));
		assertEquals(8L, object.getLong("long"));
		assertEquals(2.5d, object.getDouble("double"), 0.0001);
		assertEquals(1.5f, object.getFloat("float"), 0.0001f);
		assertEquals("value", object.getString("string"));
		assertEquals(DayOfWeek.MONDAY, object.getEnum(DayOfWeek.class, "enum"));
		assertEquals(new BigInteger("7"), object.getBigInteger("int"));
		assertEquals(new BigDecimal("2.5"), object.getBigDecimal("double"));
		assertEquals(7, object.getNumber("int").intValue());
		assertTrue(object.getJSONArray("array") != null);
		assertTrue(object.getJSONObject("object") != null);
		try {
			object.get("missing");
			fail("Expected JSONException for missing key");
		}
		catch (final JSONException expected) {
			assertEquals("JSONObject[\"missing\"] not found.", expected.getMessage());
		}
		try {
			object.get(null);
			fail("Expected JSONException for null key");
		}
		catch (final JSONException expected) {
			assertEquals("Null key.", expected.getMessage());
		}
		try {
			object.getBoolean("string");
			fail("Expected JSONException for non-boolean");
		}
		catch (final JSONException expected) {
			assertTrue(expected.getMessage().contains("is not a Boolean"));
		}
		try {
			object.getString("int");
			fail("Expected JSONException for non-string");
		}
		catch (final JSONException expected) {
			assertEquals("JSONObject[\"int\"] not a string.", expected.getMessage());
		}
		try {
			object.getJSONArray("string");
			fail("Expected JSONException for non-array");
		}
		catch (final JSONException expected) {
			assertTrue(expected.getMessage().contains("is not a JSONArray"));
		}
		try {
			object.getJSONObject("string");
			fail("Expected JSONException for non-object");
		}
		catch (final JSONException expected) {
			assertTrue(expected.getMessage().contains("is not a JSONObject"));
		}
		try {
			object.getEnum(DayOfWeek.class, "string");
			fail("Expected JSONException for non-enum");
		}
		catch (final JSONException expected) {
			assertTrue(expected.getMessage().contains("is not an enum of type"));
		}
	}

	@Test
	public void putVariantsAndValidityChecksKeepKeySet() throws Exception {
		final JSONObject object = new JSONObject();
		assertTrue(object.isEmpty());
		assertEquals(0, object.length());
		assertSame(object, object.put("a", 1));
		assertSame(object, object.put("b", 2L));
		assertSame(object, object.put("c", 3.5d));
		assertSame(object, object.put("d", 4.5f));
		assertSame(object, object.put("e", true));
		final List<String> values = new ArrayList<>();
		values.add("x");
		assertSame(object, object.put("f", values));
		final Map<String, Object> map = new HashMap<>();
		map.put("y", 1);
		assertSame(object, object.put("g", map));
		assertEquals(7, object.length());
		assertTrue(object.has("a"));
		assertTrue(object.isNull("missing"));
		assertTrue(object.keySet().contains("g"));
		assertEquals(7, object.names().length());
		assertEquals(7, JSONObject.getNames(object).length);
		assertEquals(1, object.getJSONObject("g").getInt("y"));
		assertEquals(1, object.getJSONArray("f").length());
		assertSame(object, object.putOnce("h", 8));
		try {
			object.putOnce("h", 9);
			fail("Expected JSONException for duplicate key");
		}
		catch (final JSONException expected) {
			assertEquals("Duplicate key \"h\"", expected.getMessage());
		}
		assertSame(object, object.putOpt("i", 10));
		assertSame(object, object.putOpt("missing", null));
		assertEquals(9, object.length());
		assertEquals(8, object.remove("h"));
		assertEquals(8, object.length());
		object.put("a", (Object) null);
		assertTrue(!object.has("a"));
		try {
			object.put("bad", Double.NaN);
			fail("Expected JSONException for non-finite number");
		}
		catch (final JSONException expected) {
			assertTrue(expected.getMessage().contains("non-finite numbers"));
		}
		try {
			object.put(null, 1);
			fail("Expected NullPointerException for null key");
		}
		catch (final NullPointerException expected) {
			assertEquals("Null key.", expected.getMessage());
		}
	}

	@Test
	public void queryAndConversionHelpersKeepBoundaryForms() throws Exception {
		final JSONObject object = populated();
		assertEquals("value", object.query("/string"));
		assertEquals("value", object.optQuery("/string"));
		assertNull(object.optQuery("/missing"));
		assertEquals("7", object.get("int").toString());
		assertEquals("2.5", JSONObject.doubleToString(2.5d));
		assertEquals("7", JSONObject.numberToString(Integer.valueOf(7)));
		assertEquals("\"a\\nb\"", JSONObject.quote("a\nb"));
		assertNull(JSONObject.getNames(new NamedJsonString("Named", false)));
		assertNull(JSONObject.getNames((Object) null));
		assertTrue(object.similar(populated()));
	}
}
