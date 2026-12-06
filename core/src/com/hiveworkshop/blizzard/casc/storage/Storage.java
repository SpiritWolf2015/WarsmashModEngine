package com.hiveworkshop.blizzard.casc.storage;

import java.io.EOFException;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.MappedByteBuffer;
import java.nio.channels.ClosedChannelException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileChannel.MapMode;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

import com.hiveworkshop.blizzard.casc.Key;
import com.hiveworkshop.blizzard.casc.nio.MalformedCASCStructureException;

/** CASC 归档的主数据存储，由指向数据文件中存储容器的索引文件组成。
 */
public class Storage implements AutoCloseable {
	/** 存放配置文件的数据目录名称。 */
	public static final String DATA_FOLDER_NAME = "data";

	/** 数据存储所用索引文件数量。
	 */
	private static final int INDEX_COUNT = 16;

	/** 文件夹中某索引的常见副本数。这只是用于提升查找性能的估计，不影响结果。
	 */
	private static final int INDEX_COPIES = 2;

	/** 存储索引文件使用的扩展名。
	 */
	public static final String INDEX_FILE_EXTENSION = "idx";

	/** 数据文件的文件名，3 字符扩展名即索引。
	 */
	public static final String DATA_FILE_NAME = "data";

	/** 允许的最大数据文件索引。
	 */
	public static final int DATA_FILE_INDEX_MAXIMUM = 999;

	/** 数据文件使用的扩展名长度，由以十进制字符串存储 DATA_FILE_INDEX_MAXIMUM 所需长度决定。
	 */
	public static final int DATA_FILE_EXTENSION_LENGTH = 3;

	/** 把编码键转换为索引文件编号。@param encodingKey 为输入编码键，@param keyLength 为待处理键长度，@return 返回索引编号。
	 */
	public static int getBucketIndex(final byte[] encodingKey, final int keyLength) {
		int accumulator = 0;
		for (int i = 0; i < keyLength; i += 1) {
			accumulator ^= encodingKey[i];
		}
		final int nibbleMask = (1 << 4) - 1;
		return (accumulator & nibbleMask) ^ ((accumulator >> 4) & nibbleMask);
	}

	private Path folder;

	private final HashMap<Integer, FileChannel> channelMap = new HashMap<>();

	private final IndexFile[] indicies = new IndexFile[INDEX_COUNT];

	/** 已加载的索引文件版本，可能对调试有用。
	 */
	private final long[] idxVersions = new long[INDEX_COUNT];

	/** 用于跟踪存储的关闭状态。
	 */
	private boolean closed = false;

	private boolean useMemoryMapping;

	private int encodingKeyLength;

	/**
	 * Construct a storage object from the provided data folder.
	 * <p>
	 * Using memory mapping should give the best performance. However some platforms
	 * or file systems might not support it.
	 *
	 * @param dataFolder       Path of the CASC data folder.
	 * @param useOld           Use other (old?) version of index files.
	 * @param useMemoryMapping If IO should be memory mapped.
	 * @throws IOException If there was a problem loading from the data folder.
	 */
	public Storage(final Path dataFolder, final boolean useOld, final boolean useMemoryMapping) throws IOException {
		folder = dataFolder.resolve(DATA_FOLDER_NAME);
		this.useMemoryMapping = useMemoryMapping;

		final ArrayList<Path> indexFiles = new ArrayList<Path>(INDEX_COUNT * INDEX_COPIES);
		try (final DirectoryStream<Path> indexFileIterator = Files.newDirectoryStream(folder,
				"*." + INDEX_FILE_EXTENSION)) {
			for (final Path indexFile : indexFileIterator) {
				indexFiles.add(indexFile);
			}
		}



		final HashMap<Integer, ArrayList<StorageIndexFileNameMeta>> metaMap = new HashMap<Integer, ArrayList<StorageIndexFileNameMeta>>(
				INDEX_COUNT);

		for (final Path indexFile : indexFiles) {
			final String fileName = indexFile.getFileName().toString();

			final StorageIndexFileNameMeta fileMeta = new StorageIndexFileNameMeta();
			fileMeta.filePath = indexFile;
			fileMeta.index = Integer.parseUnsignedInt(fileName.substring(0, 2), 16);
			fileMeta.version = Long.parseUnsignedLong(fileName.substring(2, 10), 16);

			ArrayList<StorageIndexFileNameMeta> bucketList = metaMap.get(fileMeta.index);
			if (bucketList == null) {
				bucketList = new ArrayList<>();
				metaMap.put(fileMeta.index, bucketList);
			}

			bucketList.add(fileMeta);
		}

		
		for (int index = 0; index < indicies.length; index += 1) {
			final ArrayList<StorageIndexFileNameMeta> bucketList = metaMap.get(index);
			if (bucketList == null) {
				throw new MalformedCASCStructureException("storage index file missing");
			}

			for (int i = 1; i < bucketList.size(); i += 1) {
					final StorageIndexFileNameMeta fileMeta = bucketList.get(i);
					int j = i - 1;
					while (j >= 0) {
						final StorageIndexFileNameMeta otherMeta = bucketList.get(j);
						int versionDiff = (int) (otherMeta.version - fileMeta.version);
						if (!useOld) {
							versionDiff = -versionDiff;
						}
						if (versionDiff <= 0) {
							break;
						}
						bucketList.set(j + 1, otherMeta);
						j -= 1;
					}
					bucketList.set(j + 1, fileMeta);
				}

			final StorageIndexFileNameMeta fileMeta = bucketList.get(0);
			idxVersions[index] = fileMeta.version;
			indicies[index] = new IndexFile(loadFileFully(fileMeta.filePath));
		}

		// 解析正在使用的索引键长度
		int index = 0;
		encodingKeyLength = indicies[index++].getEncodingKeyLength();
		for (; index < indicies.length; index += 1) {
			if (encodingKeyLength != indicies[index].getEncodingKeyLength()) {
				throw new MalformedCASCStructureException("inconsistent encoding key length between index files");
			}
		}
	}

