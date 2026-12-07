package mpq.compression;

import java.nio.ByteBuffer;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

import mpq.compression.adpcm.ADPCM;
import mpq.compression.huffman.Huffman;
import mpq.compression.pkware.PKException;
import mpq.compression.pkware.PKExploder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Compression {
	private static final Logger LOGGER = LogManager.getLogger(Compression.class);

	/*static TDecompressTable dcmp_table[] =
	{
	    {MPQ_COMPRESSION_BZIP2,        Decompress_BZIP2},        // Decompression with Bzip2 library
	    {MPQ_COMPRESSION_PKWARE,       Decompress_PKLIB},        // Decompression with Pkware Data Compression Library
	    {MPQ_COMPRESSION_ZLIB,         Decompress_ZLIB},         // Decompression with the "zlib" library
	    {MPQ_COMPRESSION_HUFFMANN,     Decompress_huff},         // Huffmann decompression
	    {MPQ_COMPRESSION_ADPCM_STEREO, Decompress_ADPCM_stereo}, // IMA ADPCM stereo decompression
	    {MPQ_COMPRESSION_ADPCM_MONO,   Decompress_ADPCM_mono},   // IMA ADPCM mono decompression
	    {MPQ_COMPRESSION_SPARSE,       Decompress_SPARSE}        // Sparse decompression
	};*/
	//private WritableByteBuffer adapter = new WritableByteBuffer();
	/*private OutputStream adapterFront = Channels.newOutputStream(adapter);

	private InflaterOutputStream zlibInflater = new InflaterOutputStream(adapterFront);
	private WritableByteChannel zlibDecompressWriter = Channels.newChannel(zlibInflater);*/
	private PKExploder pkexploderDecompress = new mpq.compression.pkware.PKExploder();
	private Huffman huffmanDecompress = new mpq.compression.huffman.Huffman();
	private ADPCM adpcmDecompress = new mpq.compression.adpcm.ADPCM(2);

	// 用于缓存各种常规大小缓冲区以减少分配开销的数组
	private final ByteBuffer[] bufferCache = new ByteBuffer[22];

	/* 压缩掩码
	 */
	/* 压缩类型 2 的掩码 */
	private static final byte FLAG_HUFFMAN = 0x01;
	private static final byte FLAG_DEFLATE = 0x02;
	// 0x04 含义未知
	private static final byte FLAG_IMPLODE = 0x08;
	private static final byte FLAG_BZIP2   = 0x10; // 版本 1 引入
	private static final byte FLAG_SPARSE  = 0x20; // 版本 2 引入
	private static final byte FLAG_ADPCM1C = 0x40;
	private static final byte FLAG_ADPCM2C =-0x80;
	/* 压缩类型 3 的掩码 */
	private static final byte FLAG_LZMA    = 0x12;
	private static final byte FLAG_SPARSE_DEFLATE = FLAG_SPARSE  | FLAG_DEFLATE;
	private static final byte FLAG_SPARSE_BZIP2   = FLAG_SPARSE  | FLAG_BZIP2  ;

	private ByteBuffer fetchBuffer(int size) {
		ByteBuffer out;
		if (size >= 0) {
			out = bufferCache[size];
			if (out == null) {
				out = ByteBuffer.allocate(512 << size);
				bufferCache[size] = out;
			}
		} else {
			out = ByteBuffer.allocate(-size);
		}
		return out;
	}

	/**
	 * 按版本 2 及以后 MPQ 所用的压缩规范 3 解压扇区。用查找表解析压缩方式。
	 *
	 * @param in 为含压缩扇区的缓冲区
	 * @param size 为以位移表示的扇区大小，不规则扇区为负值
	 * @return 返回含解压扇区的缓冲区
	 * @throws DecompressionException 表示解压失败
	 */
	public ByteBuffer blockDecompress3(ByteBuffer in, int size) throws DecompressionException {
		byte mask = in.get();

		ByteBuffer out = fetchBuffer(size);
		boolean flip = true;

		// 合法压缩类型的查找表
		if (mask == FLAG_DEFLATE) {
			sectorInflate(in, out);
		} else if (mask == FLAG_IMPLODE) {
			sectorExplode(in, out);
		} else if (mask == FLAG_BZIP2) {
			// 待办：补充支持
			throw new mpq.compression.DecompressionException(in, "unsupported compression type: BZIP2");
		} else if (mask == FLAG_SPARSE) {
			// 待办：补充支持
			throw new mpq.compression.DecompressionException(in, "unsupported compression type: SPARSE");
		} else if (mask == FLAG_LZMA) {
			// 待办：补充支持
			throw new mpq.compression.DecompressionException(in, "unsupported compression type: LZMA");
		} else if (mask == FLAG_SPARSE_DEFLATE) {
			// 待办：补充支持
			throw new mpq.compression.DecompressionException(in, "unsupported compression type: SPARSE");
		} else if (mask == FLAG_SPARSE_BZIP2) {
			// 待办：补充支持
			throw new mpq.compression.DecompressionException(in, "unsupported compression type: SPARSE");
		} else {
			throw new mpq.compression.DecompressionException(in, "sector has unknown compression");
		}

		if (size >= 0) {
			if (flip) {
				in.clear();
				bufferCache[size] = in;
			} else {
				out.clear();
				out = in;
			}
		} else {
			if (!flip) {
				out = in;
			}
		}

		return out;
	}

	/**
	 * 按版本 0 与 1 MPQ 所用的压缩规范 2 解压扇区。按顺序求值掩码以撤销压缩。
	 *
	 * @param in 为含压缩扇区的缓冲区
	 * @param size 为以位移表示的扇区大小，不规则扇区为负值
	 * @return 返回含解压扇区的缓冲区
	 * @throws DecompressionException 表示解压失败
	 */
	public ByteBuffer blockDecompress2(ByteBuffer in, int size) throws DecompressionException {
		byte mask = in.get();

		ByteBuffer out = fetchBuffer(size);
		boolean flip = false;

		// 逐个应用解压标志
		if ((mask & FLAG_BZIP2) != 0) {
			// 待办：补充支持
			throw new mpq.compression.DecompressionException(in, "unsupported compression type: BZIP2");
		}
		if ((mask & FLAG_IMPLODE) != 0) {
			sectorExplode(flip ? out : in, flip ? in : out);
			(flip ? out : in).clear();
			flip = !flip;
		}
		if ((mask & FLAG_DEFLATE) != 0) {
			sectorInflate(flip ? out : in, flip ? in : out);
			(flip ? out : in).clear();
			flip = !flip;
		}
		if ((mask & FLAG_HUFFMAN) != 0) {
			sectorHuffmanExpand(flip ? out : in, flip ? in : out);
			(flip ? out : in).clear();
			flip = !flip;
		}
		if ((mask & FLAG_ADPCM2C) != 0) {
			sectorADPCMReconstruct(flip ? out : in, flip ? in : out, 2);
			(flip ? out : in).clear();
			flip = !flip;
		}
		if ((mask & FLAG_ADPCM1C) != 0) {
			sectorADPCMReconstruct(flip ? out : in, flip ? in : out, 1);
			(flip ? out : in).clear();
			flip = !flip;
		}
		if ((mask & FLAG_SPARSE) != 0) {
			LOGGER.error("sparse compression flag present in mpq version that lacked support");
		}

		if (flip) {
			bufferCache[size] = in;
			return out;
		} else {
			return in;
		}
	}

	/**
	 * 按 imploded 块所用的压缩规范 1 解压扇区。输入始终使用 pkware explode，并总会发生缓冲区 flip。
	 *
	 * @param in 为含压缩扇区的缓冲区
	 * @param size 为以位移表示的扇区大小，不规则扇区为负值
	 * @return 返回含解压扇区的缓冲区
	 * @throws DecompressionException 表示解压失败
	 */
	public ByteBuffer blockDecompress1(ByteBuffer in, int size) throws DecompressionException {
		ByteBuffer out = fetchBuffer(size);
		sectorExplode(in, out);
		in.clear();
		bufferCache[size] = in;
		return out;
	}

	private void sectorExplode(ByteBuffer in, ByteBuffer out) throws DecompressionException {
		try {
			pkexploderDecompress.explode(in, out);
		} catch (PKException e) {
			throw new mpq.compression.DecompressionException(in, "sector explode exception", e);
		}

		out.flip();
	}

	private void sectorInflate(ByteBuffer in, ByteBuffer out) throws DecompressionException {
		try {
			// 每个扇区都需要新的 inflater，因为它们无法回收复用
			Inflater zlibInflater = new java.util.zip.Inflater();
			zlibInflater.setInput(in.array(), in.position(), in.remaining());
			out.position(zlibInflater.inflate(out.array()));
		} catch ( DataFormatException e ) {
			throw new mpq.compression.DecompressionException(in, "sector deflae exception", e);
		}

		out.flip();
	}

	private void sectorHuffmanExpand(ByteBuffer in, ByteBuffer out) throws DecompressionException {
		try {
			huffmanDecompress.Decompress(in, out);
		} catch ( Exception e ) {
			throw new mpq.compression.DecompressionException(in, "sector huffman expand exception", e);
		}

		out.flip();
	}

	private void sectorADPCMReconstruct(ByteBuffer in, ByteBuffer out, int channeln) throws DecompressionException {
		try {
			adpcmDecompress.decompress(in, out, channeln);
		} catch ( Exception e ) {
			throw new mpq.compression.DecompressionException(in, "sector adpcm reconstruction exception", e);
		}

		out.flip();
	}

	/*private static class WritableByteBuffer implements WritableByteChannel{
		public ByteBuffer dst;

		@Override
		public void close() throws IOException {
			// nothing to close
		}

		@Override
		public boolean isOpen() {
			// always open
			return true;
		}

		@Override
		public int write(ByteBuffer src) throws IOException {
			int size = src.remaining();
			dst.put(src);
			return size;
		}

	}*/
	public ByteBuffer blockDecompressAny(ByteBuffer block, ByteBuffer extra) throws DecompressionException {
		if (blockDecompress(block, extra)) {
			return extra;
		} else {
			return block;
		}
	}

	public void blockExplode(ByteBuffer block, ByteBuffer extra) {
		try {
			pkexploderDecompress.explode(block, extra);
		} catch (PKException e) {
			LOGGER.error("pkware decompression exception: "+e.getLocalizedMessage());
		}

		if (extra.position() != extra.limit()) {
			LOGGER.error("a block failed exploding");
		}

		block.clear();
		extra.rewind();;
	}

	public boolean blockDecompress(ByteBuffer block, ByteBuffer extra) throws DecompressionException {
		return blockDecompress(block, extra, false);
	}

	public boolean blockDecompress(ByteBuffer block, ByteBuffer extra, boolean strict) throws DecompressionException {
		byte mask = block.get();

		if (strict) {
			LOGGER.error("strict compression flag mode not supported");
		}

		boolean swap = false;

		// BZIP2
		if ((mask & 0x10) > 0) {
			// 待办：补充支持
			throw new mpq.compression.DecompressionException(block, "unsupported compression type: BZIP2");
		}

		// PKWARE
		if ((mask & 0x08) > 0) {
			try {
				pkexploderDecompress.explode(block, extra);
			} catch (PKException e) {
				throw new mpq.compression.DecompressionException(block, "failed PKWARE decompression", e);
			}
			block.rewind();
			block.limit(extra.limit());
			extra.flip();

			ByteBuffer temp = extra;
			extra = block;
			block = temp;

			swap = !swap;
		}

		// ZLIB
		if ((mask & 0x02) > 0) {
			try {
				Inflater zlibInflater = new java.util.zip.Inflater();
				zlibInflater.setInput(block.array(), block.position(), block.remaining());
				extra.position(zlibInflater.inflate(extra.array()));
			} catch ( DataFormatException e ) {
				throw new mpq.compression.DecompressionException(block, "failed ZLIB decompression", e);
			}
			block.rewind();
			block.limit(extra.limit());
			extra.flip();

			ByteBuffer temp = extra;
			extra = block;
			block = temp;

			swap = !swap;
		}

		// HUFFMANN
		if ((mask & 0x01) > 0) {
			huffmanDecompress.Decompress(block, extra);

			block.rewind();
			block.limit(extra.limit());
			extra.flip();

			ByteBuffer temp = extra;
			extra = block;
			block = temp;

			swap = !swap;
		}

		// ADPCM_STEREO
		if ((mask & 0x80) > 0) {
			adpcmDecompress.decompress(block, extra, 2);

			block.rewind();
			block.limit(extra.limit());
			extra.flip();

			ByteBuffer temp = extra;
			extra = block;
			block = temp;

			swap = !swap;
		}

		// ADPCM_MONO
		if ((mask & 0x40) > 0) {
			adpcmDecompress.decompress(block, extra, 1);

			block.rewind();
			block.limit(extra.limit());
			extra.flip();

			ByteBuffer temp = extra;
			extra = block;
			block = temp;

			swap = !swap;
		}

		// SPARSE
		if ((mask & 0x20) > 0) {
			// 待办：补充支持
			throw new mpq.compression.DecompressionException(block, "unsupported compression type: SPARSE");
		}

		if (block.limit() != extra.limit()) {
			throw new mpq.compression.DecompressionException(block, "decompression result was smaller than expected");
			//System.err.println("a sector passed decompression but failed to meet the expected size");
			//block.limit(extra.limit());
		}

		extra.clear();
		return swap;
	}
}
