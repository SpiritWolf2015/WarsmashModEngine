package com.etheller.warsmash.desktop;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;

import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics.DisplayMode;
import com.badlogic.gdx.backends.lwjgl.LwjglApplication;
import com.badlogic.gdx.backends.lwjgl.LwjglApplicationConfiguration;
import com.etheller.warsmash.WarsmashGdxMultiScreenGame;
import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.gl.Extensions;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

public class DesktopLauncher {

	public static void main(final String[] arg) {
		DesktopNativeLibraries.configure();
		final LwjglApplicationConfiguration config = new
				LwjglApplicationConfiguration();
		config.useGL30 = true;
		config.gles30ContextMajorVersion = 3;
		config.gles30ContextMinorVersion = 3;
//		config.samples = 16;
//		config.vSyncEnabled = false;
		config.addIcon("resources/Icon16.png", Files.FileType.Internal);
		config.addIcon("resources/Icon32.png", Files.FileType.Internal);
		config.addIcon("resources/Icon64.png", Files.FileType.Internal);
		config.addIcon("resources/Icon128.png", Files.FileType.Internal);
//		config.foregroundFPS = 0;
//		config.backgroundFPS = 0;
		final DisplayMode desktopDisplayMode = LwjglApplicationConfiguration.getDesktopDisplayMode();
		config.width = desktopDisplayMode.width;
		config.height = desktopDisplayMode.height;
		config.fullscreen = true;
		String fileToLoad = null;
		String iniPath = null;
		boolean noLogs = false;
		for (int argIndex = 0; argIndex < arg.length; argIndex++) {
			if ("-window".equals(arg[argIndex])) {
				config.fullscreen = false;
			} else if ("-nolog".equals(arg[argIndex])) {
				noLogs = true;
			} else if ((arg.length > (argIndex + 1)) && "-loadfile".equals(arg[argIndex])) {
				argIndex++;
				fileToLoad = arg[argIndex];
			} else if ((arg.length > (argIndex + 1)) && "-ini".equals(arg[argIndex])) {
				argIndex++;
				iniPath = arg[argIndex];
			}
		}
		if (noLogs) {
			System.setProperty("log4j2.configurationFile", "log4j2-console.xml");
		}
		final Logger logger = LogManager.getLogger(DesktopLauncher.class);
		logger.info("Warsmash engine is starting...");
		loadExtensions();
		final DataTable warsmashIni = loadWarsmashIni(iniPath);
		final Element emulatorConstants = warsmashIni.get("Emulator");
		WarsmashConstants.loadConstants(emulatorConstants, warsmashIni);

		if (fileToLoad != null) {
			logger.info("About to run loading file: " + fileToLoad);
		}
		final WarsmashGdxMultiScreenGame warsmashGdxMultiScreenGame = new
				WarsmashGdxMultiScreenGame();
		new
				LwjglApplication(warsmashGdxMultiScreenGame, config);
		final String finalFileToLoad = fileToLoad;
		Gdx.app.postRunnable(new
				DesktopLauncherRunnable101(finalFileToLoad, warsmashGdxMultiScreenGame, warsmashIni));
	}

	public static DataTable loadWarsmashIni(final String iniPath) {
		final DataTable warsmashIni = new
				DataTable(StringBundle.EMPTY);
		try (FileInputStream warsmashIniInputStream = new
				java.io.FileInputStream(iniPath != null ? iniPath : "warsmash.ini")) {
			warsmashIni.readTXT(warsmashIniInputStream, true);
		} catch (final FileNotFoundException e) {
			throw new java.lang.RuntimeException(e);
		} catch (final IOException e) {
			throw new java.lang.RuntimeException(e);
		}
		return warsmashIni;
	}

	public static DataTable loadWarsmashIni() {
		return loadWarsmashIni(null);
	}

	public static void loadExtensions() {
		DesktopNativeLibraries.load();
		Extensions.angleInstancedArrays = new
				DesktopLauncherAnon704();
		Extensions.dynamicShadowExtension = new
				DesktopLauncherAnon703();
		Extensions.wireframeExtension = new
				DesktopLauncherAnon201();
		Extensions.audio = new
				DesktopLauncherAnon901();
		Extensions.GL_LINE = GL11.GL_LINE;
		Extensions.GL_FILL = GL11.GL_FILL;
	}
}
