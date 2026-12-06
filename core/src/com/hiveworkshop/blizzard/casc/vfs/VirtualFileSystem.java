package com.hiveworkshop.blizzard.casc.vfs;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CharsetEncoder;
import java.nio.charset.CodingErrorAction;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import com.hiveworkshop.ReteraCASCUtils;
import com.hiveworkshop.blizzard.casc.Key;
import com.hiveworkshop.blizzard.casc.nio.MalformedCASCStructureException;
import com.hiveworkshop.blizzard.casc.storage.BankStream;
import com.hiveworkshop.blizzard.casc.storage.Storage;

/** 使用 TVFS 目录从存储中提取文件的高层文件系统 API。
 */
public final class VirtualFileSystem {
	/** 在 TVFS 文件系统中查找文件路径的结果，可用于取文件数据。
	 */


	/** VFS 存储引用键前缀。
	 */
	public static final String CONFIGURATION_KEY_PREFIX = "vfs-";

	/** 根 VFS 存储引用。
	 */
	public static final String ROOT_KEY = "root";

	/** 文件路径内部使用的字符编码。
	 */
	public static final Charset PATH_ENCODING = Charset.forName("UTF8");

	/** 路径字符串使用的路径分隔符。
	 */
	public static final String PATH_SEPERATOR = "\\";

	/**
	 * Compares the path fragments of a node with a section of file path fragments.
	 * This is useful for performing a binary search on a node's children.
	 * <p>
	 * A return value of 0 does not mean that the node is in the path fragments.
	 * Only that if it were, it would be this node. This is because the children of
	 * a node all have unique first fragment sequences so only the first fragment is
	 * tested.
	 *
	 * @param pathFragments  Path fragments of a file path.
	 * @param fragmentIndex  Index of fragment where to start comparing at.
	 * @param fragmentOffset Offset into fragment to start comparing at.
	 * @param node           Node which is being compared.
	 * @return Similar to standard comparator value (see above).
	 */
	private static int compareNodePathFragments(final byte[][] pathFragments, final int fragmentIndex,
			final int fragmentOffset, final PathNode node) {
		final int nodeFragmentCount = node.getPathFragmentCount();
		if (nodeFragmentCount == 0) {
			// 没有片段的节点不含路径片段，因此总是匹配
			return 0;
		}

		final byte[] nodeFragment = node.getFragment(0);
		final byte[] fragment = pathFragments[fragmentIndex];
		if ((nodeFragment.length == 0) && ((fragment.length - fragmentOffset) > 0)) {
			// 带终止片段的节点始终排在所有其它子节点之前
			return 1;
		}
		return ReteraCASCUtils.arraysCompareUnsigned(fragment, fragmentOffset,
				Math.min(fragmentOffset + nodeFragment.length, fragment.length), nodeFragment, 0, nodeFragment.length);
	}

	/** 把路径字符串转换为路径片段以便在 VFS 中解析。@param filePath 为待转换的路径字符串，@return 返回路径片段，@throws CharacterCodingException 表示路径字符串无法编码为片段。
	 */
	public static byte[][] convertFilePath(final String filePath) throws CharacterCodingException {
		final String[] fragmentStrings = filePath.toLowerCase(Locale.ROOT).split("\\" + PATH_SEPERATOR);
		final byte[][] pathFragments = new byte[fragmentStrings.length][]; 

		final CharsetEncoder encoder = PATH_ENCODING.newEncoder();
		encoder.onMalformedInput(CodingErrorAction.REPORT);
		encoder.onUnmappableCharacter(CodingErrorAction.REPORT);
		for (int index = 0; index < fragmentStrings.length; index += 1) {
			final ByteBuffer fragmentBuffer = encoder.encode(CharBuffer.wrap(fragmentStrings[index]));
			if (fragmentBuffer.hasArray() && (fragmentBuffer.limit() == fragmentBuffer.capacity())
					&& (fragmentBuffer.position() == 0)) {
				// 可以直接使用底层数组
				pathFragments[index] = fragmentBuffer.array();
			} else {
				// 复制进数组
				final byte[] pathFragment = new byte[fragmentBuffer.remaining()];
				fragmentBuffer.get(pathFragment);
				pathFragments[index] = pathFragment;
			}
		}

		return pathFragments;
	}

