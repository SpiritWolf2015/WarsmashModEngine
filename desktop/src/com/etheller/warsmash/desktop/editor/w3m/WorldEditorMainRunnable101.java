package com.etheller.warsmash.desktop.editor.w3m;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import com.etheller.warsmash.desktop.DesktopLauncher;
import com.etheller.warsmash.desktop.editor.w3m.ui.WorldEditorFrame;
import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxHandler.ShaderEnvironmentType;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxViewer;

public class WorldEditorMainRunnable101 implements Runnable {
	private final DataTable warsmashIni;

	public WorldEditorMainRunnable101(final DataTable warsmashIni) {
		this.warsmashIni = warsmashIni;
	}

	@Override
	public void run() {
				final WorldEditorFrame frame = new WorldEditorFrame(this.warsmashIni);
				frame.setVisible(true);
				}
}
