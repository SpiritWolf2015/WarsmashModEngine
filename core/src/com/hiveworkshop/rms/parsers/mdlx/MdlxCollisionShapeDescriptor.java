package com.hiveworkshop.rms.parsers.mdlx;

public class MdlxCollisionShapeDescriptor implements MdlxBlockDescriptor<MdlxCollisionShape> {
	@Override
	public MdlxCollisionShape create() {
		return new MdlxCollisionShape();
	}
}
