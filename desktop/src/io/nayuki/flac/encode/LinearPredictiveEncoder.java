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
import java.util.Arrays;
import java.util.Comparator;
import java.util.Objects;


/* 
 * Under the linear predictive coding (LPC) mode of some order, this provides size estimates on and bitstream encoding of audio sample data.
 */
final class LinearPredictiveEncoder extends SubframeEncoder {
	
	// Computes a good way to encode the given values under the linear predictive coding (LPC) mode of the given order,
	// 返回大小以及一个与输入参数关联的新编码器对象。这个最小化大小的过程
	// 搜索空间极大，无法保证得到绝对最优解。maxRiceOrder 参数
	// 由 Rice 编码器用来估计编码残差信号的大小，roundVars 参数控制
	// 有多少个不同系数会同时按向上与向下取整测试，导致指数级时间行为。
	public static SizeEstimate<SubframeEncoder> computeBest(long[] samples, int shift, int depth, int order, int roundVars, FastDotProduct fdp, int maxRiceOrder) {
		// 检查参数
		if (order < 1 || order > 32)
			throw new IllegalArgumentException();
		if (roundVars < 0 || roundVars > order || roundVars > 30)
			throw new IllegalArgumentException();
		
		LinearPredictiveEncoder enc = new LinearPredictiveEncoder(samples, shift, depth, order, fdp);
		samples = shiftRight(samples, shift);
		
		final double[] residues;
		Integer[] indices = null;
		int scaler = 1 << enc.coefShift;
		if (roundVars > 0) {
			residues = new double[order];
			indices = new Integer[order];
			for (int i = 0; i < order; i++) {
				residues[i] = Math.abs(Math.round(enc.realCoefs[i] * scaler) - enc.realCoefs[i] * scaler);
				indices[i] = i;
			}
			Arrays.sort(indices, new LinearPredictiveEncoderAnon901(residues));
		} else
			residues = null;
		
		long bestSize = Long.MAX_VALUE;
		int[] bestCoefs = enc.coefficients.clone();
		for (int i = 0; i < (1 << roundVars); i++) {
			for (int j = 0; j < roundVars; j++) {
				int k = indices[j];
				double coef = enc.realCoefs[k];
				int val;
				if (((i >>> j) & 1) == 0)
					val = (int)Math.floor(coef * scaler);
				else
					val = (int)Math.ceil(coef * scaler);
				enc.coefficients[order - 1 - k] = Math.max(Math.min(val, (1 << (enc.coefDepth - 1)) - 1), -(1 << (enc.coefDepth - 1)));
			}
			
			long[] newData = roundVars > 0 ? samples.clone() : samples;
			applyLpc(newData, enc.coefficients, enc.coefShift);
			long temp = RiceEncoder.computeBestSizeAndOrder(newData, order, maxRiceOrder);
			long size = 1 + 6 + 1 + shift + order * depth + (temp >>> 4);
			if (size < bestSize) {
				bestSize = size;
				bestCoefs = enc.coefficients.clone();
				enc.riceOrder = (int)(temp & 0xF);
			}
		}
		enc.coefficients = bestCoefs;
		return new SizeEstimate<SubframeEncoder>(bestSize, enc);
	}
	
	
	
