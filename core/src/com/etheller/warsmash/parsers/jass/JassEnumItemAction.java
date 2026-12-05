package com.etheller.warsmash.parsers.jass;

import java.util.List;

import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.scope.trigger.TriggerBooleanExpression;
import com.etheller.interpreter.ast.value.CodeJassValue;
import com.etheller.warsmash.parsers.jass.scope.CommonTriggerExecutionScope;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CItem;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CItemEnumFunction;

public class JassEnumItemAction implements CItemEnumFunction {
	private final CodeJassValue actionFunc;
	private final TriggerBooleanExpression filter;
	private final GlobalScope globalScope;
	private final TriggerExecutionScope triggerScope;

	public JassEnumItemAction(final CodeJassValue actionFunc, final TriggerBooleanExpression filter, final GlobalScope globalScope, final TriggerExecutionScope triggerScope) {
		this.actionFunc = actionFunc;
		this.filter = filter;
		this.globalScope = globalScope;
		this.triggerScope = triggerScope;
	}

	@Override
	public boolean call(final CItem unit) {
		if ((this.filter == null) || this.filter.evaluate(this.globalScope,
				CommonTriggerExecutionScope.filterScope(this.triggerScope, unit))) {
			this.globalScope.runThreadUntilCompletion(this.globalScope.createThread(this.actionFunc,
					CommonTriggerExecutionScope.enumScope(this.triggerScope, unit)));
		}
		return false;
	}
}