	/** 把 VFS 内部使用的路径片段转换为路径字符串。@param pathFragments 为待转换的路径片段，@return 返回路径字符串，@throws CharacterCodingException 表示片段无法解码为合法 String。
	 */
	public static String convertPathFragments(final byte[][] pathFragments) throws CharacterCodingException {
		final String[] fragmentStrings = new String[pathFragments.length];

		final CharsetDecoder decoder = PATH_ENCODING.newDecoder();
		decoder.onMalformedInput(CodingErrorAction.REPORT);
		decoder.onUnmappableCharacter(CodingErrorAction.REPORT);

		for (int index = 0; index < fragmentStrings.length; index += 1) {
			fragmentStrings[index] = decoder.decode(ByteBuffer.wrap(pathFragments[index])).toString();
		}

		return String.join(PATH_SEPERATOR, fragmentStrings);
	}

	/** 测试某节点的路径片段是否构成文件路径片段的一段。@param pathFragments 为文件路径的片段，@param fragmentIndex 为开始测试的片段索引，@param fragmentOffset 为片段内开始测试的偏移，@param node 为待测节点，@return 节点包含在这些路径片段中时返回 true。
	 */
	private static boolean equalNodePathFragments(final byte[][] pathFragments, final int fragmentIndex,
			int fragmentOffset, final PathNode node) {
		final int nodeFragmentCount = node.getPathFragmentCount();
		if (nodeFragmentCount == 0) {
			// 没有片段的节点不含路径片段，因此总是匹配
			return true;
		}

		if ((nodeFragmentCount == 1) && (node.getFragment(0).length == 0)) {
			// 带终止片段的节点
			return fragmentOffset == pathFragments[fragmentIndex].length;
		} else if (pathFragments.length < (fragmentIndex + nodeFragmentCount)) {
			// 片段太短
			return false;
		}

		boolean result = true;
		int nodeFragmentIndex = 0;
		while (result && (nodeFragmentIndex < nodeFragmentCount)) {
			final byte[] fragment = pathFragments[fragmentIndex + nodeFragmentIndex];
			final byte[] nodeFragment = node.getFragment(nodeFragmentIndex);
			result = result && ReteraCASCUtils.arraysEquals(fragment, fragmentOffset,
					Math.min(fragmentOffset + nodeFragment.length, fragment.length), nodeFragment, 0,
					nodeFragment.length);
			fragmentOffset = 0;
			nodeFragmentIndex += 1;
		}

		return result;
	}

	/** 本地 CASC 存储，用于取回文件数据。
	 */
	 final Storage storage;

	/** 用于加载 TVFS 树中 TVFS 文件的解码器。
	 */
	private final TVFSDecoder decoder = new TVFSDecoder();

	/** 含文件系统根目录的 TVFS 文件。
	 */
	private final TVFSFile tvfsRoot;

	/** TVFS 文件缓存，保存该文件系统已加载的全部 TVFS 文件，使其可延迟加载；当只访问 TVFS 文件树的部分分支时，可能减少加载时间与内存占用。
	 */
	private final TreeMap<Key, TVFSFile> tvfsCache = new TreeMap<>();

	/** TVFS 文件树所用全部 TVFS 文件的映射，不在该映射中的键被视为叶文件而非嵌套 TVFS 文件。
	 */
	 final TreeMap<Key, com.hiveworkshop.blizzard.casc.StorageReference> tvfsStorageReferences = new TreeMap<>();

