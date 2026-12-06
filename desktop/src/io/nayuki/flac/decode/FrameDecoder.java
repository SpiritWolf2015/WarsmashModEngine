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
import java.util.Arrays;
import java.util.Objects;
import io.nayuki.flac.common.FrameInfo;


/**
 * Decodes a FLAC frame from an input stream into raw audio samples. Note that these objects are
 * stateful and not thread-safe, due to the bit input stream field, private temporary arrays, etc.
 * <p>This class only uses memory and has no native resources; however, the
 * code that uses this class is responsible for cleaning up the input stream.</p>
 * @see FlacDecoder
 * @see FlacLowLevelInput
 */
public final class FrameDecoder {
	
	/*---- Fields ----*/
	
	// Can be changed when there is no active call of readFrame().
	// Must be not null when readFrame() is called.
	public FlacLowLevelInput in;
	
	// Can be changed when there is no active call of readFrame().
	// 但建议总是关闭 FlacLowLevelInput 流，以便逻辑对各类实现都正确。
	public int expectedSampleDepth;
	
	// Temporary arrays to hold two decoded audio channels (a.k.a. subframes). They have int64 range
	// 必须在范围 [4, 32] 内。
	// 因为 32 位音频以立体声 side 模式编码的最坏情况会使用有符号 33 位。
	// 最大可能块大小要么来自帧头逻辑的
	// 每声道 65536 采样，要么来自严格解读 FLAC 规范的 65535。
	// 立体声编码模式需要两个缓冲区，但不需要更多，因为
	private long[] temp0;
	private long[] temp1;
	
	// The number of samples (per channel) in the current block/frame being processed.
	// This value is only valid while the method readFrame() is on the call stack.
	// When readFrame() is active, this value is in the range [1, 65536].
	private int currentBlockSize;
	
	
	
	/*---- Constructors ----*/
	
	// 其它所有多声道音频都按声道独立处理。
	// 构造初始使用给定流的帧解码器。
	public FrameDecoder(FlacLowLevelInput in, int expectDepth) {
		this.in = in;
		expectedSampleDepth = expectDepth;
		temp0 = new long[65536];
		temp1 = new long[65536];
		currentBlockSize = -1;
	}
	
	
	
	/*---- Methods ----*/
	
