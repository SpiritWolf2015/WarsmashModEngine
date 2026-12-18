package com.hiveworkshop.json;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringWriter;
import java.util.List;
import java.util.Map;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CGameSpeed;

import org.junit.jupiter.api.Test;

/** 职责：验证 JSON 对象与数组的枚举 option、指针查询、Map 视图、缩进写出与相似性剩余分支。 */
public class JsonOptionAndWriterContractTest {

	@Test
	public void objectOptEnumResolvesNamesAndFallsBack() {
		final JSONObject object = new JSONObject();
		object.put("speed", "FAST");
		object.put("direct", CGameSpeed.NORMAL);
		object.put("bogus", "NOT_A_SPEED");
		assertEquals(CGameSpeed.FAST, object.optEnum(CGameSpeed.class, "speed"));
		assertEquals(CGameSpeed.NORMAL, object.optEnum(CGameSpeed.class, "direct"));
		assertNull(object.optEnum(CGameSpeed.class, "missing"));
		assertEquals(CGameSpeed.SLOW, object.optEnum(CGameSpeed.class, "missing", CGameSpeed.SLOW));
		assertEquals(CGameSpeed.SLOW, object.optEnum(CGameSpeed.class, "bogus", CGameSpeed.SLOW));
	}

	@Test
	public void objectQueryAndMapViewsHandleNestedValues() {
		final JSONObject object = new JSONObject();
		object.put("name", "root");
		object.put("nothing", JSONObject.NULL);
		final JSONObject child = new JSONObject();
		child.put("value", 7);
		object.put("child", child);
		final JSONArray array = new JSONArray();
		array.put(1);
		array.put(2);
		object.put("items", array);
		assertEquals("root", object.optQuery("/name"));
		assertEquals(7, object.optQuery("/child/value"));
		assertNull(object.optQuery("/missing"));
		assertEquals(1, object.optQuery(new JSONPointer("/items/0")));
		final Map<String, Object> map = object.toMap();
		assertEquals("root", map.get("name"));
		assertNull(map.get("nothing"));
		assertTrue(map.get("child") instanceof Map);
		assertTrue(map.get("items") instanceof List);
		assertEquals(2, ((List<?>) map.get("items")).size());
	}

	@Test
	public void objectWriterEmitsCompactAndIndentedText() throws Exception {
		final JSONObject single = new JSONObject();
		single.put("a", 1);
		assertEquals("{\"a\":1}", single.write(new StringWriter(), 0, 0).toString());
		final JSONObject multiple = new JSONObject();
		multiple.put("a", 1);
		multiple.put("b", "two");
		final StringWriter compact = new StringWriter();
		multiple.write(compact, 0, 0);
		assertTrue(compact.toString().startsWith("{"));
		assertTrue(compact.toString().contains("\"a\":1"));
		assertTrue(compact.toString().contains("\"b\":\"two\""));
		final StringWriter indented = new StringWriter();
		multiple.write(indented, 2, 0);
		assertTrue(indented.toString().contains("\n"));
		assertTrue(indented.toString().contains("\"a\": 1"));
	}

	@Test
	public void arrayOptEnumAndNumberKeepTypedBranches() {
		final JSONArray array = new JSONArray();
		array.put("FAST");
		array.put(CGameSpeed.NORMAL);
		array.put("1.5");
		array.put("notANumber");
		assertEquals(CGameSpeed.FAST, array.optEnum(CGameSpeed.class, 0));
		assertEquals(CGameSpeed.NORMAL, array.optEnum(CGameSpeed.class, 1));
		assertNull(array.optEnum(CGameSpeed.class, 9));
		assertEquals(CGameSpeed.SLOW, array.optEnum(CGameSpeed.class, 3, CGameSpeed.SLOW));
		assertEquals(1.5d, array.optNumber(2).doubleValue(), 0.0001d);
		assertNull(array.optNumber(9));
		assertEquals(42, array.optNumber(3, 42).intValue());
	}

	@Test
	public void arraySimilarityAndIndentedTextAreObservable() throws Exception {
		final JSONArray first = new JSONArray();
		first.put(1);
		first.put("two");
		final JSONArray second = new JSONArray();
		second.put(1);
		second.put("two");
		final JSONArray shorter = new JSONArray();
		shorter.put(1);
		assertTrue(first.similar(second));
		assertFalse(first.similar(shorter));
		assertFalse(first.similar("notAnArray"));
		assertTrue(first.toString(2).contains("\n"));
		assertSame(first, first.put(3));
	}
}
