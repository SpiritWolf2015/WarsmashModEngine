package com.hiveworkshop.rms.parsers.mdlx;

public class MdlxFaceEffectDescriptor implements MdlxBlockDescriptor<MdlxFaceEffect> {
	@Override
	public MdlxFaceEffect create() {
		return new MdlxFaceEffect();
	}
}
