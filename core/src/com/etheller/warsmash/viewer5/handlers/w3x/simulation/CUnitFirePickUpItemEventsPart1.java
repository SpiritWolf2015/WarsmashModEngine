package com.etheller.warsmash.viewer5.handlers.w3x.simulation;
import java.util.List;

import com.etheller.warsmash.parsers.jass.scope.CommonTriggerExecutionScope;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.JassGameEventsWar3;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.CWidgetEvent;

public class CUnitFirePickUpItemEventsPart1 {
	public List<CWidgetEvent> eventList;
	public CSimulation game;
	public CItem item;
	public final CUnit outer;
	public CUnitFirePickUpItemEventsPart1(final CUnit outer, final List<CWidgetEvent> eventList) {
		this.outer = outer;

		this.eventList = eventList;

	}

	public void run() {

		if (eventList != null) {
			for (final CWidgetEvent event : eventList) {
				event.fire(this.outer, CommonTriggerExecutionScope.unitPickupItemScope(
						JassGameEventsWar3.EVENT_UNIT_PICKUP_ITEM, event.getTrigger(), this.outer, item));
			}
		}
		game.getPlayer(this.outer.playerIndex).firePickUpItemEvents(this.outer, item, game);
	}
}
