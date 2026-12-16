package com.etheller.warsmash.datasources;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 职责：以内存字节表实现数据源接口，记录请求路径与关闭次数供断言型测试使用。 */
public class MemoryDataSource implements DataSource {

	private final Map<String, byte[]> files = new LinkedHashMap<>();
	private final List<String> requests = new ArrayList<>();
	private int closeCount;
	private boolean listfileMissing;

	public void put(final String path, final byte[] contents) {
		this.files.put(path, contents);
	}

	public void setListfileMissing(final boolean listfileMissing) {
		this.listfileMissing = listfileMissing;
	}

	public List<String> getRequests() {
		return this.requests;
	}

	public int getCloseCount() {
		return this.closeCount;
	}

	@Override
	public InputStream getResourceAsStream(final String filepath) throws IOException {
		this.requests.add(filepath);
		final byte[] contents = this.files.get(filepath);
		return contents == null ? null : new ByteArrayInputStream(contents);
	}

	@Override
	public File getFile(final String filepath) throws IOException {
		this.requests.add(filepath);
		return this.files.containsKey(filepath) ? new File(filepath) : null;
	}

	@Override
	public File getDirectory(final String filepath) throws IOException {
		this.requests.add(filepath);
		return null;
	}

	@Override
	public ByteBuffer read(final String path) throws IOException {
		this.requests.add(path);
		final byte[] contents = this.files.get(path);
		return contents == null ? null : ByteBuffer.wrap(contents);
	}

	@Override
	public boolean has(final String filepath) {
		this.requests.add(filepath);
		return this.files.containsKey(filepath);
	}

	@Override
	public Collection<String> getListfile() {
		return this.listfileMissing ? null : new ArrayList<>(this.files.keySet());
	}

	@Override
	public void close() throws IOException {
		this.closeCount += 1;
	}
}
