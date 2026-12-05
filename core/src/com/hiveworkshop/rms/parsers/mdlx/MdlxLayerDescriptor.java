package com.hiveworkshop.rms.parsers.mdlx;

public class MdlxLayerDescriptor implements MdlxBlockDescriptor<MdlxLayer> {
	@Override
	public MdlxLayer create() {
		return new MdlxLayer();
	}
}
