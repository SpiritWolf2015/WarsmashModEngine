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

		/** 私有构造器，目前未使用。
		 */
		 WarcraftIIICASCFileSystem(final WarcraftIIICASC outer) {
		this.outer = outer;

		}

		/** 枚举该文件系统中的全部文件路径。此操作可能相当慢。@return 返回含全部文件路径的列表，@throws IOException 表示解析文件时发生异常。
		 */
		public List<String> enumerateFiles() throws IOException {
			final List<VirtualFileSystemPathResult> pathResults = this.outer.vfs.getAllFiles();
			final ArrayList<String> filePathStrings = new ArrayList<String>(pathResults.size());

			for (final VirtualFileSystemPathResult pathResult : pathResults) {
				filePathStrings.add(pathResult.getPath());
			}

			return filePathStrings;
		}

		/** 测试指定文件路径是否为文件。@param filePath 为待测试路径，@return 路径表示文件时返回 true，@throws IOException 表示解析文件时发生异常。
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

		/** 测试指定文件路径在本地存储中是否可用。@param filePath 为待测试路径，@return 路径表示本地存储内文件时返回 true，@throws IOException 表示解析文件时发生异常。
		 */
		public boolean isFileAvailable(final String filePath) throws IOException {
			final byte[][] pathFragments = VirtualFileSystem.convertFilePath(filePath);
			final VirtualFileSystemPathResult resolveResult = this.outer.vfs.resolvePath(pathFragments);
			return resolveResult.existsInStorage();
		}

		/** 测试指定文件路径是否为嵌套文件系统。若为 true，可从该路径解析出文件系统，其文件解析效率高于从更上层文件系统解析。此特性尚未实现，请一律从根解析。@param filePath 为待测试路径，@return 为嵌套文件系统时返回 true，@throws IOException 表示解析文件时发生异常。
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

		/** 把指定路径的文件完整读入内存。@param filePath 为待读文件路径，@return 返回含文件数据的缓冲区，@throws IOException 表示读取出错。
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
