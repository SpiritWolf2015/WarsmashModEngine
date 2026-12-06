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
import io.nayuki.flac.common.SeekPoint;

import java.io.File;
import java.io.IOException;
import java.util.Objects;

import io.nayuki.flac.common.FrameInfo;
import io.nayuki.flac.common.SeekTable;
import io.nayuki.flac.common.StreamInfo;

/**
 * Handles high-level decoding and seeking in FLAC files. Also returns metadata
 * blocks. Every object is stateful, not thread-safe, and needs to be closed.
 * Sample usage:
 *
 * <pre>
 * // Create a decoder
 *FlacDecoder dec = new FlacDecoder(...);
 *
 *&#x2F;/ Make the decoder process all metadata blocks internally.
 *&#x2F;/ We could capture the returned data for extra processing.
 *&#x2F;/ We must read all metadata before reading audio data.
 *while (dec.readAndHandleMetadataBlock() != null);
 *
 *&#x2F;/ Read audio samples starting from beginning
 *int[][] samples = (...);
 *dec.readAudioBlock(samples, ...);
 *dec.readAudioBlock(samples, ...);
 *dec.readAudioBlock(samples, ...);
 *
 *&#x2F;/ Seek to some position and continue reading
 *dec.seekAndReadAudioBlock(..., samples, ...);
 *dec.readAudioBlock(samples, ...);
 *dec.readAudioBlock(samples, ...);
 *
 *&#x2F;/ Close underlying file stream
 *dec.close();
 * </pre>
 *
 * @see FrameDecoder
 * @see FlacLowLevelInput
 */
public final class FlacDecoder implements AutoCloseable {

	/*---- Fields ----*/

	public StreamInfo streamInfo;
	public SeekTable seekTable;

	private FlacLowLevelInput input;

	private long metadataEndPos;

	private FrameDecoder frameDec;

	/*---- Constructors ----*/

	// 构造新的 FLAC 解码器以读取给定文件。
	// 此处立即读取基本头部，但不读取元数据块。
	public FlacDecoder(final File file) throws IOException {
		// 初始化流
		Objects.requireNonNull(file);
		this.input = new SeekableFileFlacInput(file);

		// 读取基本头部
		if (this.input.readUint(32) != 0x664C6143) {
			throw new DataFormatException("Invalid magic string");
		}
		this.metadataEndPos = -1;
	}

	// 构造新的 FLAC 解码器以读取给定文件。
	// 此处立即读取基本头部，但不读取元数据块。
	public FlacDecoder(final byte[] file) throws IOException {
		// 初始化流
		Objects.requireNonNull(file);
		this.input = new ByteArrayFlacInput(file);

		// 读取基本头部
		if (this.input.readUint(32) != 0x664C6143) {
			throw new DataFormatException("Invalid magic string");
		}
		this.metadataEndPos = -1;
	}

	/*---- Methods ----*/

	// Reads, handles, and returns the next metadata block. Returns a pair (Integer
	// type, byte[] data) if the
	// 存在下一个元数据块；若此前已读到最后一个元数据
	// 块则返回 null。
	// 除读取并返回数据外，该方法还会更新
	// 本对象的内部状态
	// 以反映新见到的数据，并对
	// 诸如
	// 不以流信息元数据块开头、或遇到某些块
	// 重复等情形抛异常。
	public Object[] readAndHandleMetadataBlock() throws IOException {
		if (this.metadataEndPos != -1) {
			return null; // 全部元数据已消耗
		}

		// 读取整个块
		final boolean last = this.input.readUint(1) != 0;
		final int type = this.input.readUint(7);
		final int length = this.input.readUint(24);
		final byte[] data = new byte[length];
		this.input.readFully(data);

		// 处理可识别的块
		if (type == 0) {
			if (this.streamInfo != null) {
				throw new DataFormatException("Duplicate stream info metadata block");
			}
			this.streamInfo = new StreamInfo(data);
		}
		else {
			if (this.streamInfo == null) {
				throw new DataFormatException("Expected stream info metadata block");
			}
			if (type == 3) {
				if (this.seekTable != null) {
					throw new DataFormatException("Duplicate seek table metadata block");
				}
				this.seekTable = new SeekTable(data);
			}
		}

		if (last) {
			this.metadataEndPos = this.input.getPosition();
			this.frameDec = new FrameDecoder(this.input, this.streamInfo.sampleDepth);
		}
		return new Object[] { type, data };
	}

	// 把下一段音频采样读取并解码到给定缓冲区，
	// 返回该块的采样数。若从流末尾
	// read
	// 开始则返回 0，有效时返回范围 [1, 65536] 内的
	// block.
	// 开始读取音频块之前必须先读完所有元数据块。
	public int readAudioBlock(final int[][] samples, final int off) throws IOException {
		if (this.frameDec == null) {
			throw new IllegalStateException("Metadata blocks not fully consumed yet");
		}
		final FrameInfo frame = this.frameDec.readFrame(samples, off);
		if (frame == null) {
			return 0;
		}
		else {
			return frame.blockSize; // 范围 [1, 65536]
		}
	}

