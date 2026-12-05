package com.hiveworkshop.rms.parsers.mdlx;

public class MdlxParticleEmitter2Descriptor implements MdlxBlockDescriptor<MdlxParticleEmitter2> {
	@Override
	public MdlxParticleEmitter2 create() {
		return new MdlxParticleEmitter2();
	}
}
