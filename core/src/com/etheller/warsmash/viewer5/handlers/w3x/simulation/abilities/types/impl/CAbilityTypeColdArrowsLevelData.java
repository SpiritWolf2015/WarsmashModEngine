package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.impl;

import java.util.EnumSet;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.CAbilityTypeLevelData;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;

/** 职责：自动施法箭的单等级数据，保存 DataA 的每箭额外伤害与 Cost 的每箭法力消耗，数值由能力编辑器字段驱动。 */
public class CAbilityTypeColdArrowsLevelData extends CAbilityTypeLevelData {
	private final float damage;
	private final int manaCost;

	public CAbilityTypeColdArrowsLevelData(final EnumSet<CTargetType> targetsAllowed, final float damage,
			final int manaCost) {
		super(targetsAllowed);
		this.damage = damage;
		this.manaCost = manaCost;
	}

	public float getDamage() {
		return this.damage;
	}

	public int getManaCost() {
		return this.manaCost;
	}
}
