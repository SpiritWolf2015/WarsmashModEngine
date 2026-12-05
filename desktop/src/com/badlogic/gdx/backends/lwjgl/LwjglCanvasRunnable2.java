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

public class LwjglCanvasRunnable2 implements Runnable {
	private final LwjglCanvas outer;

	public LwjglCanvasRunnable2(final LwjglCanvas outer) {
		this.outer = outer;
	}

	@Override
	public void run() {
				if (!this.outer.running) {
					return;
				}
				this.outer.running = false;
				final Array<LifecycleListener> listeners = this.outer.lifecycleListeners;
				synchronized (listeners) {
					for (final LifecycleListener listener : listeners) {
						listener.pause();
						listener.dispose();
					}
				}
				this.outer.listener.pause();
				this.outer.listener.dispose();
				try {
					Display.destroy();
					if (this.outer.audio != null) {
						this.outer.audio.dispose();
					}
				}
				catch (final Throwable ignored) {
				}
			}
}
