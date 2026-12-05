package com.etheller.warsmash.parsers.jass;

import java.util.List;

import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.scope.trigger.TriggerBooleanExpression;
import com.etheller.interpreter.ast.value.CodeJassValue;
import com.etheller.warsmash.parsers.jass.scope.CommonTriggerExecutionScope;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;

public class JassGroupEnumUnitDistanceFilter implements CUnitEnumFunction {
	private final List<CUnit> group;
	private final TriggerBooleanExpression filter;
	private final GlobalScope globalScope;
	private final TriggerExecutionScope triggerScope;
	private final float x;
	private final float y;
	private final float radius;

	public JassGroupEnumUnitDistanceFilter(final List<CUnit> group, final TriggerBooleanExpression filter, final GlobalScope globalScope, final TriggerExecutionScope triggerScope, final float x, final float y, final float radius) {
		this.group = group;
		this.filter = filter;
		this.globalScope = globalScope;
		this.triggerScope = triggerScope;
		this.x = x;
		this.y = y;
		this.radius = radius;
	}

	@Override
	public boolean call(final CUnit unit) {
		if (unit.distance(this.x, this.y) <= this.radius) {
			if ((this.filter == null) || this.filter.evaluate(this.globalScope,
					CommonTriggerExecutionScope.filterScope(this.triggerScope, unit))) {
				this.group.add(unit);
			}
		}
		return false;
	}
}
