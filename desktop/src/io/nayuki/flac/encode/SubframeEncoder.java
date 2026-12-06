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


/* 计算或估计音频采样子帧的编码大小，并执行到输出流的编码。
 */
public abstract class SubframeEncoder {
	
	/* ---- 静态函数 ---- */
	
	// 在给定搜索条件下，按给定采样深度计算或估计编码给定音频采样数据向量的最佳方式，
	// 返回大小估计以及与该大小关联的新编码器对象。
	public static SizeEstimate<SubframeEncoder> computeBest(long[] samples, int sampleDepth, SearchOptions opt) {
		// 检查参数
		Objects.requireNonNull(samples);
		if (sampleDepth < 1 || sampleDepth > 33)
			throw new IllegalArgumentException();
		Objects.requireNonNull(opt);
		for (long x : samples) {
			x >>= sampleDepth - 1;
			if (x != 0 && x != -1)  // 检查输入是否真的符合所指明的采样深度
				throw new IllegalArgumentException();
		}
		
		// 可能时用常量方式编码
		SizeEstimate<SubframeEncoder> result = ConstantEncoder.computeBest(samples, 0, sampleDepth);
		if (result != null)
			return result;
		
		// 检测末尾零位的个数
		int shift = computeWastedBits(samples);
		
		// 先以逐字方式作为兜底
		result = VerbatimEncoder.computeBest(samples, shift, sampleDepth);
		
		// 尝试固定预测编码
		for (int order = opt.minFixedOrder; 0 <= order && order <= opt.maxFixedOrder; order++) {
			SizeEstimate<SubframeEncoder> temp = FixedPredictionEncoder.computeBest(
				samples, shift, sampleDepth, order, opt.maxRiceOrder);
			result = result.minimum(temp);
		}
		
		// 尝试线性预测编码
		FastDotProduct fdp = new FastDotProduct(samples, Math.max(opt.maxLpcOrder, 0));
		for (int order = opt.minLpcOrder; 0 <= order && order <= opt.maxLpcOrder; order++) {
			SizeEstimate<SubframeEncoder> temp = LinearPredictiveEncoder.computeBest(
				samples, shift, sampleDepth, order, Math.min(opt.lpcRoundVariables, order), fdp, opt.maxRiceOrder);
			result = result.minimum(temp);
		}
		
		// 返回找到的位长最短的编码器
		return result;
	}
	
	
	// 查看数组中每个值并计算末尾二进制零的最小数量
	// among all the elements. For example, computedwastedBits({0b10, 0b10010, 0b1100}) = 1.
	// If there are no elements or every value is zero (the former actually implies the latter), then
	// 返回值为 0。这是因为每个零值都有无穷多个末尾零。
	private static int computeWastedBits(long[] data) {
		Objects.requireNonNull(data);
		long accumulator = 0;
		for (long x : data)
			accumulator |= x;
		if (accumulator == 0)
			return 0;
		else {
			int result = Long.numberOfTrailingZeros(accumulator);
			assert 0 <= result && result <= 63;
			return result;
		}
	}
	
	
	
	/* ---- 实例成员 ---- */
	
	protected final int sampleShift;  // 每个采样右移的位数，范围 [0, sampleDepth]。
	protected final int sampleDepth;  // 规定每个音频采样都能放入该宽度的有符号整数，范围 [1, 33]。
	
	
	// Constructs a subframe encoder on some data array with the given right shift (wasted bits) and sample depth.
	// 注意数组每个元素都必须能放入有符号 depth 位整数，且至少有 'shift' 个末尾二进制零。
	// After the encoder object is created and when encode() is called, it must receive the same array length and values (but the object reference can be different).
	// 子帧编码器不应保留对采样数据数组的引用，因为上层编码器可能请求并
	// 保留许多与编码器对象关联的大小估计，而最终只使用其中少量编码器对象。
	protected SubframeEncoder(int shift, int depth) {
		if (depth < 1 || depth > 33 || shift < 0 || shift > depth)
			throw new IllegalArgumentException();
		sampleShift = shift;
		sampleDepth = depth;
	}
	
	
	// 把给定的音频采样数据向量编码到给定的位输出流，
	// using the current encoding method (dictated by subclasses and field values).
	// This requires the data array to have the same values (but not necessarily be the same object reference)
	// 所用数组与创建该编码器对象时传入构造器的数组相同。
	public abstract void encode(long[] samples, BitOutputStream out) throws IOException;
	
	
	// 按给定参数把子帧头写到给定输出流，
	// type code (uint6) and this object's sampleShift field (a.k.a. wasted bits per sample).
	protected final void writeTypeAndShift(int type, BitOutputStream out) throws IOException {
		// 检查参数
		if ((type >>> 6) != 0)
			throw new IllegalArgumentException();
		Objects.requireNonNull(out);
		
		// 写出若干字段
		out.writeInt(1, 0);
		out.writeInt(6, type);
		
		// 以准一元编码写出移位值
		if (sampleShift == 0)
			out.writeInt(1, 0);
		else {
			out.writeInt(1, 1);
			for (int i = 0; i < sampleShift - 1; i++)
				out.writeInt(1, 0);
			out.writeInt(1, 1);
		}
	}
	
	
	// Writes the given value to the output stream as a signed (sampleDepth-sampleShift) bit integer.
	// 注意要写出的值等于原始采样值右移 sampleShift 位。
	protected final void writeRawSample(long val, BitOutputStream out) throws IOException {
		int width = sampleDepth - sampleShift;
		if (width < 1 || width > 33)
			throw new IllegalStateException();
		long temp = val >> (width - 1);
		if (temp != 0 && temp != -1)
			throw new IllegalArgumentException();
		if (width <= 32)
			out.writeInt(width, (int)val);
		else {  // width == 33
			out.writeInt(1, (int)(val >>> 32));
			out.writeInt(32, (int)val);
		}
	}
	
	
	
	/* ---- 辅助结构 ---- */
	
	// 表示如何搜索子帧编码参数的选项，由
	// SubframeEncoder.computeBest() and indirectly by its sub-calls. Objects of this class are immutable.

	
}