	/** 由 CASC 本地存储与构建配置构造 TVFS 文件系统。@param storage 为提供文件的 CASC 本地存储，@param buildConfiguration 为 CASC 归档的构建配置，@throws IOException 表示加载文件系统时发生异常。
	 */
	public VirtualFileSystem(final Storage storage, final Map<String, String> buildConfiguration) throws IOException {
		this.storage = storage;

		int vfsNumber = 0;
		String configurationKey;
		while (buildConfiguration
				.containsKey(configurationKey = CONFIGURATION_KEY_PREFIX + Integer.toUnsignedString(++vfsNumber))) {
			final com.hiveworkshop.blizzard.casc.StorageReference storageReference = new com.hiveworkshop.blizzard.casc.StorageReference(
					configurationKey, buildConfiguration);
			tvfsStorageReferences.put(storageReference.getEncodingKey(), storageReference);
		}

		final com.hiveworkshop.blizzard.casc.StorageReference rootReference = new com.hiveworkshop.blizzard.casc.StorageReference(
				CONFIGURATION_KEY_PREFIX + ROOT_KEY, buildConfiguration);
		final ByteBuffer rootBuffer = fetchStoredBuffer(rootReference);
		tvfsRoot = decoder.loadFile(rootBuffer);

		tvfsCache.put(rootReference.getEncodingKey(), tvfsRoot);
	}

	/** 把 TVFS 存储引用解析为本地存储中的数据缓冲区。@param storageReference 为 TVFS 存储引用，@return 返回含所引用内容的缓冲区，@throws IOException 表示取缓冲区时发生异常。
	 */
	private ByteBuffer fetchStoredBuffer(final com.hiveworkshop.blizzard.casc.StorageReference storageReference)
			throws IOException {
		final long size = storageReference.getSize();
		if (size > Integer.MAX_VALUE) {
			throw new MalformedCASCStructureException("stored data too large to process");
		}

		final BankStream bankStream = storage.getBanks(storageReference.getEncodingKey());
		final ByteBuffer storedBuffer = ByteBuffer.allocate((int) size);
		try {
			while (bankStream.hasNextBank()) {
				bankStream.getBank(storedBuffer);
			}
		} catch (final BufferOverflowException e) {
			throw new MalformedCASCStructureException("stored data is bigger than expected");
		}

		if (storedBuffer.hasRemaining()) {
			throw new MalformedCASCStructureException("stored data is smaller than expected");
		}

		storedBuffer.rewind();
		return storedBuffer;
	}

	/** 取文件系统中全部文件的方法。@return 返回文件系统中每个文件的路径结果列表，@throws IOException 表示加载 TVFS 文件或把路径片段解码为路径字符串时抛异常。
	 */
	public List<VirtualFileSystemPathResult> getAllFiles() throws IOException {
		final ArrayList<VirtualFileSystemPathResult> pathStringList = new ArrayList<VirtualFileSystemPathResult>();

		final int rootCount = tvfsRoot.getRootNodeCount();
		for (int rootIndex = 0; rootIndex < rootCount; rootIndex += 1) {
			final PathNode root = tvfsRoot.getRootNode(rootIndex);
			recursiveFilePathRetrieve(new byte[1][0], pathStringList, root);
		}

		return pathStringList;
	}

