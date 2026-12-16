package com.hiveworkshop.rms.parsers.mdlx.timeline;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import com.etheller.warsmash.util.War3ID;
import com.hiveworkshop.rms.parsers.mdlx.AnimationMap;
import com.hiveworkshop.rms.parsers.mdlx.InterpolationType;
import com.hiveworkshop.rms.parsers.mdlx.MdlxTextureAnimation;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenInputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenOutputStream;
import com.hiveworkshop.rms.util.BinaryReader;
import com.hiveworkshop.rms.util.BinaryWriter;

import org.junit.jupiter.api.Test;

/** 职责：用内存字节数组与文本流验证时间线的读写往返、字节长度、插值分派与失败原因。 */
public class MdlxTimelineContractTest {

	private MdlTokenInputStream stream(final String text) {
		return new MdlTokenInputStream(ByteBuffer.wrap(text.getBytes(StandardCharsets.US_ASCII)));
	}

	// values 运行时是 Object[]，泛型擦除后不能直接用 float[][] 下标取值
	private float[] vector(final Object[] array, final int index) {
		return (float[]) array[index];
	}

	private float scalar(final MdlxTimeline<?> timeline, final int index) {
		return vector(timeline.getValues(), index)[0];
	}

	private long uint32(final MdlxTimeline<?> timeline, final int index) {
		return ((long[]) timeline.getValues()[index])[0];
	}

	@Test
	public void floatTimelineBinaryRoundTrip() {
		final MdlxFloatTimeline source = new MdlxFloatTimeline();
		source.name = AnimationMap.KMTA.getWar3id();
		source.interpolationType = InterpolationType.LINEAR;
		source.globalSequenceId = -1;
		source.frames = new long[] { 0L, 100L };
		source.values = new float[][] { { 1f }, { 2f } };
		assertEquals(32L, source.getByteLength());

		final BinaryWriter writer = new BinaryWriter((int) source.getByteLength());
		source.writeMdx(writer);
		assertEquals(32, writer.position());
		// readMdx 由 readTimelines 调用，块标签已由调用方消费
		final BinaryReader reader = new BinaryReader(writer.buffer);
		assertEquals("KMTA", new War3ID(reader.readTag()).asStringValue());

		final MdlxFloatTimeline target = new MdlxFloatTimeline();
		target.readMdx(reader, AnimationMap.KMTA.getWar3id());
		assertEquals("KMTA", target.getName().asStringValue());
		assertEquals(InterpolationType.LINEAR, target.getInterpolationType());
		assertEquals(-1, target.getGlobalSequenceId());
		assertArrayEquals(new long[] { 0L, 100L }, target.getFrames());
		assertEquals(1f, scalar(target, 0), 0f);
		assertEquals(2f, scalar(target, 1), 0f);
		assertEquals(32L, target.getByteLength());
	}

	@Test
	public void tangentialVectorTimelineRoundTrip() {
		final MdlxFloatArrayTimeline source = new MdlxFloatArrayTimeline(3);
		source.name = AnimationMap.KGTR.getWar3id();
		source.interpolationType = InterpolationType.BEZIER;
		source.globalSequenceId = 2;
		source.frames = new long[] { 0L, 50L };
		source.values = new float[][] { { 1f, 2f, 3f }, { 4f, 5f, 6f } };
		source.inTans = new float[][] { { 7f, 8f, 9f }, { 10f, 11f, 12f } };
		source.outTans = new float[][] { { 13f, 14f, 15f }, { 16f, 17f, 18f } };
		assertEquals(3, source.getArraySize());
		assertEquals(96L, source.getByteLength());

		final BinaryWriter writer = new BinaryWriter((int) source.getByteLength());
		source.writeMdx(writer);
		assertEquals(96, writer.position());

		final BinaryReader reader = new BinaryReader(writer.buffer);
		assertEquals("KGTR", new War3ID(reader.readTag()).asStringValue());
		final MdlxFloatArrayTimeline target = new MdlxFloatArrayTimeline(3);
		target.readMdx(reader, AnimationMap.KGTR.getWar3id());
		assertEquals(InterpolationType.BEZIER, target.getInterpolationType());
		assertEquals(2, target.getGlobalSequenceId());
		assertArrayEquals(new long[] { 0L, 50L }, target.getFrames());
		assertArrayEquals(new float[] { 1f, 2f, 3f }, vector(target.getValues(), 0), 0f);
		assertArrayEquals(new float[] { 4f, 5f, 6f }, vector(target.getValues(), 1), 0f);
		assertArrayEquals(new float[] { 7f, 8f, 9f }, vector(target.getInTans(), 0), 0f);
		assertArrayEquals(new float[] { 16f, 17f, 18f }, vector(target.getOutTans(), 1), 0f);
	}

