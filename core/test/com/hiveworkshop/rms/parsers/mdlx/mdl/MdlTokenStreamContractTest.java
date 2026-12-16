package com.hiveworkshop.rms.parsers.mdlx.mdl;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/** 职责：用内存文本缓冲验证 MDL token 流的切分、类型读取、块迭代、写出格式与失败原因。 */
public class MdlTokenStreamContractTest {

	private MdlTokenInputStream stream(final String text) {
		return new MdlTokenInputStream(ByteBuffer.wrap(text.getBytes(StandardCharsets.US_ASCII)));
	}

	@Test
	public void readSplitsTokensCommentsBracesAndStrings() {
		final MdlTokenInputStream input = stream("Alpha 1 {\n Linear,\n 0: 1.5,\n // ignored\n 100: 2.5,\n}\n");
		assertEquals("Alpha", input.read());
		assertEquals("1", input.peek());
		assertEquals("1", input.read());
		assertEquals("{", input.read());
		assertEquals("Linear", input.read());
		assertEquals("0", input.read());
		assertEquals("1.5", input.read());
		assertEquals("100", input.read());
		assertEquals("2.5", input.read());
		assertEquals("}", input.read());
		assertNull(input.read());

		final MdlTokenInputStream quoted = stream("Model \"my model\" {\n Image \"textures/a.blp\",\n}\n");
		assertEquals("Model", quoted.read());
		assertEquals("my model", quoted.read());
		assertEquals("{", quoted.read());
		assertEquals("Image", quoted.read());
		assertEquals("textures/a.blp", quoted.read());
		assertEquals("}", quoted.read());
		assertNull(quoted.read());
	}

	@Test
	public void typedReadsAssertValuesAndIterationCount() {
		// read 只在遇到分隔符或花括号时返回累积 token，末尾需带换行
		final MdlTokenInputStream numbers = stream("4294967295 -3 1.25\n");
		assertEquals(4294967295L, numbers.readUInt32());
		assertEquals(-3, numbers.readInt());
		assertEquals(1.25f, numbers.readFloat(), 0f);

		final MdlTokenInputStream arrays = stream("{ 1 2 3 } { 4.5 5.5 6.5 }");
		final long[] ints = new long[3];
		arrays.readIntArray(ints);
		assertArrayEquals(new long[] { 1L, 2L, 3L }, ints);
		final float[] floats = new float[3];
		arrays.readFloatArray(floats);
		assertArrayEquals(new float[] { 4.5f, 5.5f, 6.5f }, floats, 0f);

		final MdlTokenInputStream scalar = stream("7.5\n");
		final float[] scalarValue = new float[1];
		scalar.readKeyframe(scalarValue);
		assertArrayEquals(new float[] { 7.5f }, scalarValue, 0f);
		final MdlTokenInputStream vector = stream("{ 1 2 3 }");
		final float[] vectorValue = new float[3];
		vector.readKeyframe(vectorValue);
		assertArrayEquals(new float[] { 1f, 2f, 3f }, vectorValue, 0f);

		final MdlTokenInputStream vectors = stream("{ { 1 2 3 } { 4 5 6 } }");
		assertArrayEquals(new float[] { 1f, 2f, 3f, 4f, 5f, 6f },
				vectors.readVectorArray(new float[6], 3), 0f);
		final MdlTokenInputStream shorts = stream("{ 7 250 } { 1 2 }");
		assertArrayEquals(new int[] { 7, 250 }, shorts.readUInt16Array(new int[2]));
		assertArrayEquals(new short[] { 1, 2 }, shorts.readUInt8Array(new short[2]));
		final MdlTokenInputStream color = stream("{ 0.1 0.2 0.3 }");
		final float[] rgb = new float[3];
		color.readColor(rgb);
		assertArrayEquals(new float[] { 0.3f, 0.2f, 0.1f }, rgb, 0f);
	}

	@Test
	public void readBlockStopsAtClosingBrace() {
		final MdlTokenInputStream input = stream("Version 1 { FormatVersion 800 }");
		assertEquals("Version", input.read());
		assertEquals("1", input.read());
		final List<String> tokens = new ArrayList<>();
		for (final String token : input.readBlock()) {
			tokens.add(token);
		}
		assertEquals(2, tokens.size());
		assertEquals("FormatVersion", tokens.get(0));
		assertEquals("800", tokens.get(1));
		assertNull(input.read());
	}

