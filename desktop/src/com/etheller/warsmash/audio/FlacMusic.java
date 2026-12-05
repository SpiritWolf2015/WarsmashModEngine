package com.etheller.warsmash.audio;
import static com.etheller.warsmash.audio.Flac.*;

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

	 public class FlacMusic extends OpenALMusic {
		WavInputStream input;

		public FlacMusic(final OpenALAudio audio, final FileHandle file) {
			super(audio, file);
			try {
				this.input = new WavInputStream(new ByteArrayInputStream(makeItWav(file)), file);
			}
			catch (final IOException ex) {
				throw new GdxRuntimeException("Error reading FLAC file: " + this.file, ex);
			}
			if (audio.noDevice) {
				return;
			}
			setup(this.input.channels, this.input.sampleRate);
		}

		@Override
		public int read(final byte[] buffer) {
			if (this.input == null) {
				try {
					this.input = new WavInputStream(new ByteArrayInputStream(makeItWav(this.file)), this.file);
				}
				catch (final IOException ex) {
					throw new GdxRuntimeException("Error reading FLAC file: " + this.file, ex);
				}
				setup(this.input.channels, this.input.sampleRate);
			}
			try {
				return this.input.read(buffer);
			}
			catch (final IOException ex) {
				throw new GdxRuntimeException("Error reading FLAC file: " + this.file, ex);
			}
		}

		@Override
		public void reset() {
			StreamUtils.closeQuietly(this.input);
			this.input = null;
		}
	}
