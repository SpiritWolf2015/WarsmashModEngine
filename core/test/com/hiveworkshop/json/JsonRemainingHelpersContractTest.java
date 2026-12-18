package com.hiveworkshop.json;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.StringWriter;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.DayOfWeek;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

/** 职责：用固定值组合验证 JSONObject 剩余变更助手、数值转换、转义写出、JSONPointer 与 bean 反射装配的可观察结果。 */
public class JsonRemainingHelpersContractTest {

	@Test
	public void mutationHelpersKeepAccumulateAppendAndIncrementBranches() throws Exception {
		final JSONObject object = new JSONObject();
		assertSame(object, object.accumulate("a", 1));
		assertEquals(1, object.getInt("a"));
		object.accumulate("a", 2);
		assertEquals(2, object.getJSONArray("a").length());
		object.accumulate("b", new JSONArray().put(3));
		assertEquals(1, object.getJSONArray("b").getJSONArray(0).length());
		assertSame(object, object.append("c", 4));
		assertEquals(1, object.getJSONArray("c").length());
		object.append("c", 5);
		assertEquals(2, object.getJSONArray("c").length());
		object.put("scalar", 9);
		try {
			object.append("scalar", 6);
			fail("Expected JSONException for append on non-array");
		}
		catch (final JSONException expected) {
			assertEquals("JSONObject[scalar] is not a JSONArray.", expected.getMessage());
		}

		final JSONObject counters = new JSONObject();
		assertSame(counters, counters.increment("fresh"));
		assertEquals(1, counters.getInt("fresh"));
		counters.put("bi", new BigInteger("7"));
		counters.increment("bi");
		assertEquals(new BigInteger("8"), counters.get("bi"));
		counters.put("bd", new BigDecimal("2.50"));
		counters.increment("bd");
		assertEquals(new BigDecimal("3.50"), counters.get("bd"));
		counters.put("integer", Integer.valueOf(3));
		counters.increment("integer");
		assertEquals(4, counters.getInt("integer"));
		counters.put("long", Long.valueOf(5L));
		counters.increment("long");
		assertEquals(6L, counters.getLong("long"));
		counters.put("double", Double.valueOf(1.5d));
		counters.increment("double");
		assertEquals(2.5d, counters.getDouble("double"), 0.0001);
		counters.put("float", Float.valueOf(2.5f));
		counters.increment("float");
		assertEquals(3.5f, counters.getFloat("float"), 0.0001f);
		counters.put("text", "x");
		try {
			counters.increment("text");
			fail("Expected JSONException for increment on non-number");
		}
		catch (final JSONException expected) {
			assertEquals("Unable to increment [\"text\"].", expected.getMessage());
		}
	}

	@Test
	public void numberStringConvertersKeepBoundaryForms() throws Exception {
		assertEquals("null", JSONObject.doubleToString(Double.NaN));
		assertEquals("null", JSONObject.doubleToString(Double.NEGATIVE_INFINITY));
		assertEquals("2", JSONObject.doubleToString(2.0d));
		assertEquals("2.5", JSONObject.doubleToString(2.500d));
		assertEquals("1.0E20", JSONObject.doubleToString(1.0E20));
		assertEquals("3.5", JSONObject.numberToString(new BigDecimal("3.500")));
		assertEquals("7", JSONObject.numberToString(Integer.valueOf(7)));
		try {
			JSONObject.numberToString(null);
			fail("Expected JSONException for null number");
		}
		catch (final JSONException expected) {
			assertEquals("Null pointer", expected.getMessage());
		}
		try {
			JSONObject.numberToString(Double.valueOf(Double.NaN));
			fail("Expected JSONException for non-finite number");
		}
		catch (final JSONException expected) {
			assertTrue(expected.getMessage().contains("non-finite numbers"));
		}

		assertEquals(Integer.valueOf(7), JSONObject.stringToNumber("7"));
		assertEquals(Long.valueOf(4294967296L), JSONObject.stringToNumber("4294967296"));
		assertEquals(new BigInteger("123456789012345678901234"),
				JSONObject.stringToNumber("123456789012345678901234"));
		assertEquals(Double.valueOf(2.5), JSONObject.stringToNumber("2.5"));
		assertEquals(new BigDecimal("1.234567890123456"), JSONObject.stringToNumber("1.234567890123456"));
		assertEquals(new BigDecimal("4.65e5324"), JSONObject.stringToNumber("4.65e5324"));
		assertTrue(JSONObject.isDecimalNotation("-0"));
		assertTrue(JSONObject.isDecimalNotation("1e3"));
		assertTrue(!JSONObject.isDecimalNotation("7"));
		try {
			JSONObject.stringToNumber("x");
			fail("Expected NumberFormatException for non-number string");
		}
		catch (final NumberFormatException expected) {
			assertEquals("val [x] is not a valid number.", expected.getMessage());
		}
		assertEquals("01", JSONObject.stringToValue("01"));
		assertEquals(Double.valueOf(-0.0d), JSONObject.stringToValue("-0"));
		JSONObject.testValidity(null);
		try {
			JSONObject.testValidity(Float.valueOf(Float.NaN));
			fail("Expected JSONException for non-finite float");
		}
		catch (final JSONException expected) {
			assertEquals("JSON does not allow non-finite numbers.", expected.getMessage());
		}
	}

