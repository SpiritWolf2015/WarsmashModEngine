package com.etheller.warsmash.desktop.util;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import javax.swing.Box;
import javax.swing.JPanel;
import com.etheller.warsmash.parsers.w3x.w3e.Corner;
import com.etheller.warsmash.parsers.w3x.w3e.War3MapW3e;

public class TerrainViewPanelAnon901 implements MouseListener {
	private final TerrainViewPanel outer;

	public TerrainViewPanelAnon901(final TerrainViewPanel outer) {
		this.outer = outer;
	}

			@Override
			public void mouseReleased(final MouseEvent e) {

			}

			@Override
			public void mousePressed(final MouseEvent e) {
				this.outer.cliffMode = (this.outer.cliffMode + 1) % 4;
				this.outer.repaint();
			}

			@Override
			public void mouseExited(final MouseEvent e) {

			}

			@Override
			public void mouseEntered(final MouseEvent e) {

			}

			@Override
			public void mouseClicked(final MouseEvent e) {

			}
		}
