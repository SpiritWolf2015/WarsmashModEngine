package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CItem;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;

public class AbilityTargetVisitorAnon702 implements AbilityTargetVisitor {

	public AbilityTargetVisitorAnon702() {
	}


		@Override
		public AbilityPointTarget accept(AbilityPointTarget target) {
			return target;
		}

		@Override
		public AbilityPointTarget accept(CUnit target) {
			return null;
		}

		@Override
		public AbilityPointTarget accept(CDestructable target) {
			return null;
		}

		@Override
		public AbilityPointTarget accept(CItem target) {
			return null;
		}
	}
