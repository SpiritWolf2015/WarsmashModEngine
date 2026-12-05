package com.etheller.warsmash.desktop.editor.mdx;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import com.etheller.warsmash.desktop.DesktopLauncher;
import com.etheller.warsmash.desktop.editor.mdx.ui.YseraFrame;
import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxHandler.ShaderEnvironmentType;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxViewer;

public class MdxEditorMainRunnable101 implements Runnable {
	private final DataTable warsmashIni;

	public MdxEditorMainRunnable101(final DataTable warsmashIni) {
		this.warsmashIni = warsmashIni;
	}

	@Override
	public void run() {
				final YseraFrame frame = new YseraFrame(this.warsmashIni);
				frame.setVisible(true);
				}
}
