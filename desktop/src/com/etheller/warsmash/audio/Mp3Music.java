package com.etheller.warsmash.audio;
import static com.etheller.warsmash.audio.Mp3.*;

import java.io.ByteArrayOutputStream;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.GdxRuntimeException;
import javazoom.jl.decoder.Bitstream;
import javazoom.jl.decoder.BitstreamException;
import javazoom.jl.decoder.Header;
import javazoom.jl.decoder.MP3Decoder;
import javazoom.jl.decoder.OutputBuffer;

	 public class Mp3Music extends OpenALMusic {
		// Note: This uses a slightly modified version of JLayer.

		Bitstream bitstream;
		OutputBuffer outputBuffer;
		MP3Decoder decoder;

		public Mp3Music(final OpenALAudio audio, final FileHandle file) {
			super(audio, file);
			if (audio.noDevice) {
				return;
			}
			this.bitstream = new Bitstream(file.read());
			this.decoder = new MP3Decoder();
			this.bufferOverhead = 4096;
			try {
				final Header header = this.bitstream.readFrame();
				if (header == null) {
					throw new GdxRuntimeException("Empty MP3");
				}
				final int channels = header.mode() == Header.SINGLE_CHANNEL ? 1 : 2;
				this.outputBuffer = new OutputBuffer(channels, false);
				this.decoder.setOutputBuffer(this.outputBuffer);
				setup(channels, header.getSampleRate());
			}
			catch (final BitstreamException e) {
				throw new GdxRuntimeException("error while preloading mp3", e);
			}
		}

		@Override
		public int read(final byte[] buffer) {
			try {
				boolean setup = this.bitstream == null;
				if (setup) {
					this.bitstream = new Bitstream(this.file.read());
					this.decoder = new MP3Decoder();
				}

				int totalLength = 0;
				final int minRequiredLength = buffer.length - (OutputBuffer.BUFFERSIZE * 2);
				while (totalLength <= minRequiredLength) {
					final Header header = this.bitstream.readFrame();
					if (header == null) {
						break;
					}
					if (setup) {
						final int channels = header.mode() == Header.SINGLE_CHANNEL ? 1 : 2;
						this.outputBuffer = new OutputBuffer(channels, false);
						this.decoder.setOutputBuffer(this.outputBuffer);
						setup(channels, header.getSampleRate());
						setup = false;
					}
					try {
						this.decoder.decodeFrame(header, this.bitstream);
					}
					catch (final Exception ignored) {
						// JLayer's decoder throws ArrayIndexOutOfBoundsException sometimes!?
					}
					this.bitstream.closeFrame();

					final int length = this.outputBuffer.reset();
					System.arraycopy(this.outputBuffer.getBuffer(), 0, buffer, totalLength, length);
					totalLength += length;
				}
				return totalLength;
			}
			catch (final Throwable ex) {
				reset();
				throw new GdxRuntimeException("Error reading audio data.", ex);
			}
		}

		@Override
		public void reset() {
			if (this.bitstream == null) {
				return;
			}
			try {
				this.bitstream.close();
			}
			catch (final BitstreamException ignored) {
			}
			this.bitstream = null;
		}
	}
