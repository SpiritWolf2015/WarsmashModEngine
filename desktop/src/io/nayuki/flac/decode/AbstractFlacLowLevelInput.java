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

import java.io.EOFException;
import java.io.IOException;
import java.util.Arrays;
import java.util.Objects;


/** FlacLowLevelInpuut 所需大部分功能的基础实现。
 */
public abstract class AbstractFlacLowLevelInput implements FlacLowLevelInput {
	
	/*---- Fields ----*/
	
	// 底层流的数据先存入该字节缓冲区，再作进一步处理。
	private long byteBufferStartPos;
	private byte[] byteBuffer;
	private int byteBufferLen;
	private int byteBufferIndex;
	
	// 待返回给读取者的下一批位的缓冲区。注意把字节值放入位缓冲区时 byteBufferIndex 会递增，
	// 但最终读取者可能尚未消耗它们。
	private long bitBuffer;  // Only the bottom bitBufferLen bits are valid; the top bits are garbage.
	private int bitBufferLen;  // 始终在 [0, 64] 范围内。
	
	// CRC 计算的当前状态。
	private int crc8;  // 始终为 uint8 值。
	private int crc16;  // 始终为 uint16 值。
	private int crcStartIndex;  // 范围 [0, byteBufferLen]，除非 byteBufferLen = -1。
	
	
	
	/*---- Constructors ----*/
	
	public AbstractFlacLowLevelInput() {
		byteBuffer = new byte[4096];
		positionChanged(0);
	}
	
	
	
	/*---- Methods ----*/
	
	/* -- 流位置 -- */
	
	public long getPosition() {
		return byteBufferStartPos + byteBufferIndex - (bitBufferLen + 7) / 8;
	}
	
	
	public int getBitPosition() {
		return (-bitBufferLen) & 7;
	}
	
	
	// When a subclass handles seekTo() and didn't throw UnsupportedOperationException,
	// 它必须调用此方法来清空即将到来的数据缓冲区。
	protected void positionChanged(long pos) {
		byteBufferStartPos = pos;
		Arrays.fill(byteBuffer, (byte)0);  // 防御性清理，除调试外不应有可见影响
		byteBufferLen = 0;
		byteBufferIndex = 0;
		bitBuffer = 0;  // 防御性清理，除调试外不应有可见影响
		bitBufferLen = 0;
		resetCrcs();
	}
	
	
	// 要么静默返回，要么抛出异常。
	private void checkByteAligned() {
		if (bitBufferLen % 8 != 0)
			throw new IllegalStateException("Not at a byte boundary");
	}
	
	
	/* -- 按位读取整数 -- */
	
