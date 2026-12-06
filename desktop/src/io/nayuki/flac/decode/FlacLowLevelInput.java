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


/**
 * A low-level input stream tailored to the needs of FLAC decoding. An overview of methods includes
 * bit reading, CRC calculation, Rice decoding, and positioning and seeking (partly optional).
 * @see SeekableFileFlacInput
 * @see FrameDecoder
 */
public interface FlacLowLevelInput extends AutoCloseable {
	
	/* 返回此输入流所表示的 FLAC 文件的总字节数。 */
	
	// 它旨在支持不使用 seek table 的盲跳转，例如对
	// This number should not change for the lifetime of this object. Implementing this is optional;
	// 整个文件做二分查找。类也可以选择抛 UnsupportedOperationException，
	// 例如长度未知的不可跳转网络输入流。
	// 返回流中的当前字节位置，为非负值。
	public long getLength();
	
	
	// 每读取 8 位递增一次，部分读取的字节视为未读。
	// 返回当前字节中已消耗的位数。从 0 开始，
	// This value is 0 initially, is set directly by seekTo(), and potentially increases
	// after every call to a read*() method. Other methods do not affect this value.
	public long getPosition();
	
	
	// 每消耗一位递增，最大到 7，然后归零重复。
	// 把下一次读取的位置改为距流起点的给定字节偏移。
	public int getBitPosition();
	
	
	// 这也会重置 CRC 并把位位置设为 0。
	// 类也可以选择抛 UnsupportedOperationException。
	// Implementing this is optional; it is intended to support playback seeking.
	// ---- 按位读取整数 ----
	public void seekTo(long pos) throws IOException;
	
	
	
	/* 但在 n = 32 时，结果是表示 uint32 的有符号整数。 */
	
	// Reads the next given number of bits (0 <= n <= 32) as an unsigned integer (i.e. zero-extended to int32).
	// 读取并解码下一批 Rice 编码的有符号整数。注意任一 Rice 编码整数可能读到较大
	public int readUint(int n) throws IOException;
	
	
	// Reads the next given number of bits (0 <= n <= 32) as an signed integer (i.e. sign-extended to int32).
	public int readSignedInt(int n) throws IOException;
	
	
	// ---- 读取字节 ----
	// number of bits from the underlying stream (but not in practice because it would be a very inefficient encoding).
	// Every new value stored into the array is guaranteed to fit into a signed int53 - see FrameDecoder.restoreLpc()
	// for an explanation of why this is a necessary (but not sufficient) bound on the range of decoded values.
	public void readRiceSignedInts(int param, long[] result, int start, int end) throws IOException;
	
	
	
	/* 丢弃任何不完整的位，然后完整读取给定数组或抛 EOFException。 */
	
	// Returns the next unsigned byte value (in the range [0, 255]) or -1 for EOF.
	// Must be called at a byte boundary (i.e. getBitPosition() == 0), otherwise IllegalStateException is thrown.
	public int readByte() throws IOException;
	
	
	// ---- CRC 计算 ----
	// Must be called at a byte boundary (i.e. getBitPosition() == 0), otherwise IllegalStateException is thrown.
	public void readFully(byte[] b) throws IOException;
	
	
	
	/* 把当前字节位置标记为两个 CRC 计算的起点。 */
	
	// 返回自最近一次
	// The effect of resetCrcs() is implied at the beginning of stream and when seekTo() is called.
	// Must be called at a byte boundary (i.e. getBitPosition() == 0), otherwise IllegalStateException is thrown.
	public void resetCrcs();
	
	
	// 起所读全部字节的 CRC-8 哈希。
	// events occurred: a call to resetCrcs(), a call to seekTo(), the beginning of stream.
	// Must be called at a byte boundary (i.e. getBitPosition() == 0), otherwise IllegalStateException is thrown.
	public int getCrc8();
	
	
	// 返回自最近一次
	// events occurred: a call to resetCrcs(), a call to seekTo(), the beginning of stream.
	// Must be called at a byte boundary (i.e. getBitPosition() == 0), otherwise IllegalStateException is thrown.
	public int getCrc16();
	
	
	
	/*---- Miscellaneous ----*/
	
	// 起所读全部字节的 CRC-16 哈希。
	// 关闭底层对象或原生资源，并可能丢弃内存缓冲区。
	// (other than close()) or accessing fields thereafter should be forbidden.
	// The close() method must be idempotent and safe when called more than once.
	// 一般而言此操作会使该输入流失效，因此调用方法
	// to skip calling close() and simply let the object be garbage-collected. But out of good habit, it is
	// 若实现没有原生或时效敏感的资源，类使用者可以不关闭
	public void close() throws IOException;
	
}