	@Test
	public void outputStreamWritesExactIndentedText() {
		final MdlTokenOutputStream output = new MdlTokenOutputStream();
		output.startBlock("Version", 1);
		assertEquals(1, output.ident);
		output.writeAttrib("FormatVersion", 800);
		output.endBlock();
		assertEquals(0, output.ident);
		assertEquals("Version 1 {\n\tFormatVersion 800,\n}\n", output.buffer.toString());

		final MdlTokenOutputStream object = new MdlTokenOutputStream();
		object.startObjectBlock(MdlUtils.TOKEN_MODEL, "Footman");
		object.writeFlag(MdlUtils.TOKEN_NONLOOPING);
		object.writeStringAttrib(MdlUtils.TOKEN_IMAGE, "textures/a.blp");
		object.writeAttrib(MdlUtils.TOKEN_GEOSETID, MdlUtils.TOKEN_MULTIPLE);
		object.writeFlagUInt32(333L);
		object.endBlockComma();
		assertEquals("Model \"Footman\" {\n\tNonLooping,\n\tImage \"textures/a.blp\",\n"
				+ "\tGeosetId Multiple,\n\t333,\n},\n", object.buffer.toString());
	}

	@Test
	public void outputStreamFormatsArraysAndKeyframes() {
		final MdlTokenOutputStream output = new MdlTokenOutputStream();
		output.writeFloatAttrib("Alpha", 1.5f);
		output.writeFloatArrayAttrib("Color", new float[] { 1f, 2f });
		output.writeLongSubArrayAttrib("Intervals", new long[] { 1L, 2L, 3L }, 1, 3);
		output.writeFloatArray(new float[] { 3f, 4f });
		output.writeShortArrayRaw(new short[] { 5, 6 });
		output.writeFloatSubArray(new float[] { 7f, 8f, 9f }, 0, 2);
		output.writeArrayAttrib("Shorts", new short[] { 1, 2 });
		output.writeArrayAttrib("Ints", new int[] { 3, 4 });
		output.writeArrayAttrib("Longs", new long[] { 5L, 6L });
		output.writeColor("Color", new float[] { 0.3f, 0.2f, 0.1f });
		output.writeKeyframe("0:", 1.5f);
		output.writeKeyframe("100:", 4294967295L);
		output.writeKeyframe("200:", new float[] { 1f, 2f });
		assertEquals("Alpha 1.5,\nColor { 1.0, 2.0 },\nIntervals { 2, 3 },\n{ 3.0, 4.0 },\n"
				+ "5, 6,\n{ 7.0, 8.0 },\nShorts { 1, 2 },\nInts { 3, 4 },\nLongs { 5, 6 },\n"
				+ "Color { 0.1, 0.2, 0.3 },\n0: 1.5,\n100: 4294967295,\n200: { 1.0, 2.0 },\n",
				output.buffer.toString());
	}

	@Test
	public void outputStreamBlocksAndFractionDigits() {
		final MdlTokenOutputStream output = new MdlTokenOutputStream();
		output.fractionDigits = 2;
		output.startBlock("Vertices", 2);
		output.writeVectorArray("Vectors", new float[] { 1f, 2f, 3f, 4f, 5f, 6f }, 3);
		output.endBlock();
		assertEquals("Vertices 2 {\n\tVectors 2 {\n\t\t{ 1.0, 2.0, 3.0 },\n"
				+ "\t\t{ 4.0, 5.0, 6.0 },\n\t}\n}\n", output.buffer.toString());

		final MdlTokenOutputStream three = new MdlTokenOutputStream();
		three.startBlock("Faces", 2, 3);
		three.writeKeyframe("0:", 1.234f);
		three.indent();
		three.writeFloatAttrib("Nested", 2.5f);
		three.unindent();
		three.endBlock();
		assertEquals("Faces 2 3 {\n\t0: 1.234,\n\t\tNested 2.5,\n}\n", three.buffer.toString());
	}

	@Test
	public void malformedNumberAndConstantsFailWithReason() {
		final MdlTokenInputStream input = stream("abc\n");
		try {
			input.readInt();
			fail("NumberFormatException expected");
		}
		catch (final NumberFormatException error) {
			assertEquals("For input string: \"abc\"", error.getMessage());
		}
		assertEquals("static Alpha", MdlUtils.TOKEN_STATIC_ALPHA);
		assertEquals("static TextureID", MdlUtils.TOKEN_STATIC_TEXTURE_ID);
		assertEquals("DontInterp", MdlUtils.TOKEN_DONT_INTERP);
		assertEquals("GlobalSeqId", MdlUtils.TOKEN_GLOBAL_SEQ_ID);
		assertTrue(MdlUtils.TOKEN_STATIC_COLOR.startsWith(MdlUtils.TOKEN_STATIC));
	}
}
