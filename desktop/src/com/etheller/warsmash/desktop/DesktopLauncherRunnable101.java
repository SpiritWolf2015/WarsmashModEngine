package com.etheller.warsmash.desktop;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import static org.lwjgl.openal.AL10.AL_ORIENTATION;
import static org.lwjgl.openal.AL10.AL_POSITION;
import static org.lwjgl.openal.AL10.alListener;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.FloatBuffer;
import org.lwjgl.BufferUtils;
import org.lwjgl.openal.AL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL31;
import org.lwjgl.opengl.GL32;
import org.lwjgl.opengl.GL33;
import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics.DisplayMode;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.backends.lwjgl.LwjglApplication;
import com.badlogic.gdx.backends.lwjgl.LwjglApplicationConfiguration;
import com.badlogic.gdx.backends.lwjgl.LwjglNativesLoader;
import com.etheller.warsmash.WarsmashGdxFDFTestRenderScreen;
import com.etheller.warsmash.WarsmashGdxMenuScreen;
import com.etheller.warsmash.WarsmashGdxMultiScreenGame;
import com.etheller.warsmash.audio.OpenALSound;
import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.AudioContext;
import com.etheller.warsmash.viewer5.AudioContext.Listener;
import com.etheller.warsmash.viewer5.AudioDestination;
import com.etheller.warsmash.viewer5.gl.ANGLEInstancedArrays;
import com.etheller.warsmash.viewer5.gl.AudioExtension;
import com.etheller.warsmash.viewer5.gl.DynamicShadowExtension;
import com.etheller.warsmash.viewer5.gl.Extensions;
import com.etheller.warsmash.viewer5.gl.WireframeExtension;

public class DesktopLauncherRunnable101 implements Runnable {
	private final String finalFileToLoad;
	private final WarsmashGdxMultiScreenGame warsmashGdxMultiScreenGame;
	private final DataTable warsmashIni;

	public DesktopLauncherRunnable101(final String finalFileToLoad, final WarsmashGdxMultiScreenGame warsmashGdxMultiScreenGame, final DataTable warsmashIni) {
		this.finalFileToLoad = finalFileToLoad;
		this.warsmashGdxMultiScreenGame = warsmashGdxMultiScreenGame;
		this.warsmashIni = warsmashIni;
	}

	@Override
	public void run() {
				if ((this.finalFileToLoad != null) && this.finalFileToLoad.toLowerCase().endsWith(".toc")) {
					this.warsmashGdxMultiScreenGame.setScreen(new WarsmashGdxFDFTestRenderScreen(this.warsmashIni,
							this.warsmashGdxMultiScreenGame, this.finalFileToLoad));
				}
				else {
					final WarsmashGdxMenuScreen menuScreen = new WarsmashGdxMenuScreen(this.warsmashIni,
							this.warsmashGdxMultiScreenGame);
					this.warsmashGdxMultiScreenGame.setScreen(menuScreen);
					if (this.finalFileToLoad != null) {
						menuScreen.startMap(this.finalFileToLoad);
					}
				}
				}
}
