package com.hiveworkshop.rms.parsers.mdlx;

import com.hiveworkshop.rms.parsers.mdlx.timeline.MdlxFloatArrayTimeline;
import com.hiveworkshop.rms.parsers.mdlx.timeline.MdlxFloatTimeline;
import com.hiveworkshop.rms.parsers.mdlx.timeline.MdlxTimeline;
import com.hiveworkshop.rms.parsers.mdlx.timeline.MdlxUInt32Timeline;

public class MdlxFloatArrayTimeline3Descriptor implements MdlxTimelineDescriptor {
	@Override
	public MdlxTimeline<?> createTimeline() {
		return new MdlxFloatArrayTimeline(3);
	}
}
