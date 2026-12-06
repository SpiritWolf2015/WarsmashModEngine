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
import java.util.Objects;


/* 计算或估计残差向量的编码大小，并执行到输出流的编码。
 */
final class RiceEncoder {
	
	/* ---- 大小计算函数 --- */
	
	// 计算编码 data[warmup : data.length] 中数值所需的最佳位数与分区阶数。
	// 该子区间内每个值都必须能放入有符号 53 位整数，结果按
	// ((bestSize << 4) | bestOrder), where bestSize is an unsigned integer and bestOrder is a uint4.
	// 注意所搜索的分区阶数以及由此得到的 bestOrder 都在范围 [0, maxPartOrder] 内。
	public static long computeBestSizeAndOrder(long[] data, int warmup, int maxPartOrder) {
		// 严格检查参数
		Objects.requireNonNull(data);
		if (warmup < 0 || warmup > data.length)
			throw new IllegalArgumentException();
		if (maxPartOrder < 0 || maxPartOrder > 15)
			throw new IllegalArgumentException();
		for (long x : data) {
			x >>= 52;
			if (x != 0 && x != -1)  // 检查是否能放入有符号 int53
				throw new IllegalArgumentException();
		}
		
		long bestSize = Integer.MAX_VALUE;
		int bestOrder = -1;
		
		int[] escapeBits = null;
		int[] bitsAtParam = null;
		for (int order = maxPartOrder; order >= 0; order--) {
			int partSize = data.length >>> order;
			if ((partSize << order) != data.length || partSize < warmup)
				continue;
			int numPartitions = 1 << order;
			
			if (escapeBits == null) {  // 且 bitsAtParam 为 null
				escapeBits = new int[numPartitions];
				bitsAtParam = new int[numPartitions * 16];
				for (int i = warmup; i < data.length; i++) {
					int j = i / partSize;
					long val = data[i];
					escapeBits[j] = Math.max(65 - Long.numberOfLeadingZeros(val ^ (val >> 63)), escapeBits[j]);
					val = (val >= 0) ? (val << 1) : (((-val) << 1) - 1);
					for (int param = 0; param < 15; param++, val >>>= 1)
						bitsAtParam[param + j * 16] += val + 1 + param;
				}
			} else {  // 两个数组都非 null
				// Logically halve the size of both arrays (but without reallocating to the true new size)
				for (int i = 0; i < numPartitions; i++) {
					int j = i << 1;
					escapeBits[i] = Math.max(escapeBits[j], escapeBits[j + 1]);
					for (int param = 0; param < 15; param++)
						bitsAtParam[param + i * 16] = bitsAtParam[param + j * 16] + bitsAtParam[param + (j + 1) * 16];
				}
			}
			
			long size = 4 + (4 << order);
			for (int i = 0; i < numPartitions; i++) {
				int min = Integer.MAX_VALUE;
				if (escapeBits[i] <= 31)
					min = 5 + escapeBits[i] * (partSize - (i == 0 ? warmup : 0));
				for (int param = 0; param < 15; param++)
					min = Math.min(bitsAtParam[param + i * 16], min);
				size += min;
			}
			if (size < bestSize) {
				bestSize = size;
				bestOrder = order;
			}
		}
		
		if (bestSize == Integer.MAX_VALUE || (bestOrder >>> 4) != 0)
			throw new AssertionError();
		return bestSize << 4 | bestOrder;
	}
	
	
	// 计算以最优 Rice 参数编码数值序列
	// data[start : end] 所需的位数。
	private static long computeBestSizeAndParam(long[] data, int start, int end) {
		assert data != null && 0 <= start && start <= end && end <= data.length;
		
		// 使用转义码
		int bestParam;
		long bestSize;
		{
			long accumulator = 0;
			for (int i = start; i < end; i++) {
				long val = data[i];
				accumulator |= val ^ (val >> 63);
			}
			int numBits = 65 - Long.numberOfLeadingZeros(accumulator);
			assert 1 <= numBits && numBits <= 65;
			if (numBits <= 31) {
				bestSize = 4 + 5 + (end - start) * numBits;
				bestParam = 16 + numBits;
				if ((bestParam >>> 6) != 0)
					throw new AssertionError();
			} else {
				bestSize = Long.MAX_VALUE;
				bestParam = 0;
			}
		}
		
		// 使用 Rice 编码
		for (int param = 0; param <= 14; param++) {
			long size = 4;
			for (int i = start; i < end; i++) {
				long val = data[i];
				if (val >= 0)
					val <<= 1;
				else
					val = ((-val) << 1) - 1;
				size += (val >>> param) + 1 + param;
			}
			if (size < bestSize) {
				bestSize = size;
				bestParam = param;
			}
		}
		return bestSize << 6 | bestParam;
	}
	
	
	
	/* ---- 数据编码函数 --- */
	
	// 以恰当选择的阶数与 Rice 参数编码数值序列 data[warmup : data.length]。
	// data 中每个值都必须能放入有符号 53 位整数。
	public static void encode(long[] data, int warmup, int order, BitOutputStream out) throws IOException {
		// 严格检查参数
		Objects.requireNonNull(data);
		Objects.requireNonNull(out);
		if (warmup < 0 || warmup > data.length)
			throw new IllegalArgumentException();
		if (order < 0 || order > 15)
			throw new IllegalArgumentException();
		for (long x : data) {
			x >>= 52;
			if (x != 0 && x != -1)  // 检查是否能放入有符号 int53
				throw new IllegalArgumentException();
		}
		
		out.writeInt(2, 0);
		out.writeInt(4, order);
		int numPartitions = 1 << order;
		int start = warmup;
		int end = data.length >>> order;
		for (int i = 0; i < numPartitions; i++) {
			int param = (int)computeBestSizeAndParam(data, start, end) & 0x3F;
			encode(data, start, end, param, out);
			start = end;
			end += data.length >>> order;
		}
	}
	
	
	// 以给定 Rice 参数编码数值序列 data[start : end]。
	private static void encode(long[] data, int start, int end, int param, BitOutputStream out) throws IOException {
		assert 0 <= param && param <= 31 && data != null && out != null;
		assert 0 <= start && start <= end && end <= data.length;
		
		if (param < 15) {
			out.writeInt(4, param);
			for (int j = start; j < end; j++)
				writeRiceSignedInt(data[j], param, out);
		} else {
			out.writeInt(4, 15);
			int numBits = param - 16;
			out.writeInt(5, numBits);
			for (int j = start; j < end; j++)
				out.writeInt(numBits, (int)data[j]);
		}
	}
	
	
	private static void writeRiceSignedInt(long val, int param, BitOutputStream out) throws IOException {
		assert 0 <= param && param <= 31 && out != null;
		assert (val >> 52) == 0 || (val >> 52) == -1;  // 能放入有符号 int53
		
		long unsigned = val >= 0 ? val << 1 : ((-val) << 1) - 1;
		int unary = (int)(unsigned >>> param);
		for (int i = 0; i < unary; i++)
			out.writeInt(1, 0);
		out.writeInt(1, 1);
		out.writeInt(param, (int)unsigned);
	}
	
}
