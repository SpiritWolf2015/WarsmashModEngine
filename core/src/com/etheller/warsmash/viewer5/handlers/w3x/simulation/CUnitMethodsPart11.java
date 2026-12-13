package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.COrder;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;

public class CUnitMethodsPart11 {
	public final CUnit outer;
	public CUnitMethodsPart11(final CUnit outer) {
		this.outer = outer;
	}

	public void run(final CSimulation game, final COrder order, final boolean queue) {

		if (this.outer.isDead()) {
			return;
		}

		if (order != null) {
			final CAbility ability = game.getAbility(order.getAbilityHandleId());

			if (ability != null) {
				if (!this.outer.getAbilities().contains(ability)) {
					// 不允许使用其它单位的技能……
					return;
				}
				// 允许技能在不真正把自身放入队列的情况下响应订单
				// the queue, nor modifying (interrupting) the queue.
				if (!ability.checkBeforeQueue(game, this.outer, order.getOrderId(), order.getTarget(game))) {
					// 待办：this.outer 会不会是个潜在 bug 来源：网络请求没有
					// 像界面那样在 checkBeforeQueue 调用前做 checkCanUse？？
					order.fireEvents(game, this.outer);
					this.outer.stateNotifier.ordersChanged();
					return;
				}
			}
		}

		if ((this.outer.lastStartedOrder != null) && this.outer.lastStartedOrder.equals(order)
				&& (this.outer.lastStartedOrder.getOrderId() == OrderIds.smart)) {
			// 我会跳过刷屏的移动订单，待办：this.outer 以后大概会破坏某些重复
			// 攻击订单之类的逻辑
			return;
		}
		if (!queue && (!this.outer.acceptingOrders
				|| ((this.outer.currentBehavior != null) && !this.outer.currentBehavior.interruptable()))) {
			for (final COrder queuedOrder : this.outer.orderQueue) {
				if (queuedOrder != null) {
					final int abilityHandleId = queuedOrder.getAbilityHandleId();
					new CUnitOrderPart5(this.outer, abilityHandleId, queuedOrder, game).run();
				}
			}
			this.outer.orderQueue.clear();new CUnitOrderPart4(this.outer, order).run();
		} else if (queue && (this.outer.currentBehavior != this.outer.stopBehavior)
				&& (this.outer.currentBehavior != this.outer.holdPositionBehavior)) {
			if (order.getOrderId() == OrderIds.patrol) {
				if (this.outer.defaultBehavior == this.outer.patrolBehavior) {
					this.outer.patrolBehavior.addPatrolPoint(order.getTarget(game));
				} else {
					this.outer.orderQueue.add(order);
				}
			} else {
				this.outer.orderQueue.add(order);
			}
			this.outer.stateNotifier.waypointsChanged();
		} else {
			this.outer.setDefaultBehavior(this.outer.stopBehavior);new CUnitOrderPart2(this.outer, game, order).run();
		}

	}
}
