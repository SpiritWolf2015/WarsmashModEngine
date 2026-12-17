package com.hiveworkshop.json;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/** 职责：用内存文档验证 JSONPointer 的路径解析、转义、查询分派与失败原因。 */
public class JSONPointerContractTest {

	@Test
	public void pointerParsesPathFormsAndEscapes() {
		assertEquals("", new JSONPointer("").toString());
		assertEquals("#", new JSONPointer("").toURIFragment());
		assertEquals("", new JSONPointer("#").toString());
		assertEquals("/", new JSONPointer("/").toString());
		assertEquals("/a/b", new JSONPointer("/a/b").toString());
		assertEquals("/a//b/", new JSONPointer("/a//b/").toString());
		assertEquals("/a~1b/~0", new JSONPointer("/a~1b/~0").toString());
		assertEquals("/a~1b/~0", new JSONPointer("#/a~1b/~0").toString());
		assertEquals("/a b", new JSONPointer("#/a%20b").toString());
		assertEquals("/a\\\"b", new JSONPointer("/a\\\"b").toString());
		assertEquals("/a\\\\b", new JSONPointer("/a\\\\b").toString());
		assertEquals("#/a%2Fb/%7E", new JSONPointer("/a~1b/~0").toURIFragment());
		assertEquals("#/a+b", new JSONPointer("#/a%20b").toURIFragment());
	}

	@Test
	public void pointerRejectsInvalidPathForms() {
		try {
			new JSONPointer((String) null);
			fail("NullPointerException expected");
		}
		catch (final NullPointerException error) {
			assertEquals("pointer cannot be null", error.getMessage());
		}
		try {
			new JSONPointer("a/b");
			fail("IllegalArgumentException expected");
		}
		catch (final IllegalArgumentException error) {
			assertEquals("a JSON pointer should start with '/' or '#/'", error.getMessage());
		}
	}

	@Test
	public void pointerQueriesObjectsAndArrays() {
		final JSONObject document = new JSONObject("{\"units\":[{\"name\":\"Footman\"}],\"a/b\":9,\"a~b\":8}");
		assertSame(document, new JSONPointer("").queryFrom(document));
		assertEquals("Footman", new JSONPointer("/units/0/name").queryFrom(document));
		assertEquals(9, new JSONPointer("/a~1b").queryFrom(document));
		assertEquals(8, new JSONPointer("/a~0b").queryFrom(document));
		assertEquals(7, new JSONPointer("/a\\\"b").queryFrom(new JSONObject("{\"a\\\"b\":7}")));
	}

	@Test
	public void pointerReportsQueryFailures() {
		final JSONObject document = new JSONObject("{\"units\":[{\"name\":\"Footman\"}]}");
		try {
			new JSONPointer("/units/5").queryFrom(document);
			fail("JSONPointerException expected");
		}
		catch (final JSONPointerException error) {
			assertEquals("index 5 is out of bounds - the array has 1 elements", error.getMessage());
		}
		try {
			new JSONPointer("/units/x").queryFrom(document);
			fail("JSONPointerException expected");
		}
		catch (final JSONPointerException error) {
			assertEquals("x is not an array index", error.getMessage());
			assertTrue(error.getCause() instanceof NumberFormatException);
		}
		try {
			new JSONPointer("/deep").queryFrom("text");
			fail("JSONPointerException expected");
		}
		catch (final JSONPointerException error) {
			assertTrue(error.getMessage().contains("is not an array or object"));
		}
	}

	@Test
	public void builderAndTokenListConstructorsKeepIndependentTokens() {
		final List<String> tokens = new ArrayList<>();
		tokens.add("units");
		tokens.add("0");
		final JSONPointer fromList = new JSONPointer(tokens);
		assertEquals("/units/0", fromList.toString());
		tokens.clear();
		assertEquals("/units/0", fromList.toString());

		final Builder builder = JSONPointer.builder();
		assertSame(builder, builder.append("units"));
		assertSame(builder, builder.append(0));
		assertEquals("/units/0", builder.build().toString());
		assertEquals("Footman", JSONPointer.builder().append("units").append(0).append("name")
				.build().queryFrom(new JSONObject("{\"units\":[{\"name\":\"Footman\"}]}")));
		try {
			builder.append(null);
			fail("NullPointerException expected");
		}
		catch (final NullPointerException error) {
			assertEquals("token cannot be null", error.getMessage());
		}
	}
}
