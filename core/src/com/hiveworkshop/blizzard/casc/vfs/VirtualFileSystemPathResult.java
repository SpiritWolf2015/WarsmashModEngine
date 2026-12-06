package com.hiveworkshop.blizzard.casc.vfs;
import static com.hiveworkshop.blizzard.casc.vfs.VirtualFileSystem.*;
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

	public final class VirtualFileSystemPathResult {
public final VirtualFileSystem outer;

		private final PathNode node;
		private final byte[][] pathFragments;

		/** 路径结果的内部构造器。@param node 为解析出的节点，@param pathFragments 为解析出节点的路径。
		 */
		 VirtualFileSystemPathResult(final VirtualFileSystem outer, final PathNode node, final byte[][] pathFragments) {
		this.outer = outer;
			this.node = node;
			this.pathFragments = pathFragments;
		}

		/** 若该文件完整存在于 this.outer.storage 中则返回 true。虚拟文件系统结构会列出所有文件，即便某些可能不在 this.outer.storage 中；只有在其中的文件才能读取其文件缓冲区。若此结果不是文件，则因无存储占用而视为存在。@return 返回文件是否存在于 this.outer.storage。
		 */
		public boolean existsInStorage() {
			boolean exists = true;

			if (isFile()) {
				final FileNode fileNode = (FileNode) node;
				final int fileReferenceCount = fileNode.getFileReferenceCount();
				for (int fileReferenceIndex = 0; fileReferenceIndex < fileReferenceCount; fileReferenceIndex += 1) {
					final StorageReference fileReference = fileNode.getFileReference(fileReferenceIndex);
					exists = exists && this.outer.storage.hasBanks(fileReference.getEncodingKey());
				}
			}

			return exists;
		}

		/** 取文件的字节大小。若此结果不是文件则返回 0。@return 返回以字节计的文件大小。
		 */
		public long getFileSize() {
			long size = 0L;

			if (isFile()) {
				final FileNode fileNode = (FileNode) node;
				final int fileReferenceCount = fileNode.getFileReferenceCount();
				for (int fileReferenceIndex = 0; fileReferenceIndex < fileReferenceCount; fileReferenceIndex += 1) {
					final StorageReference fileReference = fileNode.getFileReference(fileReferenceIndex);
					size = Math.max(size, fileReference.getOffset() + fileReference.getSize());
				}
			}

			return size;
		}

		public String getPath() throws CharacterCodingException {
			return convertPathFragments(pathFragments);
		}

		public byte[][] getPathFragments() {
			return pathFragments;
		}

		public boolean isFile() {
			return node instanceof FileNode;
		}

		/** 返回此路径结果是否表示本文件系统所用的 TVFS 文件节点。这类节点在文件路径上逻辑上充当文件夹，同时又含有本文件系统使用的文件数据；标准文件系统不支持同一路径既是文件夹又是文件，故可能不兼容。非文件的结果不可能是 TVFS 文件。@return 返回该节点是否为本文件系统使用的 TVFS 文件。
		 */
		public boolean isTVFS() {
			if (!isFile()) {
				return false;
			}

			final FileNode fileNode = (FileNode) node;
			final StorageReference fileReference = fileNode.getFileReference(0);
			return this.outer.tvfsStorageReferences.containsKey(fileReference.getEncodingKey());
		}

		/** 把该文件完整读入指定目标缓冲区；未指定缓冲区时会新分配一个。指定缓冲区至少须剩余 getFileSize 字节。@param destBuffer 为待写入的缓冲区，@return 返回被写入的缓冲区，@throws IOException 表示读取出错，@throws OutOfMemoryError 表示未指定缓冲区且文件大到单个缓冲区装不下。
		 */
		public ByteBuffer readFile(ByteBuffer destBuffer) throws IOException {
			if (!isFile()) {
				throw new FileNotFoundException("result is not a file");
			}

			final long fileSize = getFileSize();
			if (fileSize > Integer.MAX_VALUE) {
				throw new OutOfMemoryError("file too big to process");
			}

			if (destBuffer == null) {
				destBuffer = ByteBuffer.allocate((int) fileSize);
			} else if (destBuffer.remaining() < fileSize) {
				throw new BufferOverflowException();
			}

			final ByteBuffer fileBuffer = destBuffer.slice();

			final FileNode fileNode = (FileNode) node;
			final int fileReferenceCount = fileNode.getFileReferenceCount();
			for (int fileReferenceIndex = 0; fileReferenceIndex < fileReferenceCount; fileReferenceIndex += 1) {
				final StorageReference fileReference = fileNode.getFileReference(fileReferenceIndex);

				final long logicalSize = fileReference.getSize();
				if (logicalSize != fileReference.getActualSize()) {
					throw new MalformedCASCStructureException("inconsistent size");
				}
				final long logicalOffset = fileReference.getOffset();

				final BankStream bankStream = this.outer.storage.getBanks(fileReference.getEncodingKey());
				// 待办：测试压缩大小与逻辑大小是否与存储大小一致。

				fileBuffer.limit((int) (logicalOffset + logicalSize));
				fileBuffer.position((int) logicalOffset);
				while (bankStream.hasNextBank()) {
					bankStream.getBank(fileBuffer);
				}
			}

			destBuffer.position(destBuffer.position() + (int) fileSize);
			return destBuffer;
		}
	}
