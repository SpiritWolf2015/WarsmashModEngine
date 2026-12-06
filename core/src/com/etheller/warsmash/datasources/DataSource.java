package com.etheller.warsmash.datasources;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Collection;

public interface DataSource {
	/** 高效地返回一个直接从数据源读取文件内容的流，例如无需解压即可读取 MPQ 或 CASC 存储中的文件。@param filepath 为文件路径，@return 返回流，@throws IOException 表示读取失败 */
	InputStream getResourceAsStream(String filepath) throws IOException;

	/** 低效地把文件从数据源复制到计算机硬盘，再返回指向该文件的 java File 实例。@param filepath 为文件路径，@return 返回文件，@throws IOException 表示复制失败 */
	File getFile(String filepath) throws IOException;

	/** 从 FolderDataSource 返回目录，否则返回 null。@param filepath 为路径，@return 返回目录，@throws IOException 表示读取失败 */
	File getDirectory(String filepath) throws IOException;

	ByteBuffer read(String path) throws IOException;

	/**
	 * Returns true if the data source contains a valid entry for a particular file.
	 * Some data sources (MPQs) may contain files for which this returns true, even
	 * though they cannot list the file in their Listfile.
	 *
	 * @param filepath
	 * @return
	 */
	boolean has(String filepath);

	/**
	 * @return a list of data source contents, or null if no list is provided
	 */
	Collection<String> getListfile();

	void close() throws IOException;
}
