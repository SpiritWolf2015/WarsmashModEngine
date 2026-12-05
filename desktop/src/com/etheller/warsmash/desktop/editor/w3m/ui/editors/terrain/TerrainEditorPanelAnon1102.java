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
import com.etheller.warsmash.viewer5.handlers.w3x.War3MapViewerMapLoader;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.config.War3MapConfig;

public class TerrainEditorPanelAnon1102 implements Runnable {
	private final TerrainEditorPanel outer;
	private final File selectedFile;
	private final GameTurnManager turnManager;

	public TerrainEditorPanelAnon1102(final TerrainEditorPanel outer, final File selectedFile, final GameTurnManager turnManager) {
		this.outer = outer;
		this.selectedFile = selectedFile;
		this.turnManager = turnManager;
	}

	@Override
	public void run() {
									try {
										final War3MapViewer viewer = new War3MapViewer(
												this.outer.dataSource, new TerrainEditorPanelAnon701(this.outer), new War3MapConfig(WarsmashConstants.MAX_PLAYERS), this.turnManager);
										final War3Map map = War3MapViewer.beginLoadingMap(
												this.outer.dataSource, this.selectedFile.toString());
										final DataTable worldEditData = viewer.loadWorldEditData(map);
										final War3MapW3i mapInfo = map.readMapInformation();
										final War3MapViewerMapLoader mapLoader = viewer.createMapLoader(map, mapInfo, 0);
										while (!mapLoader.process()) {
											TerrainEditorPanel.LOGGER.info(mapLoader.getCompletionRatio());
										}
										final Element unitLights = worldEditData.get("UnitLights");
										final Element terrainLights = worldEditData.get("TerrainLights");
										final String tilesetString = String.valueOf(mapInfo.getTileset());
										final String unitLightString = unitLights.getField(tilesetString);
										final String terrainLightString = unitLights.getField(tilesetString);
										viewer.setDayNightModels(terrainLightString, unitLightString);
										TerrainEditorPanel.LOGGER.info("map loader finished");
										this.outer.warsmashGdxTerrainEditor.loadViewer(viewer);
									}
									catch (final IOException exc) {
										TerrainEditorPanel.LOGGER.catching(exc);
										SwingUtilities.invokeLater(new TerrainEditorPanelAnon901(this.outer, exc));
									}
									}
}
