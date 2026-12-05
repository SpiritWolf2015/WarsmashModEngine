package com.etheller.warsmash.desktop.editor.abilitybuilder;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.AbilityBuilderFileListener;

import javax.swing.DefaultListModel;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.AbilityBuilderConfiguration;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.AbilityBuilderDupe;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.AbilityBuilderParser;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.AbilityBuilderParserUtil;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.AbilityBuilderType;

public class AbilityBuilderUIPanelFileListener
		implements AbilityBuilderFileListener {
	private final DefaultListModel<AbilityBuilderConfiguration> idsListModel;

	public AbilityBuilderUIPanelFileListener(final DefaultListModel<AbilityBuilderConfiguration> idsListModel) {
		this.idsListModel = idsListModel;
	}

	@Override
	public void callback(final AbilityBuilderParser behavior) {
		if (behavior.getType() == AbilityBuilderType.TEMPLATE) {
			for (final AbilityBuilderDupe dupe : behavior.getIds()) {
				AbilityBuilderUIPanel.LOGGER.info("template: " + dupe.getId());
				this.idsListModel.addElement(new AbilityBuilderConfiguration(behavior, dupe));
			}
		}
		else {
			for (final AbilityBuilderDupe dupe : behavior.getIds()) {
				AbilityBuilderUIPanel.LOGGER.info("non-template: " + dupe.getId());
				this.idsListModel.addElement(new AbilityBuilderConfiguration(behavior, dupe));
			}
		}
	}
}
