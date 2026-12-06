/**
 * Copyright (c) 2007, Slick 2D
 *
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without modification, are permitted provided that the following
 * conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice, this list of conditions and the following disclaimer.
 * Redistributions in binary form must reproduce the above copyright notice, this list of conditions and the following disclaimer
 * in the documentation and/or other materials provided with the distribution. Neither the name of the Slick 2D nor the names of
 * its contributors may be used to endorse or promote products derived from this software without specific prior written
 * permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING,
 * BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT
 * SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING
 * NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

package com.etheller.warsmash.audio;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteOrder;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.badlogic.gdx.utils.StreamUtils;
import com.jcraft.jogg.Packet;
import com.jcraft.jogg.Page;
import com.jcraft.jogg.StreamState;
import com.jcraft.jogg.SyncState;
import com.jcraft.jorbis.Block;
import com.jcraft.jorbis.Comment;
import com.jcraft.jorbis.DspState;
import com.jcraft.jorbis.Info;

/** 读取 Ogg Vorbis 的输入流。@author kevin
 */
public class OggInputStream extends InputStream {
	private final static int BUFFER_SIZE = 512;

	/** 转换缓冲区大小 */
	private int convsize = BUFFER_SIZE * 4;
	/** 用于读取 OGG 文件的缓冲区 */
	private byte[] convbuffer;
	/** 读取 OGG 文件所用的流 */
	private final InputStream input;
	/** 来自 OGG 头的音频信息 */
	private final Info oggInfo = new Info(); // 保存全部静态 vorbis 比特流设置的结构体
	/** 已到达可用数据末尾时为 true */
	private boolean endOfStream;

	/** 用于解码 OGG 的 Vorbis SyncState */
	private final SyncState syncState = new SyncState(); // 同步并校验传入的物理比特流
	/** 用于解码 OGG 的 Vorbis Stream State */
	private final StreamState streamState = new StreamState(); // 取物理页并焊接成逻辑流
																// packets
	/** 当前 OGG 页 */
	private final Page page = new Page(); // 一个 Ogg 比特流页，Vorbis 包在其中
	/** 当前包页 */
	private final Packet packet = new Packet(); // 一个待解码的原始数据包

	/** 从 OGG 文件读到的注释 */
	private final Comment comment = new Comment(); // 保存全部比特流用户注释的结构体
	/** 用于解码 OGG 的 Vorbis DSP 状态 */
	private final DspState dspState = new DspState(); // 包到 PCM 解码器的中心工作状态
	/** 当前用于转换 PCM 的 OGG 块 */
	private final Block vorbisBlock = new Block(this.dspState); // 包到 PCM 解码的局部工作空间

	/** 临时暂存缓冲区 */
	byte[] buffer;
	/** 已读取的字节数 */
	int bytes = 0;
	/** 是否应按大端读取时为 true */
	boolean bigEndian = ByteOrder.nativeOrder().equals(ByteOrder.BIG_ENDIAN);
	/** 已到达当前比特流末尾时为 true */
	boolean endOfBitStream = true;
	/** 是否已初始化 OGG 信息块时为 true */
	boolean inited = false;

	/** 当前读取的字节数组索引 */
	private int readIndex;
	/** 保存从 ogg 读到数据的字节数组 */
	private byte[] outBuffer;
	private int outIndex;
	/** 字节总数 */
	private int total;

	/** 创建解码 OGG 数据的新流。@param input 为读取 OGG 文件的输入流
	 */
	public OggInputStream(final InputStream input) {
		this(input, null);
	}

