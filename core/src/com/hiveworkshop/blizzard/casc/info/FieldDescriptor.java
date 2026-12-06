package com.hiveworkshop.blizzard.casc.info;

public class FieldDescriptor {
	private static final int NAME_TERMINATOR = '!';
	private static final int DATA_TYPE_TERMINATOR = ':';

	private final String name;
	private FieldDataType dataType;
	private final int size;

	/** 由字段声明字符串构造字段描述符。@param encoded 为字段声明字符串。
	 */
	public FieldDescriptor(final String encoded) {
		final int nameEnd = encoded.indexOf(NAME_TERMINATOR);
		if (nameEnd == -1) {
			throw new IllegalArgumentException("missing name terminator");
		}
		final int dataTypeEnd = encoded.indexOf(DATA_TYPE_TERMINATOR, nameEnd + 1);
		if (dataTypeEnd == -1) {
			throw new IllegalArgumentException("missing data type terminator");
		}

		name = encoded.substring(0, nameEnd);

		try {
			dataType = FieldDataType.valueOf(encoded.substring(nameEnd + 1, dataTypeEnd));
		} catch (final IllegalArgumentException e) {
			dataType = FieldDataType.UNSUPPORTED;
		}

		size = Integer.parseInt(encoded.substring(dataTypeEnd + 1));
	}

	/** 取字段名。@return 返回字段名。
	 */
	public String getName() {
		return name;
	}

	/** 取字段数据类型。@return 返回字段数据类型。
	 */
	public FieldDataType getDataType() {
		return dataType;
	}

	/** 取字段大小。字段大小是以原生形式表示该字段所需的字节数，0 表示变长。@return 返回以字节计的字段大小。
	 */
	public int getSize() {
		return size;
	}

}
