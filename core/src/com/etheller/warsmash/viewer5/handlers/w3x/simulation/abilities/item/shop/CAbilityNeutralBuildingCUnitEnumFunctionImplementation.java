package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.item.shop;
import static com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.item.shop.CAbilityNeutralBuilding.*;
import com.badlogic.gdx.math.Rectangle;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityCategory;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.AbstractGenericAliasedAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityPointTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTargetVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehavior;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CEffectType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.AbilityActivationReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.AbilityTargetCheckReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.SimulationRenderComponent;

	public final class CAbilityNeutralBuildingCUnitEnumFunctionImplementation implements CUnitEnumFunction {
public final CAbilityNeutralBuilding outer;

		private final int maxMapPlayers;
		private final CSimulation game;
		private final CUnit unit;
		private boolean updated = false;

		 CAbilityNeutralBuildingCUnitEnumFunctionImplementation(final CAbilityNeutralBuilding outer, final int maxMapPlayers, final CSimulation game, final CUnit unit) {
		this.outer = outer;
			this.maxMapPlayers = maxMapPlayers;
			this.game = game;
			this.unit = unit;
		}

		@Override
		public boolean call(final CUnit enumUnit) {
			final int playerIndex = enumUnit.getPlayerIndex();
			if (playerIndex < maxMapPlayers) {
				if (this.outer.selectedPlayerUnit[playerIndex] == null) {
					if (this.outer.canSelectUnit(game, unit, enumUnit)) {
						this.outer.selectUnit(game, enumUnit, playerIndex);
						updated = true;
					}
				}
			}
			return false;
		}
	}
