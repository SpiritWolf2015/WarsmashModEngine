package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.ability.template;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import com.badlogic.gdx.math.Rectangle;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.AbilityGenericSingleIconPassiveAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.CBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.CLevelingAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABLocalStoreKeys;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.types.impl.CAbilityTypeAbilityBuilderLevelData;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;

public class CAbilityAbilityBuilderSimpleAuraTemplateAnon201 implements CUnitEnumFunction {
	private final CAbilityAbilityBuilderSimpleAuraTemplate outer;
	private final Set<CUnit> auraGroup;
	private final CSimulation game;
	private final float range;
	private final EnumSet<CTargetType> targetsAllowed;
	private final CUnit unit;

	public CAbilityAbilityBuilderSimpleAuraTemplateAnon201(final CAbilityAbilityBuilderSimpleAuraTemplate outer, final Set<CUnit> auraGroup, final CSimulation game, final float range, final EnumSet<CTargetType> targetsAllowed, final CUnit unit) {
		this.outer = outer;
		this.auraGroup = auraGroup;
		this.game = game;
		this.range = range;
		this.targetsAllowed = targetsAllowed;
		this.unit = unit;
	}

	@Override
	public boolean call(final CUnit enumUnit) {
					if (this.unit.canReach(enumUnit, this.range) && enumUnit.canBeTargetedBy(this.game, this.unit, this.targetsAllowed)
							&& !this.auraGroup.contains(enumUnit)) {
						this.outer.addUnitToAura(game, enumUnit);
					}
					return false;
					}
}