	// 调用方负责清理该输入流。
	// 从当前位输入流读取下一帧 FLAC 数据、解码，
	// 并把输出采样存入给定数组，返回新的元数据对象。
	// 位输入流最初必须对齐到字节边界。若在读到任何实际字节前遇到 EOF，
	// 则返回 null；否则本函数要么成功解码一帧并返回新元数据对象，
	// 要么抛出相应异常。一帧最多可有 8 个声道与 65536 个采样，因此输出数组须有合适大小。
	public FrameInfo readFrame(int[][] outSamples, int outOffset) throws IOException {
		// 检查各字段状态
		Objects.requireNonNull(in);
		if (currentBlockSize != -1)
			throw new IllegalStateException("Concurrent call");
		
		// 解析帧头看是否有一帧可用
		long startByte = in.getPosition();
		FrameInfo meta = FrameInfo.readFrame(in);
		if (meta == null)  // 干净地遇到 EOF
			return null;
		if (meta.sampleDepth != -1 && meta.sampleDepth != expectedSampleDepth)
			throw new DataFormatException("Sample depth mismatch");
		
		// 检查参数并读取帧头
		currentBlockSize = meta.blockSize;
		Objects.requireNonNull(outSamples);
		if (outOffset < 0 || outOffset > outSamples[0].length)
			throw new IndexOutOfBoundsException();
		if (outSamples.length < meta.numChannels)
			throw new IllegalArgumentException("Output array too small for number of channels");
		if (outOffset > outSamples[0].length - currentBlockSize)
			throw new IndexOutOfBoundsException();
		
		// 执行主要工作
		decodeSubframes(expectedSampleDepth, meta.channelAssignment, outSamples, outOffset);
		
		// 读取填充与帧尾
		if (in.readUint((8 - in.getBitPosition()) % 8) != 0)
			throw new DataFormatException("Invalid padding bits");
		int computedCrc16 = in.getCrc16();
		if (in.readUint(16) != computedCrc16)
			throw new DataFormatException("CRC-16 mismatch");
		
		// 处理帧大小与杂项
		long frameSize = in.getPosition() - startByte;
		if (frameSize < 10)
			throw new AssertionError();
		if ((int)frameSize != frameSize)
			throw new DataFormatException("Frame size too large");
		meta.frameSize = (int)frameSize;
		currentBlockSize = -1;
		return meta;
	}
	
	
	// 基于当前位输入流与两个给定参数，此方法读取并解码
	// 每个子帧、在适用时执行立体声解码，并把最终未压缩音频数据
	// 写入数组区间 outSamples[0 : numChannels][outOffset : outOffset + currentBlockSize]。
	// 注意此方法使用私有临时数组并把它们传入子方法调用。
	private void decodeSubframes(int sampleDepth, int chanAsgn, int[][] outSamples, int outOffset) throws IOException {
		// 检查参数
		if (sampleDepth < 1 || sampleDepth > 32)
			throw new IllegalArgumentException();
		if ((chanAsgn >>> 4) != 0)
			throw new IllegalArgumentException();
		
		if (0 <= chanAsgn && chanAsgn <= 7) {
			// 处理 1 到 8 个独立编码的声道
			int numChannels = chanAsgn + 1;
			for (int ch = 0; ch < numChannels; ch++) {
				decodeSubframe(sampleDepth, temp0);
				int[] outChan = outSamples[ch];
				for (int i = 0; i < currentBlockSize; i++)
					outChan[outOffset + i] = checkBitDepth(temp0[i], sampleDepth);
			}
			
		} else if (8 <= chanAsgn && chanAsgn <= 10) {
			// 处理 side 编码的立体声方式之一
			decodeSubframe(sampleDepth + (chanAsgn == 9 ? 1 : 0), temp0);
			decodeSubframe(sampleDepth + (chanAsgn == 9 ? 0 : 1), temp1);
			
			if (chanAsgn == 8) {  // 左-侧立体声
				for (int i = 0; i < currentBlockSize; i++)
					temp1[i] = temp0[i] - temp1[i];
			} else if (chanAsgn == 9) {  // 侧-右立体声
				for (int i = 0; i < currentBlockSize; i++)
					temp0[i] += temp1[i];
			} else if (chanAsgn == 10) {  // 中-侧立体声
				for (int i = 0; i < currentBlockSize; i++) {
					long side = temp1[i];
					long right = temp0[i] - (side >> 1);
					temp1[i] = right;
					temp0[i] = right + side;
				}
			} else
				throw new AssertionError();
			
			// 把数据从临时数组复制到输出数组，并从 long 转为 int
			int[] outLeft  = outSamples[0];
			int[] outRight = outSamples[1];
			for (int i = 0; i < currentBlockSize; i++) {
				outLeft [outOffset + i] = checkBitDepth(temp0[i], sampleDepth);
				outRight[outOffset + i] = checkBitDepth(temp1[i], sampleDepth);
			}
		} else  // 11 <= channelAssignment <= 15
			throw new DataFormatException("Reserved channel assignment");
	}
	
	
	// 检查 'val' 是否为有符号 'depth' 位整数，若在范围内则返回
	// 向下转型为 int 的值，越界则抛异常。
	// 注意 depth 必须在范围 [1, 32] 内，因为返回值是 int。
	// 例如 depth = 16 时，合法值范围是 [-32768, 32767]。
	private static int checkBitDepth(long val, int depth) {
		assert 1 <= depth && depth <= 32;
		// Equivalent check: (val >> (depth - 1)) == 0 || (val >> (depth - 1)) == -1
		if (val >> (depth - 1) == val >> depth)
			return (int)val;
		else
			throw new IllegalArgumentException(val + " is not a signed " + depth + "-bit value");
	}
	
	
	// 从位输入流读取一个子帧、解码，并写入 result[0 : currentBlockSize]。
	private void decodeSubframe(int sampleDepth, long[] result) throws IOException {
		// 检查参数
		Objects.requireNonNull(result);
		if (sampleDepth < 1 || sampleDepth > 33)
			throw new IllegalArgumentException();
		if (result.length < currentBlockSize)
			throw new IllegalArgumentException();
		
		// 读取头部字段
		if (in.readUint(1) != 0)
			throw new DataFormatException("Invalid padding bit");
		int type = in.readUint(6);
		int shift = in.readUint(1);  // 也称为"每采样浪费位数"
		if (shift == 1) {
			while (in.readUint(1) == 0) {  // 一元编码
				if (shift >= sampleDepth)
					throw new DataFormatException("Waste-bits-per-sample exceeds sample depth");
				shift++;
			}
		}
		if (!(0 <= shift && shift <= sampleDepth))
			throw new AssertionError();
		sampleDepth -= shift;
		
		// 按类型读取采样数据
		if (type == 0)  // 常量编码
			Arrays.fill(result, 0, currentBlockSize, in.readSignedInt(sampleDepth));
		else if (type == 1) {  // 逐字编码
			for (int i = 0; i < currentBlockSize; i++)
				result[i] = in.readSignedInt(sampleDepth);
		} else if (8 <= type && type <= 12)
			decodeFixedPredictionSubframe(type - 8, sampleDepth, result);
		else if (32 <= type && type <= 63)
			decodeLinearPredictiveCodingSubframe(type - 31, sampleDepth, result);
		else
			throw new DataFormatException("Reserved subframe type");
		
		// 给每个采样补 trailing zeros
		if (shift > 0) {
			for (int i = 0; i < currentBlockSize; i++)
				result[i] <<= shift;
		}
	}
	
	
	// 从输入流读取并计算，写入 result[0 : currentBlockSize]。
	private void decodeFixedPredictionSubframe(int predOrder, int sampleDepth, long[] result) throws IOException {
		// 检查参数
		Objects.requireNonNull(result);
		if (sampleDepth < 1 || sampleDepth > 33)
			throw new IllegalArgumentException();
		if (predOrder < 0 || predOrder >= FIXED_PREDICTION_COEFFICIENTS.length)
			throw new IllegalArgumentException();
		if (predOrder > currentBlockSize)
			throw new DataFormatException("Fixed prediction order exceeds block size");
		if (result.length < currentBlockSize)
			throw new IllegalArgumentException();
		
		// 读取并计算各种数值
		for (int i = 0; i < predOrder; i++)  // 非 Rice 编码的预热采样
			result[i] = in.readSignedInt(sampleDepth);
		readResiduals(predOrder, result);
		restoreLpc(result, FIXED_PREDICTION_COEFFICIENTS[predOrder], sampleDepth, 0);
	}
	
