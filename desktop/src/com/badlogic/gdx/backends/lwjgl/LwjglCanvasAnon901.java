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

public class LwjglCanvasAnon901 implements Runnable {
	private final LwjglCanvas outer;
	private final boolean isWindows;

	int lastWidth;
	int lastHeight;
	public LwjglCanvasAnon901(final LwjglCanvas outer, final boolean isWindows) {
		this.outer = outer;
this.lastWidth = Math.max(1, this.outer.graphics.getWidth());
this.lastHeight = Math.max(1, this.outer.graphics.getHeight());
		this.isWindows = isWindows;
	}


			@Override
			public void run() {
				if (!this.outer.running || Display.isCloseRequested()) {
					this.outer.running = false;
					this.outer.stopped();
					return;
				}
				try {
					Display.processMessages();
					if ((this.outer.cursor != null) || !this.isWindows) {
						this.outer.canvas.setCursor(this.outer.cursor);
					}

					boolean shouldRender = false;

					final int width = Math.max(1, this.outer.graphics.getWidth());
					final int height = Math.max(1, this.outer.graphics.getHeight());
					if ((this.lastWidth != width) || (this.lastHeight != height)) {
						this.lastWidth = width;
						this.lastHeight = height;
						Gdx.gl.glViewport(0, 0, this.lastWidth, this.lastHeight);
						this.outer.resize(width, height);
						this.outer.listener.resize(width, height);
						shouldRender = true;
					}

					if (this.outer.executeRunnables()) {
						shouldRender = true;
					}

					// If one of the runnables set running to false, for example after an exit().
					if (!this.outer.running) {
						return;
					}

					this.outer.input.update();
					shouldRender |= this.outer.graphics.shouldRender();
					this.outer.input.processEvents();
					if (this.outer.audio != null) {
						this.outer.audio.update();
					}

					if (shouldRender) {
						this.outer.graphics.updateTime();
						this.outer.graphics.frameId++;
						this.outer.listener.render();
						Display.update(false);
					}

					Display.sync(this.outer.getFrameRate());
				}
				catch (final Throwable ex) {
					this.outer.exception(ex);
				}
				EventQueue.invokeLater(this);
			}
		}
