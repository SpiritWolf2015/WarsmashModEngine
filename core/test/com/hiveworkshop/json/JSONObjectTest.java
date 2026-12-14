package com.hiveworkshop.json;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.StringWriter;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

/** 职责：验证 JSON 对象的空集合默认值、键值往返、可选读取与序列化往返。 */
public class JSONObjectTest {

	@Test
	public void emptyObjectKeepsDefaults() {
		final JSONObject object = new JSONObject();
		assertTrue(object.isEmpty());
		assertEquals(0, object.length());
		assertFalse(object.has("missing"));
		assertNull(object.opt("missing"));
		assertEquals(0, object.optInt("missing"));
		assertEquals(-1, object.optInt("missing", -1));
		assertEquals(2.5, object.optDouble("missing", 2.5), 0f);
		assertFalse(object.optBoolean("missing"));
		assertTrue(object.optBoolean("missing", true));
		assertEquals("fallback", object.optString("missing", "fallback"));
		assertEquals("", object.optString("missing"));
		assertNull(object.optJSONObject("missing"));
		assertNull(object.optJSONArray("missing"));
		// JSONObject.NULL.equals(null) 为真，缺失键也按 isNull 的真值返回
		assertTrue(object.isNull("missing"));
		assertNull(object.remove("missing"));
	}

	@Test
	public void typedPutAndGetRoundTrip() throws Exception {
		final JSONObject object = new JSONObject();
		assertSame(object, object.put("count", 7));
		object.put("flag", true);
		object.put("name", "Footman");
		object.put("ratio", 1.25);
		object.put("big", 9000000000L);
		assertEquals(5, object.length());
		assertEquals(7, object.getInt("count"));
		assertEquals(7L, object.getLong("count"));
		assertEquals(7.0, object.getDouble("count"), 0f);
		assertEquals(7.0f, object.getFloat("count"), 0f);
		assertTrue(object.getBoolean("flag"));
		assertEquals("Footman", object.getString("name"));
		assertEquals(9000000000L, object.getLong("big"));
		assertEquals(1.25, object.getDouble("ratio"), 0f);
		assertEquals(5, object.keySet().size());
		assertEquals(5, JSONObject.getNames(object).length);
	}

	@Test
	public void serializeAndParseRoundTrip() throws Exception {
		final JSONObject object = new JSONObject();
		object.put("name", "Footman");
		object.put("count", 3);
		object.put("nested", new JSONObject().put("flag", true));
		object.put("items", new JSONArray().put("a").put("b"));

		final JSONObject parsed = new JSONObject(object.toString());
		assertEquals("Footman", parsed.getString("name"));
		assertEquals(3, parsed.getInt("count"));
		assertTrue(parsed.getJSONObject("nested").getBoolean("flag"));
		assertEquals("b", parsed.getJSONArray("items").getString(1));
		assertTrue(object.similar(parsed));

		final StringWriter writer = new StringWriter();
		object.write(writer, 2, 0);
		assertNotNull(new JSONObject(writer.toString()));
	}

	@Test
	public void accumulateAppendAndIncrementBuildUpValues() throws Exception {
		final JSONObject object = new JSONObject();
		object.accumulate("items", "a");
		object.accumulate("items", "b");
		assertEquals(2, object.getJSONArray("items").length());
		object.append("items", "c");
		assertEquals(3, object.getJSONArray("items").length());
		object.increment("count");
		object.increment("count");
		assertEquals(2, object.getInt("count"));
	}

	@Test
	public void nullValueAndPutNullRemoveKeys() throws Exception {
		final JSONObject object = new JSONObject();
		object.put("nullable", JSONObject.NULL);
		assertTrue(object.isNull("nullable"));
		object.put("nullable", (Object) null);
		assertFalse(object.has("nullable"));
		object.put("once", 1);
		try {
			object.putOnce("once", 2);
			fail("Expected JSONException for duplicate putOnce");
		}
		catch (final JSONException expected) {
			assertEquals(1, object.getInt("once"));
		}
		object.putOpt("skipped", null);
		assertFalse(object.has("skipped"));
	}

	@Test
	public void valueConversionHelpersKeepBoundaryForms() {
		assertEquals("\"a\\nb\"", JSONObject.quote("a\nb"));
		assertEquals("1", JSONObject.numberToString(Integer.valueOf(1)));
		assertEquals("1.5", JSONObject.doubleToString(1.5));
		assertEquals(Boolean.TRUE, JSONObject.stringToValue("true"));
		assertEquals(Boolean.FALSE, JSONObject.stringToValue("false"));
		assertEquals(JSONObject.NULL, JSONObject.stringToValue("null"));
		assertEquals(Double.valueOf(2.25), JSONObject.stringToValue("2.25"));
		assertEquals("\"text\"", JSONObject.valueToString("text"));
		final Map<String, Object> source = new HashMap<>();
		source.put("key", "value");
		assertTrue(JSONObject.wrap(source).toString().contains("key"));
	}

	@Test
	public void missingKeyThrowsJsonException() {
		final JSONObject object = new JSONObject();
		try {
			object.get("missing");
			fail("Expected JSONException for missing key");
		}
		catch (final JSONException expected) {
			assertNotNull(expected.getMessage());
		}
	}
}