	@Test
	public void uint32TimelineAndEmptyTrackRoundTrip() {
		final MdlxUInt32Timeline source = new MdlxUInt32Timeline();
		source.name = AnimationMap.KMTF.getWar3id();
		source.interpolationType = InterpolationType.DONT_INTERP;
		source.frames = new long[] { 7L };
		source.values = new long[][] { { 4294967295L } };
		assertEquals(24L, source.getByteLength());
		final BinaryWriter writer = new BinaryWriter((int) source.getByteLength());
		source.writeMdx(writer);
		assertEquals(24, writer.position());
		final BinaryReader reader = new BinaryReader(writer.buffer);
		assertEquals("KMTF", new War3ID(reader.readTag()).asStringValue());
		final MdlxUInt32Timeline target = new MdlxUInt32Timeline();
		target.readMdx(reader, AnimationMap.KMTF.getWar3id());
		assertEquals(4294967295L, uint32(target, 0));
		assertEquals(InterpolationType.DONT_INTERP, target.getInterpolationType());

		final MdlxFloatTimeline empty = new MdlxFloatTimeline();
		empty.name = AnimationMap.KMTA.getWar3id();
		empty.interpolationType = InterpolationType.LINEAR;
		empty.frames = new long[0];
		empty.values = new float[0][];
		assertEquals(16L, empty.getByteLength());
		final BinaryWriter emptyWriter = new BinaryWriter(16);
		empty.writeMdx(emptyWriter);
		assertEquals(16, emptyWriter.position());
		final BinaryReader emptyReader = new BinaryReader(emptyWriter.buffer);
		assertEquals("KMTA", new War3ID(emptyReader.readTag()).asStringValue());
		final MdlxFloatTimeline emptyTarget = new MdlxFloatTimeline();
		emptyTarget.readMdx(emptyReader, AnimationMap.KMTA.getWar3id());
		assertEquals(0, emptyTarget.getFrames().length);
		assertEquals(16L, emptyTarget.getByteLength());
	}

	@Test
	public void floatTimelineMdlRoundTripAssertsExactText() {
		final MdlxFloatTimeline source = new MdlxFloatTimeline();
		// readMdl 由块迭代调用，块名已由调用方消费，此处从关键帧计数开始
		source.readMdl(stream("2 {\n Linear,\n GlobalSeqId 3,\n 0: 1.0,\n 100: 2.0,\n}\n"),
				AnimationMap.KMTA.getWar3id());
		assertEquals(2, source.getFrames().length);
		assertEquals(3, source.getGlobalSequenceId());
		assertEquals(1f, scalar(source, 0), 0f);

		final MdlTokenOutputStream output = new MdlTokenOutputStream();
		source.writeMdl(output);
		assertEquals("Alpha 2 {\n\tLinear,\n\tGlobalSeqId 3,\n\t0: 1.0,\n\t100: 2.0,\n}\n",
				output.buffer.toString());

		final MdlxFloatTimeline target = new MdlxFloatTimeline();
		target.readMdl(stream(output.buffer.toString().substring("Alpha ".length())),
				AnimationMap.KMTA.getWar3id());
		assertArrayEquals(new long[] { 0L, 100L }, target.getFrames());
		assertEquals(1f, scalar(target, 0), 0f);
		assertEquals(2f, scalar(target, 1), 0f);
		assertEquals(3, target.getGlobalSequenceId());
	}

	@Test
	public void hermiteTimelineMdlRoundTripAssertsTangents() {
		final MdlxFloatArrayTimeline source = new MdlxFloatArrayTimeline(4);
		final String text = "1 {\n Hermite,\n 0: { 1 2 3 4 },\n InTan { 5 6 7 8 },\n"
				+ " OutTan { 9 10 11 12 },\n}\n";
		source.readMdl(stream(text), AnimationMap.KGRT.getWar3id());
		assertEquals(InterpolationType.HERMITE, source.getInterpolationType());
		assertEquals(-1, source.getGlobalSequenceId());
		assertArrayEquals(new float[] { 1f, 2f, 3f, 4f }, vector(source.getValues(), 0), 0f);
		assertArrayEquals(new float[] { 5f, 6f, 7f, 8f }, vector(source.getInTans(), 0), 0f);
		assertArrayEquals(new float[] { 9f, 10f, 11f, 12f }, vector(source.getOutTans(), 0), 0f);

		final MdlTokenOutputStream output = new MdlTokenOutputStream();
		source.writeMdl(output);
		assertEquals("Rotation 1 {\n\tHermite,\n\t0: { 1.0, 2.0, 3.0, 4.0 },\n"
				+ "\t\tInTan { 5.0, 6.0, 7.0, 8.0 },\n\t\tOutTan { 9.0, 10.0, 11.0, 12.0 },\n}\n",
				output.buffer.toString());

		final MdlxFloatArrayTimeline target = new MdlxFloatArrayTimeline(4);
		target.readMdl(stream(output.buffer.toString().substring("Rotation ".length())),
				AnimationMap.KGRT.getWar3id());
		assertArrayEquals(new float[] { 1f, 2f, 3f, 4f }, vector(target.getValues(), 0), 0f);
		assertArrayEquals(new float[] { 9f, 10f, 11f, 12f }, vector(target.getOutTans(), 0), 0f);
	}

	@Test
	public void unknownTimelineTagFailsWithReason() {
		final BinaryWriter writer = new BinaryWriter(16);
		writer.writeTag(War3ID.fromString("ZZZZ").getValue());
		writer.writeUInt32(1L);
		writer.writeInt32(0);
		writer.writeInt32(-1);
		final MdlxTextureAnimation animated = new MdlxTextureAnimation();
		try {
			animated.readTimelines(new BinaryReader(writer.buffer), 16);
			fail("IllegalStateException expected");
		}
		catch (final IllegalStateException error) {
			assertEquals("Unknown node tag: ZZZZ", error.getMessage());
		}
		assertEquals(0, animated.getTimelines().size());
	}
}