	public int readUint(int n) throws IOException {
		if (n < 0 || n > 32)
			throw new IllegalArgumentException();
		while (bitBufferLen < n) {
			int b = readUnderlying();
			if (b == -1)
				throw new EOFException();
			bitBuffer = (bitBuffer << 8) | b;
			bitBufferLen += 8;
			assert 0 <= bitBufferLen && bitBufferLen <= 64;
		}
		int result = (int)(bitBuffer >>> (bitBufferLen - n));
		if (n != 32) {
			result &= (1 << n) - 1;
			assert (result >>> n) == 0;
		}
		bitBufferLen -= n;
		assert 0 <= bitBufferLen && bitBufferLen <= 64;
		return result;
	}
	
	
	public int readSignedInt(int n) throws IOException {
		int shift = 32 - n;
		return (readUint(n) << shift) >> shift;
	}
	
	
	public void readRiceSignedInts(int param, long[] result, int start, int end) throws IOException {
		if (param < 0 || param > 31)
			throw new IllegalArgumentException();
		long unaryLimit = 1L << (53 - param);
		
		byte[] consumeTable = RICE_DECODING_CONSUMED_TABLES[param];
		int[] valueTable = RICE_DECODING_VALUE_TABLES[param];
		while (true) {
			middle:
			while (start <= end - RICE_DECODING_CHUNK) {
				if (bitBufferLen < RICE_DECODING_CHUNK * RICE_DECODING_TABLE_BITS) {
					if (byteBufferIndex <= byteBufferLen - 8) {
						fillBitBuffer();
					} else
						break;
				}
				for (int i = 0; i < RICE_DECODING_CHUNK; i++, start++) {
					// 快速解码器
					int extractedBits = (int)(bitBuffer >>> (bitBufferLen - RICE_DECODING_TABLE_BITS)) & RICE_DECODING_TABLE_MASK;
					int consumed = consumeTable[extractedBits];
					if (consumed == 0)
						break middle;
					bitBufferLen -= consumed;
					result[start] = valueTable[extractedBits];
				}
			}
			
			// 慢速解码器
			if (start >= end)
				break;
			long val = 0;
			while (readUint(1) == 0) {
				if (val >= unaryLimit) {
					// 此时最终解码值会大到使
					// downstream restoreLpc() calculation would not fit in the output sample's bit depth -
					// 结果溢出，因此我们提前终止并抛异常。不过该检查是保守的，
					// 并不能覆盖所有 LPC 后结果放不下的情形。
					throw new DataFormatException("Residual value too large");
				}
				val++;
			}
			val = (val << param) | readUint(param);  // 注意：因参数不超过 31，无需长整型掩码
			assert (val >>> 53) == 0;  // 按 unaryLimit 的设计必须能放入 uint53
			val = (val >>> 1) ^ -(val & 1);  // 按有符号数的 Rice 编码把 uint53 转换为 int53
			assert (val >> 52) == 0 || (val >> 52) == -1;  // 按设计必须能放入有符号 int53
			result[start] = val;
			start++;
		}
	}
	
	
	// 向位缓冲区追加至少 8 位，否则抛 EOFException。
	private void fillBitBuffer() throws IOException {
		int i = byteBufferIndex;
		int n = Math.min((64 - bitBufferLen) >>> 3, byteBufferLen - i);
		byte[] b = byteBuffer;
		if (n > 0) {
			for (int j = 0; j < n; j++, i++)
				bitBuffer = (bitBuffer << 8) | (b[i] & 0xFF);
			bitBufferLen += n << 3;
		} else if (bitBufferLen <= 56) {
			int temp = readUnderlying();
			if (temp == -1)
				throw new EOFException();
			bitBuffer = (bitBuffer << 8) | temp;
			bitBufferLen += 8;
		}
		assert 8 <= bitBufferLen && bitBufferLen <= 64;
		byteBufferIndex += n;
	}
	
	
	/* -- 读取字节 -- */
	
	public int readByte() throws IOException {
		checkByteAligned();
		if (bitBufferLen >= 8)
			return readUint(8);
		else {
			assert bitBufferLen == 0;
			return readUnderlying();
		}
	}
	
	
	public void readFully(byte[] b) throws IOException {
		Objects.requireNonNull(b);
		checkByteAligned();
		for (int i = 0; i < b.length; i++)
			b[i] = (byte)readUint(8);
	}
	
	
	// Reads a byte from the byte buffer (if available) or from the underlying stream, returning either a uint8 or -1.
	private int readUnderlying() throws IOException {
		if (byteBufferIndex >= byteBufferLen) {
			if (byteBufferLen == -1)
				return -1;
			byteBufferStartPos += byteBufferLen;
			updateCrcs(0);
			byteBufferLen = readUnderlying(byteBuffer, 0, byteBuffer.length);
			crcStartIndex = 0;
			if (byteBufferLen <= 0)
				return -1;
			byteBufferIndex = 0;
		}
		assert byteBufferIndex < byteBufferLen;
		int temp = byteBuffer[byteBufferIndex] & 0xFF;
		byteBufferIndex++;
		return temp;
	}
	
	
	// 从底层基于字节的输入流最多读取 'len' 字节到给定数组的子区间。
	// 成功读取时返回 [0, len] 范围内的值，到达流末尾时返回 -1。
	protected abstract int readUnderlying(byte[] buf, int off, int len) throws IOException;
	
	
	/* -- CRC 计算 -- */
	
