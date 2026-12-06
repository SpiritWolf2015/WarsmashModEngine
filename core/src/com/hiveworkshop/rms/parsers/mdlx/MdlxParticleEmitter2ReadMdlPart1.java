package com.hiveworkshop.rms.parsers.mdlx;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenInputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenOutputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlUtils;
import com.hiveworkshop.rms.util.BinaryReader;
import com.hiveworkshop.rms.util.BinaryWriter;

public class MdlxParticleEmitter2ReadMdlPart1 {
	public MdlTokenInputStream stream;
	public final MdlxParticleEmitter2 outer;
	public MdlxParticleEmitter2ReadMdlPart1(final MdlxParticleEmitter2 outer, final MdlTokenInputStream stream) {
		this.outer = outer;
		this.stream = stream;

	}

	public void run() {
 // {
										for (int i = 0; i < 3; i++) {
											stream.read(); // Color
											stream.readColor(this.outer.segmentColors[i]);
										}
										stream.read();
	}
}
