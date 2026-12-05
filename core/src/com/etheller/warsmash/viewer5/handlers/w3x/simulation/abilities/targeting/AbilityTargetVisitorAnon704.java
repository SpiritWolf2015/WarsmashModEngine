package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CItem;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;

public class AbilityTargetVisitorAnon704 implements AbilityTargetVisitor {

	public AbilityTargetVisitorAnon704() {
	}


		@Override
		public CUnit accept(AbilityPointTarget target) {
			return null;
		}

		@Override
		public CUnit accept(CUnit target) {
			return target;
		}

		@Override
		public CUnit accept(CDestructable target) {
			return null;
		}

		@Override
		public CUnit accept(CItem target) {
			return null;
		}
	}
