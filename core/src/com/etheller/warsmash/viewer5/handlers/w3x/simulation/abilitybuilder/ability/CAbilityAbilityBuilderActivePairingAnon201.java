package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.ability;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import com.badlogic.gdx.math.Rectangle;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.AnimationTokens.PrimaryTag;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.CPairingAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityPointTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTargetVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.ABBehavior;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.CBehaviorSendOrder;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABLocalStoreKeys;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.iterstructs.UnitAndRange;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.AbilityBuilderConfiguration;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.types.impl.CAbilityTypeAbilityBuilderLevelData;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehavior;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.AbilityActivationReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.AbilityTargetCheckReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.CommandStringErrorKeys;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.CommandStringErrorKeysEnum;

public class CAbilityAbilityBuilderActivePairingAnon201 implements CUnitEnumFunction {
	private final CAbilityAbilityBuilderActivePairing outer;
	private final CUnit caster;
	private final CSimulation game;
	private final float rangeVal;
	private final UnitAndRange ur;

	public CAbilityAbilityBuilderActivePairingAnon201(final CAbilityAbilityBuilderActivePairing outer, final CUnit caster, final CSimulation game, final float rangeVal, final UnitAndRange ur) {
		this.outer = outer;
		this.caster = caster;
		this.game = game;
		this.rangeVal = rangeVal;
		this.ur = ur;
	}

	@Override
	public boolean call(final CUnit enumUnit) {
						if (caster.canReach(enumUnit, rangeVal)) {
							double dist = caster.distance(enumUnit);
							if (this.ur.getUnit() == null || this.ur.getRange() > dist) {
								if ((enumUnit != this.caster) && this.outer.canPairWith(this.game, this.caster, enumUnit)) {
									this.ur.setRange(dist);
									this.ur.setUnit(enumUnit);
								}
							}
						}
						return false;
						}
}
