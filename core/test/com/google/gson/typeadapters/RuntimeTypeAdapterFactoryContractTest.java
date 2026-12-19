package com.google.gson.typeadapters;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.TypeAdapter;
import com.google.gson.reflect.TypeToken;
import org.junit.jupiter.api.Test;

/** 职责：用内存 Gson 与具名值对象验证运行时类型适配器的注册、往返与英文失败原因。 */
public class RuntimeTypeAdapterFactoryContractTest {

	private static RuntimeTypeAdapterFactory<ShapeValue> factory(final String label) {
		return RuntimeTypeAdapterFactory.of(ShapeValue.class, label).registerSubtype(CircleValue.class, "circle")
				.registerSubtype(SquareValue.class);
	}

	private static Gson gson(final RuntimeTypeAdapterFactory<?> factory) {
		return new GsonBuilder().registerTypeAdapterFactory(factory).create();
	}

	private static CircleValue circle() {
		final CircleValue value = new CircleValue();
		value.name = "round";
		value.radius = 7;
		return value;
	}

	@Test
	public void factoryOverloadsAndRegistrationAreObservable() {
		final Gson gson = new Gson();
		final RuntimeTypeAdapterFactory<ShapeValue> withKind = factory("kind");
		final TypeAdapter<ShapeValue> adapter = withKind.create(gson, TypeToken.get(ShapeValue.class));
		assertNotNull(adapter);
		assertNull(withKind.create(gson, null));
		assertNull(withKind.create(gson, TypeToken.get(String.class)));
		assertNull(withKind.create(gson, TypeToken.get(CircleValue.class)));
		assertNotNull(withKind.recognizeSubtypes().create(gson, TypeToken.get(CircleValue.class)));
		assertFalse(RuntimeTypeAdapterFactory.of(ShapeValue.class).maintainType);
		assertTrue(RuntimeTypeAdapterFactory.of(ShapeValue.class, "kind", true).maintainType);
	}

	@Test
	public void duplicateAndNullRegistrationReportEnglishReasons() {
		final RuntimeTypeAdapterFactory<ShapeValue> factory = factory("kind");
		try {
			factory.registerSubtype(CircleValue.class, "other");
			fail("duplicate type must be rejected");
		}
		catch (final IllegalArgumentException e) {
			assertEquals("types and labels must be unique", e.getMessage());
		}
		try {
			factory.registerSubtype(SquareValue.class, "circle");
			fail("duplicate label must be rejected");
		}
		catch (final IllegalArgumentException e) {
			assertEquals("types and labels must be unique", e.getMessage());
		}
		try {
			RuntimeTypeAdapterFactory.of(ShapeValue.class, "kind").registerSubtype(null, "x");
			fail("null type must be rejected");
		}
		catch (final NullPointerException e) {
			assertNotNull(e);
		}
	}

	@Test
	public void typedJsonRoundTripUsesRegisteredLabels() {
		final Gson gson = gson(factory("kind"));
		final String json = gson.toJson(circle(), ShapeValue.class);
		final JsonObject tree = JsonParser.parseString(json).getAsJsonObject();
		assertEquals("circle", tree.get("kind").getAsString());
		assertEquals("round", tree.get("name").getAsString());
		assertEquals(7, tree.get("radius").getAsInt());
		final ShapeValue restored = gson.fromJson(json, ShapeValue.class);
		assertTrue(restored instanceof CircleValue);
		assertEquals("round", restored.name);
		assertEquals(7, ((CircleValue) restored).radius);
		final SquareValue square = new SquareValue();
		square.name = "box";
		square.side = 3;
		final JsonObject squareTree = JsonParser.parseString(gson.toJson(square, ShapeValue.class))
				.getAsJsonObject();
		assertEquals("SquareValue", squareTree.get("kind").getAsString());
		assertEquals(3, squareTree.get("side").getAsInt());
	}

	@Test
	public void maintainTypeKeepsLabelInDeserializedTree() {
		final RuntimeTypeAdapterFactory<ShapeValue> factory = RuntimeTypeAdapterFactory
				.of(ShapeValue.class, "kind", true).registerSubtype(CircleValue.class, "circle");
		final Gson gson = gson(factory);
		final String json = gson.toJson(circle(), ShapeValue.class);
		assertFalse(json.contains("\"kind\""));
		final ShapeValue restored = gson.fromJson("{\"kind\":\"circle\",\"radius\":7}", ShapeValue.class);
		assertTrue(restored instanceof CircleValue);
		assertEquals(7, ((CircleValue) restored).radius);
	}

	@Test
	public void missingLabelReportsEnglishReason() {
		final Gson gson = gson(factory("kind"));
		try {
			gson.fromJson("{\"radius\":7}", ShapeValue.class);
			fail("missing label must be rejected");
		}
		catch (final JsonParseException e) {
			assertTrue(e.getMessage().contains("does not define a field named kind"));
		}
	}

	@Test
	public void unknownLabelReportsEnglishReason() {
		final Gson gson = gson(factory("kind"));
		try {
			gson.fromJson("{\"kind\":\"triangle\"}", ShapeValue.class);
			fail("unknown label must be rejected");
		}
		catch (final JsonParseException e) {
			assertTrue(e.getMessage().contains("did you forget to register a subtype?"));
		}
	}

	@Test
	public void unregisteredSubtypeReportsEnglishReason() {
		final RuntimeTypeAdapterFactory<ShapeValue> factory = RuntimeTypeAdapterFactory
				.of(ShapeValue.class, "kind").registerSubtype(CircleValue.class, "circle");
		final Gson gson = gson(factory);
		final SquareValue square = new SquareValue();
		try {
			gson.toJson(square, ShapeValue.class);
			fail("unregistered subtype must be rejected");
		}
		catch (final JsonParseException e) {
			assertTrue(e.getMessage().contains("did you forget to register a subtype?"));
		}
	}
}
