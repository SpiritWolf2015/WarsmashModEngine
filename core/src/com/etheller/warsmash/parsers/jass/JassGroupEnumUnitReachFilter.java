package com.etheller.warsmash.parsers.jass;

import java.util.List;

import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.scope.trigger.TriggerBooleanExpression;
import com.etheller.interpreter.ast.value.CodeJassValue;
import com.etheller.warsmash.parsers.jass.scope.CommonTriggerExecutionScope;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;

public class JassGroupEnumUnitReachFilter implements CUnitEnumFunction {
	private final List<CUnit> group;
	private final TriggerBooleanExpression filter;
	private final GlobalScope globalScope;
	private final TriggerExecutionScope triggerScope;
	private final CUnit whichUnit;
	private final float radius;

	public JassGroupEnumUnitReachFilter(final List<CUnit> group, final TriggerBooleanExpression filter, final GlobalScope globalScope, final TriggerExecutionScope triggerScope, final CUnit whichUnit, final float radius) {
		this.group = group;
		this.filter = filter;
		this.globalScope = globalScope;
		this.triggerScope = triggerScope;
		this.whichUnit = whichUnit;
		this.radius = radius;
	}

	@Override
	public boolean call(final CUnit unit) {
		if (this.whichUnit.canReach(unit, this.radius)) {
			if ((this.filter == null) || this.filter.evaluate(this.globalScope,
					CommonTriggerExecutionScope.filterScope(this.triggerScope, unit))) {
				this.group.add(unit);
			}
		}
		return false;
	}
}
