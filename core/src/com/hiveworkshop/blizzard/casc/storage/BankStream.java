package com.hiveworkshop.blizzard.casc.storage;

import java.io.EOFException;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

import com.hiveworkshop.blizzard.casc.Key;
import com.hiveworkshop.blizzard.casc.nio.MalformedCASCStructureException;

/** 支持对已存储文件数据块的高层访问，这些数据块可由更上层逻辑拼装成连续文件。
 */
public class BankStream {
	private final StorageContainer container;
	private final BLTEContent[] content;
	private final ByteBuffer streamBuffer;
	private int bank = 0;
	private boolean hasBanks;

	/** 由给定缓冲区构造块流。可选键用于校验处理的是否为正确文件；若提供键，则假定缓冲区剩余大小恰好等于容器大小。@param storageBuffer 为索引文件指定的存储缓冲区，@param key 为校验内容用的文件编码键，无需校验时为 null，@throws IOException 表示解码存储缓冲区时发生异常。
	 */
	public BankStream(final ByteBuffer storageBuffer, final Key encodingKey) throws IOException {
		ByteBuffer streamBuffer = storageBuffer.slice();
		container = new StorageContainer(streamBuffer);
		if ((encodingKey != null) && !container.getKey().equals(encodingKey)) {
			throw new MalformedCASCStructureException("container encoding key mismatch");
		}

		final int storageSize = (int) container.getSize();
		final int storageSizeDiff = Integer.compare(streamBuffer.capacity(), storageSize);

		if (storageSizeDiff < 0) {
			throw new MalformedCASCStructureException("container buffer smaller than container");
		} else if ((encodingKey != null) && (storageSizeDiff != 0)) {
			throw new MalformedCASCStructureException("container buffer size mismatch");
		} else if (storageSizeDiff > 0) {
			// 调整缓冲区大小以匹配文件
			final int streamPos = streamBuffer.position();
			streamBuffer.limit(storageSize);
			streamBuffer.position(0);
			streamBuffer = streamBuffer.slice();
			streamBuffer.position(streamPos);
		}

		if (streamBuffer.hasRemaining()) {
			content = BLTEContent.decodeContent(streamBuffer);
			hasBanks = true;
		} else {
			content = null;
			hasBanks = false;
		}

		this.streamBuffer = streamBuffer;
		storageBuffer.position(storageBuffer.position() + streamBuffer.capacity());
	}

	/** 取下一个块的字节长度。@return 返回块的字节长度，@throws EOFException 表示该流中已无更多块。
	 */
	public long getNextBankLength() throws EOFException {
		if (!hasNextBank()) {
			throw new EOFException("no more banks to decode");
		}

		return content.length != 0 ? content[bank].getDecompressedSize() : streamBuffer.remaining();
	}

	/** 从流中解码一个块。块缓冲区须足够大以容纳 getNextBankLength 指定的数据；传 null 会自动分配足够大的缓冲区。块缓冲区的位置会相应前移，从而可连续取多个块。@param bankBuffer 为接收块数据的缓冲区，@return 为 null 时返回新建的合适缓冲区，否则返回 bankBuffer，@throws IOException 表示取块出错，@throws EOFException 表示已无更多块。
	 */
	public ByteBuffer getBank(ByteBuffer bankBuffer) throws IOException {
		if (!hasNextBank()) {
			throw new EOFException("no more banks to decode");
		}

		if (content.length != 0) {
			final BLTEContent blteEntry = content[bank];
			final long encodedSize = blteEntry.getCompressedSize();
			final long decodedSize = blteEntry.getDecompressedSize();

			if (streamBuffer.remaining() < encodedSize) {
				throw new MalformedCASCStructureException("encoded data beyond end of file");
			} else if (bankBuffer == null) {
				if (decodedSize > Integer.MAX_VALUE) {
					throw new MalformedCASCStructureException("bank too large for Java to manipulate");
				}
				bankBuffer = ByteBuffer.allocate((int) decodedSize);
			} else if (bankBuffer.remaining() < decodedSize) {
				throw new BufferOverflowException();
			}

			final ByteBuffer encodedBuffer = ((ByteBuffer) streamBuffer.slice().limit((int) encodedSize)).slice();
			final ByteBuffer decodedBuffer = ((ByteBuffer) bankBuffer.slice().limit((int) decodedSize)).slice();
			final byte[] intermediateEncodedCopy = new byte[encodedBuffer.remaining()];
			final byte[] intermediateDecodedCopy = new byte[decodedBuffer.remaining()];

			final char encodingMode = (char) encodedBuffer.get();
						{
				final Object _sw132 = encodingMode;
					if ((((Character) _sw132) == 'N')) {

										// 未压缩数据
										if (encodedBuffer.remaining() != decodedSize) {
											throw new MalformedCASCStructureException("not enough uncompressed bytes");
										}
										decodedBuffer.put(encodedBuffer);


					}
					else if ((((Character) _sw132) == 'Z')) {

										// zlib 压缩数据
										final Inflater zlib = new Inflater();
										encodedBuffer.get(intermediateEncodedCopy, 0, encodedBuffer.remaining());
										zlib.setInput(intermediateEncodedCopy);
										final int resultSize;
										try {
											resultSize = zlib.inflate(intermediateDecodedCopy);
											decodedBuffer.put(intermediateDecodedCopy, 0, resultSize);
										} catch (final DataFormatException e) {
											throw new MalformedCASCStructureException("zlib inflate exception", e);
										}
										if (resultSize != decodedSize) {
											throw new MalformedCASCStructureException("not enough bytes generated: " + resultSize + "B");
										} else if (!zlib.finished()) {
											throw new MalformedCASCStructureException("unfinished inflate operation");
										}


					}
					else {

										throw new UnsupportedEncodingException("unsupported encoding mode: " + encodingMode);

					}
			}

			streamBuffer.position(streamBuffer.position() + encodedBuffer.position());
			bankBuffer.position(bankBuffer.position() + decodedBuffer.position());

			bank += 1;
			if (bank == content.length) {
				hasBanks = false;
			}
		} else {
			// 此逻辑系猜测，需确认
			if (bankBuffer == null) {
				bankBuffer = ByteBuffer.allocate(streamBuffer.remaining());
			} else if (bankBuffer.remaining() < streamBuffer.remaining()) {
				throw new MalformedCASCStructureException("bank buffer too small");
			}

			bankBuffer.put(streamBuffer);
			hasBanks = false;
		}

		return bankBuffer;
	}

	/** 当还有一个或多个块待流式读取时返回 true，仅在 hasBanks 为 true 时有效。@return 返回是否还能解码一个块。
	 */
	public boolean hasNextBank() {
		return hasBanks;
	}
}
