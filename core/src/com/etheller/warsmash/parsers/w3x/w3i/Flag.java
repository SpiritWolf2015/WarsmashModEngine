package com.etheller.warsmash.parsers.w3x.w3i;
import static com.etheller.warsmash.parsers.w3x.w3i.Force.*;

import java.io.IOException;
import com.etheller.warsmash.util.ParseUtils;
import com.google.common.io.LittleEndianDataInputStream;
import com.google.common.io.LittleEndianDataOutputStream;

	public  final class Flag {
		public static final int ALLIED = 0x0001;
		public static final int ALLIED_VICTORY = 0x0002;
		public static final int SHARE_VISION = 0x0008;
		public static final int SHARE_UNIT_CONTROL = 0x0010;
		public static final int SHARE_ADV_UNIT_CONTROL = 0x0020;
	}
