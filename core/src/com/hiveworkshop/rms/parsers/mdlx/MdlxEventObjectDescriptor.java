package com.hiveworkshop.rms.parsers.mdlx;

public class MdlxEventObjectDescriptor implements MdlxBlockDescriptor<MdlxEventObject> {
	@Override
	public MdlxEventObject create() {
		return new MdlxEventObject();
	}
}
