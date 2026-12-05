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

public class LwjglCanvasAnon1101 extends Canvas {
	private final LwjglCanvas outer;

	public LwjglCanvasAnon1101(final LwjglCanvas outer) {
		this.outer = outer;
	}

			private final Dimension minSize = new Dimension(1, 1);

			@Override
			public final void addNotify() {
				super.addNotify();
				if (SharedLibraryLoader.isMac) {
					EventQueue.invokeLater(new LwjglCanvasAnon902(this.outer));
				}
				else {
					this.outer.create();
				}
			}

			@Override
			public final void removeNotify() {
				this.outer.stop();
				super.removeNotify();
			}

			@Override
			public Dimension getMinimumSize() {
				return this.minSize;
			}
		}
