package com.hiveworkshop.blizzard.casc;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

import com.hiveworkshop.blizzard.casc.nio.MalformedCASCStructureException;
import com.hiveworkshop.nio.ByteBufferInputStream;

/** 存放 CASC 配置信息的文件，本质上是键值集合，值的含义取决于键的用途。
 */
public class ConfigurationFile {
	/** 存放配置文件的数据目录名称。 */
	public static final String CONFIGURATION_FOLDER_NAME = "config";

	/** 配置文件使用的字符编码。
	 */
	public static final Charset FILE_ENCODING = Charset.forName("UTF8");

	/** 配置桶文件夹名的长度。
	 */
	public static final int BUCKET_NAME_LENGTH = 2;

	/** 配置桶文件夹层级的数量。
	 */
	public static final int BUCKET_TIERS = 2;

	/** 按键从数据文件夹取配置文件。@param dataFolder 为 CASC 数据文件夹路径，@param keyHex 为十六进制字符串形式的配置文件键，@return 返回所请求的配置文件，@throws IOException 表示取文件时发生异常。
	 */
	public static ConfigurationFile lookupConfigurationFile(final Path dataFolder, final String keyHex)
			throws IOException {
		Path file = dataFolder.resolve(CONFIGURATION_FOLDER_NAME);
		for (int tier = 0; tier < BUCKET_TIERS; tier += 1) {
			final int keyOffset = tier * BUCKET_NAME_LENGTH;
			final String bucketFolderName = keyHex.substring(keyOffset, keyOffset + BUCKET_NAME_LENGTH);
			file = file.resolve(bucketFolderName);
		}

		file = file.resolve(keyHex);

		final ByteBuffer fileBuffer = ByteBuffer.wrap(Files.readAllBytes(file));

		return new ConfigurationFile(fileBuffer);
	}

	/** 保存配置数据的底层映射。
	 */
	private final Map<String, String> configuration = new HashMap<>();

	/** 通过解码文件缓冲区构造配置文件。@param fileBuffer 为待解码的文件缓冲区，@throws IOException 表示发生一处或多处 IO 错误。
	 */
	public ConfigurationFile(final ByteBuffer fileBuffer) throws IOException {
		try (final ByteBufferInputStream fileStream = new ByteBufferInputStream(fileBuffer);
				final Scanner lineScanner = new Scanner(new InputStreamReader(fileStream, FILE_ENCODING))) {
			while (lineScanner.hasNextLine()) {
				final String line = lineScanner.nextLine().trim();
				final int lineLength = line.indexOf('#');
				final String record;
				if (lineLength != -1) {
					record = line.substring(0, lineLength);
				} else {
					record = line;
				}

				if (!record.equals("")) {
					final int assignmentIndex = record.indexOf('=');
					if (assignmentIndex == -1) {
						throw new MalformedCASCStructureException(
								"configuration file line contains record with no assignment");
					}

					final String key = record.substring(0, assignmentIndex).trim();
					final String value = record.substring(assignmentIndex + 1).trim();

					if (configuration.putIfAbsent(key, value) != null) {
						throw new MalformedCASCStructureException(
								"configuration file contains duplicate key declarations");
					}
				}
			}
		}
	}

	/** 获取该文件所定义的配置。@return 返回配置映射。
	 */
	public Map<String, String> getConfiguration() {
		return configuration;
	}

}
