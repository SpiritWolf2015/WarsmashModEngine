package com.etheller.warsmash.viewer5.handlers.mdx;
import static com.etheller.warsmash.viewer5.handlers.mdx.EventObjectEmitterObject.*;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import com.etheller.warsmash.common.FetchDataTypeName;
import com.etheller.warsmash.common.LoadGenericCallback;
import com.etheller.warsmash.util.MappedData;
import com.etheller.warsmash.util.MappedDataRow;
import com.etheller.warsmash.viewer5.GenericResource;
import com.etheller.warsmash.viewer5.ModelViewer;
import com.etheller.warsmash.viewer5.PathSolver;
import com.etheller.warsmash.viewer5.Texture;
import com.etheller.warsmash.viewer5.handlers.EmitterObject;
import com.etheller.warsmash.viewer5.handlers.w3x.War3MapViewer;
import com.hiveworkshop.rms.parsers.mdlx.MdlxEventObject;
import com.hiveworkshop.rms.parsers.mdlx.MdlxParticleEmitter2;

	public  final class LoadGenericSoundCallback implements LoadGenericCallback {
		final String filename;

		public LoadGenericSoundCallback(final String filename) {
			this.filename = filename;
		}

		@Override
		public Object call(final InputStream data) {
			final FileHandle temp = new EventObjectEmitterObjectFileHandle(data, this.filename);
			if (data != null) {
				return Gdx.audio.newSound(temp);
			}
			else {
				LOGGER.error("Warning: missing sound file: " + this.filename);
				return null;
			}
		}
	}
