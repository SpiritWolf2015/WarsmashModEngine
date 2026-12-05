package com.etheller.warsmash.desktop.editor.mdx.ui;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.GroupLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.plaf.basic.BasicComboBoxRenderer;
import com.etheller.warsmash.WarsmashPreviewApplication;
import com.etheller.warsmash.desktop.editor.mdx.listeners.YseraGUIListener;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxComplexInstance;
import com.etheller.warsmash.viewer5.handlers.mdx.SequenceLoopMode;
import com.hiveworkshop.rms.parsers.mdlx.MdlxModel;
import com.hiveworkshop.rms.parsers.mdlx.MdlxSequence;

public class AnimationControllerPanelAnon905 implements MouseWheelListener {
	private final AnimationControllerPanel outer;

	public AnimationControllerPanelAnon905(final AnimationControllerPanel outer) {
		this.outer = outer;
	}

			@Override
			public void mouseWheelMoved(final MouseWheelEvent e) {
				final int wheelRotation = e.getWheelRotation();
				int previousSelectedIndex = this.outer.animationBox.getSelectedIndex();
				if (previousSelectedIndex < 0) {
					previousSelectedIndex = 0;
				}
				int newIndex = previousSelectedIndex + wheelRotation;
				if (newIndex > (this.outer.animations.getSize() - 1)) {
					newIndex = this.outer.animations.getSize() - 1;
				}
				else if (newIndex < 0) {
					newIndex = 0;
				}
				if (newIndex != previousSelectedIndex) {
					this.outer.animationBox.setSelectedIndex(newIndex);
					// animationBox.setSelectedIndex(
					// ((newIndex % animations.getSize()) + animations.getSize()) %
					// animations.getSize());
				}
			}
		}
