package com.hiveworkshop.json;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/** 职责：验证 JSON 剩余的 option、wrap、布尔放入、JSONString 写出与 bootstrap bean 分支。 */
public class JsonRemainingBranchesContractTest {

	@Test
	public void optWithNullKeyAndWrongTypedArrayOptionsReturnNull() {
		final JSONObject object = new JSONObject();
		object.put("k", 1);
		assertNull(object.opt(null));
		assertEquals(1, object.opt("k"));
		final JSONArray array = new JSONArray();
		array.put("text");
		array.put(true);
		assertNull(array.optJSONArray(0));
		assertNull(array.optJSONObject(0));
		assertEquals("text", array.opt(0));
	}

	@Test
	public void booleanPutOverloadsStoreBooleanValues() {
		final JSONObject object = new JSONObject();
		object.put("yes", true);
		object.put("no", false);
		assertEquals(true, object.getBoolean("yes"));
		assertEquals(false, object.getBoolean("no"));
		final JSONArray array = new JSONArray();
		array.put(true);
		array.put(false);
		assertEquals(true, array.getBoolean(0));
		assertEquals(false, array.getBoolean(1));
	}

	@Test
	public void wrapHandlesCollectionsAndPrimitiveArrays() {
		final List<String> values = new ArrayList<>();
		values.add("a");
		assertTrue(JSONObject.wrap(values) instanceof JSONArray);
		assertTrue(JSONObject.wrap(new int[] { 1, 2 }) instanceof JSONArray);
		assertTrue(JSONObject.wrap(new String[] { "a" }) instanceof JSONArray);
		assertEquals("a", ((JSONArray) JSONObject.wrap(values)).getString(0));
	}

	@Test
	public void jsonStringReturningNullIsWrittenQuoted() {
		final JSONObject object = new JSONObject();
		object.put("k", new NullJsonString());
		final StringWriter writer = new StringWriter();
		object.write(writer);
		assertTrue(writer.toString().contains("\"null-json-string\""));
		assertTrue(object.toString().contains("\"null-json-string\""));
	}

	@Test
	public void bootstrapClassBeanUsesDeclaredMethods() {
		final JSONObject fromString = new JSONObject((Object) new String("value"));
		assertTrue(fromString.has("empty") || fromString.has("blank"));
		assertTrue(fromString.length() > 0);
	}
}
