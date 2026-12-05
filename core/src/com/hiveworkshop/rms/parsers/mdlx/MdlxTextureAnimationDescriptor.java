package com.hiveworkshop.rms.parsers.mdlx;

public class MdlxTextureAnimationDescriptor implements MdlxBlockDescriptor<MdlxTextureAnimation> {
	@Override
	public MdlxTextureAnimation create() {
		return new MdlxTextureAnimation();
	}
}