	public void resetCrcs() {
		checkByteAligned();
		crcStartIndex = byteBufferIndex - bitBufferLen / 8;
		crc8 = 0;
		crc16 = 0;
	}
	
	
	public int getCrc8() {
		checkByteAligned();
		updateCrcs(bitBufferLen / 8);
		if ((crc8 >>> 8) != 0)
			throw new AssertionError();
		return crc8;
	}
	
	
	public int getCrc16() {
		checkByteAligned();
		updateCrcs(bitBufferLen / 8);
		if ((crc16 >>> 16) != 0)
			throw new AssertionError();
		return crc16;
	}
	
	
	// 用 byteBuffer[crcStartIndex : byteBufferIndex - unusedTrailingBytes] 的数据更新两个 CRC 值。
	private void updateCrcs(int unusedTrailingBytes) {
		int end = byteBufferIndex - unusedTrailingBytes;
		for (int i = crcStartIndex; i < end; i++) {
			int b = byteBuffer[i] & 0xFF;
			crc8 = CRC8_TABLE[crc8 ^ b] & 0xFF;
			crc16 = CRC16_TABLE[(crc16 >>> 8) ^ b] ^ ((crc16 & 0xFF) << 8);
			assert (crc8 >>> 8) == 0;
			assert (crc16 >>> 16) == 0;
		}
		crcStartIndex = end;
	}
	
	
	/*-- Miscellaneous --*/
	
	// 注意：此类只使用内存、没有原生资源，并非必须
	// call the implementation of AbstractFlacLowLevelInput.close() here, but it's a good habit anyway.
	public void close() throws IOException {
		byteBuffer = null;
		byteBufferLen = -1;
		byteBufferIndex = -1;
		bitBuffer = 0;
		bitBufferLen = -1;
		crc8 = -1;
		crc16 = -1;
		crcStartIndex = -1;
	}
	
	
	
	/* ---- 常量表 ---- */
	
	// 用于 Rice 解码
	
	private static final int RICE_DECODING_TABLE_BITS = 13;  // 可配置，必须为正
	private static final int RICE_DECODING_TABLE_MASK = (1 << RICE_DECODING_TABLE_BITS) - 1;
	private static final byte[][] RICE_DECODING_CONSUMED_TABLES = new byte[31][1 << RICE_DECODING_TABLE_BITS];
	private static final int[][] RICE_DECODING_VALUE_TABLES = new int[31][1 << RICE_DECODING_TABLE_BITS];
	private static final int RICE_DECODING_CHUNK = 4;  // 可配置，必须为正，且 RICE_DECODING_CHUNK 乘 RICE_DECODING_TABLE_BITS 不超过 64
	
	static {
		for (int param = 0; param < RICE_DECODING_CONSUMED_TABLES.length; param++) {
			byte[] consumed = RICE_DECODING_CONSUMED_TABLES[param];
			int[] values = RICE_DECODING_VALUE_TABLES[param];
			for (int i = 0; ; i++) {
				int numBits = (i >>> param) + 1 + param;
				if (numBits > RICE_DECODING_TABLE_BITS)
					break;
				int bits = ((1 << param) | (i & ((1 << param) - 1)));
				int shift = RICE_DECODING_TABLE_BITS - numBits;
				for (int j = 0; j < (1 << shift); j++) {
					consumed[(bits << shift) | j] = (byte)numBits;
					values[(bits << shift) | j] = (i >>> 1) ^ -(i & 1);
				}
			}
			if (consumed[0] != 0)
				throw new AssertionError();
		}
	}
	
	
	// 用于 CRC 计算
	
	private static byte[] CRC8_TABLE  = new byte[256];
	private static char[] CRC16_TABLE = new char[256];
	
	static {
		for (int i = 0; i < CRC8_TABLE.length; i++) {
			int temp8 = i;
			int temp16 = i << 8;
			for (int j = 0; j < 8; j++) {
				temp8 = (temp8 << 1) ^ ((temp8 >>> 7) * 0x107);
				temp16 = (temp16 << 1) ^ ((temp16 >>> 15) * 0x18005);
			}
			CRC8_TABLE[i] = (byte)temp8;
			CRC16_TABLE[i] = (char)temp16;
		}
	}
	
}
