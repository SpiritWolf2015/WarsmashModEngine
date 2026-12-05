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
		
		/**
		 * The byte offset relative to the start of the foremost frame, a uint64 value.
		 * If sampleOffset is -1, then this value is ignored.
		 */
		public long fileOffset;
		
		/**
		 * The number of audio samples in the target block/frame, a uint16 value.
		 * If sampleOffset is -1, then this value is ignored.
		 */
		public int frameSamples;
		
	}
