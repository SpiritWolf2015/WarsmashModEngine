package io.nayuki.flac.common;
import static io.nayuki.flac.common.SeekTable.*;

import java.io.ByteArrayInputStream;
import java.io.DataInput;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import io.nayuki.flac.decode.FlacDecoder;
import io.nayuki.flac.encode.BitOutputStream;

	public  final class SeekPoint {

		/**
		 * The sample offset in the audio stream, a uint64 value.
		 * A value of -1 (i.e. 0xFFF...FFF) means this is a placeholder point.
		 */
		public long sampleOffset;

		/** 相对最前帧起点的字节偏移，为 uint64 值。若 sampleOffset 为 -1，则忽略该值。
		 */
		public long fileOffset;

		/** 目标块或帧中的音频采样数，为 uint16 值。若 sampleOffset 为 -1，则忽略该值。
		 */
		public int frameSamples;

	}