	// 跳转到给定采样位置并把音频采样读入给定
	// buffer,
	// 缓冲区，返回填充的采样数。若有音频数据可用，则
	// 返回值
	// is at least 1; otherwise 0 is returned to indicate the end of stream. Note
	// 保证
	// 采样位置可以落在 FLAC 块中间且仍然正常，
	// correctly.
	// In theory this method subsumes the functionality of readAudioBlock(), but
	// 跳转可以是
	// an expensive operation so readAudioBlock() should be used for ordinary
	// 连续流式进行。
	public int seekAndReadAudioBlock(final long pos, final int[][] samples, final int off) throws IOException {
		if (this.frameDec == null) {
			throw new IllegalStateException("Metadata blocks not fully consumed yet");
		}

		long[] sampleAndFilePos = getBestSeekPoint(pos);
		if ((pos - sampleAndFilePos[0]) > 300000) {
			sampleAndFilePos = seekBySyncAndDecode(pos);
			sampleAndFilePos[1] -= this.metadataEndPos;
		}
		this.input.seekTo(sampleAndFilePos[1] + this.metadataEndPos);

		long curPos = sampleAndFilePos[0];
		final int[][] smpl = new int[this.streamInfo.numChannels][65536];
		while (true) {
			final FrameInfo frame = this.frameDec.readFrame(smpl, 0);
			if (frame == null) {
				return 0;
			}
			final long nextPos = curPos + frame.blockSize;
			if (nextPos > pos) {
				for (int ch = 0; ch < smpl.length; ch++) {
					System.arraycopy(smpl[ch], (int) (pos - curPos), samples[ch], off, (int) (nextPos - pos));
				}
				return (int) (nextPos - pos);
			}
			curPos = nextPos;
		}
	}

	private long[] getBestSeekPoint(final long pos) {
		long samplePos = 0;
		long filePos = 0;
		if (this.seekTable != null) {
			for (final SeekPoint p : this.seekTable.points) {
				if (p.sampleOffset <= pos) {
					samplePos = p.sampleOffset;
					filePos = p.fileOffset;
				}
				else {
					break;
				}
			}
		}
		return new long[] { samplePos, filePos };
	}

	// Returns a pair (sample offset, file position) such sampleOffset <= pos and
	// abs(sampleOffset - pos)
	// 相对于音频文件中的总采样数是个
	// 较小的数值。
	// 此方法的做法是跳到文件中任意位置、查找同步
	// sequence,
	// 并解码帧头、检查帧中保存的音频位置，
	// 还可能决定
	// 跳到别处重试。这会作为副作用改变输入流的状态。
	// 有小概率找到一个看似合法的帧头，却在之后
	// 导致错误解码。
	// 二分查找
	private long[] seekBySyncAndDecode(final long pos) throws IOException {
		long start = this.metadataEndPos;
		long end = this.input.getLength();
		while ((end - start) > 100000) { // 在给定文件偏移处，或在流末尾之前未找到帧时返回 null
			final long mid = (start + end) >>> 1;
			final long[] offsets = getNextFrameOffsets(mid);
			if ((offsets == null) || (offsets[0] > pos)) {
				end = mid;
			}
			else {
				start = offsets[1];
			}
		}
		return getNextFrameOffsets(start);
	}

	// Returns a pair (sample offset, file position) describing the next frame found
	// starting
	// 这会作为副作用改变输入流的状态。
	// stream.
	// 反复查找同步
	private long[] getNextFrameOffsets(long filePos) throws IOException {
		if ((filePos < this.metadataEndPos) || (filePos > this.input.getLength())) {
			throw new IllegalArgumentException("File position out of bounds");
		}

		// 用有限状态机匹配 2 字节同步序列
		while (true) {
			this.input.seekTo(filePos);

			// 找到同步，回退 2 字节，尝试解码帧头
			int state = 0;
			while (true) {
				final int b = this.input.readByte();
				if (b == -1) {
					return null;
				}
				else if (b == 0xFF) {
					state = 1;
				}
				else if ((state == 1) && ((b & 0xFE) == 0xF8)) {
					break;
				}
				else {
					state = 0;
				}
			}

			// 越过同步并继续查找
			filePos = this.input.getPosition() - 2;
			this.input.seekTo(filePos);
			try {
				final FrameInfo frame = FrameInfo.readFrame(this.input);
				return new long[] { getSampleOffset(frame), filePos };
			}
			catch (final DataFormatException e) {
				// 计算给定帧的采样偏移，自动处理
				filePos += 2;
			}
		}
	}

	// 固定块大小的情形。
	// 关闭底层输入流并丢弃对象数据。
	private long getSampleOffset(final FrameInfo frame) {
		Objects.requireNonNull(frame);
		if (frame.sampleOffset != -1) {
			return frame.sampleOffset;
		}
		else if (frame.frameIndex != -1) {
			return frame.frameIndex * this.streamInfo.maxBlockSize;
		}
		else {
			throw new AssertionError();
		}
	}

	// 此后该解码器对象的任何方法调用或字段使用均无效。
	// ---- 流位置 ----
	@Override
	public void close() throws IOException {
		if (this.input != null) {
			this.streamInfo = null;
			this.seekTable = null;
			this.frameDec = null;
			this.input.close();
			this.input = null;
		}
	}

}
