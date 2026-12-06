/* 要修改此模板，请选择 Tools | Templates 并在编辑器中打开该模板。 */
package com.etheller.warsmash.viewer5.handlers.tga;

import java.awt.image.BufferedImage;
import java.awt.image.DataBuffer;
import java.awt.image.DataBufferByte;
import java.awt.image.DataBufferInt;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;

/**
 *
 * @author Riven, modified by Oger-Lord
 */
public class TgaFile {

	/** 从文件读取 TGA 图像。@param file 为文件，@return 返回图像，@throws FileNotFoundException 表示文件不存在，@throws IOException 表示读取失败 */
	public static BufferedImage readTGA(final File file) throws FileNotFoundException, IOException {
		return readTGA(file.getName(), new FileInputStream(file));

	}

	/** 从输入流读取 TGA 图像。@param name 为名称，@param stream 为流，@return 返回图像，@throws IOException 表示读取失败 */
	public static BufferedImage readTGA(final String name, final InputStream stream) throws IOException {

		// 读取头部
		final byte[] header = new byte[18];
		stream.read(header);

		// 读取像素数据
		final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
		int nRead;
		byte[] data = new byte[16384];

		while ((nRead = stream.read(data, 0, data.length)) != -1) {
			buffer.write(data, 0, nRead);
		}
		buffer.flush();
		data = buffer.toByteArray();

		// 校验头部
		if ((header[0] | header[1]) != 0) {
			throw new IllegalStateException("Error " + name);
		}
		if (header[2] != 2) {
			throw new IllegalStateException("Error " + name);
		}
		int w = 0, h = 0;
		w |= (header[12] & 0xFF) << 0;
		w |= (header[13] & 0xFF) << 8;
		h |= (header[14] & 0xFF) << 0;
		h |= (header[15] & 0xFF) << 8;

		boolean alpha;

		if ((header[16] == 24)) {
			alpha = false;
		}
		else if (header[16] == 32) {
			alpha = true;
		}
		else {
			throw new IllegalStateException("Error " + name + " invalid pixel depth: " + header[16]);
		}

		if ((header[17] & 15) != (alpha ? 8 : 0)) {
			throw new IllegalStateException("Error " + name);
		}

		final BufferedImage dst = new BufferedImage(w, h,
				alpha ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB);
		final int[] pixels = ((DataBufferInt) dst.getRaster().getDataBuffer()).getData();
		if (pixels.length != (w * h)) {
			throw new IllegalStateException("Error " + name);
		}
		if (data.length < (pixels.length * (alpha ? 4 : 3))) {
			throw new IllegalStateException("Error " + name + " not enaugh pixel data");
		}

		if (alpha) {
			for (int i = 0, p = (pixels.length - 1) * 4; i < pixels.length; i++, p -= 4) {
				pixels[i] |= ((data[p + 0]) & 0xFF) << 0;
				pixels[i] |= ((data[p + 1]) & 0xFF) << 8;
				pixels[i] |= ((data[p + 2]) & 0xFF) << 16;
				pixels[i] |= ((data[p + 3]) & 0xFF) << 24;
			}
		}
		else {
			for (int i = 0, p = (pixels.length - 1) * 3; i < pixels.length; i++, p -= 3) {
				pixels[i] |= ((data[p + 0]) & 0xFF) << 0;
				pixels[i] |= ((data[p + 1]) & 0xFF) << 8;
				pixels[i] |= ((data[p + 2]) & 0xFF) << 16;
			}
		}

		if ((header[17] >> 4) == 1) {
			// ok
		}
		else if ((header[17] >> 4) == 0) {
			// 水平翻转

			for (int y = 0; y < h; y++) {
				final int w2 = w / 2;
				for (int x = 0; x < w2; x++) {
					final int a = (y * w) + x;
					final int b = (y * w) + (w - 1 - x);
					final int t = pixels[a];
					pixels[a] = pixels[b];
					pixels[b] = t;
				}
			}
		}
		else if ((header[17] >> 4) == 2) {
			// 水平并垂直翻转

			for (int y = 0; y < h; y++) {
				final int w2 = w / 2;
				for (int x = 0; x < w2; x++) {
					final int a = (y * w) + x;
					final int b = ((h - 1 - y) * w) + (w - 1 - x);
					final int t = pixels[a];
					pixels[a] = pixels[b];
					pixels[b] = t;
				}
			}
		}
		else {
			final int headerval = header[17] >> 4;
			throw new UnsupportedOperationException("Error " + name + " (" + headerval + ")");
		}

		return dst;
	}

	/** 把 BufferedImage 写入 TGA 文件，BufferedImage 应为 TYPE_INT_ARGB 或 TYPE_INT_RGB。@param src 为源图像，@param file 为目标文件，@throws IOException 表示写入失败 */
	public static void writeTGA(BufferedImage src, final File file) throws IOException {

		final boolean alpha = src.getColorModel().hasAlpha();
		src = ImageUtils.convertStandardImageType(src, alpha);

		final DataBuffer buffer = src.getRaster().getDataBuffer();
		byte[] data;

		if (buffer instanceof DataBufferByte) {

			// 因转换为标准图像类型后缓冲区是 int，故不再使用
			final byte[] pixels = ((DataBufferByte) src.getRaster().getDataBuffer()).getData();
			if (pixels.length != (src.getWidth() * src.getHeight() * (alpha ? 4 : 3))) {
				throw new IllegalStateException();
			}

			data = pixels;

		}
		else if (buffer instanceof DataBufferInt) {

			final int[] pixels = ((DataBufferInt) src.getRaster().getDataBuffer()).getData();
			if (pixels.length != (src.getWidth() * src.getHeight())) {
				throw new IllegalStateException();
			}

			data = new byte[pixels.length * (alpha ? 4 : 3)];

			if (alpha) {

				for (int p = 0; p < pixels.length; p++) {
					final int i = p * 4;
					data[i + 0] = (byte) ((pixels[p] >> 0) & 0xFF);
					data[i + 1] = (byte) ((pixels[p] >> 8) & 0xFF);
					data[i + 2] = (byte) ((pixels[p] >> 16) & 0xFF);
					data[i + 3] = (byte) ((pixels[p] >> 24) & 0xFF);
				}
			}
			else {

				for (int p = 0; p < pixels.length; p++) {
					final int i = p * 3;
					data[i + 0] = (byte) ((pixels[p] >> 0) & 0xFF);
					data[i + 1] = (byte) ((pixels[p] >> 8) & 0xFF);
					data[i + 2] = (byte) ((pixels[p] >> 16) & 0xFF);
				}
			}
		}
		else {
			throw new UnsupportedOperationException();
		}

		final byte[] header = new byte[18];
		header[2] = 2; // 未压缩的真彩色图像
		header[12] = (byte) ((src.getWidth() >> 0) & 0xFF);
		header[13] = (byte) ((src.getWidth() >> 8) & 0xFF);
		header[14] = (byte) ((src.getHeight() >> 0) & 0xFF);
		header[15] = (byte) ((src.getHeight() >> 8) & 0xFF);
		header[16] = (byte) (alpha ? 32 : 24); // 每像素位数
		header[17] = (byte) ((alpha ? 8 : 0) | (2 << 4));

		final RandomAccessFile raf = new RandomAccessFile(file, "rw");
		raf.write(header);
		raf.write(data);
		raf.setLength(raf.getFilePointer()); // trim
		raf.close();
	}
}
