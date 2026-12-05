package com.hiveworkshop.rms.parsers.mdlx;

public class MdlxCameraDescriptor implements MdlxBlockDescriptor<MdlxCamera> {
	@Override
	public MdlxCamera create() {
		return new MdlxCamera();
	}
}
