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
