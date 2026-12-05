package com.hiveworkshop.rms.parsers.mdlx;
import static com.hiveworkshop.rms.parsers.mdlx.MdlxParticleEmitter2.*;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenInputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenOutputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlUtils;
import com.hiveworkshop.rms.util.BinaryReader;
import com.hiveworkshop.rms.util.BinaryWriter;

	public enum MdlxParticleEmitter2FilterMode2 {
		BLEND("Blend"),
		ADDITIVE("Additive"),
		MODULATE("Modulate"),
		MODULATE2X("Modulate2x"),
		ALPHAKEY("AlphaKey");

		String token;

		MdlxParticleEmitter2FilterMode2(final String token) {
			this.token = token;
		}

		public static MdlxParticleEmitter2FilterMode2 fromId(final int id) {
			return values()[id];
		}

		public static int nameToId(final String name) {
			for (final MdlxParticleEmitter2FilterMode2 mode : values()) {
				if (mode.token.equals(name)) {
					return mode.ordinal();
				}
			}
			return -1;
		}

		@Override
		public String toString() {
			return this.token;
		}
	}
