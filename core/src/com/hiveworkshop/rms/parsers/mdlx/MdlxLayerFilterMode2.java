package com.hiveworkshop.rms.parsers.mdlx;
import static com.hiveworkshop.rms.parsers.mdlx.MdlxLayer.*;
import java.util.Iterator;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenInputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenOutputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlUtils;
import com.hiveworkshop.rms.util.BinaryReader;
import com.hiveworkshop.rms.util.BinaryWriter;

	public enum MdlxLayerFilterMode2 {
		NONE("None"),
		TRANSPARENT("Transparent"),
		BLEND("Blend"),
		ADDITIVE("Additive"),
		ADDALPHA("AddAlpha"),
		MODULATE("Modulate"),
		MODULATE2X("Modulate2x");

		String token;

		MdlxLayerFilterMode2(final String token) {
			this.token = token;
		}

		public static MdlxLayerFilterMode2 fromId(final int id) {
			return values()[id];
		}

		public static int nameToId(final String name) {
			for (final MdlxLayerFilterMode2 mode : values()) {
				if (mode.token.equals(name)) {
					return mode.ordinal();
				}
			}
			return -1;
		}

		public static MdlxLayerFilterMode2 nameToFilter(final String name) {
			for (final MdlxLayerFilterMode2 mode : values()) {
				if (mode.token.equals(name)) {
					return mode;
				}
			}
			return null;
		}

		@Override
		public String toString() {
			return this.token;
		}
	}