	@Override
	public synchronized void close() throws IOException {
		if (closed) {
			return;
		}

		IOException exception = null;
		for (final Map.Entry<Integer, FileChannel> channelEntry : channelMap.entrySet()) {
			try {
				channelEntry.getValue().close();
			} catch (final IOException e) {
				if (exception != null) {
					exception.addSuppressed(e);
				} else {
					exception = e;
				}
			}
		}

		closed = true;

		if (exception != null) {
			throw new IOException("IOExceptions occured during closure", exception);
		}
	}

	public boolean hasBanks(final Key encodingKey) {
		final int bucketIndex = getBucketIndex(encodingKey.getKey(), encodingKeyLength);
		final IndexFile index = indicies[bucketIndex];
		final IndexEntry indexEntry = index.getEntry(encodingKey);

		return indexEntry != null;
	}

	public BankStream getBanks(final Key encodingKey) throws IOException {
		final int bucketIndex = getBucketIndex(encodingKey.getKey(), encodingKeyLength);
		final IndexFile index = indicies[bucketIndex];
		final IndexEntry indexEntry = index.getEntry(encodingKey);

		if (indexEntry == null) {
			throw new FileNotFoundException("encoding key not in store indicies");
		}

		final long dataOffset = indexEntry.getDataOffset();
		final int storeIndex = index.getStoreIndex(dataOffset);
		final long storeOffset = index.getStoreOffset(dataOffset);

		final ByteBuffer storageBuffer = getStorageBuffer(storeIndex, storeOffset, indexEntry.getFileSize());

		return new BankStream(storageBuffer, indexEntry.getKey());
	}

	private synchronized FileChannel getDataFileChannel(final int index) throws IOException {
		if (closed) {
			throw new ClosedChannelException();
		}

		FileChannel fileChannel = channelMap.get(index);
		if (fileChannel == null) {
			if (index > DATA_FILE_INDEX_MAXIMUM) {
				throw new MalformedCASCStructureException("storage data file index too large");
			}

			final StringBuilder builder = new StringBuilder();
			builder.append(DATA_FILE_NAME);
			builder.append('.');
			final String extensionNumber = Integer.toUnsignedString(index);
			final int extensionZeroCount = DATA_FILE_EXTENSION_LENGTH - extensionNumber.length();
			for (int i = 0; i < extensionZeroCount; i += 1) {
				builder.append('0');
			}
			builder.append(extensionNumber);

			final Path filePath = folder.resolve(builder.toString());
			fileChannel = FileChannel.open(filePath, StandardOpenOption.READ);
			channelMap.put(index, fileChannel);
		}

		return fileChannel;
	}

	/** 从存储取缓冲区。@param index 为数据文件索引，@param offset 为数据文件偏移，@param length 为请求的缓冲区长度，@return 返回存储缓冲区，@throws IOException 表示准备缓冲区出错。
	 */
	private ByteBuffer getStorageBuffer(final int index, final long offset, final long length) throws IOException {
		final FileChannel fileChannel = getDataFileChannel(index);
		if (length > Integer.MAX_VALUE) {
			throw new MalformedCASCStructureException("data buffer too large to process");
		}

		final ByteBuffer storageBuffer;
		if (useMemoryMapping) {
			final MappedByteBuffer mappedBuffer = fileChannel.map(MapMode.READ_ONLY, offset, length);
			mappedBuffer.load();
			storageBuffer = mappedBuffer;
		} else {
			storageBuffer = ByteBuffer.allocate((int) length);
			while (storageBuffer.hasRemaining()
					&& (fileChannel.read(storageBuffer, offset + storageBuffer.position()) != -1)) {
				;
			}

			if (storageBuffer.hasRemaining()) {
				throw new EOFException("unexpected end of file");
			}
			storageBuffer.clear();
		}

		return storageBuffer;
	}

	/** 把文件完整加载进内存，允许时使用内存映射。@param file 为待加载文件路径，@return 返回已缓冲到内存的文件，@throws IOException 表示发生 IO 异常。
	 */
	private ByteBuffer loadFileFully(final Path file) throws IOException {
		final ByteBuffer fileBuffer;
		try (final FileChannel channel = FileChannel.open(file, StandardOpenOption.READ)) {
			final long fileLength = channel.size();
			if (fileLength > Integer.MAX_VALUE) {
				throw new MalformedCASCStructureException("file too large to process");
			}

			if (useMemoryMapping) {
				final MappedByteBuffer mappedBuffer = channel.map(MapMode.READ_ONLY, 0, fileLength);
				mappedBuffer.load();
				fileBuffer = mappedBuffer;
			} else {
				fileBuffer = ByteBuffer.allocate((int) fileLength);
				while (fileBuffer.hasRemaining() && (channel.read(fileBuffer, fileBuffer.position()) != -1)) {
					;
				}

				if (fileBuffer.hasRemaining()) {
					throw new EOFException("unexpected end of file");
				}
				fileBuffer.clear();
			}
		}

		return fileBuffer;
	}

}
