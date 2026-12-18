package com.etheller.warsmash.viewer5.handlers.mdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;

import com.etheller.warsmash.viewer5.handlers.w3x.PrimaryTag;
import com.etheller.warsmash.viewer5.handlers.w3x.SecondaryTag;
import com.hiveworkshop.rms.parsers.mdlx.MdlxSequence;

import org.junit.jupiter.api.Test;

/** 职责：用内存 MdlxSequence 验证动画序列的标签分派、字段访问器与包围盒计算。 */
public class SequenceContractTest {

	private static Sequence sequence(final String name, final float rarity) {
		final MdlxSequence source = new MdlxSequence();
		source.name = name;
		source.rarity = rarity;
		source.interval = new long[] { 100L, 300L };
		source.moveSpeed = 260f;
		source.flags = 3;
		source.syncPoint = 150L;
		source.extent.setMin(new float[] { -10f, -20f, -30f });
		source.extent.setMax(new float[] { 10f, 20f, 30f });
		source.extent.setBoundsRadius(0f);
		return new Sequence(source);
	}

	@Test
	public void gettersExposeMdlxSequenceFields() {
		final Sequence sequence = sequence("ATTACK READY", 0.5f);
		assertEquals("ATTACK READY", sequence.getName());
		assertEquals(100L, sequence.getInterval()[0]);
		assertEquals(300L, sequence.getInterval()[1]);
		assertEquals(260f, sequence.getMoveSpeed(), 0.0001f);
		assertEquals(3, sequence.getFlags());
		assertEquals(0.5f, sequence.getRarity(), 0.0001f);
		assertEquals(150L, sequence.getSyncPoint());
		assertEquals(-10f, sequence.getExtent().getMin()[0], 0.0001f);
		assertEquals(0f, sequence.getBounds().x, 0.0001f);
		assertEquals(0f, sequence.getBounds().y, 0.0001f);
		assertEquals(0f, sequence.getBounds().z, 0.0001f);
		assertEquals(30f, sequence.getBounds().r, 0.0001f);
	}

	@Test
	public void populateTagsSplitsPrimaryAndSecondaryTokens() {
		assertTrue(sequence("ATTACK READY", 0f).getPrimaryTags().contains(PrimaryTag.ATTACK));
		assertTrue(sequence("ATTACK READY", 0f).getSecondaryTags().contains(SecondaryTag.READY));
		assertTrue(sequence("BIRTH,FIRST", 0f).getPrimaryTags().contains(PrimaryTag.BIRTH));
		assertTrue(sequence("BIRTH,FIRST", 0f).getSecondaryTags().contains(SecondaryTag.FIRST));
		assertTrue(sequence("Stand Ready", 0f).getPrimaryTags().contains(PrimaryTag.STAND));
		assertTrue(sequence("Stand Ready", 0f).getSecondaryTags().contains(SecondaryTag.READY));
		assertTrue(sequence("Unknown Ready", 0f).getPrimaryTags().isEmpty());
		assertTrue(sequence("Unknown Ready", 0f).getSecondaryTags().isEmpty());
	}

	@Test
	public void staticTagHelpersHandleEmptySets() {
		final EnumSet<PrimaryTag> primaries = EnumSet.of(PrimaryTag.ATTACK);
		final EnumSet<SecondaryTag> secondaries = EnumSet.of(SecondaryTag.READY, SecondaryTag.SPELL);
		Sequence.populateTags(primaries, secondaries, "BIRTH WORK");
		assertTrue(primaries.contains(PrimaryTag.BIRTH));
		assertTrue(secondaries.contains(SecondaryTag.WORK));
		assertEquals(1, primaries.size());
		assertEquals(1, secondaries.size());
		assertSame(PrimaryTag.ATTACK, Sequence.any(EnumSet.of(PrimaryTag.ATTACK)));
		assertNull(Sequence.any(EnumSet.noneOf(PrimaryTag.class)));
		assertSame(SecondaryTag.SPELL, Sequence.anySecondary(EnumSet.of(SecondaryTag.SPELL)));
		assertNull(Sequence.anySecondary(EnumSet.noneOf(SecondaryTag.class)));
	}

	@Test
	public void staticTagHelpersStopAtUnknownToken() {
		final EnumSet<PrimaryTag> primaries = EnumSet.noneOf(PrimaryTag.class);
		final EnumSet<SecondaryTag> secondaries = EnumSet.noneOf(SecondaryTag.class);
		Sequence.populateTags(primaries, secondaries, "ATTACK unknown READY");
		assertEquals(1, primaries.size());
		assertTrue(secondaries.isEmpty());
		assertEquals(10, PrimaryTag.VALUES.length);
		assertEquals(53, SecondaryTag.VALUES.length);
	}
}