	/** 创建解码 OGG 数据的新流，复用另一流的缓冲区。之后不宜再使用旧的流实例。@param input 为读取 OGG 文件的输入流，@param previousStream 为复用其缓冲区的流实例，可为 null
	 */
	public OggInputStream(final InputStream input, final OggInputStream previousStream) {
		if (previousStream == null) {
			this.convbuffer = new byte[this.convsize];
			this.outBuffer = new byte[4096 * 500];
		}
		else {
			this.convbuffer = previousStream.convbuffer;
			this.outBuffer = previousStream.outBuffer;
		}

		this.input = input;
		try {
			this.total = input.available();
		}
		catch (final IOException ex) {
			throw new GdxRuntimeException(ex);
		}

		init();
	}

	/** 取流上的字节数。@return 返回流上的字节数
	 */
	public int getLength() {
		return this.total;
	}

	public int getChannels() {
		return this.oggInfo.channels;
	}

	public int getSampleRate() {
		return this.oggInfo.rate;
	}

	/** 初始化 OGG 数据流式处理涉及的流与线程 */
	private void init() {
		initVorbis();
		readPCM();
	}

	/** @see java.io.InputStream#available() */
	@Override
	public int available() {
		return this.endOfStream ? 0 : 1;
	}

	/** 初始化 vorbis 解码 */
	private void initVorbis() {
		this.syncState.init();
	}

	/** 取一页及该页中的包。@return 有可用页时返回 true
	 */
	private boolean getPageAndPacket() {
		// 从流头部取一些数据，我们需要第一页
		// (which is guaranteed to be small and only contain the Vorbis
		// stream initial header) We need the first page to get the stream
		// serialno.

		// 向 libvorbis 的 Ogg 层提交一个 4k 块
		int index = this.syncState.buffer(BUFFER_SIZE);
		if (index == -1) {
			return false;
		}

		this.buffer = this.syncState.data;
		if (this.buffer == null) {
			this.endOfStream = true;
			return false;
		}

		try {
			this.bytes = this.input.read(this.buffer, index, BUFFER_SIZE);
		}
		catch (final Exception e) {
			throw new GdxRuntimeException("Failure reading Vorbis.", e);
		}
		this.syncState.wrote(this.bytes);

		// 取第一页。
		if (this.syncState.pageout(this.page) != 1) {
			// 是不是仅仅是数据用完了？若是，就结束了。
			if (this.bytes < BUFFER_SIZE) {
				return false;
			}

			// 错误情形，一定不是 Vorbis 数据
			throw new GdxRuntimeException("Input does not appear to be an Ogg bitstream.");
		}

		// 取序列号并完成解码的其余设置。
		// serialno first; use it to set up a logical stream
		this.streamState.init(this.page.serialno());

		// 从第一页提取初始头，并校验
		// Ogg 比特流确实是 Vorbis 数据

		// 我先单独处理初始头，而不是让代码
		// 一次读完三个 Vorbis 头，因为读初始头
		// 是识别 Vorbis 比特流的简便方式，把这项
		// 功能单独拆出来也有用。

		this.oggInfo.init();
		this.comment.init();
		if (this.streamState.pagein(this.page) < 0) {
			// error; stream version mismatch perhaps
			throw new GdxRuntimeException("Error reading first page of Ogg bitstream.");
		}

		if (this.streamState.packetout(this.packet) != 1) {
			// 没有页？一定不是 vorbis
			throw new GdxRuntimeException("Error reading initial header packet.");
		}

		if (this.oggInfo.synthesis_headerin(this.comment, this.packet) < 0) {
			// error case; not a vorbis header
			throw new GdxRuntimeException("Ogg bitstream does not contain Vorbis audio data.");
		}

		// 到这里我们已确定是 Vorbis，并已建立逻辑
		// (Ogg) bitstream decoder. Get the comment and codebook headers and
		// 设置 Vorbis 解码器

		// 接下来按顺序的两个包是注释头与码本头。
		// 它们可能较大并跨多页，因此要持续读取
		// 并提交数据直到拿到这两个包，同时注意只有
		// pages are missing. If a page is missing, error out; losing a
		// 头页处缺失数据才是致命的。*/

		int i = 0;
		while (i < 2) {
			while (i < 2) {
				int result = this.syncState.pageout(this.page);
				if (result == 0) {
					break; // 需要更多数据
					// 暂不报缺失或损坏数据的错，我们会在
					// 包输出阶段捕获它
				}

				if (result == 1) {
					this.streamState.pagein(this.page); // 这里的错误可以忽略
					// 因为它们同样会在
					// packetout 时显现
					while (i < 2) {
						result = this.streamState.packetout(this.packet);
						if (result == 0) {
							break;
						}
						if (result == -1) {
							// Uh oh; data at some point was corrupted or missing!
							// 头里不能容忍这种情况，直接终止。
							throw new GdxRuntimeException("Corrupt secondary header.");
						}

						this.oggInfo.synthesis_headerin(this.comment, this.packet);
						i++;
					}
				}
			}
			// 添加更多之前不检查也无妨
			index = this.syncState.buffer(BUFFER_SIZE);
			if (index == -1) {
				return false;
			}
			this.buffer = this.syncState.data;
			try {
				this.bytes = this.input.read(this.buffer, index, BUFFER_SIZE);
			}
			catch (final Exception e) {
				throw new GdxRuntimeException("Failed to read Vorbis.", e);
			}
			if ((this.bytes == 0) && (i < 2)) {
				throw new GdxRuntimeException("End of file before finding all Vorbis headers.");
			}
			this.syncState.wrote(this.bytes);
		}

		this.convsize = BUFFER_SIZE / this.oggInfo.channels;

		// 好，已取得并解析全部三个头。初始化 Vorbis 的
		// 包到 PCM 解码器。
		this.dspState.synthesis_init(this.oggInfo); // 中心解码状态
		this.vorbisBlock.init(this.dspState); // 大部分解码用的局部状态
		// 以便多个块解码
		// 可以并行进行；这里可以为 vd
		// 初始化多个
		// vorbis_block 结构

		return true;
	}

