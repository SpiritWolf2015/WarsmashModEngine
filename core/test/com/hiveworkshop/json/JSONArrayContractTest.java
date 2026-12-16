package com.hiveworkshop.json;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/** 职责：用内存集合与字符串验证 JSON 数组、token 流、指针与写出器的往返和失败原因。 */
public class JSONArrayContractTest {

	@Test
	public void arrayRoundTripsTypedValuesAndDefaults() {
		final JSONArray array = new JSONArray();
		assertEquals(0, array.length());
		assertNull(array.opt(0));
		assertFalse(array.optBoolean(0));
		assertTrue(array.optBoolean(0, true));
		assertEquals(0, array.optInt(0));
		assertEquals(-1, array.optInt(0, -1));
		assertEquals(2.5, array.optDouble(0, 2.5), 0f);
		assertEquals("fallback", array.optString(0, "fallback"));
		assertNull(array.optJSONObject(0));
		assertNull(array.optJSONArray(0));
		assertTrue(array.isNull(0));

		assertSame(array, array.put(7));
		array.put(true);
		array.put("Footman");
		array.put(1.25);
		assertEquals(4, array.length());
		assertEquals(7, array.getInt(0));
		assertEquals(7L, array.getLong(0));
		assertEquals(7.0, array.getDouble(0), 0f);
		assertEquals(7.0f, array.getFloat(0), 0f);
		assertTrue(array.getBoolean(1));
		assertEquals("Footman", array.getString(2));
		assertEquals(1.25f, array.getFloat(3), 0f);
		assertEquals(new BigDecimal("1.25"), array.getBigDecimal(3));
		assertEquals(new BigInteger("7"), array.getBigInteger(0));
		assertEquals("7,true,\"Footman\",1.25", array.join(","));
	}

	@Test
	public void arrayParsesAndIterates() {
		final JSONArray parsed = new JSONArray("[1, {\"flag\": true}, [2, 3]]");
		assertEquals(3, parsed.length());
		assertEquals(1, parsed.getInt(0));
		assertTrue(parsed.getJSONObject(1).getBoolean("flag"));
		assertEquals(3, parsed.getJSONArray(2).getInt(1));
		final List<Object> values = new ArrayList<>();
		for (final Object value : parsed) {
			values.add(value);
		}
		assertEquals(3, values.size());
		assertEquals("[1,{\"flag\":true},[2,3]]", parsed.toString());
		assertEquals(4, new JSONArray(new int[] { 1, 2, 3, 4 }).length());
	}

	@Test
	public void arrayGetOutOfRangeFailsWithReason() {
		final JSONArray array = new JSONArray();
		try {
			array.get(0);
			fail("JSONException expected");
		}
		catch (final JSONException error) {
			assertTrue(error.getMessage().contains("JSONArray[0] not found"));
		}
		try {
			array.getString(3);
			fail("JSONException expected");
		}
		catch (final JSONException error) {
			assertTrue(error.getMessage().contains("JSONArray[3] not found"));
		}
	}

	@Test
	public void tokenerReadsTokensAndReportsSyntaxErrors() {
		final JSONTokener tokener = new JSONTokener("  {\"a\": 12} tail");
		assertEquals(0, JSONTokener.dehexchar('0'));
		assertEquals(10, JSONTokener.dehexchar('a'));
		assertEquals(15, JSONTokener.dehexchar('F'));
		assertEquals(-1, JSONTokener.dehexchar('z'));
		assertEquals('{', tokener.nextClean());
		assertEquals('"', tokener.next());
		assertEquals("a", tokener.nextString('"'));
		assertEquals(':', tokener.next());
		assertEquals("12", tokener.nextTo('}'));
		assertTrue(tokener.more());
		assertFalse(tokener.end());
		assertTrue(tokener.syntaxError("bad ").getMessage().startsWith("bad "));
		assertTrue(tokener.syntaxError("bad ").getMessage().contains(" at "));
		assertEquals('}', tokener.next());
		assertEquals('t', tokener.nextClean());
	}

	@Test
	public void pointerQueriesObjectsAndArrays() {
		final JSONObject document = new JSONObject("{\"units\": [{\"name\": \"Footman\"}]}");
		final JSONPointer pointer = JSONPointer.builder().append("units").append(0).append("name").build();
		assertEquals("Footman", pointer.queryFrom(document));
		assertEquals("/units/0/name", pointer.toString());
		assertEquals("#/units/0/name", pointer.toURIFragment());

		final JSONPointer escaped = new JSONPointer("#/a~1b/~0");
		assertEquals("/a~1b/~0", escaped.toString());
		try {
			escaped.queryFrom(new JSONObject());
			fail("JSONPointerException expected");
		}
		catch (final JSONPointerException error) {
			assertTrue(error.getMessage().contains("is not an array or object"));
		}
		try {
			JSONPointer.builder().append(null);
			fail("NullPointerException expected");
		}
		catch (final NullPointerException error) {
			assertEquals("token cannot be null", error.getMessage());
		}
	}

	@Test
	public void stringerWritesExactJsonText() {
		final JSONStringer stringer = new JSONStringer();
		stringer.object().key("count").value(3).key("items").array().value("a").value("b").endArray()
				.key("empty").value(JSONObject.NULL).endObject();
		assertEquals("{\"count\":3,\"items\":[\"a\",\"b\"],\"empty\":null}", stringer.toString());
		assertEquals("null", JSONObject.NULL.toString());
		assertTrue(JSONObject.NULL.equals(null));
		assertEquals(0, JSONObject.NULL.hashCode());
	}
}
