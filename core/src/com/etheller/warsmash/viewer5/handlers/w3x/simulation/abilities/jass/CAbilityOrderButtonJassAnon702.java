package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.jass;

import java.util.ArrayList;
import java.util.List;
import com.etheller.interpreter.ast.execution.JassThread;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.util.CHandle;
import com.etheller.interpreter.ast.value.HandleJassType;
import com.etheller.interpreter.ast.value.HandleJassValue;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.StructJassType;
import com.etheller.interpreter.ast.value.StructJassValue;
import com.etheller.interpreter.ast.value.visitor.ObjectJassValueVisitor;
import com.etheller.warsmash.parsers.jass.scope.CommonTriggerExecutionScope;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CItem;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidgetVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.COrderButton;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityPointTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehavior;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.AbilityActivationReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.AbilityTargetCheckReceiver;

public class CAbilityOrderButtonJassAnon702 implements CWidgetVisitor<Integer> {
	private final CAbilityOrderButtonJass outer;
	private final List<JassValue> arguments;
	private final GlobalScope globalScope;
	private final StructJassValue structValue;

	public CAbilityOrderButtonJassAnon702(final CAbilityOrderButtonJass outer, final List<JassValue> arguments, final GlobalScope globalScope, final StructJassValue structValue) {
		this.outer = outer;
		this.arguments = arguments;
		this.globalScope = globalScope;
		this.structValue = structValue;
	}

			@Override
			public Integer accept(final CUnit target) {
				this.arguments.add(new HandleJassValue((HandleJassType) this.globalScope.parseType("unit"), target));
				return this.structValue.getType().getMethodTable()
						.get(this.outer.checkTargetUnitIdxVtable);
			}

			@Override
			public Integer accept(final CDestructable target) {
				this.arguments.add(new HandleJassValue((HandleJassType) this.globalScope.parseType("destructable"), target));
				return this.structValue.getType().getMethodTable()
						.get(this.outer.checkTargetDestructableIdxVtable);
			}

			@Override
			public Integer accept(final CItem target) {
				this.arguments.add(new HandleJassValue((HandleJassType) this.globalScope.parseType("item"), target));
				return this.structValue.getType().getMethodTable()
						.get(this.outer.checkTargetItemIdxVtable);
			}
		}
