package com.hiveworkshop.rms.parsers.mdlx;

public class MdlxMaterialDescriptor implements MdlxBlockDescriptor<MdlxMaterial> {
	@Override
	public MdlxMaterial create() {
		return new MdlxMaterial();
	}
}
