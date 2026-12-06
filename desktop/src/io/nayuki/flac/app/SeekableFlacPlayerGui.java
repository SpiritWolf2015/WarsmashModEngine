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

package io.nayuki.flac.app;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;
import javax.swing.JFrame;
import javax.swing.JSlider;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.plaf.basic.BasicSliderUI;
import javax.swing.plaf.metal.MetalSliderUI;
import io.nayuki.flac.common.StreamInfo;
import io.nayuki.flac.decode.FlacDecoder;


/** 把单个 FLAC 文件播放到系统音频输出，显示带进度条的 GUI 窗口。待播放文件以命令行参数指定；进度条既显示当前播放位置，也允许用户点击跳转到新位置。用法：java SeekableFlacPlayerGui InFile.flac
 */
public final class SeekableFlacPlayerGui {
	private static final Logger LOGGER = LogManager.getLogger(SeekableFlacPlayerGui.class);

	
	public static void main(String[] args) throws
		LineUnavailableException, IOException, InterruptedException {
		
		/* -- 初始化代码 -- */
		
		// 处理命令行参数
		if (args.length != 1) {
			LOGGER.error("Usage: java SeekableFlacPlayerGui InFile.flac");
			System.exit(1);
			return;
		}
		File inFile = new File(args[0]);
		
		// 处理头部元数据块
		FlacDecoder decoder = new FlacDecoder(inFile);
		while (decoder.readAndHandleMetadataBlock() != null);
		StreamInfo streamInfo = decoder.streamInfo;
		if (streamInfo.numSamples == 0)
			throw new IllegalArgumentException("Unknown audio length");
		
		// 启动 Java 声音输出 API
		AudioFormat format = new AudioFormat(streamInfo.sampleRate,
			streamInfo.sampleDepth, streamInfo.numChannels, true, false);
		DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);
		SourceDataLine line = (SourceDataLine)AudioSystem.getLine(info);
		line.open(format);
		line.start();
		
		// 创建 GUI 对象、事件处理器与通信对象
		final double[] seekRequest = {-1};
		AudioPlayerGui gui = new AudioPlayerGui("FLAC Player");
		gui.listener = new SeekableFlacPlayerGuiAnon701(seekRequest);
		
		/* -- 音频播放循环 -- */
		
		// 解码并写出音频数据、处理跳转请求、到达流末尾时等待跳转
		int bytesPerSample = streamInfo.sampleDepth / 8;
		long startTime = line.getMicrosecondPosition();
		
		// 每轮循环内创建并丢弃数据的缓冲区，但在循环外分配
		int[][] samples = new int[streamInfo.numChannels][65536];
		byte[] sampleBytes = new byte[65536 * streamInfo.numChannels * bytesPerSample];
		while (true) {
			
			// 若有跳转请求则取出并清空
			double seekReq;
			synchronized(seekRequest) {
				seekReq = seekRequest[0];
				seekRequest[0] = -1;
			}
			
			// 解码下一个音频块，或跳转后解码
			int blockSamples;
			if (seekReq == -1)
				blockSamples = decoder.readAudioBlock(samples, 0);
			else {
				long samplePos = Math.round(seekReq * streamInfo.numSamples);
				seekReq = -1;
				blockSamples = decoder.seekAndReadAudioBlock(samplePos, samples, 0);
				line.flush();
				startTime = line.getMicrosecondPosition() - Math.round(samplePos * 1e6 / streamInfo.sampleRate);
			}
			
			// 设置显示位置
			double timePos = (line.getMicrosecondPosition() - startTime) / 1e6;
			gui.setPosition(timePos * streamInfo.sampleRate / streamInfo.numSamples);
			
			// 到达流末尾时等待
			if (blockSamples == 0) {
				synchronized(seekRequest) {
					while (seekRequest[0] == -1)
						seekRequest.wait();
				}
				continue;
			}
			
			// 把采样转换为小端的按声道交错字节
			int sampleBytesLen = 0;
			for (int i = 0; i < blockSamples; i++) {
				for (int ch = 0; ch < streamInfo.numChannels; ch++) {
					int val = samples[ch][i];
					for (int j = 0; j < bytesPerSample; j++, sampleBytesLen++)
						sampleBytes[sampleBytesLen] = (byte)(val >>> (j << 3));
				}
			}
			line.write(sampleBytes, 0, sampleBytesLen);
		}
	}
	
	
	
	/* ---- 用户界面类 ---- */
	

	
}
