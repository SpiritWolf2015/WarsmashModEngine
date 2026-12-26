package com.etheller.warsmash.viewer5.handlers.w3x.simulation.data;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.combat.CAbilityBlackArrowSummon;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.CAbilitySpell;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbilityConstructor;

/** 职责：为黑暗之球的击杀召唤被动（ANbs）提供具名能力构造器，供注册表按代号装配 Java 能力实现。 */
public class CAbilityDataFactoryBlackArrowSummon implements AbilityConstructor {
	@Override
	public CAbilitySpell create(final int handleId, final War3ID alias) {
		return new CAbilityBlackArrowSummon(handleId, alias);
	}
}
