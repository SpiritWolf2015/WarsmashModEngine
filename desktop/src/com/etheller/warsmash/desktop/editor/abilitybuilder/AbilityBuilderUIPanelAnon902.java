package com.etheller.warsmash.desktop.editor.abilitybuilder;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import javax.swing.DefaultListModel;
import javax.swing.JFileChooser;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.AbilityBuilderGsonBuilder;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.AbilityBuilderConfiguration;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.AbilityBuilderDupe;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.AbilityBuilderParserUtil;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.AbilityBuilderType;
import com.google.gson.Gson;

public class AbilityBuilderUIPanelAnon902 implements ListSelectionListener {
	private final AbilityBuilderUIPanel outer;
	private final AbilityBuilderConfigTree abilityBuilderConfigTree;
	private final JList<AbilityBuilderConfiguration> idsList;

	public AbilityBuilderUIPanelAnon902(final AbilityBuilderUIPanel outer, final AbilityBuilderConfigTree abilityBuilderConfigTree, final JList<AbilityBuilderConfiguration> idsList) {
		this.outer = outer;
		this.abilityBuilderConfigTree = abilityBuilderConfigTree;
		this.idsList = idsList;
	}

			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (!e.getValueIsAdjusting()) {
					AbilityBuilderConfiguration selectedValue = this.idsList.getSelectedValue();
					if (selectedValue != null) {
						this.abilityBuilderConfigTree.setConfig(selectedValue);
					}
				}
			}
		}
