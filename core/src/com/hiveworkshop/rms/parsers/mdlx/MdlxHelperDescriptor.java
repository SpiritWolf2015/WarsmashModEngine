package com.hiveworkshop.rms.parsers.mdlx;

public class MdlxHelperDescriptor implements MdlxBlockDescriptor<MdlxHelper> {
	@Override
	public MdlxHelper create() {
		return new MdlxHelper();
	}
}
