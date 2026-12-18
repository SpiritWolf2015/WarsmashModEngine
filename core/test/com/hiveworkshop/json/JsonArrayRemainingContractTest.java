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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

/** 职责：用固定值组合验证 JSONArray 剩余构造入口、put 重载、类型化 option 与查询/相似/列表视图的可观察结果。 */
public class JsonArrayRemainingContractTest {

	@Test
	public void constructorsAndPutOverloadsKeepValues() throws Exception {
		assertEquals(3, new JSONArray(new JSONTokener("[1,,{\"a\":2}]")).length());
		assertEquals(1, new JSONArray("[1,]").length());
		assertEquals(2, new JSONArray("[1,2]").length());
		final List<String> values = new ArrayList<>();
		values.add("x");
		assertEquals(1, new JSONArray(values).length());
		assertEquals(2, new JSONArray(new int[] { 1, 2 }).length());
		final Map<String, Object> map = new HashMap<>();
		map.put("k", 3);
		final JSONArray array = new JSONArray();
		assertSame(array, array.put(true));
		assertSame(array, array.put(values));
		assertSame(array, array.put(1.5f));
		assertSame(array, array.put(2L));
		assertSame(array, array.put(map));
		assertSame(array, array.put(3.5d));
		assertSame(array, array.put(4));
		assertEquals(7, array.length());
		assertEquals(1, array.getJSONArray(1).length());
		assertEquals(3, array.getJSONObject(4).getInt("k"));
		assertSame(array, array.put(0, false));
		assertSame(array, array.put(1, values));
		assertSame(array, array.put(2, 2.5d));
		assertSame(array, array.put(3, 3.5f));
		assertSame(array, array.put(4, 4L));
		assertSame(array, array.put(5, map));
		assertEquals(false, array.getBoolean(0));
		assertEquals(2.5d, array.getDouble(2), 0.0001);
		assertEquals(3.5f, array.getFloat(3), 0.0001f);
		assertEquals(4L, array.getLong(4));
		assertSame(array, array.put(9, "tail"));
		assertEquals(10, array.length());
		assertEquals(JSONObject.NULL, array.get(8));
		assertEquals("tail", array.getString(9));
		assertSame(array, array.put(0, (Object) 8));
		assertEquals(8, array.getInt(0));
		try {
			array.put(-1, 1);
			fail("Expected JSONException for negative index");
		}
		catch (final JSONException expected) {
			assertEquals("JSONArray[-1] not found.", expected.getMessage());
		}
	}

	@Test
	public void requiredGettersReportTypedEnglishFailures() throws Exception {
		final JSONArray array = new JSONArray();
		array.put("false");
		array.put("TRUE");
		array.put("2.5");
		array.put(DayOfWeek.MONDAY);
		array.put(new BigInteger("6"));
		array.put(new BigDecimal("7.5"));
		array.put(new JSONObject().put("k", 1));
		array.put("other");
		assertEquals(false, array.getBoolean(0));
		assertEquals(true, array.getBoolean(1));
		assertEquals(2.5d, array.getNumber(2).doubleValue(), 0.0001);
		assertEquals(DayOfWeek.MONDAY, array.getEnum(DayOfWeek.class, 3));
		assertEquals(new BigDecimal(new BigInteger("6")), array.getBigDecimal(4));
		assertEquals(new BigDecimal("7.5"), array.getBigDecimal(5));
		assertEquals(new BigInteger("6"), array.getBigInteger(4));
		assertEquals(new BigInteger("7"), array.getBigInteger(5));
		assertEquals(1, array.getJSONObject(6).getInt("k"));
		try {
			array.getBoolean(7);
			fail("Expected JSONException for non-boolean");
		}
		catch (final JSONException expected) {
			assertEquals("JSONArray[7] is not a boolean.", expected.getMessage());
		}
		try {
			array.getNumber(7);
			fail("Expected JSONException for non-number");
		}
		catch (final JSONException expected) {
			assertTrue(expected.getMessage().contains("is not a number"));
		}
		try {
			array.getEnum(DayOfWeek.class, 7);
			fail("Expected JSONException for non-enum");
		}
		catch (final JSONException expected) {
			assertTrue(expected.getMessage().contains("is not an enum of type"));
		}
		try {
			array.getBigDecimal(7);
			fail("Expected JSONException for non-convertible BigDecimal");
		}
		catch (final JSONException expected) {
			assertTrue(expected.getMessage().contains("could not convert to BigDecimal"));
		}
		try {
			array.getBigInteger(7);
			fail("Expected JSONException for non-convertible BigInteger");
		}
		catch (final JSONException expected) {
			// 生产源码此处沿用 BigDecimal 的失败消息，按公开契约如实断言。
			assertTrue(expected.getMessage().contains("could not convert to BigDecimal"));
		}
		try {
			array.getJSONObject(0);
			fail("Expected JSONException for non-object");
		}
		catch (final JSONException expected) {
			assertTrue(expected.getMessage().contains("is not a JSONObject"));
		}
	}

