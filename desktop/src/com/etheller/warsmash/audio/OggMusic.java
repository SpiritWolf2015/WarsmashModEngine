package com.etheller.warsmash.audio;
import static com.etheller.warsmash.audio.Ogg.*;

import java.io.ByteArrayOutputStream;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.StreamUtils;

	 public class OggMusic extends OpenALMusic {
		OggInputStream input;
		OggInputStream previousInput;

		public OggMusic(final OpenALAudio audio, final FileHandle file) {
			super(audio, file);
			if (audio.noDevice) {
				return;
			}
			this.input = new OggInputStream(file.read());
			setup(this.input.getChannels(), this.input.getSampleRate());
		}

		@Override
		public int read(final byte[] buffer) {
			if (this.input == null) {
				this.input = new OggInputStream(this.file.read(), this.previousInput);
				setup(this.input.getChannels(), this.input.getSampleRate());
				this.previousInput = null; // release this reference
			}
			return this.input.read(buffer);
		}

		@Override
		public void reset() {
			StreamUtils.closeQuietly(this.input);
			this.previousInput = null;
			this.input = null;
		}

		@Override
		protected void loop() {
			StreamUtils.closeQuietly(this.input);
			this.previousInput = this.input;
			this.input = null;
		}
	}
