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

		/**
		 * Internal constructor for path results.
		 *
		 * @param node          Resolved node.
		 * @param pathFragments Path of resolved node.
		 */
		 VirtualFileSystemPathResult(final VirtualFileSystem outer, final PathNode node, final byte[][] pathFragments) {
		this.outer = outer;
			this.node = node;
			this.pathFragments = pathFragments;
		}

		/**
		 * Returns true if this file completely exists in this.outer.storage.
		 * <p>
		 * The virtual file system structure lists all files, even ones that may not be
		 * in this.outer.storage. Only files that are in this.outer.storage can have their file buffer read.
		 * <p>
		 * If this result is not a file then it exists in this.outer.storage as it has no this.outer.storage
		 * footprint.
		 *
		 * @return True if the file exists in this.outer.storage.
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

		/**
		 * Get the size of the file in bytes.
		 * <p>
		 * If this result is not a file a value of 0 is returned.
		 *
		 * @return File size in bytes.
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

		/**
		 * Returns if this path result represents a TVFS file node used by this file
		 * system.
		 * <p>
		 * Such nodes logically act as folders in the file path but also contain file
		 * data used by this file system. Such behaviour may be incompatible with
		 * standard file systems which do not support both a folder and file at the same
		 * path.
		 * <p>
		 * Results that are not files cannot be a TVFS file.
		 *
		 * @return If this node is a TVFS file used by this file system.
		 */
		public boolean isTVFS() {
			if (!isFile()) {
				return false;
			}

			final FileNode fileNode = (FileNode) node;
			final StorageReference fileReference = fileNode.getFileReference(0);
			return this.outer.tvfsStorageReferences.containsKey(fileReference.getEncodingKey());
		}

		/**
		 * Fully read this file into the specified destination buffer. If no buffer is
		 * specified a new one will be allocated.
		 * <p>
		 * The specified buffer must have at least getFileSize bytes remaining.
		 *
		 * @param destBuffer Buffer to be written to.
		 * @return Buffer that was written to.
		 * @throws IOException      If an error occurs during reading.
		 * @throws OutOfMemoryError If no buffer is specified and the file is too big
		 *                          for a single buffer.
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
				// TODO test if compressed and logical sizes match stored sizes.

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
