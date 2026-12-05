package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.util;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.CLevelingAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.GetAbilityByRawcodeVisitor;

public class CAbilityAuraBaseEnum implements CUnitEnumFunction {
	private final CAbilityAuraBase outer;
	private final CSimulation game;
	private final CUnit source;

	public CAbilityAuraBaseEnum(final CAbilityAuraBase outer, final CSimulation game, final CUnit source) {
		this.outer = outer;
		this.game = game;
		this.source = source;
	}

	@Override
	public boolean call(final CUnit enumUnit) {
		if (enumUnit.canBeTargetedBy(this.game, this.source, this.outer.getTargetsAllowed())) {
			final CLevelingAbility existingBuff = enumUnit
					.getAbility(GetAbilityByRawcodeVisitor.getInstance().reset(this.outer.getBuffId()));
			boolean addNewBuff = false;
			final int level = this.outer.getLevel();
			if (existingBuff == null) {
				addNewBuff = true;
			}
			else {
				if (existingBuff.getLevel() < level) {
					enumUnit.remove(this.game, existingBuff);
					addNewBuff = true;
				}
			}
			if (addNewBuff) {
				final CBuffAuraBase buff = this.outer.createBuff(this.game.getHandleIdAllocator().createId(),
						this.source, enumUnit);
				buff.setAuraSourceUnit(this.source);
				buff.setAuraSourceAbility(this.outer);
				buff.setLevel(this.game, this.source, level);
				enumUnit.add(this.game, buff);
			}
		}
		return false;
	}
}
