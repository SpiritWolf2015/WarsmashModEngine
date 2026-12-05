package com.etheller.warsmash.desktop.editor.mdx.ui;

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

public class YseraPanelAnon901 implements ActionListener {
	private final YseraPanel outer;
	private final JFrame frame;

	public YseraPanelAnon901(final YseraPanel outer, final JFrame frame) {
		this.outer = outer;
		this.frame = frame;
	}

			@Override
			public void actionPerformed(final ActionEvent e) {
				if (this.outer.animationControllerFrame == null) {
					this.outer.animationControllerFrame = new AnimationControllerFrame(
							this.outer.warsmashPreviewApplication);
					this.outer.notifier.subscribe(this.outer.animationControllerFrame);
					this.outer.animationControllerFrame.setLocationRelativeTo(this.frame);
				}
				this.outer.animationControllerFrame.setVisible(true);
				this.outer.animationControllerFrame.toFront();
			}
		}
