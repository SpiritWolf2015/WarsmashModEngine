package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.ability.template;

import java.util.ArrayList;
import java.util.EnumSet;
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
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.AbilityGenericSingleIconPassiveAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.CBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.buff.ABGenericAuraBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABLocalStoreKeys;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.template.MeleeRangeTargetOverride;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.template.StatBuffFromDataField;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.types.impl.CAbilityTypeAbilityBuilderLevelData;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CEffectType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.CUnitTypeJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.NonStackingStatBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.NonStackingStatBuffType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.SimulationRenderComponent;

public class CAbilityAbilityBuilderStatAuraTemplateAnon201 implements CUnitEnumFunction {
	private final CAbilityAbilityBuilderStatAuraTemplate outer;
	private final Set<CUnit> auraGroup;
	private final CSimulation game;
	private final float range;
	private final boolean targetMelee;
	private final boolean targetRange;
	private final EnumSet<CTargetType> targetsAllowed;
	private final CUnit unit;

	public CAbilityAbilityBuilderStatAuraTemplateAnon201(final CAbilityAbilityBuilderStatAuraTemplate outer, final Set<CUnit> auraGroup, final CSimulation game, final float range, final boolean targetMelee, final boolean targetRange, final EnumSet<CTargetType> targetsAllowed, final CUnit unit) {
		this.outer = outer;
		this.auraGroup = auraGroup;
		this.game = game;
		this.range = range;
		this.targetMelee = targetMelee;
		this.targetRange = targetRange;
		this.targetsAllowed = targetsAllowed;
		this.unit = unit;
	}

	@Override
	public boolean call(final CUnit enumUnit) {
					if (this.unit.canReach(enumUnit, this.range) && enumUnit.canBeTargetedBy(this.game, this.unit, this.targetsAllowed)
							&& !this.auraGroup.contains(enumUnit)
							&& ((this.targetMelee && enumUnit.isUnitType(CUnitTypeJass.MELEE_ATTACKER)
									|| (this.targetRange && enumUnit.isUnitType(CUnitTypeJass.RANGED_ATTACKER))))) {
						this.outer.addUnitToAura(game, enumUnit);
					}
					return false;
					}
}
