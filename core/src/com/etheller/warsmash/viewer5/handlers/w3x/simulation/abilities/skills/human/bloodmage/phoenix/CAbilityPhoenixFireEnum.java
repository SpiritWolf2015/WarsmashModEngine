package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.human.bloodmage.phoenix;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttackListener;

public class CAbilityPhoenixFireEnum implements CUnitEnumFunction {
	private final CAbilityPhoenixFire outer;
	private final CSimulation game;
	private final CUnit unit;
	private final int gameTurnTick;

	public CAbilityPhoenixFireEnum(final CAbilityPhoenixFire outer, final CSimulation game, final CUnit unit, final int gameTurnTick) {
		this.outer = outer;
		this.game = game;
		this.unit = unit;
		this.gameTurnTick = gameTurnTick;
	}

	@Override
	public boolean call(final CUnit enumUnit) {
		if (this.unit.canReach(enumUnit, this.outer.getAreaOfEffect())
				&& enumUnit.canBeTargetedBy(this.game, this.unit, this.outer.targetsAllowed)) {
			this.unit.getCurrentAttacks().get(0).launch(this.game, this.unit, enumUnit, this.outer.getInitialDamage(),
					CUnitAttackListener.DO_NOTHING);
			this.outer.lastAttackTurnTick = this.gameTurnTick;
		}
		return false;
	}
}
