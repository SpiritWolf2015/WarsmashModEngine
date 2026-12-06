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

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.awt.Canvas;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.util.HashMap;
import java.util.Map;
import org.lwjgl.opengl.AWTGLCanvas;
import org.lwjgl.opengl.Display;
import com.badlogic.gdx.Application;
import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.ApplicationLogger;
import com.badlogic.gdx.Audio;
import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.LifecycleListener;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Clipboard;
import com.badlogic.gdx.utils.SharedLibraryLoader;
import com.etheller.warsmash.audio.OpenALAudio;

public class LwjglCanvasGraphics extends LwjglGraphics {
	private final LwjglCanvas outer;
	private final LwjglApplicationConfiguration config;

	public LwjglCanvasGraphics(final LwjglCanvas outer, final Canvas canvas, final LwjglApplicationConfiguration config) {
		super(canvas, config);
		this.outer = outer;
		this.config = config;
	}

			@Override
			public void setTitle(final String title) {
				super.setTitle(title);
				this.outer.setTitle(title);
			}

			public boolean setWindowedMode(final int width, final int height, final boolean fullscreen) {
				if (!super.setWindowedMode(width, height)) {
					return false;
				}
				if (!fullscreen) {
					this.outer.setDisplayMode(width, height);
				}
				return true;
			}

			@Override
			public boolean setFullscreenMode(final DisplayMode displayMode) {
				if (!super.setFullscreenMode(displayMode)) {
					return false;
				}
				this.outer.setDisplayMode(displayMode.width, displayMode.height);
				return true;
			}
		}
