package com.etheller.warsmash.networking.codec;
// 职责：对局帧的编码与批量解码工具。

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.MessageLite;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

public class GameFrameCodecUtil {
	private static final Logger LOGGER = LogManager.getLogger(GameFrameCodecUtil.class);

	private GameFrameCodecUtil() {
	}

	public static ByteBuf encode(final MessageLite envelope) {
		final byte[] data = envelope.toByteArray();
		final ByteBuf frame = Unpooled.buffer(GameFrameDecoder.LENGTH_FIELD_BYTES + data.length);
		frame.writeInt(data.length);
		frame.writeBytes(data);
		return frame;
	}

	public static void decodeFrames(final ByteBuf in, final GameEnvelopeParser parser, final List<Object> out) {
		while (in.readableBytes() >= GameFrameDecoder.LENGTH_FIELD_BYTES) {
			final int length = in.getInt(in.readerIndex());
			if (length < 0 || length > GameFrameDecoder.MAX_FRAME_LENGTH) {
				LOGGER.warn("discarding malformed frame with length " + length);
				in.skipBytes(in.readableBytes());
				return;
			}
			if (in.readableBytes() < GameFrameDecoder.LENGTH_FIELD_BYTES + length) {
				return;
			}
			in.skipBytes(GameFrameDecoder.LENGTH_FIELD_BYTES);
			final byte[] data = new byte[length];
			in.readBytes(data);
			try {
				out.add(parser.parse(data));
			}
			catch (final InvalidProtocolBufferException exc) {
				LOGGER.warn("discarding frame with unknown envelope payload", exc);
			}
		}
	}
}
