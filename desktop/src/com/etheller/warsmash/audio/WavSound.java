package com.etheller.warsmash.audio;
import static com.etheller.warsmash.audio.Wav.*;

import java.io.EOFException;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.badlogic.gdx.utils.StreamUtils;

	 public class WavSound extends OpenALSound {
		public WavSound(final OpenALAudio audio, final FileHandle file) {
			super(audio);
			if (audio.noDevice) {
				return;
			}

			WavInputStream input = null;
			try {
				input = new WavInputStream(file);
				setup(StreamUtils.copyStreamToByteArray(input, input.dataRemaining), input.channels, input.sampleRate);
			}
			catch (final IOException ex) {
				throw new GdxRuntimeException("Error reading WAV file: " + file, ex);
			}
			finally {
				StreamUtils.closeQuietly(input);
			}
		}
	}
