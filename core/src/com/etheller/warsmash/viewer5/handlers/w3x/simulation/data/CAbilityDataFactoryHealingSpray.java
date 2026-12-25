package com.etheller.warsmash.viewer5.handlers.w3x.simulation.data;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.CAbilitySpell;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.alchemist.CAbilityHealingSpray;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbilityConstructor;

/** 职责：为「治疗喷雾」提供具名能力构造器，供 CAbilityData 的注册表按代号装配对应的 Java 能力实现。 */
public class CAbilityDataFactoryHealingSpray implements AbilityConstructor {
	@Override
	public CAbilitySpell create(final int handleId, final War3ID alias) {
		return new CAbilityHealingSpray(handleId, alias);
	}
}
