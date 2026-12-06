package com.hiveworkshop.blizzard.casc.nio;

import java.io.IOException;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class LittleHashBlockProcessor {

	/**
	 *
	 * @param encoded
	 * @return The size of the block
	 * @throws MalformedCASCStructureException If file is malformed.
	 */
	public int processBlock(final ByteBuffer encoded) throws MalformedCASCStructureException {
		encoded.order(ByteOrder.LITTLE_ENDIAN);
		final int length;
		final int expectedHash;
		try {
			length = encoded.getInt();
			expectedHash = encoded.getInt();
		} catch (final BufferUnderflowException e) {
			throw new MalformedCASCStructureException("little hash block header out of bounds");
		}

		final int actualHash = expectedHash; // 待办：生成实际哈希

		if (actualHash != expectedHash) {
			return -length;
		}

		return length;
	}

	/** 从源缓冲区取一块带哈希校验的数据。@param sourceBuffer 为取块的缓冲区，@return 返回受校验的块，@throws MalformedCASCStructureException 表示文件格式错误，@throws HashMismatchException 表示块已损坏。
	 */
	public ByteBuffer getBlock(final ByteBuffer sourceBuffer) throws IOException {
		final ByteBuffer workingBuffer = sourceBuffer.slice();

		workingBuffer.order(ByteOrder.LITTLE_ENDIAN);
		final int length;
		final int expectedHash;
		try {
			length = workingBuffer.getInt();
			expectedHash = workingBuffer.getInt();
		} catch (final BufferUnderflowException e) {
			throw new MalformedCASCStructureException("little hash block header out of bounds");
		}

		if (workingBuffer.remaining() < length) {
			throw new MalformedCASCStructureException("little hash block out of bounds");
		}

		workingBuffer.limit(workingBuffer.position() + length);
		final ByteBuffer blockBuffer = workingBuffer.slice();
		workingBuffer.position(workingBuffer.limit());
		workingBuffer.limit(workingBuffer.capacity());

		final int actualHash = expectedHash; // 待办：生成实际哈希

		if (actualHash != expectedHash) {
			throw new HashMismatchException("little hash block");
		}

		sourceBuffer.position(sourceBuffer.position() + workingBuffer.position());

		return blockBuffer;
	}
}