	@Test
	public void optionalBigNumberConversionsKeepTypedBranches() throws Exception {
		final JSONObject object = new JSONObject();
		object.put("str", "2.5");
		object.put("dbl", 3.5d);
		object.put("flt", 4.5f);
		object.put("bd", new BigDecimal("5.5"));
		object.put("bi", new BigInteger("6"));
		object.put("lng", 7L);
		object.put("bool", true);
		assertEquals(new BigDecimal("2.5"), object.optBigDecimal("str", BigDecimal.ONE));
		assertEquals(new BigDecimal(3.5d), object.optBigDecimal("dbl", BigDecimal.ONE));
		assertEquals(new BigDecimal(4.5d), object.optBigDecimal("flt", BigDecimal.ONE));
		assertEquals(new BigDecimal("5.5"), object.optBigDecimal("bd", BigDecimal.ONE));
		assertEquals(new BigDecimal(new BigInteger("6")), object.optBigDecimal("bi", BigDecimal.ONE));
		assertEquals(new BigDecimal(7L), object.optBigDecimal("lng", BigDecimal.ONE));
		assertEquals(BigDecimal.ONE, object.optBigDecimal("bool", BigDecimal.ONE));
		assertEquals(BigDecimal.ONE, JSONObject.objectToBigDecimal(Double.valueOf(Double.NaN), BigDecimal.ONE));
		assertEquals(new BigInteger("2"), object.optBigInteger("str", BigInteger.ONE));
		assertEquals(new BigDecimal(3.5d).toBigInteger(), object.optBigInteger("dbl", BigInteger.ONE));
		assertEquals(new BigInteger("5"), object.optBigInteger("bd", BigInteger.ONE));
		assertEquals(new BigInteger("6"), object.optBigInteger("bi", BigInteger.ONE));
		assertEquals(BigInteger.valueOf(7L), object.optBigInteger("lng", BigInteger.ONE));
		assertEquals(BigInteger.ONE, object.optBigInteger("bool", BigInteger.ONE));
		assertEquals(BigInteger.ONE, JSONObject.objectToBigInteger(Double.valueOf(Double.NaN), BigInteger.ONE));

		assertEquals(new BigDecimal("2.5"), object.getBigDecimal("str"));
		assertEquals(new BigInteger("2"), object.getBigInteger("str"));
		try {
			object.getBigDecimal("bool");
			fail("Expected JSONException for non-convertible BigDecimal");
		}
		catch (final JSONException expected) {
			assertTrue(expected.getMessage().contains("could not be converted to BigDecimal"));
		}
		try {
			object.getBigInteger("bool");
			fail("Expected JSONException for non-convertible BigInteger");
		}
		catch (final JSONException expected) {
			assertTrue(expected.getMessage().contains("could not be converted to BigInteger"));
		}
		try {
			object.getNumber("bool");
			fail("Expected JSONException for non-number");
		}
		catch (final JSONException expected) {
			assertTrue(expected.getMessage().contains("is not a number"));
		}
		assertEquals(DayOfWeek.FRIDAY, object.optEnum(DayOfWeek.class, "bool", DayOfWeek.FRIDAY));
		assertEquals(DayOfWeek.MONDAY, object.optEnum(DayOfWeek.class, "missing", DayOfWeek.MONDAY));
		assertTrue(object.optBoolean("bool"));
		assertTrue(!object.optBoolean("str"));
	}

