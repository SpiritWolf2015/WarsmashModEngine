package com.hiveworkshop.rms.parsers.mdlx;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenOutputStream;
import com.hiveworkshop.rms.util.BinaryReader;
import com.hiveworkshop.rms.util.BinaryWriter;

import org.junit.jupiter.api.Test;

/** 职责：用内存字节数组验证 MDX 解析器子集的读写往返与 MDL 输出的等价类。 */
public class MdlxBinaryRoundTripTest {

	@Test
	public void extentRoundTripsThroughMemoryBuffer() {
		final MdlxExtent source = new MdlxExtent();
		source.setBoundsRadius(12.5f);
		source.setMin(new float[] { -1f, -2f, -3f });
		source.setMax(new float[] { 4f, 5f, 6f });
		final BinaryWriter writer = new BinaryWriter(28);
		source.writeMdx(writer);

		final MdlxExtent target = new MdlxExtent();
		target.readMdx(new BinaryReader(writer.buffer));
		assertEquals(12.5f, target.getBoundsRadius(), 0f);
		assertArrayEquals(source.getMin(), target.getMin(), 0f);
		assertArrayEquals(source.getMax(), target.getMax(), 0f);
		assertEquals(28, writer.position());
	}

	@Test
	public void sequenceRoundTripsThroughMemoryBuffer() {
		final MdlxSequence source = new MdlxSequence();
		source.name = "Stand";
		source.interval[0] = 100L;
		source.interval[1] = 500L;
		source.moveSpeed = 270f;
		source.flags = 1;
		source.rarity = 0.25f;
		source.syncPoint = 333L;
		source.extent.setBoundsRadius(4f);
		final BinaryWriter writer = new BinaryWriter(132);
		source.writeMdx(writer, 800);

		final MdlxSequence target = new MdlxSequence();
		target.readMdx(new BinaryReader(writer.buffer), 800);
		assertEquals("Stand", target.getName());
		assertArrayEquals(source.getInterval(), target.getInterval());
		assertEquals(270f, target.getMoveSpeed(), 0f);
		assertEquals(1, target.getFlags());
		assertEquals(0.25f, target.getRarity(), 0f);
		assertEquals(333L, target.getSyncPoint());
		assertEquals(4f, target.extent.getBoundsRadius(), 0f);
		assertEquals(132, writer.position());
	}

	@Test
	public void extentWritesMdlOnlyForNonZeroComponents() {
		final MdlxExtent zero = new MdlxExtent();
		final MdlTokenOutputStream emptyStream = new MdlTokenOutputStream();
		zero.writeMdl(emptyStream);
		assertEquals("", emptyStream.buffer.toString());

		final MdlxExtent extent = new MdlxExtent();
		extent.min = new float[] { -1f, 0f, 0f };
		extent.max = new float[] { 0f, 2f, 0f };
		extent.boundsRadius = 3f;
		final MdlTokenOutputStream stream = new MdlTokenOutputStream();
		extent.writeMdl(stream);
		final String text = stream.buffer.toString();
		assertTrue(text.contains("MinimumExtent"));
		assertTrue(text.contains("MaximumExtent"));
		assertTrue(text.contains("BoundsRadius"));
	}

	@Test
	public void sequenceWritesMdlBlockForNonDefaultValues() {
		final MdlxSequence sequence = new MdlxSequence();
		sequence.name = "Walk";
		sequence.interval[1] = 900L;
		sequence.flags = 1;
		sequence.moveSpeed = 100f;
		sequence.rarity = 1f;
		sequence.extent.setBoundsRadius(5f);
		final MdlTokenOutputStream stream = new MdlTokenOutputStream();
		sequence.writeMdl(stream, 800);
		final String text = stream.buffer.toString();
		assertTrue(text.contains("Anim \"Walk\""));
		assertTrue(text.contains("Interval"));
		assertTrue(text.contains("NonLooping"));
		assertTrue(text.contains("MoveSpeed"));
		assertTrue(text.contains("Rarity"));
		assertTrue(text.contains("BoundsRadius"));
		assertTrue(text.contains("}"));
	}
}
