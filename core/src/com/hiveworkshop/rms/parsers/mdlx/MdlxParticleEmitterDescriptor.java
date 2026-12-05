package com.hiveworkshop.rms.parsers.mdlx;

public class MdlxParticleEmitterDescriptor implements MdlxBlockDescriptor<MdlxParticleEmitter> {
	@Override
	public MdlxParticleEmitter create() {
		return new MdlxParticleEmitter();
	}
}
