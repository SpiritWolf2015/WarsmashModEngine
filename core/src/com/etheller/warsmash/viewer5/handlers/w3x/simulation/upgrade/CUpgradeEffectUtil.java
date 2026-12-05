package com.etheller.warsmash.viewer5.handlers.w3x.simulation.upgrade;
import static com.etheller.warsmash.viewer5.handlers.w3x.simulation.upgrade.CUpgradeEffect.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;

	public class CUpgradeEffectUtil {
public final CUpgradeEffect outer;
	public CUpgradeEffectUtil(final CUpgradeEffect outer) {
this.outer = outer;
}

		static int levelValue(int base, int mod, int level) {
			return base + (mod * level);
		}

		static float levelValue(float base, float mod, int level) {
			return base + (mod * level);
		}
	}
