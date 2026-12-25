package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.impl;

import java.util.EnumSet;
import java.util.List;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.CAbilityTypeLevelData;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;

/** 职责：地精修补匠「工程学升级」的单等级数据，保存移速与攻击加成、标记 buff 以及四条技能替换梯度。 */
public class CAbilityTypeEngineeringUpgradeLevelData extends CAbilityTypeLevelData {
	private final float moveSpeedBonus;
	private final int damageBonus;
	private final War3ID buffId;
	private final List<War3ID[]> upgrades;

	/** 构造单等级数据；upgrades 按 DataC 到 DataF 各占一项，元素为「被替换技能、替换后技能」二元组或 null。 */
	public CAbilityTypeEngineeringUpgradeLevelData(final EnumSet<CTargetType> targetsAllowed,
			final float moveSpeedBonus, final int damageBonus, final War3ID buffId,
			final List<War3ID[]> upgrades) {
		super(targetsAllowed);
		this.moveSpeedBonus = moveSpeedBonus;
		this.damageBonus = damageBonus;
		this.buffId = buffId;
		this.upgrades = upgrades;
	}

	public float getMoveSpeedBonus() {
		return this.moveSpeedBonus;
	}

	public int getDamageBonus() {
		return this.damageBonus;
	}

	public War3ID getBuffId() {
		return this.buffId;
	}

	public List<War3ID[]> getUpgrades() {
		return this.upgrades;
	}
}