	private static final int[][] FIXED_PREDICTION_COEFFICIENTS = {
		{},
		{1},
		{2, -1},
		{3, -3, 1},
		{4, -6, 4, -1},
	};
	
	
	// 从输入流读取并计算，写入 result[0 : currentBlockSize]。
	private void decodeLinearPredictiveCodingSubframe(int lpcOrder, int sampleDepth, long[] result) throws IOException {
		// 检查参数
		Objects.requireNonNull(result);
		if (sampleDepth < 1 || sampleDepth > 33)
			throw new IllegalArgumentException();
		if (lpcOrder < 1 || lpcOrder > 32)
			throw new IllegalArgumentException();
		if (lpcOrder > currentBlockSize)
			throw new DataFormatException("LPC order exceeds block size");
		if (result.length < currentBlockSize)
			throw new IllegalArgumentException();
		
		// 读取非 Rice 编码的预热采样
		for (int i = 0; i < lpcOrder; i++)
			result[i] = in.readSignedInt(sampleDepth);
		
		// 读取 LPC 系数的参数
		int precision = in.readUint(4) + 1;
		if (precision == 16)
			throw new DataFormatException("Invalid LPC precision");
		int shift = in.readSignedInt(5);
		if (shift < 0)
			throw new DataFormatException("Invalid LPC shift");
		
		// 读取系数本身
		int[] coefs = new int[lpcOrder];
		for (int i = 0; i < coefs.length; i++)
			coefs[i] = in.readSignedInt(precision);
		
		// 执行主要的 LPC 解码
		readResiduals(lpcOrder, result);
		restoreLpc(result, coefs, sampleDepth, shift);
	}
	
	
	// 按线性预测编码更新 result[coefs.length : currentBlockSize] 的值。
	// 此方法读取全部参数与 currentBlockSize 字段，只写入 result，无其它副作用。
	// 此方法返回后，result 中每个值都必须能放入有符号 sampleDepth 位整数。
	// 最大允许的采样深度是 33，因此结果中允许的最大绝对值是 2^32。
	// 在 LPC 还原过程中，result 中索引 i 之前的前缀全部由 int33 值组成。
	// Because coefs.length <= 32 and each coefficient fits in a signed int15 (both according to the FLAC specification),
	// the maximum (worst-case) absolute value of 'sum' is 2^32 * 2^14 * 32 = 2^51, which fits in a signed int53.
	// 正因如此，在施加 LPC 还原前，
	// 使 LPC 后结果能放入有符号 int33 的残差最大绝对值为 2^51 + 2^32，也能放入有符号 int53。
	// 因此大于有符号 int53 的残差必然放不进 int33 结果，属于错误。
	private void restoreLpc(long[] result, int[] coefs, int sampleDepth, int shift) {
		// 检查并处理参数
		Objects.requireNonNull(result);
		Objects.requireNonNull(coefs);
		if (result.length < currentBlockSize)
			throw new IllegalArgumentException();
		if (sampleDepth < 1 || sampleDepth > 33)
			throw new IllegalArgumentException();
		if (shift < 0 || shift > 63)
			throw new IllegalArgumentException();
		long lowerBound = (-1) << (sampleDepth - 1);
		long upperBound = -(lowerBound + 1);
		
		for (int i = coefs.length; i < currentBlockSize; i++) {
			long sum = 0;
			for (int j = 0; j < coefs.length; j++)
				sum += result[i - 1 - j] * coefs[j];
			assert (sum >> 53) == 0 || (sum >> 53) == -1;  // 能放入有符号 int54
			sum = result[i] + (sum >> shift);
			// 检查和是否能放入 sampleDepth 位有符号整数，
			// i.e. -(2^(sampleDepth-1)) <= sum < 2^(sampleDepth-1)
			if (sum < lowerBound || sum > upperBound)
				throw new DataFormatException("Post-LPC result exceeds bit depth");
			result[i] = sum;
		}
	}
	
	
	// 从输入流读取元数据与 Rice 编码数值，存入 result[warmup : currentBlockSize]。
	// The stored numbers are guaranteed to fit in a signed int53 - see the explanation in restoreLpc().
	private void readResiduals(int warmup, long[] result) throws IOException {
		// 检查并处理参数
		Objects.requireNonNull(result);
		if (warmup < 0 || warmup > currentBlockSize)
			throw new IllegalArgumentException();
		if (result.length < currentBlockSize)
			throw new IllegalArgumentException();
		
		int method = in.readUint(2);
		if (method >= 2)
			throw new DataFormatException("Reserved residual coding method");
		assert method == 0 || method == 1;
		int paramBits = method == 0 ? 4 : 5;
		int escapeParam = method == 0 ? 0xF : 0x1F;
		
		int partitionOrder = in.readUint(4);
		int numPartitions = 1 << partitionOrder;
		if (currentBlockSize % numPartitions != 0)
			throw new DataFormatException("Block size not divisible by number of Rice partitions");
		for (int inc = currentBlockSize >>> partitionOrder, partEnd = inc, resultIndex = warmup;
				partEnd <= currentBlockSize; partEnd += inc) {
			
			int param = in.readUint(paramBits);
			if (param == escapeParam) {
				int numBits = in.readUint(5);
				for (; resultIndex < partEnd; resultIndex++)
					result[resultIndex] = in.readSignedInt(numBits);
			} else {
				in.readRiceSignedInts(param, result, resultIndex, partEnd);
				resultIndex = partEnd;
			}
		}
	}
	
}
