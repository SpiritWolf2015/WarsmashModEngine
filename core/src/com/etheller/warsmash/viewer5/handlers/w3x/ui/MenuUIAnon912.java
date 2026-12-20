package com.etheller.warsmash.viewer5.handlers.w3x.ui;

import java.io.File;

import com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.CurrentNetGameMapLookup;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.CurrentNetGameMapLookupFile;
import net.warsmash.map.NetMapDownloader;

public class MenuUIAnon912 implements Runnable {
	private final MenuUI outer;
	private final MenuUIAnon1103 listener;
	private final CurrentNetGameMapLookup currentNetGameMapLookup;

	public MenuUIAnon912(final MenuUI outer, final MenuUIAnon1103 listener,
			final CurrentNetGameMapLookup currentNetGameMapLookup) {
		this.outer = outer;
		this.listener = listener;
		this.currentNetGameMapLookup = currentNetGameMapLookup;
	}

					@Override
					public void run() {
						if (this.currentNetGameMapLookup instanceof CurrentNetGameMapLookupFile) {
							final File mapFile = ((CurrentNetGameMapLookupFile) currentNetGameMapLookup).getFile();
							this.listener.netMapDownloader = new NetMapDownloader(mapFile);
						} else {
							throw new IllegalStateException();
						}
					}
				}