	/** 递归遍历 TVFS 树并解析文件系统中全部文件的函数。@param parentPathFragments 为父节点路径片段，@param resultList 为结果列表，@param currentNode 为待处理子节点，@throws IOException 表示处理节点时发生异常。
	 */
	private void recursiveFilePathRetrieve(final byte[][] parentPathFragments, final ArrayList<VirtualFileSystemPathResult> resultList,
			final PathNode currentNode) throws IOException {
		byte[][] currentPathFragments = parentPathFragments;

		// 处理路径片段
		final int fragmentCount = currentNode.getPathFragmentCount();
		if (fragmentCount > 0) {
			int fragmentIndex = 0;
			final byte[] fragment = currentNode.getFragment(fragmentIndex++);

			// 扩展路径片段数组
			int basePathFragmentsIndex = currentPathFragments.length;
			if ((fragmentCount > 1) || (fragment.length > 0)) {
				// 节点的第一个片段与上一个路径片段合并
				basePathFragmentsIndex -= 1;
			}
			currentPathFragments = Arrays.copyOf(currentPathFragments, basePathFragmentsIndex + fragmentCount);

			// 合并片段
			final byte[] sourceFragment = currentPathFragments[basePathFragmentsIndex];
			byte[] joinedFragment = fragment;
			if (sourceFragment != null) {
				joinedFragment = sourceFragment;
				if (fragment.length != 0) {
					final int joinOffset = sourceFragment.length;
					joinedFragment = Arrays.copyOf(sourceFragment, joinOffset + fragment.length);
					System.arraycopy(fragment, 0, joinedFragment, joinOffset, fragment.length);
				}
			}

			// 追加路径片段
			currentPathFragments[basePathFragmentsIndex] = joinedFragment;
			for (; fragmentIndex < fragmentCount; fragmentIndex += 1) {
				currentPathFragments[basePathFragmentsIndex + fragmentIndex] = currentNode.getFragment(fragmentIndex);
			}
		}

		if (currentNode instanceof PrefixNode) {
			final PrefixNode prefixNode = (PrefixNode) currentNode;

			final int childCount = prefixNode.getNodeCount();
			for (int index = 0; index < childCount; index += 1) {
				recursiveFilePathRetrieve(currentPathFragments, resultList, prefixNode.getNode(index));
			}
		} else if (currentNode instanceof FileNode) {
			final FileNode fileNode = (FileNode) currentNode;

			final int fileReferenceCount = fileNode.getFileReferenceCount();
			if (fileReferenceCount == 1) {
				// 检查是否为嵌套虚拟文件系统
				final Key encodingKey = fileNode.getFileReference(0).getEncodingKey();
				final TVFSFile tvfsFile = resolveTVFS(encodingKey);

				if (tvfsFile != null) {
					// 文件同时也是文件夹
					final byte[][] folderPathFragments = Arrays.copyOf(currentPathFragments,
							currentPathFragments.length + 1);
					folderPathFragments[currentPathFragments.length] = new byte[0];

					final int rootCount = tvfsFile.getRootNodeCount();
					for (int rootIndex = 0; rootIndex < rootCount; rootIndex += 1) {
						final PathNode root = tvfsFile.getRootNode(rootIndex);
						recursiveFilePathRetrieve(folderPathFragments, resultList, root);
					}
				}

				resultList.add(new VirtualFileSystemPathResult(this, currentNode, currentPathFragments));
			}
		} else {
			throw new IllegalArgumentException("unsupported node type");
		}
	}

