package com.hiveworkshop.json;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.StringWriter;
import java.math.BigInteger;
import java.time.DayOfWeek;

import org.junit.jupiter.api.Test;

/** 职责：验证 JSON 可选转换、查询、相似性与写出器的异常回退分支。 */
public class JsonResidualCatchContractTest {

	@Test
	public void optionalConvertersFallBackOnMissingOrMalformedValues() {
		final JSONObject object = new JSONObject();
		assertNull(object.optEnum(DayOfWeek.class, "missing"));
		assertEquals(DayOfWeek.MONDAY, object.optEnum(DayOfWeek.class, "missing", DayOfWeek.MONDAY));
		object.put("bad", "notANumber");
		assertEquals(Integer.valueOf(3), object.optNumber("bad", Integer.valueOf(3)));
		object.put("big", "42");
		assertEquals(new BigInteger("42"), object.optBigInteger("big", new BigInteger("7")));
		assertEquals(new BigInteger("7"), object.optBigInteger("missing", new BigInteger("7")));
	}

	@Test
	public void optionalQueriesReturnNullForMissingPointers() {
		final JSONObject object = new JSONObject();
		object.put("k", Integer.valueOf(1));
		assertNull(object.optQuery("/missing"));
		assertEquals(Integer.valueOf(1), object.optQuery("/k"));
	}

	@Test
	public void similarityFallsBackWhenValueComparisonThrows() {
		final JSONObject first = new JSONObject();
		first.put("k", new ThrowingEqualsObject());
		final JSONObject second = new JSONObject();
		second.put("k", new ThrowingEqualsObject());
		assertFalse(first.similar(second));
		assertTrue(first.similar(first));
	}

	@Test
	public void writerWrapsCustomSerializationFailures() {
		final JSONObject object = new JSONObject();
		object.put("k", new NamedJsonString("text", true));
		final StringWriter writer = new StringWriter();
		try {
			object.write(writer);
			fail("Expected a custom serialization failure to be wrapped");
		}
		catch (final JSONException exception) {
			assertTrue(exception.getMessage().contains("Unable to write JSONObject value for key"),
					exception.getMessage());
		}
	}

	@Test
	public void arrayOptionalConvertersFallBackOnMalformedValues() {
		final JSONArray array = new JSONArray();
		array.put("notANumber");
		assertEquals(Integer.valueOf(5), array.optNumber(0, Integer.valueOf(5)));
		assertEquals(DayOfWeek.FRIDAY, array.optEnum(DayOfWeek.class, 0, DayOfWeek.FRIDAY));
		assertNull(array.optJSONArray(0));
		assertNull(array.optJSONObject(0));
	}
}
