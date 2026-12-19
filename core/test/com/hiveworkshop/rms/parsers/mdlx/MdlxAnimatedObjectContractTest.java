package com.hiveworkshop.rms.parsers.mdlx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etheller.warsmash.util.War3ID;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenOutputStream;
import com.hiveworkshop.rms.parsers.mdlx.timeline.MdlxFloatTimeline;
import com.hiveworkshop.rms.util.BinaryWriter;

import org.junit.jupiter.api.Test;

/** 职责：验证动画对象时间线的写出、查询、字节长度与缓存分派。 */
public class MdlxAnimatedObjectContractTest {

	private static MdlxFloatTimeline timeline(final String tag) {
		final MdlxFloatTimeline timeline = new MdlxFloatTimeline();
		timeline.name = War3ID.fromString(tag);
		timeline.frames = new long[0];
		timeline.values = new float[0][];
		timeline.interpolationType = InterpolationType.DONT_INTERP;
		return timeline;
	}

	@Test
	public void byteLengthAddsEveryTimeline() {
		final FixedMdlxGenericObject object = new FixedMdlxGenericObject(0);
		assertEquals(96, object.getByteLength(800));
		object.timelines.add(timeline("KGTR"));
		assertEquals(112, object.getByteLength(800));
		object.timelines.add(timeline("KATV"));
		assertEquals(128, object.getByteLength(800));
	}

	@Test
	public void writeTimelinesWritesOneHeaderPerTimeline() {
		final FixedMdlxGenericObject object = new FixedMdlxGenericObject(0);
		object.timelines.add(timeline("KGTR"));
		object.timelines.add(timeline("KATV"));
		final BinaryWriter writer = new BinaryWriter(64);
		object.writeTimelines(writer);
		assertEquals(32, writer.position());
	}

	@Test
	public void writeTimelineSelectsAMatchingTag() {
		final FixedMdlxGenericObject object = new FixedMdlxGenericObject(0);
		final MdlTokenOutputStream stream = new MdlTokenOutputStream();
		assertFalse(object.writeTimeline(stream, AnimationMap.KGTR));
		assertEquals(0, stream.buffer.length());
		object.timelines.add(timeline("KGTR"));
		assertTrue(object.writeTimeline(stream, AnimationMap.KGTR));
		assertTrue(stream.buffer.toString().contains("0 {"));
		assertFalse(object.writeTimeline(stream, AnimationMap.KGRT));
	}

	@Test
	public void genericTimelinesAreWrittenForDeclaredTags() {
		final FixedMdlxGenericObject object = new FixedMdlxGenericObject(0);
		object.timelines.add(timeline("KGRT"));
		final MdlTokenOutputStream stream = new MdlTokenOutputStream();
		object.writeGenericTimelines(stream);
		assertTrue(stream.buffer.toString().contains("0 {"));
	}
}
