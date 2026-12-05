package com.etheller.warsmash.desktop.editor.mdx.ui;
import com.etheller.warsmash.desktop.editor.mdx.listeners.YseraGUIListenerYseraGUINotifier;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;

import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.filechooser.FileNameExtensionFilter;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.backends.lwjgl.LwjglApplicationConfiguration;
import com.badlogic.gdx.backends.lwjgl.LwjglCanvas;
import com.badlogic.gdx.math.Quaternion;
import com.badlogic.gdx.math.Vector3;
import com.etheller.warsmash.WarsmashPreviewApplication;
import com.etheller.warsmash.desktop.editor.mdx.listeners.YseraGUIListener;
import com.etheller.warsmash.desktop.editor.util.ExceptionPopup;
import com.etheller.warsmash.viewer5.handlers.w3x.camera.PortraitCameraManager;
import com.hiveworkshop.rms.parsers.mdlx.MdlxModel;

public class YseraPanel extends JPanel {
	private static final Quaternion IDENTITY = new Quaternion();
	final WarsmashPreviewApplication warsmashPreviewApplication;
	final JFileChooser userFileChooser = new JFileChooser();
	final YseraGUIListenerYseraGUINotifier notifier = new YseraGUIListenerYseraGUINotifier();

	MdlxModel model;

	AnimationControllerFrame animationControllerFrame;

	public YseraPanel(final WarsmashPreviewApplication warsmashPreviewApplication) {
		this.warsmashPreviewApplication = warsmashPreviewApplication;
		setLayout(new BorderLayout());
		final LwjglApplicationConfiguration config = new LwjglApplicationConfiguration();
		config.useGL30 = true;
		config.gles30ContextMajorVersion = 3;
		config.gles30ContextMinorVersion = 3;
		final LwjglCanvas lwjglCanvas = new LwjglCanvas(warsmashPreviewApplication, config);
		add(BorderLayout.CENTER, lwjglCanvas.getCanvas());
		setPreferredSize(new Dimension(640, 480));
		this.userFileChooser
				.setFileFilter(new FileNameExtensionFilter("Warcraft III Model or Texture", "mdx", "mdl", "blp"));

		final CameraMouseHandler cameraMouseHandler = new CameraMouseHandler(warsmashPreviewApplication);
		Gdx.input.setInputProcessor(cameraMouseHandler);

	}

	public JMenuBar createJMenuBar(final JFrame frame) {
		final JMenuBar jMenuBar = new JMenuBar();

		final JMenu fileMenu = new JMenu("File");
		final JMenuItem openItem = new JMenuItem("Open");
		openItem.addActionListener(new YseraPanelAnon902(this, frame));
		fileMenu.add(openItem);
		jMenuBar.add(fileMenu);
		jMenuBar.add(new JMenu("Recent Files"));
		jMenuBar.add(new JMenu("Edit"));
		jMenuBar.add(new JMenu("View"));
		jMenuBar.add(new JMenu("Team Color"));
		final JMenu windowMenu = new JMenu("Windows");
		final JMenuItem modelEditorItem = new JMenuItem("Model Editor");
		windowMenu.add(modelEditorItem);
		final JMenuItem animationControllerItem = new JMenuItem("Animation Controller");
		animationControllerItem.addActionListener(new YseraPanelAnon901(this, frame));
		windowMenu.add(animationControllerItem);
		jMenuBar.add(windowMenu);
		jMenuBar.add(new JMenu("Extras"));
		jMenuBar.add(new JMenu("Help"));

		return jMenuBar;
	}


}
