package com.hiveworkshop.blizzard.casc.io;
import static com.hiveworkshop.blizzard.casc.io.WarcraftIIICASC.*;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import com.hiveworkshop.blizzard.casc.ConfigurationFile;
import com.hiveworkshop.blizzard.casc.info.Info;
import com.hiveworkshop.blizzard.casc.nio.MalformedCASCStructureException;
import com.hiveworkshop.blizzard.casc.storage.Storage;
import com.hiveworkshop.blizzard.casc.vfs.VirtualFileSystem;
import com.hiveworkshop.blizzard.casc.vfs.VirtualFileSystemPathResult;

	public class WarcraftIIICASCFileSystem {
public final WarcraftIIICASC outer;

		/**
		 * Private constructor, currently not used.
		 */
		 WarcraftIIICASCFileSystem(final WarcraftIIICASC outer) {
		this.outer = outer;

		}

		/**
		 * Enumerate all file paths contained in this file system.
		 * <p>
		 * This operation might be quite slow.
		 *
		 * @return A list containing all file paths contained in this file system.
		 * @throws IOException In an exception occurs when resolving files.
		 */
		public List<String> enumerateFiles() throws IOException {
			final List<VirtualFileSystemPathResult> pathResults = this.outer.vfs.getAllFiles();
			final ArrayList<String> filePathStrings = new ArrayList<String>(pathResults.size());

			for (final VirtualFileSystemPathResult pathResult : pathResults) {
				filePathStrings.add(pathResult.getPath());
			}

			return filePathStrings;
		}

		/**
		 * Test if the specified file path is a file.
		 *
		 * @param filePath Path of file to test.
		 * @return True if path represents a file, otherwise false.
		 * @throws IOException In an exception occurs when resolving files.
		 */
		public boolean isFile(final String filePath) throws IOException {
			final byte[][] pathFragments = VirtualFileSystem.convertFilePath(filePath);
			try {
				final VirtualFileSystemPathResult resolveResult = this.outer.vfs.resolvePath(pathFragments);
				return resolveResult.isFile();
			} catch (final FileNotFoundException e) {
				return false;
			}
		}

		/**
		 * Test if the specified file path is available from local storage.
		 *
		 * @param filePath Path of file to test.
		 * @return True if path represents a file inside local storage, otherwise false.
		 * @throws IOException In an exception occurs when resolving files.
		 */
		public boolean isFileAvailable(final String filePath) throws IOException {
			final byte[][] pathFragments = VirtualFileSystem.convertFilePath(filePath);
			final VirtualFileSystemPathResult resolveResult = this.outer.vfs.resolvePath(pathFragments);
			return resolveResult.existsInStorage();
		}

		/**
		 * Test if the specified file path is a nested file system.
		 * <p>
		 * If true a file system can be resolved from the file path which files can be
		 * resolved from more efficiently than from higher up file systems.
		 * <p>
		 * Support for this feature is not yet implemented. Please resolve everything
		 * from the root.
		 *
		 * @param filePath Path of file to test.
		 * @return True if file is a nested file system, otherwise false.
		 * @throws IOException In an exception occurs when resolving files.
		 */
		public boolean isNestedFileSystem(final String filePath) throws IOException {
			final byte[][] pathFragments = VirtualFileSystem.convertFilePath(filePath);
			try {
				final VirtualFileSystemPathResult resolveResult = this.outer.vfs.resolvePath(pathFragments);
				return resolveResult.isTVFS();
			} catch (final FileNotFoundException e) {
				return false;
			}
		}

		/**
		 * Fully read the file at the specified file path into memory.
		 *
		 * @param filePath File path of file to read.
		 * @return Buffer containing file data.
		 * @throws IOException If an error occurs when reading the file.
		 */
		public ByteBuffer readFileData(final String filePath) throws IOException {
			final byte[][] pathFragments = VirtualFileSystem.convertFilePath(filePath);
			final VirtualFileSystemPathResult resolveResult = this.outer.vfs.resolvePath(pathFragments);

			if (!resolveResult.isFile()) {
				throw new FileNotFoundException("the specified file path does not resolve to a file");
			} else if (!resolveResult.existsInStorage()) {
				throw new FileNotFoundException("the specified file is not in local storage");
			}

			final ByteBuffer fileBuffer = resolveResult.readFile(null);
			fileBuffer.flip();
			return fileBuffer;
		}
	}
