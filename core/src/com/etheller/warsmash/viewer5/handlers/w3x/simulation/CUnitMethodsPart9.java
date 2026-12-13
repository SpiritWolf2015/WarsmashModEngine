package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.harvest.CAbilityHarvest;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.harvest.CBehaviorReturnResources;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.ResourceType;

public class CUnitMethodsPart9 {
	public final CUnit outer;
	public CUnitMethodsPart9(final CUnit outer) {
		this.outer = outer;
	}

	public ResourceType run(final CSimulation game, final ResourceType defaultResourceType) {

		// 如有可能，检查 this.outer 是否为工人并派去工作
		for (final CAbility ability : this.outer.abilities) {
			if (ability instanceof CAbilityHarvest) {
				final CAbilityHarvest abilityHarvest = (CAbilityHarvest) ability;
				final CUnitBackToWorkPart5 _s45h = new CUnitBackToWorkPart5(this.outer, abilityHarvest);
_s45h.run();
int carriedResourceAmount = _s45h.carriedResourceAmount;
CUnitBackToWorkPart4 _s45h19 = _s45h._s45h19;
ResourceType carriedResourceType = _s45h19.carriedResourceType;
				if (carriedResourceAmount != 0) {
										{
						final Object _sw60 = carriedResourceType;
							if ((((Enum<?>) _sw60).name().equals("GOLD"))) {

														if (carriedResourceAmount >= abilityHarvest.getGoldCapacity()) {
															abilityHarvest.getBehaviorReturnResources().reset(game);new CUnitBackToWorkPart3(this.outer, game, abilityHarvest).run();
														} else {
															this.outer.order(game, OrderIds.harvest, CBehaviorReturnResources.findNearestMine(this.outer, game));
														}
														return ResourceType.GOLD;

							} else if ((((Enum<?>) _sw60).name().equals("LUMBER"))) {

														if (carriedResourceAmount >= abilityHarvest.getLumberCapacity()) {
															abilityHarvest.getBehaviorReturnResources().reset(game);
															this.outer.order(game, OrderIds.returnresources,
																	abilityHarvest.getBehaviorReturnResources().findNearestDropoffPoint(game));
														} else {
															this.outer.order(game, OrderIds.harvest, CBehaviorReturnResources.findNearestTree(this.outer,
																	abilityHarvest, game, abilityHarvest.getLastHarvestTarget()));
														}
														return ResourceType.LUMBER;

							} else {

														throw new IllegalStateException("Worker was carrying a resource of unsupported type: "
																+ carriedResourceType);

							}
					}
				} else if (carriedResourceType != null) {
					if (carriedResourceType == ResourceType.GOLD) {
						this.outer.order(game, OrderIds.harvest, CBehaviorReturnResources.findNearestMine(this.outer, game));
						return ResourceType.GOLD;
					} else if (carriedResourceType == ResourceType.LUMBER) {
						this.outer.order(game, OrderIds.harvest, CBehaviorReturnResources.findNearestTree(this.outer,
								abilityHarvest, game, abilityHarvest.getLastHarvestTarget()));
						return ResourceType.LUMBER;
					}
				} else if (defaultResourceType != null) {
					if (((defaultResourceType == ResourceType.GOLD) || (abilityHarvest.getLumberCapacity() == 0))
							&& (abilityHarvest.getGoldCapacity() > 0)) {
						this.outer.order(game, OrderIds.harvest, CBehaviorReturnResources.findNearestMine(this.outer, game));
						return ResourceType.GOLD;
					} else if (abilityHarvest.getLumberCapacity() > 0) {
						this.outer.order(game, OrderIds.harvest, CBehaviorReturnResources.findNearestTree(this.outer,
								abilityHarvest, game, abilityHarvest.getLastHarvestTarget()));
						return ResourceType.LUMBER;
					}
				}
			}
		}

		return null;

	}
}
