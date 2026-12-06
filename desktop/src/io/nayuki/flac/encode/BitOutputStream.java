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

package io.nayuki.flac.encode;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Objects;


/* 
 * A bit-oriented output stream, with other methods tailored for FLAC usage (such as CRC calculation).
 */
public final class BitOutputStream implements AutoCloseable {
	
	/*---- Fields ----*/
	
	private OutputStream out;  // 要写出的底层基于字节的输出流。
	private long bitBuffer;  // Only the bottom bitBufferLen bits are valid; the top bits are garbage.
	private int bitBufferLen;  // 始终在 [0, 64] 范围内。
	private long byteCount;  // 自流起点以来写出的字节数。
	
	// CRC 计算的当前状态。
	private int crc8;  // 始终为 uint8 值。
	private int crc16;  // 始终为 uint16 值。
	
	
	
	/*---- Constructors ----*/
	
	// 由给定的基于字节的输出流构造面向 FLAC 的位输出流。
	public BitOutputStream(OutputStream out) throws IOException {
		this.out = Objects.requireNonNull(out);
		bitBuffer = 0;
		bitBufferLen = 0;
		byteCount = 0;
		resetCrcs();
	}
	
	
	
	/*---- Methods ----*/
	
	/* -- 位位置 -- */
	
	// 写出 0 到 7 个零位，使当前位位置对齐到字节边界。
	public void alignToByte() throws IOException {
		writeInt((64 - bitBufferLen) % 8, 0);
	}
	
	
	// 要么静默返回，要么抛出异常。
	private void checkByteAligned() {
		if (bitBufferLen % 8 != 0)
			throw new IllegalStateException("Not at a byte boundary");
	}
	
	
	/* -- 按位写出整数 -- */
	
	// 把给定值的最低 n 位写到该位输出流。
	// 这不在乎 val 表示有符号还是无符号整数。
	public void writeInt(int n, int val) throws IOException {
		if (n < 0 || n > 32)
			throw new IllegalArgumentException();
		
		if (bitBufferLen + n > 64) {
			flush();
			assert bitBufferLen + n <= 64;
		}
		bitBuffer <<= n;
		bitBuffer |= val & ((1L << n) - 1);
		bitBufferLen += n;
		assert 0 <= bitBufferLen && bitBufferLen <= 64;
	}
	
	
	// 把位缓冲区中的完整字节写出到底层流。此后
	// 位缓冲区中只剩 0 到 7 位，同时每写出一字节都会更新 CRC。
	public void flush() throws IOException {
		while (bitBufferLen >= 8) {
			bitBufferLen -= 8;
			int b = (int)(bitBuffer >>> bitBufferLen) & 0xFF;
			out.write(b);
			byteCount++;
			crc8 ^= b;
			crc16 ^= b << 8;
			for (int i = 0; i < 8; i++) {
				crc8 <<= 1;
				crc16 <<= 1;
				crc8 ^= (crc8 >>> 8) * 0x107;
				crc16 ^= (crc16 >>> 16) * 0x18005;
				assert (crc8 >>> 8) == 0;
				assert (crc16 >>> 16) == 0;
			}
		}
		assert 0 <= bitBufferLen && bitBufferLen <= 64;
		out.flush();
	}
	
	
	/* -- CRC 计算 -- */
	
	// Marks the current position (which must be byte-aligned) as the start of both CRC calculations.
	public void resetCrcs() throws IOException {
		flush();
		crc8 = 0;
		crc16 = 0;
	}
	
	
	// Returns the CRC-8 hash of all the bytes written since the last call to resetCrcs()
	// (or from the beginning of stream if reset was never called).
	public int getCrc8() throws IOException {
		checkByteAligned();
		flush();
		if ((crc8 >>> 8) != 0)
			throw new AssertionError();
		return crc8;
	}
	
	
	// Returns the CRC-16 hash of all the bytes written since the last call to resetCrcs()
	// (or from the beginning of stream if reset was never called).
	public int getCrc16() throws IOException {
		checkByteAligned();
		flush();
		if ((crc16 >>> 16) != 0)
			throw new AssertionError();
		return crc16;
	}
	
	
	/*-- Miscellaneous --*/
	
	// 返回自流起点以来写出的字节数。
	public long getByteCount() {
		return byteCount + bitBufferLen / 8;
	}
	
	
	// 写出内部缓冲的位数据、关闭底层输出流，并使此
	// 位输出流对象对以后的任何操作失效。注意 BitOutputStream 只使用内存，
	// does not have native resources. It is okay to flush() the pending data and simply let a BitOutputStream
	// be garbage collected without calling close(), but the parent is still responsible for calling close()
	// on the underlying output stream if it uses native resources (such as FileOutputStream or SocketOutputStream).
	public void close() throws IOException {
		if (out != null) {
			checkByteAligned();
			flush();
			out.close();
			out = null;
		}
	}
	
}
