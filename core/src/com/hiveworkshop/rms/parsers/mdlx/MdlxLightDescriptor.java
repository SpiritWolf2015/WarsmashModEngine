package com.hiveworkshop.rms.parsers.mdlx;

public class MdlxLightDescriptor implements MdlxBlockDescriptor<MdlxLight> {
	@Override
	public MdlxLight create() {
		return new MdlxLight();
	}
}
