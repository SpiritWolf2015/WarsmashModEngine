package com.hiveworkshop.rms.parsers.mdlx;

public class MdlxSequenceDescriptor implements MdlxBlockDescriptor<MdlxSequence> {
	@Override
	public MdlxSequence create() {
		return new MdlxSequence();
	}
}
