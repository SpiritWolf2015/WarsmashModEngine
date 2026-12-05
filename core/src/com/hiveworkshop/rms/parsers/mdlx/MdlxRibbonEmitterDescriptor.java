package com.hiveworkshop.rms.parsers.mdlx;

public class MdlxRibbonEmitterDescriptor implements MdlxBlockDescriptor<MdlxRibbonEmitter> {
	@Override
	public MdlxRibbonEmitter create() {
		return new MdlxRibbonEmitter();
	}
}
