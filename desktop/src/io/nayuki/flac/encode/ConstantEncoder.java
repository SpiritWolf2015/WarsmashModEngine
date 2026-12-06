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


/* 在常量编码模式下，提供对音频采样数据的大小计算与比特流编码。注意与其它完全通用的子帧编码器不同，并非所有数据都能用常量模式编码；编码大小取决于移位与位深，而与数据长度或内容无关。
 */
final class ConstantEncoder extends SubframeEncoder {
	
	// 计算在常量编码模式下编码给定值的最佳方式，
	// 返回精确大小以及一个与输入参数关联的新编码器对象。
	// 但若采样数据不是常量，则改为返回 null，
	// 以表示无法用该模式表示这些数据。
	public static SizeEstimate<SubframeEncoder> computeBest(long[] samples, int shift, int depth) {
		if (!isConstant(samples))
			return null;
		ConstantEncoder enc = new ConstantEncoder(samples, shift, depth);
		long size = 1 + 6 + 1 + shift + depth;
		return new SizeEstimate<SubframeEncoder>(size, enc);
	}
	
	
	// 按给定数据、右移位数与采样深度构造常量编码器。
	public ConstantEncoder(long[] samples, int shift, int depth) {
		super(shift, depth);
	}
	
	
	// 把给定的音频采样数据向量按指定方式编码到给定的位输出流
	// the this encoding method (and the superclass fields sampleShift and sampleDepth).
	// This requires the data array to have the same values (but not necessarily
	// the same object reference) as the array that was passed to the constructor.
	public void encode(long[] samples, BitOutputStream out) throws IOException {
		if (!isConstant(samples))
			throw new IllegalArgumentException("Data is not constant-valued");
		if ((samples[0] >> sampleShift) << sampleShift != samples[0])
			throw new IllegalArgumentException("Invalid shift value for data");
		writeTypeAndShift(0, out);
		writeRawSample(samples[0] >> sampleShift, out);
	}
	
	
	// 当且仅当数组中唯一值的集合大小恰为 1 时返回 true。纯函数。
	private static boolean isConstant(long[] data) {
		if (data.length == 0)
			return false;
		long val = data[0];
		for (long x : data) {
			if (x != val)
				return false;
		}
		return true;
	}
	
}
