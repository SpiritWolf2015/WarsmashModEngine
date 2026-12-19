package com.etheller.warsmash.units;

import java.io.IOException;
import java.io.InputStream;

/** 职责：为数据表 IO 失败分支提供读取即失败的具名输入流。 */
public class FailingInputStream extends InputStream {

	@Override
	public int read() throws IOException {
		throw new IOException("failing input stream");
	}
}
