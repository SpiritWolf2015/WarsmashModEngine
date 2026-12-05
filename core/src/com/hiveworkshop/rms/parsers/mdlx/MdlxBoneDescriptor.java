package com.hiveworkshop.rms.parsers.mdlx;

public class MdlxBoneDescriptor implements MdlxBlockDescriptor<MdlxBone> {
	@Override
	public MdlxBone create() {
		return new MdlxBone();
	}
}
