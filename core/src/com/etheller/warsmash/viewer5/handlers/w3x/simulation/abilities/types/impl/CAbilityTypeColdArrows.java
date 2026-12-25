package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.impl;

import java.util.List;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.combat.CAbilityColdArrows;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.CLevelingAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.CAbilityType;

/** 职责：自动施法箭的能力类型，创建能力实例并在等级变化时把该等级的伤害与法力消耗交给能力。 */
public class CAbilityTypeColdArrows extends CAbilityType<CAbilityTypeColdArrowsLevelData> {
	private final int autoCastOnOrderId;
	private final int autoCastOffOrderId;
	private final int targetOrderId;

	public CAbilityTypeColdArrows(final War3ID alias, final War3ID code,
			final List<CAbilityTypeColdArrowsLevelData> levelData, final int autoCastOnOrderId,
			final int autoCastOffOrderId, final int targetOrderId) {
		super(alias, code, levelData);
		this.autoCastOnOrderId = autoCastOnOrderId;
		this.autoCastOffOrderId = autoCastOffOrderId;
		this.targetOrderId = targetOrderId;
	}

	@Override
	public CAbility createAbility(final int handleId) {
		return new CAbilityColdArrows(getCode(), getAlias(), handleId, this.autoCastOnOrderId,
				this.autoCastOffOrderId, this.targetOrderId);
	}

	/** 升级时同步该等级的 DataA 伤害与 Cost 法力消耗，保证自动施法箭的数值随技能等级变化。 */
	@Override
	public void setLevel(final CSimulation game, final CUnit unit, final CLevelingAbility existingAbility,
			final int level) {
		final CAbilityTypeColdArrowsLevelData levelData = getLevelData(level - 1);
		final CAbilityColdArrows heroAbility = ((CAbilityColdArrows) existingAbility);
		heroAbility.setLevel(game, unit, level);
		heroAbility.setArrowData(levelData.getDamage(), levelData.getManaCost());
	}

}
