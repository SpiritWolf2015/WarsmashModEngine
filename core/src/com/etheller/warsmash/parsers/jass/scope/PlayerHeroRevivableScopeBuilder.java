package com.etheller.warsmash.parsers.jass.scope;

import com.etheller.interpreter.ast.scope.trigger.Trigger;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.JassGameEventsWar3;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;

public class PlayerHeroRevivableScopeBuilder implements CommonTriggerExecutionScope.UnitEventScopeBuilder {
	@Override
	public CommonTriggerExecutionScope create(final JassGameEventsWar3 triggerEventId, final Trigger trigger,
			final CUnit unit) {
		return CommonTriggerExecutionScope.playerHeroRevivableScope(triggerEventId, trigger, unit);
	}
}
