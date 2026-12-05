package com.hiveworkshop.rms.parsers.mdlx;

public class MdlxGeosetDescriptor implements MdlxBlockDescriptor<MdlxGeoset> {
	@Override
	public MdlxGeoset create() {
		return new MdlxGeoset();
	}
}
