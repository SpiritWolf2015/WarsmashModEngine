package com.etheller.warsmash.parsers.jass;

import java.util.List;

import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.scope.trigger.TriggerBooleanExpression;
import com.etheller.interpreter.ast.value.CodeJassValue;
import com.etheller.warsmash.parsers.jass.scope.CommonTriggerExecutionScope;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;

public class JassGroupEnumUnitFilter implements CUnitEnumFunction {
	private final List<CUnit> group;
	private final TriggerBooleanExpression filter;
	private final GlobalScope globalScope;
	private final TriggerExecutionScope triggerScope;

	public JassGroupEnumUnitFilter(final List<CUnit> group, final TriggerBooleanExpression filter, final GlobalScope globalScope, final TriggerExecutionScope triggerScope) {
		this.group = group;
		this.filter = filter;
		this.globalScope = globalScope;
		this.triggerScope = triggerScope;
	}

	@Override
	public boolean call(final CUnit unit) {
		if ((this.filter == null) || this.filter.evaluate(this.globalScope,
				CommonTriggerExecutionScope.filterScope(this.triggerScope, unit))) {
			this.group.add(unit);
		}
		return false;
	}
}
