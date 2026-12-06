/* 
 * FLAC library (Java)
 * 
 * Copyright (c) Project Nayuki
 * https://www.nayuki.io/page/flac-library-java
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 * 
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program (see COPYING.txt and COPYING.LESSER.txt).
 * If not, see <http://www.gnu.org/licenses/>.
 */

package io.nayuki.flac.decode;

import java.io.IOException;
import java.util.Objects;


/** 基于固定字节数组的 FLAC 输入流。
 */
public final class ByteArrayFlacInput extends AbstractFlacLowLevelInput {
	
	/*---- Fields ----*/
	
	// 要读取的底层字节数组。
	private byte[] data;
	private int offset;
	
	
	
	/*---- Constructors ----*/
	
	public ByteArrayFlacInput(byte[] b) {
		super();
		data = Objects.requireNonNull(b);
		offset = 0;
	}
	
	
	
	/*---- Methods ----*/
	
	public long getLength() {
		return data.length;
	}
	
	
	public void seekTo(long pos) {
		offset = (int)pos;
		positionChanged(pos);
	}
	
	
	protected int readUnderlying(byte[] buf, int off, int len) {
		if (off < 0 || off > buf.length || len < 0 || len > buf.length - off)
			throw new ArrayIndexOutOfBoundsException();
		int n = Math.min(data.length - offset, len);
		if (n == 0)
			return -1;
		System.arraycopy(data, offset, buf, off, n);
		offset += n;
		return n;
	}
	
	
	// 丢弃数据缓冲区并使该流失效。由于此类及其父类
	// 只使用内存、没有原生资源，因此直接让 ByteArrayFlacInput
	// be garbage-collected without calling close().
	public void close() throws IOException {
		if (data != null) {
			data = null;
			super.close();
		}
	}
	
}
