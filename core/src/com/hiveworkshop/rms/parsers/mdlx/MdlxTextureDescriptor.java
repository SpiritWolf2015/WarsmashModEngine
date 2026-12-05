package com.hiveworkshop.rms.parsers.mdlx;

public class MdlxTextureDescriptor implements MdlxBlockDescriptor<MdlxTexture> {
	@Override
	public MdlxTexture create() {
		return new MdlxTexture();
	}
}
