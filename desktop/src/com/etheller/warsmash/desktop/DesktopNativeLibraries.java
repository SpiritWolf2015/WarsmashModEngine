package com.etheller.warsmash.desktop;

import com.badlogic.gdx.backends.lwjgl.LwjglNativesLoader;

public class DesktopNativeLibraries {

	private static final String LIBRARY_PATH = "org.lwjgl.librarypath";
	private static final String IMAGE_CODE = "org.graalvm.nativeimage.imagecode";

	// native 产物把原生库随可执行文件分发；HotSpot 产物线保持既有加载路径
	public static void configure() {
		if (System.getProperty(LIBRARY_PATH) != null) {
			return;
		}
		if (!"runtime".equals(System.getProperty(IMAGE_CODE))) {
			return;
		}
		final String workingDirectory = System.getProperty("user.dir");
		if (new java.io.File(workingDirectory, "lwjgl64.dll").isFile()
				|| new java.io.File(workingDirectory, "liblwjgl64.so").isFile()) {
			System.setProperty(LIBRARY_PATH, new java.io.File(workingDirectory).getAbsolutePath());
		} else {
			System.setProperty(LIBRARY_PATH, System.getProperty("java.io.tmpdir"));
		}
	}

	public static void load() {
		configure();
		LwjglNativesLoader.load();
	}
}
