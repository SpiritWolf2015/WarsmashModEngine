package com.hiveworkshop.json;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.io.StringWriter;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

/** 职责：用内存文本流验证 JSONWriter 与 JSONStringer 的作用域、写出字节数、值转换与失败原因。 */
public class JSONWriterContractTest {

	@Test
	public void stringerWritesExactTextAndTracksCompletion() {
		final JSONStringer stringer = new JSONStringer();
		assertNull(stringer.toString());
		assertSame(stringer, stringer.object());
		assertNull(stringer.toString());
		stringer.key("count").value(3).key("items").array().value("a").value("b").endArray()
				.key("empty").value(JSONObject.NULL).endObject();
		assertEquals("{\"count\":3,\"items\":[\"a\",\"b\"],\"empty\":null}", stringer.toString());
		assertEquals(42, stringer.toString().length());
	}

	@Test
	public void writerHandlesNestedScopesAndTypedValues() {
		final StringWriter sink = new StringWriter();
		final JSONWriter writer = new JSONWriter(sink);
		writer.object().key("a").object().key("b").array().value(true).value(false).endArray().endObject()
				.key("c").value(2.5).key("d").value(7L).endObject();
		assertEquals("{\"a\":{\"b\":[true,false]},\"c\":2.5,\"d\":7}", sink.toString());
		assertEquals(38, sink.getBuffer().length());

		final StringBuilder builder = new StringBuilder();
		new JSONWriter(builder).array().value(1L).value("x").endArray();
		assertEquals("[1,\"x\"]", builder.toString());
	}

	@Test
	public void writerRejectsSequenceViolationsWithReasons() {
		try {
			new JSONWriter(new StringWriter()).value(1L);
			fail("JSONException expected");
		}
		catch (final JSONException error) {
			assertEquals("Value out of sequence.", error.getMessage());
		}
		try {
			new JSONWriter(new StringWriter()).key("a");
			fail("JSONException expected");
		}
		catch (final JSONException error) {
			assertEquals("Misplaced key.", error.getMessage());
		}
		try {
			new JSONStringer().object().key(null);
			fail("JSONException expected");
		}
		catch (final JSONException error) {
			assertEquals("Null key.", error.getMessage());
		}
		final JSONStringer duplicate = new JSONStringer();
		duplicate.object().key("a").value(1);
		try {
			duplicate.key("a");
			fail("JSONException expected");
		}
		catch (final JSONException error) {
			assertEquals("Duplicate key \"a\"", error.getMessage());
		}
	}

	@Test
	public void writerRejectsMisplacedScopesAndDeepNesting() {
		final JSONWriter done = new JSONWriter(new StringBuilder());
		done.array().endArray();
		try {
			done.array();
			fail("JSONException expected");
		}
		catch (final JSONException error) {
			assertEquals("Misplaced array.", error.getMessage());
		}
		try {
			done.object();
			fail("JSONException expected");
		}
		catch (final JSONException error) {
			assertEquals("Misplaced object.", error.getMessage());
		}
		try {
			done.endArray();
			fail("JSONException expected");
		}
		catch (final JSONException error) {
			assertEquals("Misplaced endArray.", error.getMessage());
		}
		try {
			done.endObject();
			fail("JSONException expected");
		}
		catch (final JSONException error) {
			assertEquals("Misplaced endObject.", error.getMessage());
		}

		final JSONWriter deep = new JSONWriter(new StringBuilder());
		int opened = 0;
		try {
			for (int index = 0; index < 201; index++) {
				deep.array();
				opened += 1;
			}
			fail("JSONException expected");
		}
		catch (final JSONException error) {
			assertEquals("Nesting too deep.", error.getMessage());
			assertEquals(200, opened);
		}
	}

	@Test
	public void valueToStringConvertsEveryValueKind() {
		assertEquals("null", JSONWriter.valueToString(null));
		assertEquals("null", JSONWriter.valueToString(JSONObject.NULL));
		assertEquals("\"plain\"", JSONWriter.valueToString("plain"));
		assertEquals("true", JSONWriter.valueToString(Boolean.TRUE));
		assertEquals("3", JSONWriter.valueToString(Integer.valueOf(3)));
		assertEquals("\"1/2\"", JSONWriter.valueToString(new FractionNumber()));
		assertEquals("{\"a\":1}", JSONWriter.valueToString(new JSONObject().put("a", 1)));
		assertEquals("[1,2]", JSONWriter.valueToString(new JSONArray().put(1).put(2)));

		final Map<String, Object> map = new HashMap<>();
		map.put("k", "v");
		assertEquals("{\"k\":\"v\"}", JSONWriter.valueToString(map));
		final List<Object> list = new ArrayList<>();
		list.add(1);
		list.add("x");
		assertEquals("[1,\"x\"]", JSONWriter.valueToString(list));
		assertEquals("[1,2]", JSONWriter.valueToString(new int[] { 1, 2 }));
		assertEquals("\"MONDAY\"", JSONWriter.valueToString(DayOfWeek.MONDAY));
		assertEquals("[custom]", JSONWriter.valueToString(new NamedJsonString("[custom]", false)));
	}

	@Test
	public void valueToStringReportsCustomSerializationFailures() {
		try {
			JSONWriter.valueToString(new NamedJsonString(null, false));
			fail("JSONException expected");
		}
		catch (final JSONException error) {
			assertEquals("Bad value from toJSONString: null", error.getMessage());
		}
		try {
			JSONWriter.valueToString(new NamedJsonString(null, true));
			fail("JSONException expected");
		}
		catch (final JSONException error) {
			assertTrue(error.getCause() instanceof IllegalStateException);
			assertEquals("serialization failed", error.getMessage());
		}
		try {
			new JSONStringer().array().value(Double.NaN);
			fail("JSONException expected");
		}
		catch (final JSONException error) {
			assertEquals("JSON does not allow non-finite numbers.", error.getMessage());
		}
	}

	@Test
	public void writerConvertsAppendableIoFailures() {
		final FailingAppendable first = new FailingAppendable(1);
		try {
			new JSONWriter(first).object();
			fail("JSONException expected");
		}
		catch (final JSONException error) {
			assertTrue(error.getCause() instanceof IOException);
			assertEquals("append failed", error.getMessage());
		}
		assertEquals(1, first.getCalls());

		final FailingAppendable closing = new FailingAppendable(2);
		try {
			new JSONWriter(closing).array().endArray();
			fail("JSONException expected");
		}
		catch (final JSONException error) {
			assertTrue(error.getCause() instanceof IOException);
		}
		assertEquals(2, closing.getCalls());
		assertEquals("[", closing.getAccepted());

		final FailingAppendable keySink = new FailingAppendable(2);
		try {
			new JSONWriter(keySink).object().key("a");
			fail("JSONException expected");
		}
		catch (final JSONException error) {
			assertTrue(error.getCause() instanceof IOException);
		}
		assertEquals(2, keySink.getCalls());
		assertEquals("{", keySink.getAccepted());
	}
}
