package com.etheller.warsmash.audio;
import static com.etheller.warsmash.audio.Wav.*;

import java.io.EOFException;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.badlogic.gdx.utils.StreamUtils;

	 public class WavMusic extends OpenALMusic {
		WavInputStream input;

		public WavMusic(final OpenALAudio audio, final FileHandle file) {
			super(audio, file);
			this.input = new WavInputStream(file);
			if (audio.noDevice) {
				return;
			}
			setup(this.input.channels, this.input.sampleRate);
		}

		@Override
		public int read(final byte[] buffer) {
			if (this.input == null) {
				this.input = new WavInputStream(this.file);
				setup(this.input.channels, this.input.sampleRate);
			}
			try {
				return this.input.read(buffer);
			}
			catch (final IOException ex) {
				throw new GdxRuntimeException("Error reading WAV file: " + this.file, ex);
			}
		}

		@Override
		public void reset() {
			StreamUtils.closeQuietly(this.input);
			this.input = null;
		}
	}
