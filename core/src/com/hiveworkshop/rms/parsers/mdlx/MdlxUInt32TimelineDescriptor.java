package com.hiveworkshop.rms.parsers.mdlx;

import com.hiveworkshop.rms.parsers.mdlx.timeline.MdlxFloatArrayTimeline;
import com.hiveworkshop.rms.parsers.mdlx.timeline.MdlxFloatTimeline;
import com.hiveworkshop.rms.parsers.mdlx.timeline.MdlxTimeline;
import com.hiveworkshop.rms.parsers.mdlx.timeline.MdlxUInt32Timeline;

public class MdlxUInt32TimelineDescriptor implements MdlxTimelineDescriptor {
	@Override
	public MdlxTimeline<?> createTimeline() {
		return new MdlxUInt32Timeline();
	}
}
