package com.hiveworkshop.rms.parsers.mdlx;

public class MdlxGeosetAnimationDescriptor implements MdlxBlockDescriptor<MdlxGeosetAnimation> {
	@Override
	public MdlxGeosetAnimation create() {
		return new MdlxGeosetAnimation();
	}
}
