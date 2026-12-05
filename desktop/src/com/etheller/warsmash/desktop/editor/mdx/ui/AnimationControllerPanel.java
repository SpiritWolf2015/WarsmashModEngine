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

public class AnimationControllerPanel extends JPanel implements YseraGUIListener {
	final WarsmashPreviewApplication previewApplication;
	final DefaultComboBoxModel<MdlxSequence> animations;
	final JComboBox<MdlxSequence> animationBox;
	MdlxModel model;
	JRadioButton defaultLoopButton;
	JRadioButton alwaysLoopButton;
	JRadioButton neverLoopButton;
	JSlider speedSlider;
	JLabel speedSliderLabel;

	public AnimationControllerPanel(final WarsmashPreviewApplication previewApplication) {
		this.previewApplication = previewApplication;

		this.animations = new DefaultComboBoxModel<>();
		repopulateSequenceList();
		this.animationBox = new JComboBox<>(this.animations);
		this.animationBox.setRenderer(new AnimationControllerPanelAnon907(this));
		this.animationBox.addActionListener(new AnimationControllerPanelAnon906(this));
		this.animationBox.setMaximumSize(new Dimension(99999999, 35));
		this.animationBox.setFocusable(true);
		this.animationBox.addMouseWheelListener(new AnimationControllerPanelAnon905(this));
		this.speedSlider = new JSlider(0, 100, 50);
		this.speedSliderLabel = new JLabel("Speed: 100%");
		this.speedSlider.addChangeListener(new AnimationControllerPanelAnon904(this));

		final JButton playAnimationButton = new JButton("Play Animation");
		final ActionListener playAnimationActionListener = new AnimationControllerPanelAnon903(this);
		playAnimationButton.addActionListener(playAnimationActionListener);

		this.defaultLoopButton = new JRadioButton("Default Loop");
		this.alwaysLoopButton = new JRadioButton("Always Loop");
		this.neverLoopButton = new JRadioButton("Never Loop");

		final ButtonGroup buttonGroup = new ButtonGroup();
		buttonGroup.add(this.defaultLoopButton);
		buttonGroup.add(this.alwaysLoopButton);
		buttonGroup.add(this.neverLoopButton);
		final ActionListener setLoopTypeActionListener = new AnimationControllerPanelAnon902(this);
		this.defaultLoopButton.addActionListener(setLoopTypeActionListener);
		this.alwaysLoopButton.addActionListener(setLoopTypeActionListener);
		this.neverLoopButton.addActionListener(setLoopTypeActionListener);

		final JLabel levelOfDetailLabel = new JLabel("Level of Detail");
		final JSpinner levelOfDetailSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 5, 1));
		levelOfDetailSpinner.addChangeListener(new AnimationControllerPanelAnon901(this));
		levelOfDetailSpinner.setMaximumSize(new Dimension(99999, 25));
		levelOfDetailLabel.setVisible(false);
		levelOfDetailSpinner.setVisible(false);

		final GroupLayout groupLayout = new GroupLayout(this);

		groupLayout.setHorizontalGroup(groupLayout.createParallelGroup().addComponent(this.animationBox)
				.addGroup(groupLayout.createSequentialGroup().addGap(8)
						.addGroup(groupLayout.createParallelGroup().addComponent(playAnimationButton)
								.addComponent(this.defaultLoopButton).addComponent(this.alwaysLoopButton)
								.addComponent(this.neverLoopButton).addComponent(this.speedSliderLabel)
								.addComponent(this.speedSlider).addComponent(levelOfDetailLabel)
								.addComponent(levelOfDetailSpinner))
						.addGap(8)

				));
		groupLayout.setVerticalGroup(groupLayout.createSequentialGroup().addComponent(this.animationBox).addGap(32)
				.addComponent(playAnimationButton).addGap(16).addComponent(this.defaultLoopButton)
				.addComponent(this.alwaysLoopButton).addComponent(this.neverLoopButton).addGap(16)
				.addComponent(this.speedSliderLabel).addComponent(this.speedSlider).addGap(16)
				.addComponent(levelOfDetailLabel).addComponent(levelOfDetailSpinner)

		);
		setLayout(groupLayout);

		this.defaultLoopButton.doClick();
	}

	void update(final boolean playSequence) {
		SequenceLoopMode loopType;
		if (this.defaultLoopButton.isSelected()) {
			loopType = SequenceLoopMode.MODEL_LOOP;
		}
		else if (this.alwaysLoopButton.isSelected()) {
			loopType = SequenceLoopMode.ALWAYS_LOOP;
		}
		else if (this.neverLoopButton.isSelected()) {
			loopType = SequenceLoopMode.NEVER_LOOP;
		}
		else {
			throw new IllegalStateException();
		}
		this.speedSliderLabel.setText("Speed: " + (this.speedSlider.getValue() * 2) + "%");
		final MdxComplexInstance mainInstance = this.previewApplication.getMainInstance();
		if (mainInstance != null) {
			mainInstance.setAnimationSpeed(this.speedSlider.getValue() / 50f);
			mainInstance.setSequenceLoopMode(loopType);
			if (playSequence) {
				mainInstance.setSequence(this.animationBox.getSelectedIndex() - 1);
			}
		}
	}

	@Override
	public void openModel(final MdlxModel model) {
		this.model = model;

		repopulateSequenceList();
	}

	private void repopulateSequenceList() {
		this.animations.removeAllElements();
		this.animations.addElement(null);
		if (this.model != null) {
			for (final MdlxSequence animation : this.model.getSequences()) {
				this.animations.addElement(animation);
			}
		}
	}

	@Override
	public void stateChanged() {

	}
}
