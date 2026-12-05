package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CItem;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;

public class AbilityTargetVisitorAnon703 implements AbilityTargetVisitor {

	public AbilityTargetVisitorAnon703() {
	}


		@Override
		public CDestructable accept(AbilityPointTarget target) {
			return null;
		}

		@Override
		public CDestructable accept(CUnit target) {
			return null;
		}

		@Override
		public CDestructable accept(CDestructable target) {
			return target;
		}

		@Override
		public CDestructable accept(CItem target) {
			return null;
		}
	}
