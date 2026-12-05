package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.test;
import static com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.test.CAbilityCoupleInstant.*;
import java.util.EnumSet;
import com.badlogic.gdx.math.Rectangle;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityCategory;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.AbstractGenericSingleIconNoSmartActiveAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityPointTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehavior;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.test.CBehaviorCoupleInstant;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.COrderTargetWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.AbilityActivationReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.AbilityTargetCheckReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.CommandStringErrorKeys;

	public final class CAbilityCoupleInstantPossiblePairFinderEnum implements CUnitEnumFunction {
public final CAbilityCoupleInstant outer;

		private final CUnit unit;
		 CUnit pairMatchFound = null;
		 CAbilityCoupleInstant pairMatchAbility;

		 CAbilityCoupleInstantPossiblePairFinderEnum(final CAbilityCoupleInstant outer, final CUnit unit) {
		this.outer = outer;
			this.unit = unit;
		}

		@Override
		public boolean call(final CUnit otherUnit) {
			if (otherUnit.getPlayerIndex() == this.unit.getPlayerIndex()) {
				for (final CAbility ability : otherUnit.getAbilities()) {
					if (ability instanceof CAbilityCoupleInstant) {
						final CAbilityCoupleInstant otherCoupleInstant = (CAbilityCoupleInstant) ability;
						if (otherCoupleInstant.partnerUnitType.equals(this.unit.getTypeId())) {
							if (this.outer.partnerUnitType.equals(otherUnit.getTypeId())) {
								// we're a pair, make sure other unit is not already actively pairing
								if (!(otherUnit.getCurrentBehavior() instanceof CBehaviorCoupleInstant)) {
									if (otherUnit.distance(this.unit) <= this.outer.area) {
										this.pairMatchFound = otherUnit;
										this.pairMatchAbility = otherCoupleInstant;
										break;
									}
								}
							}
						}
					}
				}
			}
			return this.pairMatchFound != null;
		}
	}
