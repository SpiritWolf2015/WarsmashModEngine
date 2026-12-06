package com.hiveworkshop.blizzard.casc.storage;

import com.hiveworkshop.blizzard.casc.Key;

public class IndexEntry {
	/** 索引编码键。
	 */
	private final Key key;

	/** 存储容器的逻辑偏移。
	 */
	private final long dataOffset;

	/** 存储容器的大小。
	 */
	private final long fileSize;

	public IndexEntry(final byte[] key, final long dataOffset, final long fileSize) {
		this.key = new Key(key);
		this.dataOffset = dataOffset;
		this.fileSize = fileSize;
	}

	@Override
	public String toString() {
		final StringBuilder builder = new StringBuilder();
		builder.append("IndexEntry{key=");
		builder.append(key);
		builder.append(", dataOffset=");
		builder.append(dataOffset);
		builder.append(", fileSize=");
		builder.append(fileSize);
		builder.append("}");

		return builder.toString();
	}

	public long getDataOffset() {
		return dataOffset;
	}

	public long getFileSize() {
		return fileSize;
	}

	public String getKeyString() {
		return key.toString();
	}

	public Key getKey() {
		return key;
	}

	public int compareKey(final Key otherKey) {
		return otherKey.compareTo(key);
	}
}
