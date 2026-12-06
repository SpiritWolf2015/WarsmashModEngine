package com.etheller.warsmash.parsers.w3x.doo;

import java.io.IOException;

import com.etheller.warsmash.util.ParseUtils;
import com.etheller.warsmash.util.War3ID;
import com.google.common.io.LittleEndianDataInputStream;
import com.google.common.io.LittleEndianDataOutputStream;

/** 地形装饰物。这类装饰物与悬崖很像，使用地形高度并受地面高度图影响。在地图编辑器中放置后无法再以任何方式操作，实际上唯一改法是通过改动周围悬崖来移除它。 */
public class TerrainDoodad {
	private War3ID id;
	private long u1;
	private final long[] location = new long[2];

	public void load(final LittleEndianDataInputStream stream, final int version) throws IOException {
		this.id = ParseUtils.readWar3ID(stream);
		this.u1 = ParseUtils.readUInt32(stream);
		ParseUtils.readUInt32Array(stream, this.location);
	}

	public void save(final LittleEndianDataOutputStream stream, final int version) throws IOException {
		ParseUtils.writeWar3ID(stream, this.id);
		ParseUtils.writeUInt32(stream, this.u1);
		ParseUtils.writeUInt32Array(stream, this.location);
	}

	public War3ID getId() {
		return this.id;
	}

	public long getU1() {
		return this.u1;
	}

	public long[] getLocation() {
		return this.location;
	}

	public void setId(final War3ID id) {
		this.id = id;
	}

	public void setU1(final long u1) {
		this.u1 = u1;
	}
}
