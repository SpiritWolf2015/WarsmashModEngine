package com.etheller.warsmash.desktop.editor.mdx.ui;

import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;

import javax.swing.JFrame;

import com.badlogic.gdx.Gdx;
import com.etheller.warsmash.WarsmashPreviewApplication;
import com.etheller.warsmash.units.DataTable;

public class YseraFrame extends JFrame {
	public YseraFrame(final DataTable warsmashIni) {
		super("Warsmash Model Viewer");
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		final WarsmashPreviewApplication warsmashPreviewApplication = new WarsmashPreviewApplication(warsmashIni);
		final YseraPanel contentPane = new YseraPanel(warsmashPreviewApplication);
		setContentPane(contentPane);
//		setIconImage(ImageUtils.getBLPImage(warsmashGdxGame.getCodebase(),
//				"ReplaceableTextures\\CommandButtons\\BTNGreenDragon.blp"));
		setJMenuBar(contentPane.createJMenuBar(this));
		pack();
		setLocationRelativeTo(null);

		addWindowListener(new YseraFrameAnon901(this));
	}

}
