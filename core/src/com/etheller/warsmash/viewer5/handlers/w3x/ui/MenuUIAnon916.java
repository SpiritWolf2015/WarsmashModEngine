package com.etheller.warsmash.viewer5.handlers.w3x.ui;


public class MenuUIAnon916 implements Runnable {
	private final MenuUI outer;
	private final MenuUIAnon1103 listener;

	public MenuUIAnon916(final MenuUI outer, final MenuUIAnon1103 listener) {
		this.outer = outer;
		this.listener = listener;
	}

				@Override
				public void run() {
					this.listener.creatingGame = true;
				}
				}
