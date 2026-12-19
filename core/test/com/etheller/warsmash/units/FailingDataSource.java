package com.etheller.warsmash.units;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collection;

import com.etheller.warsmash.datasources.DataSource;

/** 职责：为标准对象数据的 IO 失败分支提供仅放行世界编辑字符串的具名数据源。 */
public class FailingDataSource implements DataSource {

	@Override
	public InputStream getResourceAsStream(final String filepath) throws IOException {
		if (filepath.equals("UI\\WorldEditGameStrings.txt")) {
			return new ByteArrayInputStream(new byte[0]);
		}
		throw new IOException("failing data source: " + filepath);
	}

	@Override
	public File getFile(final String filepath) throws IOException {
		throw new IOException("failing data source: " + filepath);
	}

	@Override
	public File getDirectory(final String filepath) throws IOException {
		throw new IOException("failing data source: " + filepath);
	}

	@Override
	public ByteBuffer read(final String path) throws IOException {
		throw new IOException("failing data source: " + path);
	}

	@Override
	public boolean has(final String filepath) {
		return false;
	}

	@Override
	public Collection<String> getListfile() {
		return new ArrayList<>();
	}

	@Override
	public void close() throws IOException {
	}
}
