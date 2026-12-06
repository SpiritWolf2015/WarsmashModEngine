/*******************************************************************************
 * Copyright 2011 See AUTHORS file.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 ******************************************************************************/
package com.badlogic.gdx.backends.lwjgl;

import java.awt.Canvas;
import java.io.File;
import org.lwjgl.LWJGLException;
import org.lwjgl.opengl.Display;
import com.badlogic.gdx.Application;
import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.ApplicationLogger;
import com.badlogic.gdx.Audio;
import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.LifecycleListener;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Clipboard;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.SnapshotArray;
import com.etheller.warsmash.audio.OpenALAudio;

public class LwjglApplicationThread extends Thread {
	private final LwjglApplication outer;

	public LwjglApplicationThread(final LwjglApplication outer) {
		super("LWJGL Application");
		this.outer = outer;
	}

			@Override
			public void run() {
				this.outer.graphics.setVSync(this.outer.graphics.config.vSyncEnabled);
				try {
					this.outer.mainLoop();
				}
				catch (final Throwable t) {
					if (this.outer.audio != null) {
						this.outer.audio.dispose();
					}
					Gdx.input.setCursorCatched(false);
					if (t instanceof RuntimeException) {
						throw (RuntimeException) t;
					}
					else {
						throw new GdxRuntimeException(t);
					}
				}
			}
		}
