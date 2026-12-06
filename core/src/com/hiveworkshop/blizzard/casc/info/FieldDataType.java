package com.hiveworkshop.blizzard.casc.info;

/** 用于辅助解码取值的字段数据类型。
 */
public enum FieldDataType {
	/** 字段含文本数据，忽略大小。
	 */
	STRING,
	/** 字段是十进制数，大小决定表示它所用的字节数。
	 */
	DEC,
	/** 字段是十六进制字符串，大小是表示它所用的字节数，每 2 个字符表示 1 字节。
	 */
	HEX,
	/** 目前不支持该字段类型。
	 */
	UNSUPPORTED
}
