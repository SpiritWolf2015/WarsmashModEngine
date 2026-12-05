package com.etheller.warsmash.viewer5.handlers.w3x;

import java.util.Comparator;
import java.util.EnumSet;

public class SecondaryTagSequenceComparator implements Comparator<IndexedSequence> {
    private final StandSequenceComparator standSequenceComparator;
    private EnumSet<SecondaryTag> ignoredTags;

    public SecondaryTagSequenceComparator(StandSequenceComparator standSequenceComparator) {
        this.standSequenceComparator = standSequenceComparator;
    }

    public SecondaryTagSequenceComparator reset(EnumSet<SecondaryTag> ignoredTags) {
        this.ignoredTags = ignoredTags;
        return this;
    }

    @Override
    public int compare(final IndexedSequence a, final IndexedSequence b) {
        EnumSet<SecondaryTag> secondaryTagsA = a.sequence.getSecondaryTags();
        EnumSet<SecondaryTag> secondaryTagsB = b.sequence.getSecondaryTags();
        int secondaryTagsAOrdinal = getTagsOrdinal(secondaryTagsA, ignoredTags);
        int secondaryTagsBOrdinal = getTagsOrdinal(secondaryTagsB, ignoredTags);
        if (secondaryTagsAOrdinal != secondaryTagsBOrdinal) {
            return secondaryTagsBOrdinal - secondaryTagsAOrdinal;
        }
        return standSequenceComparator.compare(a, b);
    }

    public static int getTagsOrdinal(EnumSet<SecondaryTag> secondaryTagsA, EnumSet<SecondaryTag> ignoredTags) {
        int secondaryTagsBOrdinal = Integer.MAX_VALUE;
        for (SecondaryTag secondaryTag : secondaryTagsA) {
            if (secondaryTag.ordinal() < secondaryTagsBOrdinal && !ignoredTags.contains(secondaryTag)) {
                secondaryTagsBOrdinal = secondaryTag.ordinal();
            }
        }
        return secondaryTagsBOrdinal;
    }

}
