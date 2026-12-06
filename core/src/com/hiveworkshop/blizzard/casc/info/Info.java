package com.hiveworkshop.blizzard.casc.info;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Scanner;

import com.hiveworkshop.blizzard.casc.nio.MalformedCASCStructureException;
import com.hiveworkshop.nio.ByteBufferInputStream;

/** 顶层 CASC 信息文件，含配置信息与入口点引用。
 */
public class Info {
	/**
	 * Name of the CASC build info file located in the install root (parent of the
	 * data folder).
	 */
	public static final String BUILD_INFO_FILE_NAME = ".build.info";

	/** 信息文件使用的字符编码。
	 */
	public static final Charset FILE_ENCODING = Charset.forName("UTF8");

	/** CASC 信息文件使用的字段分隔符。
	 */
	private static final String FIELD_SEPARATOR_REGEX = "\\|";

	/** 把信息文件的一行拆成独立字段字符串的辅助方法。@param encodedLine 为信息文件的一行，@return 返回拆分出的字段数组。
	 */
	private static String[] separateFields(final String encodedLine) {
		return encodedLine.split(FIELD_SEPARATOR_REGEX);
	}

	private final ArrayList<FieldDescriptor> fieldDescriptors = new ArrayList<>();

	private final ArrayList<ArrayList<String>> records = new ArrayList<>();

	/** 由编码行数组构造信息文件。@param encodedLines 为编码行，@throws IOException 表示构造失败。
	 */
	public Info(final ByteBuffer fileBuffer) throws IOException {
		try (final ByteBufferInputStream fileStream = new ByteBufferInputStream(fileBuffer);
				final Scanner lineScanner = new Scanner(new InputStreamReader(fileStream, FILE_ENCODING))) {
			final String[] encodedFieldDescriptors = separateFields(lineScanner.nextLine());
			for (final String encodedFieldDescriptor : encodedFieldDescriptors) {
				fieldDescriptors.add(new FieldDescriptor(encodedFieldDescriptor));
			}

			while (lineScanner.hasNextLine()) {
				records.add(new ArrayList<>(Arrays.asList(separateFields(lineScanner.nextLine()))));
			}
		} catch (final NoSuchElementException e) {
			throw new MalformedCASCStructureException("missing headers");
		}
	}

	/** 取记录中某个字段。@param recordIndex 为待查记录索引，@param fieldIndex 为待取字段索引，@return 返回字段值，@throws IndexOutOfBoundsException 表示索引越界。
	 */
	public String getField(final int recordIndex, final int fieldIndex) {
		return records.get(recordIndex).get(fieldIndex);
	}

	/** 取记录中某个字段。@param recordIndex 为待查记录索引，@param fieldName 为待取字段名，@return 返回字段值，字段不存在时返回 null，@throws IndexOutOfBoundsException 表示记录索引越界。
	 */
	public String getField(final int recordIndex, final String fieldName) {
		// 解析字段
		final int fieldIndex = getFieldIndex(fieldName);
		if (fieldIndex == -1) {
			// 字段不存在
			return null;
		}

		return getField(recordIndex, fieldIndex);
	}

	/** 取构成每条记录的字段数。@return 返回字段数量。
	 */
	public int getFieldCount() {
		return fieldDescriptors.size();
	}

	/** 取某字段索引的字段描述符。@param fieldIndex 为待取描述符的字段索引，@return 返回该索引的字段描述符。
	 */
	public FieldDescriptor getFieldDescriptor(final int fieldIndex) {
		return fieldDescriptors.get(fieldIndex);
	}

	/** 按名称查字段索引，找到则返回该字段名的索引，否则返回 -1。@param name 为待查字段名，@return 返回字段索引。
	 */
	public int getFieldIndex(final String name) {
		for (int i = 0; i < fieldDescriptors.size(); i += 1) {
			if (fieldDescriptors.get(i).getName().equals(name)) {
				return i;
			}
		}

		return -1;
	}

	/** 取该文件中的记录数。@return 返回记录数量。
	 */
	public int getRecordCount() {
		return records.size();
	}
}
