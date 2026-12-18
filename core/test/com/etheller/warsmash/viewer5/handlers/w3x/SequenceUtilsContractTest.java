package com.etheller.warsmash.viewer5.handlers.w3x;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import com.etheller.warsmash.viewer5.handlers.mdx.Sequence;
import com.hiveworkshop.rms.parsers.mdlx.MdlxSequence;

import org.junit.jupiter.api.Test;

/** 职责：用内存动画序列验证序列过滤、选择、标签计数与比较器的确定结果。 */
public class SequenceUtilsContractTest {

	private static Sequence sequence(final String name, final float rarity) {
		final MdlxSequence source = new MdlxSequence();
		source.name = name;
		source.rarity = rarity;
		return new Sequence(source);
	}

	private static List<Sequence> sequences() {
		final List<Sequence> list = new ArrayList<>();
		list.add(sequence("Stand - 1", 0f));
		list.add(sequence("Attack", 0f));
		list.add(sequence("stand - 2", 0f));
		list.add(sequence("Stand - 3", 0f));
		return list;
	}

	@Test
	public void nameFilteringKeepsOriginalIndices() {
		final List<IndexedSequence> filtered = SequenceUtils.filterSequences("stand", sequences());
		assertEquals(3, filtered.size());
		assertEquals(0, filtered.get(0).index);
		assertEquals(2, filtered.get(1).index);
		assertEquals(3, filtered.get(2).index);
		assertEquals("Stand - 1", filtered.get(0).sequence.getName());
		assertEquals("stand - 2", filtered.get(1).sequence.getName());
		assertTrue(SequenceUtils.filterSequences("walk", sequences()).isEmpty());
	}

	@Test
	public void tagCountingAndRankingUseDeclaredOrdinals() {
		final EnumSet<SecondaryTag> goal = EnumSet.of(SecondaryTag.READY, SecondaryTag.SPELL);
		assertEquals(1, SequenceUtils.matchCount(goal, EnumSet.of(SecondaryTag.SPELL)));
		assertEquals(2, SequenceUtils.matchCount(goal, goal));
		assertEquals(0, SequenceUtils.matchCount(goal, EnumSet.of(SecondaryTag.WORK)));
		assertEquals(200054 - SecondaryTag.READY.ordinal(),
				SequenceUtils.matchRank(EnumSet.of(SecondaryTag.READY), EnumSet.of(SecondaryTag.READY)));
		assertEquals(0, SequenceUtils.matchRank(goal, EnumSet.of(SecondaryTag.WORK)));
		assertEquals((200054 - SecondaryTag.READY.ordinal()) + (200054 - SecondaryTag.SPELL.ordinal()),
				SequenceUtils.matchRank(goal, goal));
	}

	@Test
	public void selectSequenceReturnsNullForEmptyAndFixedForSingleRarityZero() {
		assertNull(SequenceUtils.selectSequence("stand", new ArrayList<>()));
		final List<Sequence> single = new ArrayList<>();
		single.add(sequence("Stand - 1", 0f));
		single.add(sequence("Attack", 0f));
		final IndexedSequence selected = SequenceUtils.selectSequence("stand", single);
		assertNotNull(selected);
		assertEquals(0, selected.index);
		assertSame(single.get(0), selected.sequence);
	}

	@Test
	public void tagBasedSelectionStaysWithinFilteredCandidates() {
		final List<Sequence> list = new ArrayList<>();
		list.add(sequence("ATTACK READY", 0f));
		list.add(sequence("ATTACK SPELL", 0f));
		list.add(sequence("BIRTH WORK", 0f));
		final IndexedSequence selected = SequenceUtils.selectSequence(PrimaryTag.ATTACK,
				EnumSet.of(SecondaryTag.READY), list, false);
		assertNotNull(selected);
		assertTrue(selected.index >= 0 && selected.index < list.size());
		assertSame(list.get(selected.index), selected.sequence);
		assertNull(SequenceUtils.selectSequence(PrimaryTag.BIRTH, EnumSet.of(SecondaryTag.READY),
				new ArrayList<>(), false));
	}

	@Test
	public void comparatorsRankRarityAndIgnoredTags() {
		final StandSequenceComparator stand = new StandSequenceComparator();
		final IndexedSequence rare = new IndexedSequence(sequence("Stand - rare", 5f), 0);
		final IndexedSequence common = new IndexedSequence(sequence("Stand - common", 1f), 1);
		assertEquals(-1, stand.compare(rare, common));
		assertEquals(1, stand.compare(common, rare));
		assertEquals(0, stand.compare(rare, rare));
		assertEquals(Integer.MAX_VALUE,
				SecondaryTagSequenceComparator.getTagsOrdinal(EnumSet.noneOf(SecondaryTag.class),
						EnumSet.noneOf(SecondaryTag.class)));
		assertEquals(SecondaryTag.READY.ordinal(),
				SecondaryTagSequenceComparator.getTagsOrdinal(EnumSet.of(SecondaryTag.SPELL, SecondaryTag.READY),
						EnumSet.of(SecondaryTag.SPELL)));
		assertEquals(SecondaryTag.SPELL.ordinal(),
				SecondaryTagSequenceComparator.getTagsOrdinal(EnumSet.of(SecondaryTag.SPELL, SecondaryTag.READY),
						EnumSet.of(SecondaryTag.READY)));
		final SecondaryTagSequenceComparator comparator = new SecondaryTagSequenceComparator(stand);
		assertNotNull(comparator.reset(EnumSet.of(SecondaryTag.READY)));
		assertEquals(0, comparator.compare(rare, rare));
	}

	@Test
	public void staticTagSetsKeepDeclaredContents() {
		assertTrue(SequenceUtils.EMPTY.isEmpty());
		assertEquals(1, SequenceUtils.READY.size());
		assertTrue(SequenceUtils.READY.contains(SecondaryTag.READY));
		assertEquals(2, SequenceUtils.SPELL_EATTREE.size());
		assertTrue(SequenceUtils.SPELL_EATTREE.contains(SecondaryTag.EATTREE));
		assertTrue(SequenceUtils.SPELL_THROW.contains(SecondaryTag.THROW));
		assertEquals(1, SequenceUtils.ALTERNATE.size());
	}
}
