package com.etheller.warsmash.parsers.jass;

import java.util.List;

import com.etheller.interpreter.ast.function.JassFunction;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.scope.trigger.Trigger;
import com.etheller.interpreter.ast.value.HandleJassType;
import com.etheller.interpreter.ast.value.HandleJassValue;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.visitor.ObjectJassValueVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.JassGameEventsWar3;

public class JassNative642_TriggerRegisterUnitEvent implements JassFunction {
	private final HandleJassType eventType;

	public JassNative642_TriggerRegisterUnitEvent(final HandleJassType eventType) {
		this.eventType = eventType;
	}

	@Override
	public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
			final TriggerExecutionScope triggerScope) {
		final Trigger whichTrigger = arguments.get(0).visit(ObjectJassValueVisitor.getInstance());
		final CUnit whichWidget = arguments.get(1).visit(ObjectJassValueVisitor.getInstance());
		if (whichWidget == null) {
			return eventType.getNullValue();
		}
		final JassGameEventsWar3 whichPlayerEvent = arguments.get(2)
				.visit(ObjectJassValueVisitor.getInstance());
		return new com.etheller.interpreter.ast.value.HandleJassValue(eventType,
				whichWidget.addEvent(globalScope, whichTrigger, whichPlayerEvent));
	}
}
