package com.etheller.warsmash.desktop.editor.w3m.ui;
import static com.etheller.warsmash.desktop.editor.w3m.ui.AbstractWorldEditorPanel.*;

import java.awt.Dimension;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.Box;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;
import javax.swing.TransferHandler;
import com.etheller.warsmash.desktop.editor.w3m.util.IconUtils;
import com.etheller.warsmash.desktop.editor.w3m.util.TransferActionListener;
import com.etheller.warsmash.desktop.editor.w3m.util.WorldEditArt;
import com.etheller.warsmash.units.DataTable;

	public  final class ToolbarButtonAction extends AbstractAction {
		ToolbarButtonAction(final String name, final Icon icon) {
			super(name, icon);
		}

		@Override
		public void actionPerformed(final ActionEvent e) {

		}
	}
