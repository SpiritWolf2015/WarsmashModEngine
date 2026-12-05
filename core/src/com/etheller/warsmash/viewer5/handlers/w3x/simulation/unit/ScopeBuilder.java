package com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit;
import static com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.CWidgetEvent.*;

import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.scope.trigger.RemovableTriggerEvent;
import com.etheller.interpreter.ast.scope.trigger.Trigger;
import com.etheller.interpreter.ast.scope.trigger.TriggerBooleanExpression;
import com.etheller.warsmash.parsers.jass.scope.CommonTriggerExecutionScope;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CItem;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityPointTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTargetVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.JassGameEventsWar3;

	public  final class ScopeBuilder implements AbilityTargetVisitor<CommonTriggerExecutionScope> {
		public static final ScopeBuilder INSTANCE = new ScopeBuilder();
		TriggerExecutionScope parentScope;

		public ScopeBuilder reset(final TriggerExecutionScope parentScope) {
			this.parentScope = parentScope;
			return this;
		}

		@Override
		public CommonTriggerExecutionScope accept(final AbilityPointTarget target) {
			throw new IllegalStateException("what?");
		}

		@Override
		public CommonTriggerExecutionScope accept(final CUnit target) {
			return CommonTriggerExecutionScope.filterScope(this.parentScope, target);
		}

		@Override
		public CommonTriggerExecutionScope accept(final CDestructable target) {
			return CommonTriggerExecutionScope.filterScope(this.parentScope, target);
		}

		@Override
		public CommonTriggerExecutionScope accept(final CItem target) {
			return CommonTriggerExecutionScope.filterScope(this.parentScope, target);
		}

	}
