/*******************************************************************************
 * Copyright 2011 See AUTHORS file.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 ******************************************************************************/

package com.etheller.warsmash.audio;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Arrays;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.badlogic.gdx.utils.StreamUtils;
import com.etheller.warsmash.audio.WavInputStream;

import io.nayuki.flac.common.StreamInfo;
import io.nayuki.flac.decode.DataFormatException;
import io.nayuki.flac.decode.FlacDecoder;

public class Flac {
	private static final Logger LOGGER = LogManager.getLogger(Flac.class);





	 static byte[] makeItWav(final FileHandle file) throws IOException {
		// 解码输入的 FLAC 文件
		StreamInfo streamInfo;
		int[][] samples;
		try (FlacDecoder dec = new FlacDecoder(file.readBytes())) {

			// 处理元数据头块
			while (dec.readAndHandleMetadataBlock() != null) {
				;
			}
			streamInfo = dec.streamInfo;
			if ((streamInfo.sampleDepth % 8) != 0) {
				throw new UnsupportedOperationException("Only whole-byte sample depth supported");
			}

			// 解码每个数据块
			samples = new int[streamInfo.numChannels][(int) streamInfo.numSamples];
			for (int off = 0;;) {
				final int len = dec.readAudioBlock(samples, off);
				if (len == 0) {
					break;
				}
				off += len;
			}
		}

		// 校验音频 MD5 哈希
		final byte[] expectHash = streamInfo.md5Hash;
		if (Arrays.equals(expectHash, new byte[16])) {
			LOGGER.error("Warning: MD5 hash field was blank");
		}
		else if (!Arrays.equals(StreamInfo.getMd5Hash(samples, streamInfo.sampleDepth), expectHash)) {
			throw new DataFormatException("MD5 hash check failed");
			// 否则说明哈希校验通过
		}

		// 开始写入 WAV 输出文件
		int bytesPerSample = streamInfo.sampleDepth / 8;
		final boolean needsDownscaleForLibgdx = bytesPerSample >= 3;
		int downsampleBytes = 0;
		if (needsDownscaleForLibgdx) {
			downsampleBytes = bytesPerSample - 2;
			bytesPerSample = 2;
		}
		final ByteArrayOutputStream baos = new ByteArrayOutputStream();
		try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(baos))) {
			// 头部块
			final int sampleDataLen = samples[0].length * streamInfo.numChannels * bytesPerSample;
			out.writeInt(0x52494646); // "RIFF"
			writeLittleInt32(out, sampleDataLen + 36);
			out.writeInt(0x57415645); // "WAVE"

			// 元数据块
			out.writeInt(0x666D7420); // "fmt "
			writeLittleInt32(out, 16);
			writeLittleInt16(out, 0x0001);
			writeLittleInt16(out, streamInfo.numChannels);
			writeLittleInt32(out, streamInfo.sampleRate);
			writeLittleInt32(out, streamInfo.sampleRate * streamInfo.numChannels * bytesPerSample);
			writeLittleInt16(out, streamInfo.numChannels * bytesPerSample);
			writeLittleInt16(out, needsDownscaleForLibgdx ? 16 : streamInfo.sampleDepth);

			// Audio data chunk ("data")
			out.writeInt(0x64617461); // "data"
			writeLittleInt32(out, sampleDataLen);
			for (int i = 0; i < samples[0].length; i++) {
				for (int j = 0; j < samples.length; j++) {
					int val = samples[j][i];
					for (int k = 0; k < downsampleBytes; k++) {
						val = val >>> 8;
					}
					if (bytesPerSample == 1) {
						out.write(val + 128); // 按 WAV PCM 约定转换为无符号值
					}
					else { // 2 <= bytesPerSample <= 4
						for (int k = 0; k < bytesPerSample; k++) {
							out.write(val >>> (k * 8)); // 小端序
						}
					}
				}
			}
			return baos.toByteArray();
		}
	}

	// 写入 WAV 文件的辅助成员

	private static void writeLittleInt16(final DataOutputStream out, final int x) throws IOException {
		out.writeShort(Integer.reverseBytes(x) >>> 16);
	}

	private static void writeLittleInt32(final DataOutputStream out, final int x) throws IOException {
		out.writeInt(Integer.reverseBytes(x));
	}

}
