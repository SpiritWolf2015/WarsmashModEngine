package com.etheller.warsmash.viewer5.handlers.w3x.simulation.data;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.AbilityBuilderConfiguration;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.AbilityBuilderDupe;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.AbilityBuilderParser;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.AbilityBuilderParserUtil;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.AbilityBuilderType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.types.definitions.impl.CAbilityTypeDefinitionAbilityTemplateBuilder;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.AbilityBuilderFileListener;

public class CAbilityDataAbilityBuilderFileListener
		implements AbilityBuilderFileListener {
	private final CAbilityData abilityData;

	public CAbilityDataAbilityBuilderFileListener(final CAbilityData abilityData) {
		this.abilityData = abilityData;
	}

	@Override
	public void callback(final AbilityBuilderParser behavior) {
		if (behavior.getType().equals(AbilityBuilderType.TEMPLATE)) {
			for (final AbilityBuilderDupe dupe : behavior.getIds()) {
				this.abilityData.registerAbilityBuilderDefinition(War3ID.fromString(dupe.getId()),
						new CAbilityTypeDefinitionAbilityTemplateBuilder(behavior));
			}
		}
		else {
			for (final AbilityBuilderDupe dupe : behavior.getIds()) {
				final AbilityBuilderConfiguration config = new AbilityBuilderConfiguration(behavior, dupe);
				this.abilityData.registerAbilityBuilderDefinition(War3ID.fromString(config.getId()),
						config.createDefinition());
			}
		}
	}
}
