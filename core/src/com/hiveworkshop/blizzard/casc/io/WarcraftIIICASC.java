package com.hiveworkshop.blizzard.casc.io;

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

/** 对本地存储的 Warcraft III 数据文件的便捷访问，面向含经典版与重制版在内的 CASC 版本。
 */
public class WarcraftIIICASC implements AutoCloseable {
	/** 用于按文件路径访问文件的文件系统视图。
	 */


	/** Warcraft III 所用 CASC 数据文件夹名称。
	 */
	private static final String WC3_DATA_FOLDER_NAME = "Data";

	/** Warcraft III 构建信息。
	 */
	private final Info buildInfo;

	/** 检测到的活动构建信息记录。
	 */
	private final int activeInfoRecord;

	/** Warcraft III 构建配置。
	 */
	private final ConfigurationFile buildConfiguration;

	/** Warcraft III CASC 数据文件夹路径。
	 */
	private final Path dataPath;

	/** Warcraft III 本地存储。
	 */
	private final Storage localStorage;

	/** 用于解析文件路径的 TVFS 文件系统。
	 */
	 final VirtualFileSystem vfs;

	/**
	 * Construct an interface to the CASC local storage used by Warcraft III. Can be
	 * used to read data files from the local storage.
	 * <p>
	 * The active build record is used for local storage details.
	 * <p>
	 * Install folder is the Warcraft III installation folder where the
	 * <code>.build.info</code> file is located. For example
	 * <code>C:\Program Files (x86)\Warcraft III</code>.
	 * <p>
	 * Memory mapped IO can be used instead of conventional channel based IO. This
	 * should improve IO performance considerably by avoiding excessive memory copy
	 * operations and system calls. However it may place considerable strain on the
	 * Java VM application virtual memory address space. As such memory mapping
	 * should only be used with large address aware VMs.
	 *
	 * @param installFolder    Warcraft III installation folder.
	 * @param useMemoryMapping If memory mapped IO should be used to read file data.
	 * @throws IOException If an exception occurs while mounting.
	 */
	public WarcraftIIICASC(final Path installFolder, final boolean useMemoryMapping) throws IOException {
		final Path infoFilePath = installFolder.resolve(Info.BUILD_INFO_FILE_NAME);
		buildInfo = new Info(ByteBuffer.wrap(Files.readAllBytes(infoFilePath)));

		final int recordCount = buildInfo.getRecordCount();
		if (recordCount < 1) {
			throw new MalformedCASCStructureException("build info contains no records");
		}

		// 解析活动记录
		final int activeFiledIndex = buildInfo.getFieldIndex("Active");
		if (activeFiledIndex == -1) {
			throw new MalformedCASCStructureException("build info contains no active field");
		}
		int recordIndex = 0;
		for (; recordIndex < recordCount; recordIndex += 1) {
			if (Integer.parseInt(buildInfo.getField(recordIndex, activeFiledIndex)) == 1) {
				break;
			}
		}
		if (recordIndex == recordCount) {
			throw new MalformedCASCStructureException("build info contains no active record");
		}
		activeInfoRecord = recordIndex;

		// 解析构建配置文件
		final int buildKeyFieldIndex = buildInfo.getFieldIndex("Build Key");
		if (buildKeyFieldIndex == -1) {
			throw new MalformedCASCStructureException("build info contains no build key field");
		}
		final String buildKey = buildInfo.getField(activeInfoRecord, buildKeyFieldIndex);

		// 解析数据文件夹
		dataPath = installFolder.resolve(WC3_DATA_FOLDER_NAME);
		if (!Files.isDirectory(dataPath)) {
			throw new MalformedCASCStructureException("data folder is missing");
		}

		// 解析构建配置文件
		buildConfiguration = ConfigurationFile.lookupConfigurationFile(dataPath, buildKey);

		// 挂载本地存储
		localStorage = new Storage(dataPath, false, useMemoryMapping);

		// 挂载虚拟文件系统
		VirtualFileSystem vfs = null;
		try {
			vfs = new VirtualFileSystem(localStorage, buildConfiguration.getConfiguration());
		} finally {
			if (vfs == null) {
				// 必须关闭存储以免资源泄漏
				localStorage.close();
			}
		}
		this.vfs = vfs;
	}

	@Override
	public void close() throws IOException {
		localStorage.close();
	}

	/** 返回构建信息的活动记录索引，即已挂载记录的索引。@return 返回活动记录索引。
	 */
	public int getActiveRecordIndex() {
		return activeInfoRecord;
	}

	/** 返回当前挂载的活动分支名。它可能反映缓存到本地存储的区域设置。@return 返回分支名，@throws IOException 表示无可用分支信息。
	 */
	public String getBranch() throws IOException {
		// 解析分支
		final int branchFieldIndex = buildInfo.getFieldIndex("Branch");
		if (branchFieldIndex == -1) {
			throw new MalformedCASCStructureException("build info contains no branch field");
		}
		return buildInfo.getField(activeInfoRecord, branchFieldIndex);
	}

	/** 返回归档的构建信息。@return 返回构建信息。
	 */
	public Info getBuildInfo() {
		return buildInfo;
	}

	/** 取 Warcraft III 的根文件系统，由此可访问全部本地存储的数据文件。@return 返回含全部文件的根文件系统。
	 */
	public WarcraftIIICASCFileSystem getRootFileSystem() {
		return new WarcraftIIICASCFileSystem(this);
	}
}
