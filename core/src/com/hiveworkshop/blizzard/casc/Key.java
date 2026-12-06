package com.hiveworkshop.blizzard.casc;

import com.hiveworkshop.ReteraCASCUtils;
import com.hiveworkshop.lang.Hex;

/** 表示 CASC 相关键（例如编码键）的类。比较相等与长度时使用较短键的长度。
 */
public final class Key implements Comparable<Key> {
	/** 键数组。
	 */
	private final byte[] key;

	/** 把字节数组包装成键，直接使用该数组，因此不得修改。@param key 为键数组。
	 */
	public Key(final byte[] key) {
		this.key = key;
	}

	/** 由十六进制键字符串构造键，字节顺序与字符串中出现顺序一致，可视为大端序。@param keyString 为键的十六进制字符串形式。
	 */
	public Key(final CharSequence key) {
		this.key = Hex.decodeHex(key);
	}

	@Override
	public int compareTo(final Key o) {
		final int commonLength = Math.min(key.length, o.key.length);
		return ReteraCASCUtils.arraysCompareUnsigned(key, 0, commonLength, o.key, 0, commonLength);
	}

	@Override
	public boolean equals(final Object obj) {
		if ((obj == null) || !(obj instanceof Key)) {
			return false;
		}

		final Key otherKey = (Key) obj;
		final int commonLength = Math.min(key.length, otherKey.key.length);
		if (!ReteraCASCUtils.arraysEquals(key, 0, commonLength, otherKey.key, 0, commonLength)) {
			return false;
		}

		return true;
	}

	/** 返回被包装的键数组，供底层交互使用。@return 返回键数组。
	 */
	public byte[] getKey() {
		return key.clone();
	}

	@Override
	public int hashCode() {
		throw new UnsupportedOperationException("key hash code not safe to use due to variable sizes between systems");
	}

	@Override
	public String toString() {
		final StringBuilder builder = new StringBuilder((key.length + 1));
		Hex.stringBufferAppendHex(builder, key);
		return builder.toString();
	}
}
