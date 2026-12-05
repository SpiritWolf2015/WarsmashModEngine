package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.nightelf.keeper;
import static com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.nightelf.keeper.CAbilityForceOfNature.*;
import java.util.ArrayList;
import java.util.List;
import com.etheller.warsmash.units.GameObject;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructableEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitClassification;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.CAbilityPointTargetSpellBase;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.util.CBuffTimedLife;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityPointTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbilityFields;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbstractCAbilityTypeDefinition;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.AbilityTargetCheckReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.CommandStringErrorKeys;

	public class CAbilityForceOfNatureAnyMatchingDestFinder implements CDestructableEnumFunction {
public final CAbilityForceOfNature outer;
	public CAbilityForceOfNatureAnyMatchingDestFinder(final CAbilityForceOfNature outer) {
this.outer = outer;
}

		private CSimulation game;
		private CUnit unit;
		 boolean foundMatch = false;

		public CAbilityForceOfNatureAnyMatchingDestFinder reset(final CSimulation game, final CUnit unit) {
			this.game = game;
			this.unit = unit;
			this.foundMatch = false;
			return this;
		}

		@Override
		public boolean call(final CDestructable enumDest) {
			if (enumDest.canBeTargetedBy(this.game, this.unit, this.outer.getTargetsAllowed())) {
				this.foundMatch = true;
			}
			return this.foundMatch;
		}
	}