	/** 按 jogg/jorbis 示例所示解码 OGG 文件 */
	private void readPCM() {
		boolean wrote = false;

		while (true) { // 若比特流是链式的则重复
			if (this.endOfBitStream) {
				if (!getPageAndPacket()) {
					break;
				}
				this.endOfBitStream = false;
			}

			if (!this.inited) {
				this.inited = true;
				return;
			}

			final float[][][] _pcm = new float[1][][];
			final int[] _index = new int[this.oggInfo.channels];
			// 其余就是直到流末尾的直截了当的解码循环
			while (!this.endOfBitStream) {
				while (!this.endOfBitStream) {
					int result = this.syncState.pageout(this.page);

					if (result == 0) {
						break; // 需要更多数据
					}

					if (result == -1) { // 该页位置的数据缺失或损坏
						// throw new GdxRuntimeException("Corrupt or missing data in bitstream.");
						Gdx.app.log("gdx-audio", "Error reading OGG: Corrupt or missing data in bitstream.");
					}
					else {
						this.streamState.pagein(this.page); // 可以安全地忽略
						// 此处的错误
						while (true) {
							result = this.streamState.packetout(this.packet);

							if (result == 0) {
								break; // 需要更多数据
							}
							if (result == -1) { // 该页位置的数据缺失或损坏
								// no reason to complain; already complained above
							}
							else {
								// 拿到一个包，解码它
								int samples;
								if (this.vorbisBlock.synthesis(this.packet) == 0) { // 检测是否成功！
									this.dspState.synthesis_blockin(this.vorbisBlock);
								}

								// pcm 是多声道浮点向量。例如立体声下
								// pcm[0] 是左声道、pcm[1] 是右声道，samples 是
								// 每个声道的大小。转换这些浮点值
								// (-1.<=range<=1.) to whatever PCM format and write it out

								while ((samples = this.dspState.synthesis_pcmout(_pcm, _index)) > 0) {
									final float[][] pcm = _pcm[0];
									// boolean clipflag = false;
									final int bout = (samples < this.convsize ? samples : this.convsize);

									// convert floats to 16 bit signed ints (host order) and
									// interleave
									for (int i = 0; i < this.oggInfo.channels; i++) {
										int ptr = i * 2;
										// int ptr=i;
										final int mono = _index[i];
										for (int j = 0; j < bout; j++) {
											int val = (int) (pcm[i][mono + j] * 32767.);
											// 顺带防止削波
											if (val > 32767) {
												val = 32767;
											}
											if (val < -32768) {
												val = -32768;
											}
											if (val < 0) {
												val = val | 0x8000;
											}

											if (this.bigEndian) {
												this.convbuffer[ptr] = (byte) (val >>> 8);
												this.convbuffer[ptr + 1] = (byte) (val);
											}
											else {
												this.convbuffer[ptr] = (byte) (val);
												this.convbuffer[ptr + 1] = (byte) (val >>> 8);
											}
											ptr += 2 * (this.oggInfo.channels);
										}
									}

									final int bytesToWrite = 2 * this.oggInfo.channels * bout;
									if ((this.outIndex + bytesToWrite) > this.outBuffer.length) {
										throw new GdxRuntimeException("Ogg block too big to be buffered: "
												+ bytesToWrite + ", " + (this.outBuffer.length - this.outIndex));
									}
									else {
										System.arraycopy(this.convbuffer, 0, this.outBuffer, this.outIndex,
												bytesToWrite);
										this.outIndex += bytesToWrite;
									}

									wrote = true;
									this.dspState.synthesis_read(bout); // 告诉 libvorbis 我们
									// 实际消耗了多少
									// 个采样
								}
							}
						}
						if (this.page.eos() != 0) {
							this.endOfBitStream = true;
						}

						if ((!this.endOfBitStream) && (wrote)) {
							return;
						}
					}
				}

				if (!this.endOfBitStream) {
					this.bytes = 0;
					final int index = this.syncState.buffer(BUFFER_SIZE);
					if (index >= 0) {
						this.buffer = this.syncState.data;
						try {
							this.bytes = this.input.read(this.buffer, index, BUFFER_SIZE);
						}
						catch (final Exception e) {
							throw new GdxRuntimeException("Error during Vorbis decoding.", e);
						}
					}
					else {
						this.bytes = 0;
					}
					this.syncState.wrote(this.bytes);
					if (this.bytes == 0) {
						this.endOfBitStream = true;
					}
				}
			}

			// clean up this logical bitstream; before exit we see if we're
			// 后接另一个 [chained]
			this.streamState.clear();

			// ogg_page 与 ogg_packet 结构始终指向
			// libvorbis 中的存储，从不直接释放或操作

			this.vorbisBlock.clear();
			this.dspState.clear();
			this.oggInfo.clear(); // 必须最后调用
		}

		// 好，清理分帧器
		this.syncState.clear();
		this.endOfStream = true;
	}

	@Override
	public int read() {
		if (this.readIndex >= this.outIndex) {
			this.outIndex = 0;
			readPCM();
			this.readIndex = 0;
			if (this.outIndex == 0) {
				return -1;
			}
		}

		int value = this.outBuffer[this.readIndex];
		if (value < 0) {
			value = 256 + value;
		}
		this.readIndex++;

		return value;
	}

	public boolean atEnd() {
		return this.endOfStream && (this.readIndex >= this.outIndex);
	}

	@Override
	public int read(final byte[] b, final int off, final int len) {
		for (int i = 0; i < len; i++) {
			final int value = read();
			if (value >= 0) {
				b[i] = (byte) value;
			}
			else {
				if (i == 0) {
					return -1;
				}
				return i;
			}
		}
		return len;
	}

	@Override
	public int read(final byte[] b) {
		return read(b, 0, b.length);
	}

	@Override
	public void close() {
		StreamUtils.closeQuietly(this.input);
	}
}
