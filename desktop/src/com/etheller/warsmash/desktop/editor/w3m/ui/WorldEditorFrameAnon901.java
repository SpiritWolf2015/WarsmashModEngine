package com.etheller.warsmash.desktop.editor.w3m.ui;

import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import javax.swing.JFrame;
import com.badlogic.gdx.Gdx;
import com.etheller.warsmash.desktop.editor.w3m.ui.editors.terrain.TerrainEditorPanel;
import com.etheller.warsmash.units.DataTable;

public class WorldEditorFrameAnon901 implements WindowListener {
	private final WorldEditorFrame outer;

	public WorldEditorFrameAnon901(final WorldEditorFrame outer) {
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
