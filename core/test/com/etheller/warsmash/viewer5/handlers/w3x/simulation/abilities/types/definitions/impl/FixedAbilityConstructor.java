package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.CAbilitySpell;

/** 职责：为 SpellBase 定义装配提供固定返回的具名能力构造器。 */
public class FixedAbilityConstructor implements AbilityConstructor {

	@Override
	public CAbilitySpell create(final int handleId, final War3ID alias) {
		return null;
	}
}
