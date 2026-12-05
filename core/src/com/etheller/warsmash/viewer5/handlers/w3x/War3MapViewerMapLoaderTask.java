package com.etheller.warsmash.viewer5.handlers.w3x;

import java.io.IOException;

public class War3MapViewerMapLoaderTask implements War3MapViewer.LoadMapTask {
	private final War3MapViewer.MapLoader loader;
	private final int index;

	public War3MapViewerMapLoaderTask(final War3MapViewer.MapLoader loader, final int index) {
		this.loader = loader;
		this.index = index;
	}

	@Override
	public void run() throws IOException {
		if (this.index == 1) {
			this.loader.runTask1();
		}
		else if (this.index == 2) {
			this.loader.runTask2();
		}
		else if (this.index == 3) {
			this.loader.runTask3();
		}
		else if (this.index == 4) {
			this.loader.runTask4();
		}
		else if (this.index == 5) {
			this.loader.runTask5();
		}
		else if (this.index == 6) {
			this.loader.runTask6();
		}
		else if (this.index == 7) {
			this.loader.runTask7();
		}
		else if (this.index == 8) {
			this.loader.runTask8();
		}
		else if (this.index == 9) {
			this.loader.runTask9();
		}
		else if (this.index == 10) {
			this.loader.runTask10();
		}
		else if (this.index == 11) {
			this.loader.runTask11();
		}
		else if (this.index == 12) {
			this.loader.runTask12();
		}
		else if (this.index == 13) {
			this.loader.runTask13();
		}
		else if (this.index == 14) {
			this.loader.runTask14();
		}
		else if (this.index == 15) {
			this.loader.runTask15();
		}
		else {
			throw new IOException("Unknown map loader task: " + this.index);
		}
	}
}
