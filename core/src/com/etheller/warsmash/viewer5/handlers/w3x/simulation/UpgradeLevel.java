package com.etheller.warsmash.viewer5.handlers.w3x.simulation;
import static com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUpgradeType.*;

import java.util.List;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CUpgradeClass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.data.CUnitRace;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.upgrade.CUpgradeEffect;

	public  final class UpgradeLevel {
		final String name;
		final List<CUnitTypeRequirement> requirements;

		public UpgradeLevel(String name, List<CUnitTypeRequirement> requirements) {
			this.name = name;
			this.requirements = requirements;
		}

		public String getName() {
			return name;
		}

		public List<CUnitTypeRequirement> getRequirements() {
			return requirements;
		}
	}
