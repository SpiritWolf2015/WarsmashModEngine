package com.hiveworkshop.rms.parsers.mdlx;

public class MdlxParticleEmitterPopcornDescriptor implements MdlxBlockDescriptor<MdlxParticleEmitterPopcorn> {
	@Override
	public MdlxParticleEmitterPopcorn create() {
		return new MdlxParticleEmitterPopcorn();
	}
}
