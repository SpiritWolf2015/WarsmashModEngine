package com.etheller.warsmash.viewer5.handlers.w3x.simulation.data;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.CAbilitySpell;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.human.archmage.CAbilitySummonWaterElemental;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbilityConstructor;

/** 职责：为大法师「召唤水元素」提供具名能力构造器，供 CAbilityData 的注册表按代号装配对应的 Java 能力实现。 */
public class CAbilityDataFactorySummonWaterElemental implements AbilityConstructor {
	@Override
	public CAbilitySpell create(final int handleId, final War3ID alias) {
		return new CAbilitySummonWaterElemental(handleId, alias);
	}
}
