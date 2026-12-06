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

import java.util.Objects;


/* 通过避免冗余算术运算来加速信号向量自相关的计算，作为 LinearPredictiveEncoder 的辅助类。此类对象本意不可变，但因保存了调用方控制数组的引用而未做私有拷贝，无法强制保证。
 */
final class FastDotProduct {
	
	/*---- Fields ----*/
	
	// 非 null，且 precomputed.length 不超过 data.length。
	private long[] data;
	
	// precomputed[i] = dotProduct(0, i, data.length - i). In other words, it is the sum
	// 下标相差 i 的所有无序元素对的乘积之和。
	private double[] precomputed;
	
	
	
	/*---- Constructors ----*/
	
	// 在给定数组上以给定的最大下标差构造快速点积计算器。
	// 这会预计算一些点积并缓存，使后续查询能更快得到答案。
	// 为避免复制整个向量的开销，本对象保存了数组的引用。
	// The values from data array are still needed when dotProduct() is called, thus no other code is allowed to modify the values.
	public FastDotProduct(long[] data, int maxDelta) {
		// 检查参数
		this.data = Objects.requireNonNull(data);
		if (maxDelta < 0 || maxDelta >= data.length)
			throw new IllegalArgumentException();
		
		// 预计算一些点积
		precomputed = new double[maxDelta + 1];
		for (int i = 0; i < precomputed.length; i++) {
			double sum = 0;
			for (int j = 0; i + j < data.length; j++)
				sum += (double)data[j] * data[i + j];
			precomputed[i] = sum;
		}
	}
	
	
	
	/*---- Methods ----*/
	
	// 返回 data[off0 : off0 + len] 与 data[off1 : off1 + len] 的点积，
	// 即 data[off0]*data[off1] + data[off0+1]*data[off1+1] + ... + data[off0+len-1]*data[off1+len-1]，
	// 可能有舍入误差。注意所有端点都必须落在边界内
	// of the data array. Also, this method requires abs(off0 - off1) <= maxDelta.
	public double dotProduct(int off0, int off1, int len) {
		if (off0 > off1)  // 对称情形
			return dotProduct(off1, off0, len);
		
		// 检查参数
		if (off0 < 0 || off1 < 0 || len < 0 || data.length - len < off1)
			throw new IndexOutOfBoundsException();
		assert off0 <= off1;
		int delta = off1 - off0;
		if (delta > precomputed.length)
			throw new IllegalArgumentException();
		
		// 累加少量要从预计算和中减去的乘积
		double removal = 0;
		for (int i = 0; i < off0; i++)
			removal += (double)data[i] * data[i + delta];
		for (int i = off1 + len; i < data.length; i++)
			removal += (double)data[i] * data[i - delta];
		return precomputed[delta] - removal;
	}
	
}
