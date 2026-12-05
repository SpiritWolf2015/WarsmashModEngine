package com.etheller.warsmash.desktop.editor.mdx.ui;

import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import javax.swing.JFrame;
import com.badlogic.gdx.Gdx;
import com.etheller.warsmash.WarsmashPreviewApplication;
import com.etheller.warsmash.units.DataTable;

public class YseraFrameAnon901 implements WindowListener {
	private final YseraFrame outer;

	public YseraFrameAnon901(final YseraFrame outer) {
		this.outer = outer;
	}


			@Override
			public void windowOpened(final WindowEvent e) {

			}

			@Override
			public void windowIconified(final WindowEvent e) {

			}

			@Override
			public void windowDeiconified(final WindowEvent e) {

			}

			@Override
			public void windowDeactivated(final WindowEvent e) {

			}

			@Override
			public void windowClosing(final WindowEvent e) {
				Gdx.app.exit();
			}

			@Override
			public void windowClosed(final WindowEvent e) {

			}

			@Override
			public void windowActivated(final WindowEvent e) {

			}
		}
