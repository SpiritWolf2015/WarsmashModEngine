package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CItem;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;

public class AbilityTargetVisitorAnon701 implements AbilityTargetVisitor {

	public AbilityTargetVisitorAnon701() {
	}


		@Override
		public CItem accept(AbilityPointTarget target) {
			return null;
		}

		@Override
		public CItem accept(CUnit target) {
			return null;
		}

		@Override
		public CItem accept(CDestructable target) {
			return null;
		}

		@Override
		public CItem accept(CItem target) {
			return target;
		}
	}
