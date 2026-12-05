package com.hiveworkshop.rms.parsers.mdlx;
import static com.hiveworkshop.rms.parsers.mdlx.MdlxTexture.*;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenInputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenOutputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlUtils;
import com.hiveworkshop.rms.util.BinaryReader;
import com.hiveworkshop.rms.util.BinaryWriter;

	public enum MdlxTextureWrapMode {
		REPEAT_BOTH(false, false), WRAP_WIDTH(true, false), WRAP_HEIGHT(false, true), WRAP_BOTH(true, true);

		private final boolean wrapWidth;
		private final boolean wrapHeight;

		public static MdlxTextureWrapMode fromId(final int id) {
			return values()[id];
		}

		private MdlxTextureWrapMode(final boolean wrapWidth, final boolean wrapHeight) {
			this.wrapWidth = wrapWidth;
			this.wrapHeight = wrapHeight;
		}

		public boolean isWrapWidth() {
			return this.wrapWidth;
		}

		public boolean isWrapHeight() {
			return this.wrapHeight;
		}
	}
