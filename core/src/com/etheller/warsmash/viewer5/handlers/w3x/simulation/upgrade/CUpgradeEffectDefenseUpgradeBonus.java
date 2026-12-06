package com.etheller.warsmash.viewer5.handlers.w3x.simulation.upgrade;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;

public class CUpgradeEffectDefenseUpgradeBonus implements CUpgradeEffect {

	public CUpgradeEffectDefenseUpgradeBonus() {
	}

	@Override
	public void apply(final CSimulation simulation, final CUnit unit, final int level) {
		unit.setPermanentDefenseBonus(
				unit.getPermanentDefenseBonus() + (unit.getUnitType().getDefenseUpgradeBonus() * level));
		unit.notifyAttacksChanged(); // 可能需要为选中单位重建防御界面
	}

	@Override
	public void unapply(final CSimulation simulation, final CUnit unit, final int level) {
		unit.setPermanentDefenseBonus(
				unit.getPermanentDefenseBonus() - (unit.getUnitType().getDefenseUpgradeBonus() * level));
		unit.notifyAttacksChanged(); // 可能需要为选中单位重建防御界面
	}
}
