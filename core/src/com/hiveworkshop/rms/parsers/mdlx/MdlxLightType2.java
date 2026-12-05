package com.hiveworkshop.rms.parsers.mdlx;
import static com.hiveworkshop.rms.parsers.mdlx.MdlxLight.*;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenInputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenOutputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlUtils;
import com.hiveworkshop.rms.util.BinaryReader;
import com.hiveworkshop.rms.util.BinaryWriter;

	public enum MdlxLightType2 {
		OMNIDIRECTIONAL("Omnidirectional"),
		DIRECTIONAL("Directional"),
		AMBIENT("Ambient");

		String token;

		MdlxLightType2(final String token) {
			this.token = token;
		}

		public static MdlxLightType2 fromId(final int id) {
			return values()[id];
		}

		@Override
		public String toString() {
			return this.token;
		}
	}
