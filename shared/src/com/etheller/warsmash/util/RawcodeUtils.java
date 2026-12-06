package com.etheller.warsmash.util;

import java.nio.charset.StandardCharsets;

public final class RawcodeUtils {
	private RawcodeUtils() {
	}

	/** 把四字符字符串转换为整数。不要使用 ASCII 字符集之外的字符。@param id 为待转换字符串，@return 返回该字符串的整数表示。
	 */
	public final static int toInt(final String id) {
		final byte[] bytes = id.getBytes(StandardCharsets.US_ASCII);
		int result = 0;
		if (bytes.length >= 4) {
			result |= (bytes[3] << 0) & 0x000000FF;
			result |= (bytes[2] << 8) & 0x0000FF00;
			result |= (bytes[1] << 16) & 0x00FF0000;
			result |= (bytes[0] << 24) & 0xFF000000;
		}
		else {
			for (int i = 0; i < bytes.length; i++) {
				result |= (bytes[i] << (24 - (i << 3)));
			}
		}

		return result;
	}

	/** 把整数转换为四字符字符串。@param id 为待转换整数，@return 返回表示该整数的四字符字符串。
	 */
	public final static String toString(final int id) {
		final StringBuffer result = new StringBuffer(4);

		return toString(id, result);
	}

	/** 用已有的 StringBuffer 把整数转换为四字符字符串。@param id 为整数，@param result 为缓冲区，@return 返回结果。
	 */
	public static String toString(final int id, final StringBuffer result) {
		result.append((char) ((id >> 24) & 0xFF));
		result.append((char) ((id >> 16) & 0xFF));
		result.append((char) ((id >> 8) & 0xFF));
		result.append((char) ((id >> 0) & 0xFF));

		return result.toString();
	}
}
