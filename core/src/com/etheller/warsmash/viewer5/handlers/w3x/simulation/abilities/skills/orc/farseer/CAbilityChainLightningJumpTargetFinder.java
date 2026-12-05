package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.orc.farseer;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;

public class CAbilityChainLightningJumpTargetFinder implements CUnitEnumFunction {
	private final CSimulation game;
	private final CUnit caster;
	private final EnumSet<CTargetType> jumpTargetsAllowed;
	private final Set<CUnit> previousTargets;
	private final List<CUnit> possibleJumpTargets;

	public CAbilityChainLightningJumpTargetFinder(final CSimulation game, final CUnit caster, final EnumSet<CTargetType> jumpTargetsAllowed, final Set<CUnit> previousTargets, final List<CUnit> possibleJumpTargets) {
		this.game = game;
		this.caster = caster;
		this.jumpTargetsAllowed = jumpTargetsAllowed;
		this.previousTargets = previousTargets;
		this.possibleJumpTargets = possibleJumpTargets;
	}

	@Override
	public boolean call(final CUnit enumUnit) {
		if (enumUnit.canBeTargetedBy(this.game, this.caster, this.jumpTargetsAllowed)
				&& !this.previousTargets.contains(enumUnit)) {
			this.possibleJumpTargets.add(enumUnit);
		}
		return false;
	}
}
