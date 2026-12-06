package com.hiveworkshop.rms.parsers.mdlx;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.etheller.warsmash.util.War3ID;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenInputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenOutputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlUtils;
import com.hiveworkshop.rms.parsers.mdlx.timeline.MdlxTimeline;
import com.hiveworkshop.rms.util.BinaryReader;
import com.hiveworkshop.rms.util.BinaryWriter;

/** 基于 Chananya Freiman 的成果。
 */
public abstract class MdlxAnimatedObject implements MdlxChunk, MdlxBlock {
	public final List<MdlxTimeline<?>> timelines = new ArrayList<>();

	public void readTimelines(final BinaryReader reader, long size) {
		while (size > 0) {
			final War3ID name = new War3ID(reader.readTag());
			final AnimationMap animationMap = AnimationMap.ID_TO_TAG.get(name);
			if (animationMap == null) {
				throw new IllegalStateException("Unknown node tag: " + name);
			}
			final MdlxTimeline<?> timeline = animationMap.getImplementation().createTimeline();

			timeline.readMdx(reader, name);

			size -= timeline.getByteLength();

			this.timelines.add(timeline);
		}
	}

	public void writeTimelines(final BinaryWriter writer) {
		for (final MdlxTimeline<?> timeline : this.timelines) {
			timeline.writeMdx(writer);
		}
	}

	public Iterator<String> readAnimatedBlock(final MdlTokenInputStream stream) {
		return new TransformedAnimatedBlockIterator(stream.readBlock().iterator());
	}

	public void readTimeline(final MdlTokenInputStream stream, final AnimationMap name) {
		final MdlxTimeline<?> timeline = name.getImplementation().createTimeline();

		timeline.readMdl(stream, name.getWar3id());

		this.timelines.add(timeline);
	}

	public boolean writeTimeline(final MdlTokenOutputStream stream, final AnimationMap name) {
		for (final MdlxTimeline<?> timeline : this.timelines) {
			if (timeline.name.equals(name.getWar3id())) {
				timeline.writeMdl(stream);
				return true;
			}
		}
		return false;
	}

	@Override
	public long getByteLength(final int version) {
		long size = 0;
		for (final MdlxTimeline<?> timeline : this.timelines) {
			size += timeline.getByteLength();
		}
		return size;
	}

	public List<MdlxTimeline<?>> getTimelines() {
		return this.timelines;
	}

	/** 待办：这段代码在字符串拼接时隐式使用 StringBuilder，应升级以提升性能。@author micro
	 */

}