	@Test
	public void quoteWriterAndValueToStringKeepEscapes() throws Exception {
		final StringWriter writer = new StringWriter();
		final String text = "a\u0001" + "\b" + "\t" + "\n" + "\f" + "\r" + "\"" + "\\" + "</" + "\u0080"
				+ "\u2000";
		assertSame(writer, JSONObject.quote(text, writer));
		assertEquals("\"a\\u0001\\b\\t\\n\\f\\r\\\"\\\\<\\/\\u0080\\u2000\"", writer.toString());
		assertEquals("\"\"", JSONObject.quote(null, new StringWriter()).toString());
		assertEquals("\"\"", JSONObject.quote("", new StringWriter()).toString());
		assertEquals("null", JSONObject.valueToString(null));
		assertEquals("null", JSONObject.valueToString(JSONObject.NULL));
		assertEquals("{}", JSONObject.valueToString(new JSONObject()));
		assertEquals("[]", JSONObject.valueToString(new JSONArray()));
		assertEquals("[1,2]", JSONObject.valueToString(new int[] { 1, 2 }));
		assertEquals("\"MONDAY\"", JSONObject.valueToString(DayOfWeek.MONDAY));
		final String quoted = "\"java.lang.Object\"";
		assertEquals(quoted, JSONObject.valueToString(new NamedJsonString(quoted, false)));
		try {
			JSONObject.valueToString(new NamedJsonString("text", true));
			fail("Expected JSONException for failing JSONString");
		}
		catch (final JSONException expected) {
			assertTrue(expected.getMessage().length() > 0);
		}
		final Map<String, Object> map = new HashMap<>();
		map.put("k", 3);
		assertEquals("{\"k\":3}", JSONObject.valueToString(map));
	}

	@Test
	public void jsonPointerQueriesAndEscapesAreObservable() throws Exception {
		final JSONObject document = new JSONObject("{\"a\":{\"b\":[1,2]},\"~key\":\"v\"}");
		final JSONPointer pointer = new JSONPointer("/a/b/1");
		assertEquals(2, pointer.queryFrom(document));
		assertEquals(2, document.query(pointer));
		assertEquals("/a/b/1", pointer.toString());
		assertEquals("#/a/b/1", pointer.toURIFragment());
		assertSame(document, document.query(""));
		assertSame(document, document.optQuery("#"));
		assertEquals("v", document.query("/~0key"));
		assertEquals("v", document.optQuery("/~0key"));
		assertNull(document.optQuery("/missing"));
		assertEquals("/a/b", JSONPointer.builder().append("a").append("b").build().toString());
		try {
			new JSONPointer("bad");
			fail("Expected IllegalArgumentException for invalid pointer syntax");
		}
		catch (final IllegalArgumentException expected) {
			assertTrue(expected.getMessage().contains("should start with"));
		}
		try {
			new JSONPointer("/a/b").queryFrom("text");
			fail("Expected JSONPointerException for non-container document");
		}
		catch (final JSONPointerException expected) {
			assertTrue(expected.getMessage().contains("is not an array or object"));
		}
	}

	@Test
	public void tokenerBoundariesReportEnglishReasons() throws Exception {
		assertEquals(10, JSONTokener.dehexchar('a'));
		assertEquals(15, JSONTokener.dehexchar('F'));
		assertEquals(-1, JSONTokener.dehexchar('z'));
		final JSONTokener tokener = new JSONTokener(" abc:1 ");
		assertEquals(" at 0 [character 1 line 1]", tokener.toString());
		assertEquals('a', tokener.nextClean());
		tokener.back();
		assertEquals('a', tokener.nextClean());
		assertEquals("bc", tokener.nextTo(':'));
		assertEquals(':', tokener.next());
		assertEquals("1", tokener.nextTo(' '));
		assertEquals(' ', tokener.next());
		assertTrue(!tokener.end());
		assertEquals(0, tokener.next());
		assertTrue(tokener.end());
		assertTrue(new JSONTokener("abc").more());
		try {
			new JSONTokener("x").back();
			fail("Expected JSONException for stepping back at start");
		}
		catch (final JSONException expected) {
			assertEquals("Stepping back two steps is not supported", expected.getMessage());
		}
		final JSONTokener skipping = new JSONTokener("ab:cd");
		assertEquals(':', skipping.skipTo(':'));
		assertEquals(':', skipping.next());
		assertEquals('c', skipping.next());
		assertEquals(0, new JSONTokener("ab").skipTo('z'));
		final JSONTokener failing = new JSONTokener("abc");
		assertTrue(failing.syntaxError("bad ").getMessage().startsWith("bad  at "));
		assertTrue(failing.syntaxError("bad ", new IllegalStateException("cause")).getMessage().startsWith("bad  at "));
	}

	@Test
	public void beanAndNamesConstructorsPopulateMap() throws Exception {
		final JsonBeanFixture bean = new JsonBeanFixture("footman", true);
		final JSONObject fromBean = new JSONObject(bean);
		assertEquals("footman", fromBean.getString("name"));
		assertEquals(true, fromBean.getBoolean("ready"));
		assertEquals("alias", fromBean.getString("renamed"));
		assertTrue(!fromBean.has("hidden"));
		assertTrue(fromBean.getString("resource").startsWith("java.io.StringReader@"));
		assertEquals(5, new JSONObject(bean, new String[] { "visible" }).getInt("visible"));
		assertEquals(1, JSONObject.getNames(bean).length);
		assertTrue(new JSONObject(bean, new String[] { "missing" }).isEmpty());
		assertTrue(JSONObject.wrap(bean) instanceof JSONObject);
	}
}