	/** 由表示文件系统文件路径的片段递归解析 TVFS 树中文件节点的函数。@param pathFragments 为文件路径片段，@param fragmentIndex 为当前测试的片段索引，@param fragmentOffset 为当前测试的片段内偏移，@param node 为待测节点，@return 返回解析出的文件节点，@throws IOException 表示测试节点时发生异常。
	 */
	private FileNode recursiveResolvePathFragments(final byte[][] pathFragments, int fragmentIndex, int fragmentOffset,
			final PathNode node) throws IOException {
		if (!equalNodePathFragments(pathFragments, fragmentIndex, fragmentOffset, node)) {
			// 节点不在路径上
			return null;
		}

		// 推进片段位置
		final int nodeFragmentCount = node.getPathFragmentCount();
		if (nodeFragmentCount == 1) {
			final byte[] nodeFragment = node.getFragment(0);
			if (nodeFragment.length == 0) {
				// 带终止片段的节点
				fragmentIndex += 1;
				fragmentOffset = 0;
			} else {
				// 不足一个完整片段的节点
				fragmentOffset += nodeFragment.length;
			}

		} else if (nodeFragmentCount > 1) {
			// 完成一个或多个片段的节点。
			fragmentIndex += nodeFragmentCount - 1;
			fragmentOffset = node.getFragment(nodeFragmentCount - 1).length;
		}

		// 处理节点
		if (node instanceof PrefixNode) {
			// 对前缀节点做二分查找以找到下一个节点
			final PrefixNode prefixNode = (PrefixNode) node;
			final int childCount = prefixNode.getNodeCount();

			int low = 0;
			int high = childCount - 1;
			while (low <= high) {
				final int middle = (low + high) / 2;
				final PathNode searchNode = prefixNode.getNode(middle);
				final int result = compareNodePathFragments(pathFragments, fragmentIndex, fragmentOffset, searchNode);

				if (result == 0) {
					// 可能匹配
					return recursiveResolvePathFragments(pathFragments, fragmentIndex, fragmentOffset, searchNode);
				} else if (result < 0) {
					high = middle - 1;
				} else {
					low = middle + 1;
				}
			}

		} else if (node instanceof FileNode) {
			final FileNode fileNode = (FileNode) node;

			if ((fragmentIndex == (pathFragments.length - 1))
					&& (fragmentOffset == pathFragments[pathFragments.length - 1].length)) {
				// 找到文件
				return fileNode;
			} else if (fragmentOffset == pathFragments[fragmentIndex].length) {
				// 嵌套 TVFS 文件
				final int fileReferenceCount = fileNode.getFileReferenceCount();
				if (fileReferenceCount == 1) {
					// 检查是否为嵌套虚拟文件系统
					final Key encodingKey = fileNode.getFileReference(0).getEncodingKey();
					final TVFSFile tvfsFile = resolveTVFS(encodingKey);

					if (tvfsFile != null) {
						// 需递归解析的 TVFS 文件
						if (tvfsFile.getRootNodeCount() != 1) {
							throw new MalformedCASCStructureException("logic only defined for 1 TVFS root node");
						}

						fragmentIndex += 1;
						fragmentOffset = 0;
						return recursiveResolvePathFragments(pathFragments, fragmentIndex, fragmentOffset,
								tvfsFile.getRootNode(0));
					}
				}
			}

		} else {
			throw new IllegalArgumentException("unsupported node type");
		}

		// 未找到文件
		return null;
	}

	/** 由表示文件系统文件路径的指定片段解析文件。@param pathFragments 为文件路径片段，@return 返回文件的路径结果，@throws FileNotFoundException 表示文件不在文件系统中，@throws IOException 表示解析路径片段时发生异常。
	 */
	public VirtualFileSystemPathResult resolvePath(final byte[][] pathFragments) throws IOException {
		if (pathFragments.length == 0) {
			throw new IllegalArgumentException("pathFragments.length must be greater than 0");
		}

		if (tvfsRoot.getRootNodeCount() != 1) {
			throw new MalformedCASCStructureException("logic only defined for 1 root node");
		}

		final FileNode result = recursiveResolvePathFragments(pathFragments, 0, 0, tvfsRoot.getRootNode(0));
		if (result == null) {
			throw new FileNotFoundException("path not in storage");
		}

		return new VirtualFileSystemPathResult(this, result, pathFragments);
	}

	/** 由编码键解析 TVFS 文件。先检查该键是否属于本文件系统中的 TVFS 文件，再在本地存储中解析，随后把结果解码为 TVFS 文件返回。已解码的 TVFS 文件会缓存以提升性能，此方法可并发调用。@param encodingKey 为待解析 TVFS 文件的编码键，@return 返回解析出的 TVFS 文件，若该编码键不属于本文件系统的 TVFS 文件则返回 null，@throws IOException 表示解析出错。
	 */
	private TVFSFile resolveTVFS(final Key encodingKey) throws IOException {
		TVFSFile tvfsFile = null;
		final com.hiveworkshop.blizzard.casc.StorageReference storageReference = tvfsStorageReferences.get(encodingKey);
		if (storageReference != null) {
			// 是本文件系统中的 TVFS 文件
			synchronized (this) {
				tvfsFile = tvfsCache.get(encodingKey);
				if (tvfsFile == null) {
					// 从存储解码 TVFS
					final ByteBuffer rootBuffer = fetchStoredBuffer(storageReference);
					tvfsFile = decoder.loadFile(rootBuffer);

					tvfsCache.put(storageReference.getEncodingKey(), tvfsFile);
				}
			}
		}
		return tvfsFile;
	}
}