	private final int order;
	private final double[] realCoefs;
	private int[] coefficients;
	private final int coefDepth;
	private final int coefShift;
	public int riceOrder;
	
	
	public LinearPredictiveEncoder(long[] samples, int shift, int depth, int order, FastDotProduct fdp) {
		super(shift, depth);
		int numSamples = samples.length;
		if (order < 1 || order > 32 || numSamples < order)
			throw new IllegalArgumentException();
		this.order = order;
		
		// 建立矩阵以求解线性最小二乘问题
		double[][] matrix = new double[order][order + 1];
		for (int r = 0; r < matrix.length; r++) {
			for (int c = 0; c < matrix[r].length; c++) {
				double val;
				if (c >= r)
					val = fdp.dotProduct(r, c, samples.length - order);
				else
					val = matrix[c][r];
				matrix[r][c] = val;
			}
		}
		
		// 求解矩阵，然后考察系数范围
		realCoefs = solveMatrix(matrix);
		double maxCoef = 0;
		for (double x : realCoefs)
			maxCoef = Math.max(Math.abs(x), maxCoef);
		int wholeBits = maxCoef >= 1 ? (int)(Math.log(maxCoef) / Math.log(2)) + 1 : 0;
		
		// 量化并保存系数
		coefficients = new int[order];
		coefDepth = 15;  // 最大可能的
		coefShift = coefDepth - 1 - wholeBits;
		for (int i = 0; i < realCoefs.length; i++) {
			double coef = realCoefs[realCoefs.length - 1 - i];
			int val = (int)Math.round(coef * (1 << coefShift));
			coefficients[i] = Math.max(Math.min(val, (1 << (coefDepth - 1)) - 1), -(1 << (coefDepth - 1)));
		}
	}
	
	
	// Solves an n * (n+1) augmented matrix (which modifies its values as a side effect),
	// 返回长度为 n 的新解向量。
	private static double[] solveMatrix(double[][] mat) {
		// 高斯-约当消元算法
		int rows = mat.length;
		int cols = mat[0].length;
		if (rows + 1 != cols)
			throw new IllegalArgumentException();
		
		// 前向消元
		int numPivots = 0;
		for (int j = 0; j < rows && numPivots < rows; j++) {
			int pivotRow = rows;
			double pivotMag = 0;
			for (int i = numPivots; i < rows; i++) {
				if (Math.abs(mat[i][j]) > pivotMag) {
					pivotMag = Math.abs(mat[i][j]);
					pivotRow = i;
				}
			}
			if (pivotRow == rows)
				continue;
			
			double[] temp = mat[numPivots];
			mat[numPivots] = mat[pivotRow];
			mat[pivotRow] = temp;
			pivotRow = numPivots;
			numPivots++;
			
			double factor = mat[pivotRow][j];
			for (int k = 0; k < cols; k++)
				mat[pivotRow][k] /= factor;
			mat[pivotRow][j] = 1;
			
			for (int i = pivotRow + 1; i < rows; i++) {
				factor = mat[i][j];
				for (int k = 0; k < cols; k++)
					mat[i][k] -= mat[pivotRow][k] * factor;
				mat[i][j] = 0;
			}
		}
		
		// 回代
		double[] result = new double[rows];
		for (int i = numPivots - 1; i >= 0; i--) {
			int pivotCol = 0;
			while (pivotCol < cols && mat[i][pivotCol] == 0)
				pivotCol++;
			if (pivotCol == cols)
				continue;
			result[pivotCol] = mat[i][cols - 1];
			
			for (int j = i - 1; j >= 0; j--) {
				double factor = mat[j][pivotCol];
				for (int k = 0; k < cols; k++)
					mat[j][k] -= mat[i][k] * factor;
				mat[j][pivotCol] = 0;
			}
		}
		return result;
	}
	
	
	public void encode(long[] samples, BitOutputStream out) throws IOException {
		Objects.requireNonNull(samples);
		Objects.requireNonNull(out);
		if (samples.length < order)
			throw new IllegalArgumentException();
		
		writeTypeAndShift(32 + order - 1, out);
		samples = shiftRight(samples, sampleShift);
		
		for (int i = 0; i < order; i++)  // Warmup
			writeRawSample(samples[i], out);
		out.writeInt(4, coefDepth - 1);
		out.writeInt(5, coefShift);
		for (int x : coefficients)
			out.writeInt(coefDepth, x);
		applyLpc(samples, coefficients, coefShift);
		RiceEncoder.encode(samples, order, riceOrder, out);
	}
	
	
	
	/* ---- 静态辅助函数 ---- */
	
	// 对 data[coefs.length : data.length] 施加线性预测，使 newdata[i] 等于
	// data[i] - ((data[i-1]*coefs[0] + data[i-2]*coefs[1] + ... + data[i-coefs.length]*coefs[coefs.length]) >> shift).
	// 按 FLAC 参数，每个 data[i] 必须能放入有符号 33 位整数，每个 coef 必须能放入有符号 int15，且 coefs.length 不超过 32。
	// 满足这些前提时，可保证计算与结果不会发生算术溢出，
	// 且写回 data 数组的每个值都能放入有符号 int53。
	static void applyLpc(long[] data, int[] coefs, int shift) {
		// 严格检查参数与数组
		Objects.requireNonNull(data);
		Objects.requireNonNull(coefs);
		if (coefs.length > 32 || shift < 0 || shift > 63)
			throw new IllegalArgumentException();
		for (long x : data) {
			x >>= 32;
			if (x != 0 && x != -1)  // 检查是否能放入有符号 int33
				throw new IllegalArgumentException();
		}
		for (int x : coefs) {
			x >>= 14;
			if (x != 0 && x != -1)  // 检查是否能放入有符号 int15
				throw new IllegalArgumentException();
		}
		
		// 执行 LPC 卷积或 FIR
		for (int i = data.length - 1; i >= coefs.length; i--) {
			long sum = 0;
			for (int j = 0; j < coefs.length; j++)
				sum += data[i - 1 - j] * coefs[j];
			long val = data[i] - (sum >> shift);
			if ((val >> 52) != 0 && (val >> 52) != -1)  // 检查是否能放入有符号 int53
				throw new AssertionError();
			data[i] = val;
		}
	}
	
	
	// 返回新数组，其中每个 result[i] = data[i] 右移 shift 位。
	static long[] shiftRight(long[] data, int shift) {
		Objects.requireNonNull(data);
		if (shift < 0 || shift > 63)
			throw new IllegalArgumentException();
		long[] result = new long[data.length];
		for (int i = 0; i < data.length; i++)
			result[i] = data[i] >> shift;
		return result;
	}
	
}
