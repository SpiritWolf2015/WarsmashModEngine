package com.hiveworkshop.rms.parsers.mdlx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etheller.warsmash.util.War3ID;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenOutputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlUtils;
import com.hiveworkshop.rms.parsers.mdlx.timeline.MdlxFloatTimeline;
import com.hiveworkshop.rms.util.BinaryReader;
import com.hiveworkshop.rms.util.BinaryWriter;

import org.junit.jupiter.api.Test;

/** 职责：用内存字节缓冲与写出流验证泛型对象头部标志、时间线分派与字段往返。 */
public class MdlxGenericObjectContractTest {

	private static MdlxFloatTimeline timeline(final String tag) {
		final MdlxFloatTimeline timeline = new MdlxFloatTimeline();
		timeline.name = War3ID.fromString(tag);
		timeline.frames = new long[0];
		timeline.interpolationType = InterpolationType.DONT_INTERP;
		return timeline;
	}

	@Test
	public void headerWritesObjectIdParentAndEveryFlag() {
		final FixedMdlxGenericObject object = new FixedMdlxGenericObject(0);
		object.setObjectId(7);
		object.setParentId(3);
		object.setFlags(0x40 | 0x20 | 0x10 | 0x8 | 0x80 | 0x4 | 0x1 | 0x2);
		final MdlTokenOutputStream stream = new MdlTokenOutputStream();
		object.writeGenericHeader(stream);
		final String text = stream.buffer.toString();
		assertTrue(text.contains(MdlUtils.TOKEN_OBJECTID));
		assertTrue(text.contains("Parent"));
		assertTrue(text.contains(MdlUtils.TOKEN_BILLBOARDED_LOCK_Z));
		assertTrue(text.contains(MdlUtils.TOKEN_BILLBOARDED_LOCK_Y));
		assertTrue(text.contains(MdlUtils.TOKEN_BILLBOARDED_LOCK_X));
		assertTrue(text.contains(MdlUtils.TOKEN_BILLBOARDED));
		assertTrue(text.contains(MdlUtils.TOKEN_CAMERA_ANCHORED));
		assertTrue(text.contains(MdlUtils.TOKEN_DONT_INHERIT + " { " + MdlUtils.TOKEN_ROTATION + " }"));
		assertTrue(text.contains(MdlUtils.TOKEN_DONT_INHERIT + " { " + MdlUtils.TOKEN_TRANSLATION + " }"));
		assertTrue(text.contains(MdlUtils.TOKEN_DONT_INHERIT + " { " + MdlUtils.TOKEN_SCALING + " }"));
	}

	@Test
	public void headerSkipsAbsentParentAndFlags() {
		final FixedMdlxGenericObject object = new FixedMdlxGenericObject(0);
		final MdlTokenOutputStream stream = new MdlTokenOutputStream();
		object.writeGenericHeader(stream);
		assertTrue(stream.buffer.toString().contains(MdlUtils.TOKEN_OBJECTID));
		assertFalse(stream.buffer.toString().contains("Parent"));
		assertFalse(stream.buffer.toString().contains(MdlUtils.TOKEN_BILLBOARDED));
	}

	@Test
	public void genericTimelinesAreSelectedByAnimationTag() {
		final FixedMdlxGenericObject object = new FixedMdlxGenericObject(0);
		assertTrue(object.isGeneric(timeline("KGTR")));
		assertTrue(object.isGeneric(timeline("KGRT")));
		assertTrue(object.isGeneric(timeline("KGSC")));
		assertFalse(object.isGeneric(timeline("KATV")));
		assertEquals(96, object.getGenericByteLength(800));
		assertEquals(96, object.getByteLength(800));
		object.timelines.add(timeline("KGTR"));
		assertEquals(112, object.getGenericByteLength(800));
		assertEquals(112, object.getByteLength(800));
		object.timelines.add(timeline("KATV"));
		assertEquals(112, object.getGenericByteLength(800));
		assertEquals(128, object.getByteLength(800));
	}

	@Test
	public void binaryHeaderRoundTripsFixedFields() {
		final BinaryWriter writer = new BinaryWriter(96);
		writer.writeUInt32(96);
		writer.writeWithNulls("Bone", 80);
		writer.writeInt32(11);
		writer.writeInt32(12);
		writer.writeInt32(13);
		final FixedMdlxGenericObject object = new FixedMdlxGenericObject(0);
		object.readMdx(new BinaryReader(writer.buffer), 800);
		assertEquals("Bone", object.getName());
		assertEquals(11, object.getObjectId());
		assertEquals(12, object.getParentId());
		assertEquals(13, object.getFlags());
		object.setName("Helper");
		assertEquals("Helper", object.getName());
		assertEquals(96, object.getGenericByteLength(800));
	}

	@Test
	public void genericTimelinesAreWrittenThroughTheOutputStream() {
		final FixedMdlxGenericObject object = new FixedMdlxGenericObject(0);
		object.timelines.add(timeline("KGTR"));
		final MdlTokenOutputStream stream = new MdlTokenOutputStream();
		object.writeGenericTimelines(stream);
		assertTrue(stream.buffer.toString().contains("0 {"));
	}
}
