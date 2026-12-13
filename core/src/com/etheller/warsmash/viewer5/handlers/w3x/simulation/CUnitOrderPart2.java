package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.COrder;

public class CUnitOrderPart2 {
	public CSimulation game;
	public COrder order;
	public final CUnit outer;
	public CUnitOrderPart2(final CUnit outer, final CSimulation game, final COrder order) {
		this.outer = outer;
		this.order = order;

		this.game = game;

	}

	public void run() {

			this.outer.beginBehavior(game, this.outer.beginOrder(game, order));
			for (final COrder queuedOrder : this.outer.orderQueue) {
				if (queuedOrder != null) {
					final int abilityHandleId = queuedOrder.getAbilityHandleId();
					final CAbility ability = game.getAbility(abilityHandleId);
					ability.onCancelFromQueue(game, this.outer, queuedOrder.getOrderId());
				}
			}
			this.outer.orderQueue.clear();
			this.outer.stateNotifier.ordersChanged();
			this.outer.stateNotifier.waypointsChanged();
	}
}
