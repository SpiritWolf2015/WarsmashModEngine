package com.etheller.warsmash.parsers.jass.scope;

import com.etheller.interpreter.ast.scope.trigger.Trigger;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.JassGameEventsWar3;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerJass;

public class GuiPlayerEventScopeBuilder implements CommonTriggerExecutionScope.PlayerEventScopeBuilder {
	@Override
	public CommonTriggerExecutionScope create(final JassGameEventsWar3 triggerEventId, final Trigger trigger,
			final CPlayerJass player) {
		return CommonTriggerExecutionScope.guiPlayerEventTriggerScope(triggerEventId, trigger, player);
	}
}
