package com.etheller.warsmash.audio;
import static com.etheller.warsmash.audio.Ogg.*;

import java.io.ByteArrayOutputStream;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.StreamUtils;

	 public class OggSound extends OpenALSound {
		public OggSound(final OpenALAudio audio, final FileHandle file) {
			super(audio);
			if (audio.noDevice) {
				return;
			}
			OggInputStream input = null;
			try {
				input = new OggInputStream(file.read());
				final ByteArrayOutputStream output = new ByteArrayOutputStream(4096);
				final byte[] buffer = new byte[2048];
				while (!input.atEnd()) {
					final int length = input.read(buffer);
					if (length == -1) {
						break;
					}
					output.write(buffer, 0, length);
				}
				setup(output.toByteArray(), input.getChannels(), input.getSampleRate());
			}
			finally {
				StreamUtils.closeQuietly(input);
			}
		}
	}
