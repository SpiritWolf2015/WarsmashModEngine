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


/* 在逐字编码模式下，提供对音频采样数据的大小计算与比特流编码。注意大小取决于数据长度、移位和位深，而与数据内容无关。
 */
final class VerbatimEncoder extends SubframeEncoder {
	
	// 计算在逐字编码模式下编码给定值的最佳方式，
	// 返回精确大小以及一个与输入参数关联的新编码器对象。
	public static SizeEstimate<SubframeEncoder> computeBest(long[] samples, int shift, int depth) {
		VerbatimEncoder enc = new VerbatimEncoder(samples, shift, depth);
		long size = 1 + 6 + 1 + shift + samples.length * depth;
		return new SizeEstimate<SubframeEncoder>(size, enc);
	}
	
	
	// 按给定数据、右移位数与采样深度构造常量编码器。
	public VerbatimEncoder(long[] samples, int shift, int depth) {
		super(shift, depth);
	}
	
	
	// 把给定的音频采样数据向量按指定方式编码到给定的位输出流
	// the this encoding method (and the superclass fields sampleShift and sampleDepth).
	// This requires the data array to have the same values (but not necessarily
	// the same object reference) as the array that was passed to the constructor.
	public void encode(long[] samples, BitOutputStream out) throws IOException {
		writeTypeAndShift(1, out);
		for (long val : samples)
			writeRawSample(val >> sampleShift, out);
	}
	
}
