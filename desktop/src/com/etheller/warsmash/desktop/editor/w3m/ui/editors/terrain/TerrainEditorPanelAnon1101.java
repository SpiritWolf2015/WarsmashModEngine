package com.etheller.warsmash.desktop.editor.w3m.ui.editors.terrain;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JToolBar;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl.LwjglApplicationConfiguration;
import com.badlogic.gdx.backends.lwjgl.LwjglCanvas;
import com.etheller.warsmash.WarsmashGdxMapScreen;
import com.etheller.warsmash.WarsmashGdxTerrainEditor;
import com.etheller.warsmash.datasources.DataSource;
import com.etheller.warsmash.desktop.editor.util.ExceptionPopup;
import com.etheller.warsmash.desktop.editor.w3m.ui.AbstractWorldEditorPanel;
import com.etheller.warsmash.desktop.editor.w3m.util.WorldEditArt;
import com.etheller.warsmash.networking.GameTurnManager;
import com.etheller.warsmash.parsers.w3x.War3Map;
import com.etheller.warsmash.parsers.w3x.w3i.War3MapW3i;
import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.units.StandardObjectData;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.CanvasProvider;
import com.etheller.warsmash.viewer5.handlers.w3x.War3MapViewer;
import com.etheller.warsmash.viewer5.handlers.w3x.War3MapViewer.MapLoader;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.config.War3MapConfig;

public class TerrainEditorPanelAnon1101 implements ActionListener {
	private final TerrainEditorPanel outer;
	private final JFrame frame;

	public TerrainEditorPanelAnon1101(final TerrainEditorPanel outer, final JFrame frame) {
		this.outer = outer;
		this.frame = frame;
	}

			@Override
			public void actionPerformed(final ActionEvent e) {
				try {
					final int userResult = this.outer.userFileChooser.showOpenDialog(frame);
					if (userResult == JFileChooser.APPROVE_OPTION) {
						final File selectedFile = this.outer.userFileChooser.getSelectedFile();
						if (selectedFile != null) {
							TerrainEditorPanel.LOGGER.info("selected file: " + selectedFile);

							final GameTurnManager turnManager = GameTurnManager.PAUSED;
							Gdx.app.postRunnable(new TerrainEditorPanelAnon1102(this.outer, selectedFile, turnManager));
						}
					}
				}
				catch (final Exception exc) {
					TerrainEditorPanel.LOGGER.catching(exc);
					ExceptionPopup.display(exc);
				}
			}
		}
