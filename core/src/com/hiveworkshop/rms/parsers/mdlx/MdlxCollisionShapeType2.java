package com.hiveworkshop.rms.parsers.mdlx;
import static com.hiveworkshop.rms.parsers.mdlx.MdlxCollisionShape.*;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenInputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenOutputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlUtils;
import com.hiveworkshop.rms.util.BinaryReader;
import com.hiveworkshop.rms.util.BinaryWriter;

	public enum MdlxCollisionShapeType2 {
		BOX,
		PLANE,
		SPHERE,
		CYLINDER;

		private static final MdlxCollisionShapeType2[] VALUES = values();

		 final boolean boundsRadius;

		MdlxCollisionShapeType2() {
			this.boundsRadius = false;
		}

		MdlxCollisionShapeType2(final boolean boundsRadius) {
			this.boundsRadius = boundsRadius;
		}

		public boolean isBoundsRadius() {
			return this.boundsRadius;
		}

		public static MdlxCollisionShapeType2 from(final int index) {
			return VALUES[index];
		}
	}