	@Test
	public void optionalGettersKeepTypedBranches() throws Exception {
		final JSONArray array = new JSONArray();
		array.put("3.5");
		array.put(2.5d);
		array.put(DayOfWeek.MONDAY);
		array.put(JSONObject.NULL);
		assertEquals(3.5d, array.optDouble(0), 0.0001);
		assertEquals(9.5d, array.optDouble(9, 9.5d), 0.0001);
		assertEquals(3.5f, array.optFloat(0), 0.0001f);
		assertEquals(9.5f, array.optFloat(9, 9.5f), 0.0001f);
		assertEquals(DayOfWeek.MONDAY, array.optEnum(DayOfWeek.class, 2));
		assertEquals(DayOfWeek.MONDAY, array.optEnum(DayOfWeek.class, 2, DayOfWeek.FRIDAY));
		assertEquals(DayOfWeek.FRIDAY, array.optEnum(DayOfWeek.class, 9, DayOfWeek.FRIDAY));
		assertEquals(DayOfWeek.FRIDAY, array.optEnum(DayOfWeek.class, 3, DayOfWeek.FRIDAY));
		assertEquals(new BigInteger("2"), array.optBigInteger(1, BigInteger.ONE));
		assertEquals(new BigDecimal("3.5"), array.optBigDecimal(0, BigDecimal.ONE));
		assertNull(array.optJSONArray(0));
		assertNull(array.optJSONObject(0));
		assertEquals(3L, array.optLong(0));
		assertEquals(9L, array.optLong(9, 9L));
		assertEquals(3.5d, array.optNumber(0).doubleValue(), 0.0001);
		assertEquals(9, array.optNumber(9, Integer.valueOf(9)).intValue());
		assertEquals("", array.optString(9));
		assertEquals("def", array.optString(9, "def"));
		assertTrue(array.optBoolean(9, true));
	}

	@Test
	public void queryRemoveSimilarAndToListKeepContracts() throws Exception {
		final JSONArray array = new JSONArray("[1,{\"k\":2},[3]]");
		assertEquals(2, array.query("/1/k"));
		assertEquals(2, array.optQuery("/1/k"));
		assertNull(array.optQuery("/9"));
		assertEquals(3, array.length());
		assertEquals(1, array.remove(0));
		assertNull(array.remove(9));
		assertEquals(2, array.length());
		assertTrue(array.similar(new JSONArray("[{\"k\":2},[3]]")));
		assertTrue(!array.similar(new JSONArray("[{\"k\":3},[3]]")));
		assertTrue(!array.similar(new JSONArray("[{\"k\":2}]")));
		assertTrue(!array.similar("text"));
		final List<Object> list = array.toList();
		assertEquals(2, list.size());
		assertTrue(list.get(0) instanceof Map);
		assertTrue(list.get(1) instanceof List);
		final StringWriter writer = new StringWriter();
		array.write(writer, 2, 0);
		assertTrue(writer.toString().startsWith("["));
		assertEquals(writer.toString(), array.toString(2));
	}
}
