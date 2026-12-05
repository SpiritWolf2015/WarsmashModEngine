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

public class TerrainEditorPanel extends AbstractWorldEditorPanel {
	static final Logger LOGGER = LogManager.getLogger(TerrainEditorPanel.class);

	final JFileChooser userFileChooser = new JFileChooser();
	final WarsmashGdxTerrainEditor warsmashGdxTerrainEditor;
	final DataSource dataSource;
	final LwjglCanvas lwjglCanvas;

	public TerrainEditorPanel(final DataTable warsmashIni) {
		final Element emulatorConstants = warsmashIni.get("Emulator");
		WarsmashConstants.loadConstants(emulatorConstants, warsmashIni);
		WarsmashConstants.LOAD_UNITS_FROM_WORLDEDIT_DATA = true;
		this.dataSource = WarsmashGdxMapScreen.parseDataSources(warsmashIni);
		final StandardObjectData standardObjectData = new StandardObjectData(this.dataSource);
		final DataTable worldEditData = standardObjectData.getWorldEditData();
		final WorldEditArt worldEditArt = new WorldEditArt(this.dataSource, worldEditData);

		this.warsmashGdxTerrainEditor = new WarsmashGdxTerrainEditor();
		setLayout(new BorderLayout());
		final LwjglApplicationConfiguration config = new LwjglApplicationConfiguration();
		config.useGL30 = true;
		config.gles30ContextMajorVersion = 3;
		config.gles30ContextMinorVersion = 3;
		this.lwjglCanvas = new LwjglCanvas(this.warsmashGdxTerrainEditor, config);
		final JToolBar toolBar = createToolbar(worldEditArt, worldEditData);
		toolBar.setFloatable(false);

		add(toolBar, BorderLayout.BEFORE_FIRST_LINE);
		add(BorderLayout.CENTER, this.lwjglCanvas.getCanvas());
		setPreferredSize(new Dimension(640, 480));

		this.userFileChooser.setFileFilter(new FileNameExtensionFilter("Map Files", "w3m", "w3x"));

	}

	@Override
	protected void createWindowSpecificToolbarButtons(final WorldEditArt worldEditArt, final DataTable worldEditorData,
			final JToolBar toolBar) {
		makeButton(worldEditArt, worldEditorData, toolBar, "select", "ToolBarIcon_Select", "WESTRING_TOOLBAR_SELECT");
	}

	public JMenuBar createJMenuBar(final JFrame frame) {
		final JMenuBar jMenuBar = new JMenuBar();

		final JMenu fileMenu = new JMenu("File");
		final JMenuItem openItem = new JMenuItem("Open");
		openItem.addActionListener(new TerrainEditorPanelAnon1101(this, frame));
		fileMenu.add(openItem);
		jMenuBar.add(fileMenu);

		return jMenuBar;
	}
}
