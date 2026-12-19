package com.etheller.warsmash.viewer5.handlers.w3x.simulation.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;

import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUpgradeType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CUpgradeClass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.upgrade.CUpgradeEffect;

import org.junit.jupiter.api.Test;

/** 职责：补齐升级效果分派链的剩余等价类与短/未知效果标识处理。 */
public class CUpgradeDataEffectDispatchContractTest {

	private static CUpgradeType type(final String id, final String[] effects) {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final Element element = new Element(id, table);
		for (int i = 0; i < effects.length; i++) {
			final int slot = i + 1;
			element.setField("effect" + slot, effects[i]);
			element.setField("base" + slot, "2");
			element.setField("mod" + slot, "3");
			element.setField("code" + slot, "A000");
		}
		element.setField("maxlevel", "1");
		element.setField("class", "armor");
		element.setField("race", "human");
		element.setField("Name", "Effect Level");
		element.setField("Requires", "");
		element.setField("Requiresamount", "");
		table.put(id, element);
		return new CUpgradeData(null, table, new DataTable(StringBundle.EMPTY)).getType(War3ID.fromString(id));
	}

	private static String names(final CUpgradeType upgradeType) {
		final List<CUpgradeEffect> effects = upgradeType.getUpgradeEffects();
		final StringBuilder builder = new StringBuilder();
		for (int i = 0; i < effects.size(); i++) {
			if (i > 0) {
				builder.append(',');
			}
			builder.append(effects.get(i).getClass().getSimpleName());
		}
		return builder.toString();
	}

	@Test
	public void regenerationAndFloatEffectsAreDispatched() {
		final CUpgradeType upgradeType = type("R100",
				new String[] { "rmnx", "rmvx", "rmnr", "rhpo" });
		assertEquals("CUpgradeEffectManaPoints,CUpgradeEffectMovementSpeed,CUpgradeEffectManaRegen,"
				+ "CUpgradeEffectHitPointsPcnt", names(upgradeType));
		assertSame(CUpgradeClass.ARMOR, upgradeType.getUpgradeClass());
		assertEquals("Effect Level", upgradeType.getLevel(0).getName());
	}

	@Test
	public void percentageAndAttackEffectsAreDispatched() {
		final CUpgradeType upgradeType = type("R101",
				new String[] { "rman", "rmov", "ratx", "ratr" });
		assertEquals("CUpgradeEffectManaPointsPcnt,CUpgradeEffectMovementSpeedPcnt,"
				+ "CUpgradeEffectAttackDamage,CUpgradeEffectAttackRange", names(upgradeType));
	}

	@Test
	public void speedRegenTechMaxAndDefenseEffectsAreDispatched() {
		final CUpgradeType upgradeType = type("R102",
				new String[] { "rats", "rhpr", "rtma", "rarm" });
		assertEquals("CUpgradeEffectAttackSpeed,CUpgradeEffectHitPointRegen,"
				+ "CUpgradeEffectTechMaxAllowed,CUpgradeEffectDefenseUpgradeBonus", names(upgradeType));
	}

	@Test
	public void shortAndUnknownEffectIdsProduceNoEffects() {
		final CUpgradeType underscore = type("R103", new String[] { "_", "_" });
		assertEquals("", names(underscore));
		final CUpgradeType shortId = type("R104", new String[] { "abc", "zzzz" });
		assertEquals("", names(shortId));
		assertEquals(1, shortId.getLevelCount());
	}
}
