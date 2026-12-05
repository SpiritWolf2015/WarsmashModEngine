package com.etheller.warsmash.desktop.editor.abilitybuilder;

import javax.swing.JFrame;
import javax.swing.WindowConstants;

public class AbilityBuilderUIMainRunnable1 implements Runnable {
	@Override
	public void run() {
		final JFrame frame = new JFrame("Ability Builder UI");
		frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
		final AbilityBuilderUIPanel contentPane = this.createContentPane();
		frame.setContentPane(contentPane);
		frame.setJMenuBar(contentPane.createJMenuBar());
		frame.setBounds(0, 0, 800, 600);
		frame.setLocationRelativeTo(null);
		frame.setVisible(true);
	}

	private AbilityBuilderUIPanel createContentPane() {
		return new AbilityBuilderUIPanel();
	}
}
