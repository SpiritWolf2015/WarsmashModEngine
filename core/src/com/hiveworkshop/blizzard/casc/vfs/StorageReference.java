package com.hiveworkshop.blizzard.casc.vfs;

import com.hiveworkshop.blizzard.casc.Key;

/** 对 CASC 存储中某个文件的引用。
 */
public class StorageReference {
	/** 该块的逻辑偏移。
	 */
	private long offset = 0;

	/** 该块的逻辑大小。
	 */
	private long size = 0;

	/** 块的编码键。
	 */
	private Key encodingKey = null;

	/** 已存储数据的物理大小。
	 */
	private long physicalSize = 0;

	/** 全部解压数据块的总大小。
	 */
	private long actualSize = 0;

	public StorageReference(final long offset, final long size, final Key encodingKey, final int physicalSize,
			final int actualSize) {
		this.offset = offset;
		this.size = size;
		this.encodingKey = encodingKey;
		this.physicalSize = physicalSize;
		this.actualSize = actualSize;
	}

	@Override
	public String toString() {
		final StringBuilder builder = new StringBuilder();
		builder.append("FileReference{encodingKey=");
		builder.append(encodingKey);
		builder.append(", offset=");
		builder.append(offset);
		builder.append(", size=");
		builder.append(size);
		builder.append(", physicalSize=");
		builder.append(physicalSize);
		builder.append(", actualSize=");
		builder.append(actualSize);
		builder.append("}");

		return builder.toString();
	}

	public long getOffset() {
		return offset;
	}

	public long getSize() {
		return size;
	}

	public Key getEncodingKey() {
		return encodingKey;
	}

	public long getPhysicalSize() {
		return physicalSize;
	}

	public long getActualSize() {
		return actualSize;
	}

}
