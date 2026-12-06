package com.hiveworkshop.blizzard.casc;

import java.util.Map;

/** 对从配置文件中提取出的文件的引用。
 */
public class StorageReference {
	/** 配置文件中 sizes 映射项的后缀。
	 */
	private static final String SIZES_SUFFIX = "-size";

	private final long storedSize;
	private final long size;
	private final Key encodingKey;
	private final Key contentKey;

	/** 从配置文件解码存储引用。@param name 为引用名称，@param configuration 为配置文件内容的映射。
	 */
	public StorageReference(final String name, final Map<String, String> configuration) {
		final String keys = configuration.get(name);
		if (keys == null) {
			throw new IllegalArgumentException("name does not exist in configuration");
		}
		final String sizes = configuration.get(name + SIZES_SUFFIX);
		if (sizes == null) {
			throw new IllegalArgumentException("size missing in configuration");
		}

		final String[] keyStrings = keys.split(" ");
		contentKey = new Key(keyStrings[0]);
		encodingKey = new Key(keyStrings[1]);

		final String[] sizeStrings = sizes.split(" ");
		size = Long.parseLong(sizeStrings[0]);
		storedSize = Long.parseLong(sizeStrings[1]);
	}

	/** 内容键？@return 返回内容键。
	 */
	public Key getContentKey() {
		return contentKey;
	}

	/** 用于从 CASC 存储查找文件的编码键。@return 返回编码键。
	 */
	public Key getEncodingKey() {
		return encodingKey;
	}

	/** 文件大小。@return 返回文件的字节大小。
	 */
	public long getSize() {
		return size;
	}

	/** 文件内容在 CASC 存储中的大小。@return 返回文件在 CASC 存储中的大致字节占用。
	 */
	public long getStoredSize() {
		return storedSize;
	}

}
